package nax.glamourer.client.paint;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import nax.glamourer.Glamourer;
import nax.glamourer.paint.PaintData;
import nax.glamourer.paint.PaintLogic;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Loads source textures for palette extraction and builds cached, standalone recoloured textures
 * for live previews and worn/held rendering. Dynamic textures are keyed by the base texture, the
 * baked dye tint and the resolved per-colour map so different edit lists that produce the same
 * pixel mapping share one texture. All methods must be called on the client render/main thread.
 */
public final class PaintTextureCache {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int MAX_CACHED_TEXTURES = 96;
    private static final int MAX_CACHED_REQUESTS = 512;

    private static final Map<ResourceLocation, NativeImage> SOURCE_IMAGES = new HashMap<>();
    private static final Map<ResourceLocation, Boolean> MISSING_IMAGES = new HashMap<>();
    private static final LinkedHashMap<PaintRequest, ResolvedTextureKey> RESOLVED_REQUESTS =
            new LinkedHashMap<>(64, 0.75F, true);
    private static final LinkedHashMap<ResolvedTextureKey, ResourceLocation> PAINTED_TEXTURES =
            new LinkedHashMap<>(32, 0.75F, true);
    private static final Deque<ResourceLocation> PENDING_RELEASE = new ArrayDeque<>();
    private static long nextTextureId = 1L;
    private static int generation;

    private PaintTextureCache() {
    }

    /**
     * Returns the unmodified source image for a texture location, or null when it cannot be loaded.
     * The returned image is shared and must never be modified.
     */
    @Nullable
    public static NativeImage getSourceImage(ResourceLocation texture) {
        if (SOURCE_IMAGES.containsKey(texture)) {
            return SOURCE_IMAGES.get(texture);
        }
        if (MISSING_IMAGES.containsKey(texture)) {
            return null;
        }

        try {
            Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(texture);
            if (resource.isEmpty()) {
                MISSING_IMAGES.put(texture, Boolean.TRUE);
                return null;
            }

            NativeImage image;
            try (InputStream stream = resource.get().open()) {
                image = NativeImage.read(stream);
            }
            SOURCE_IMAGES.put(texture, image);
            return image;
        } catch (IOException | RuntimeException exception) {
            LOGGER.warn("Could not load texture {} for Paintress", texture, exception);
            MISSING_IMAGES.put(texture, Boolean.TRUE);
            return null;
        }
    }

    /**
     * Returns a dynamic, standalone texture containing the recoloured base texture with an
     * optional dye tint baked in. The raw base location is returned only when the source image
     * cannot be loaded.
     */
    public static ResourceLocation getPaintedTexture(ResourceLocation baseTexture, int tintRgb, PaintData paint) {
        PaintRequest request = new PaintRequest(baseTexture, tintRgb, paint);
        ResolvedTextureKey key = RESOLVED_REQUESTS.get(request);
        if (key == null) {
            NativeImage source = getSourceImage(baseTexture);
            if (source == null) {
                return baseTexture;
            }
            key = new ResolvedTextureKey(baseTexture, tintRgb, buildColorMap(source, tintRgb, paint));
            RESOLVED_REQUESTS.put(request, key);
            trimRequests();
        }

        ResourceLocation cached = PAINTED_TEXTURES.get(key);
        if (cached != null) {
            return cached;
        }

        NativeImage source = getSourceImage(baseTexture);
        if (source == null) {
            return baseTexture;
        }

        int width = source.getWidth();
        int height = source.getHeight();
        NativeImage output = new NativeImage(width, height, false);
        int tintRed = tintRgb < 0 ? 255 : tintRgb >> 16 & 0xFF;
        int tintGreen = tintRgb < 0 ? 255 : tintRgb >> 8 & 0xFF;
        int tintBlue = tintRgb < 0 ? 255 : tintRgb & 0xFF;
        Map<Integer, Integer> colorMap = key.colorMap();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = source.getPixelRGBA(x, y);
                int alpha = pixel >>> 24;
                if (alpha == 0) {
                    output.setPixelRGBA(x, y, 0);
                    continue;
                }

                int rgb = abgrToRgb(pixel);
                if (tintRgb >= 0) {
                    rgb = applyTint(rgb, tintRed, tintGreen, tintBlue);
                }
                rgb = colorMap.getOrDefault(rgb, rgb);
                output.setPixelRGBA(x, y, rgbToAbgr(alpha, rgb));
            }
        }

        DynamicTexture dynamicTexture = new DynamicTexture(output);
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(
                Glamourer.MOD_ID, "dynamic/paint_" + nextTextureId++
        );
        Minecraft.getInstance().getTextureManager().register(location, dynamicTexture);
        PAINTED_TEXTURES.put(key, location);
        trimTextures();
        return location;
    }

    private static Map<Integer, Integer> buildColorMap(NativeImage source, int tintRgb, PaintData paint) {
        int tintRed = tintRgb < 0 ? 255 : tintRgb >> 16 & 0xFF;
        int tintGreen = tintRgb < 0 ? 255 : tintRgb >> 8 & 0xFF;
        int tintBlue = tintRgb < 0 ? 255 : tintRgb & 0xFF;
        Map<Integer, Integer> resolved = new HashMap<>();

        for (int y = 0; y < source.getHeight(); y++) {
            for (int x = 0; x < source.getWidth(); x++) {
                int pixel = source.getPixelRGBA(x, y);
                if ((pixel >>> 24) == 0) {
                    continue;
                }
                int rgb = abgrToRgb(pixel);
                if (tintRgb >= 0) {
                    rgb = applyTint(rgb, tintRed, tintGreen, tintBlue);
                }
                resolved.computeIfAbsent(rgb, key -> PaintLogic.recolorRgb(key, paint.operations()));
            }
        }
        return Map.copyOf(resolved);
    }

    private static int applyTint(int rgb, int tintRed, int tintGreen, int tintBlue) {
        int red = (rgb >> 16 & 0xFF) * tintRed / 255;
        int green = (rgb >> 8 & 0xFF) * tintGreen / 255;
        int blue = (rgb & 0xFF) * tintBlue / 255;
        return red << 16 | green << 8 | blue;
    }

    private static void trimRequests() {
        if (RESOLVED_REQUESTS.size() <= MAX_CACHED_REQUESTS) {
            return;
        }
        Iterator<Map.Entry<PaintRequest, ResolvedTextureKey>> iterator = RESOLVED_REQUESTS.entrySet().iterator();
        while (RESOLVED_REQUESTS.size() > MAX_CACHED_REQUESTS && iterator.hasNext()) {
            iterator.next();
            iterator.remove();
        }
    }

    private static void trimTextures() {
        if (PAINTED_TEXTURES.size() <= MAX_CACHED_TEXTURES) {
            return;
        }

        Iterator<Map.Entry<ResolvedTextureKey, ResourceLocation>> iterator = PAINTED_TEXTURES.entrySet().iterator();
        while (PAINTED_TEXTURES.size() > MAX_CACHED_TEXTURES && iterator.hasNext()) {
            Map.Entry<ResolvedTextureKey, ResourceLocation> entry = iterator.next();
            iterator.remove();
            PENDING_RELEASE.addLast(entry.getValue());
        }
    }

    /**
     * Releases textures that were evicted from the LRU. Called once per client tick so a texture
     * is never released while a frame that rendered with it is still being batched.
     */
    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        while (!PENDING_RELEASE.isEmpty()) {
            minecraft.getTextureManager().release(PENDING_RELEASE.removeFirst());
        }
    }

    /**
     * Drops all cached images and dynamic textures, for example after a resource reload.
     */
    public static void clear() {
        Minecraft minecraft = Minecraft.getInstance();
        for (ResourceLocation location : PAINTED_TEXTURES.values()) {
            minecraft.getTextureManager().release(location);
        }
        while (!PENDING_RELEASE.isEmpty()) {
            minecraft.getTextureManager().release(PENDING_RELEASE.removeFirst());
        }
        PAINTED_TEXTURES.clear();
        RESOLVED_REQUESTS.clear();
        for (NativeImage image : SOURCE_IMAGES.values()) {
            image.close();
        }
        SOURCE_IMAGES.clear();
        MISSING_IMAGES.clear();
        generation++;
    }

    public static int getGeneration() {
        return generation;
    }

    public static int abgrToRgb(int pixel) {
        return (pixel & 0xFF) << 16 | (pixel >>> 8 & 0xFF) << 8 | pixel >>> 16 & 0xFF;
    }

    public static int rgbToAbgr(int alpha, int rgb) {
        return (alpha & 0xFF) << 24 | (rgb & 0xFF) << 16 | (rgb >>> 8 & 0xFF) << 8 | rgb >>> 16 & 0xFF;
    }

    private record PaintRequest(ResourceLocation texture, int tintRgb, PaintData paint) {
    }

    private record ResolvedTextureKey(ResourceLocation texture, int tintRgb, Map<Integer, Integer> colorMap) {
    }
}
