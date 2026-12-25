package nax.glamourer.client.paint;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import nax.glamourer.transformation.AppearanceLogic;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Resolves the base textures used by the item's current displayed model (copied appearance when
 * present, otherwise its own look) and extracts the unique colours shown by those textures.
 */
public final class PaintAppearanceTextures {
    public static final int MAX_PALETTE_COLORS = 128;

    private PaintAppearanceTextures() {
    }

    public record LayerTexture(ResourceLocation texture, int tintRgb) {
        public boolean hasTint() {
            return this.tintRgb >= 0;
        }
    }

    public static List<LayerTexture> describe(ItemStack displayed, @Nullable Level level) {
        AppearanceLogic.Kind kind = AppearanceLogic.getKind(displayed);
        if (kind == null) {
            return List.of();
        }

        if (kind.isArmor() && displayed.getItem() instanceof ArmorItem armorItem) {
            boolean inner = armorItem.getEquipmentSlot() == EquipmentSlot.LEGS;
            boolean dyeableItem = displayed.is(ItemTags.DYEABLE);
            int dyeRgb = dyeableItem
                    ? DyedItemColor.getOrDefault(displayed, DyedItemColor.LEATHER_COLOR) & 0xFFFFFF
                    : -1;
            List<LayerTexture> layers = new ArrayList<>();
            for (ArmorMaterial.Layer layer : armorItem.getMaterial().value().layers()) {
                int tint = dyeableItem && layer.dyeable() ? dyeRgb : -1;
                layers.add(new LayerTexture(layer.texture(inner), tint));
            }
            return layers;
        }

        BakedModel model = Minecraft.getInstance().getItemRenderer().getModel(displayed, level, null, 0);
        if (model.isCustomRenderer()) {
            return List.of();
        }

        Set<ResourceLocation> textures = new LinkedHashSet<>();
        RandomSource random = RandomSource.create();
        for (Direction direction : Direction.values()) {
            random.setSeed(42L);
            collectSprites(model.getQuads(null, direction, random), textures);
        }
        random.setSeed(42L);
        collectSprites(model.getQuads(null, null, random), textures);

        List<LayerTexture> layers = new ArrayList<>(textures.size());
        for (ResourceLocation texture : textures) {
            layers.add(new LayerTexture(texture, -1));
        }
        return layers;
    }

    private static void collectSprites(List<BakedQuad> quads, Set<ResourceLocation> textures) {
        for (BakedQuad quad : quads) {
            TextureAtlasSprite sprite = quad.getSprite();
            if (sprite == null) {
                continue;
            }
            ResourceLocation spriteName = sprite.contents().name();
            ResourceLocation png = ResourceLocation.fromNamespaceAndPath(
                    spriteName.getNamespace(), "textures/" + spriteName.getPath() + ".png"
            );
            textures.add(png);
        }
    }

    /**
     * Returns unique opaque RGB colours from all layers of the displayed model, optionally with
     * the item's current dye tint multiplied in. Most frequent colours come first.
     */
    public static List<Integer> extractPalette(ItemStack displayed, @Nullable Level level) {
        List<LayerTexture> layers = describe(displayed, level);
        if (layers.isEmpty()) {
            return List.of();
        }

        Map<Integer, Integer> counts = new HashMap<>();
        for (LayerTexture layer : layers) {
            NativeImage image = PaintTextureCache.getSourceImage(layer.texture());
            if (image == null) {
                continue;
            }

            int tintRed = layer.hasTint() ? layer.tintRgb() >> 16 & 0xFF : 255;
            int tintGreen = layer.hasTint() ? layer.tintRgb() >> 8 & 0xFF : 255;
            int tintBlue = layer.hasTint() ? layer.tintRgb() & 0xFF : 255;

            for (int y = 0; y < image.getHeight(); y++) {
                for (int x = 0; x < image.getWidth(); x++) {
                    int pixel = image.getPixelRGBA(x, y);
                    if ((pixel >>> 24) == 0) {
                        continue;
                    }

                    int rgb = PaintTextureCache.abgrToRgb(pixel);
                    if (layer.hasTint()) {
                        int red = (rgb >> 16 & 0xFF) * tintRed / 255;
                        int green = (rgb >> 8 & 0xFF) * tintGreen / 255;
                        int blue = (rgb & 0xFF) * tintBlue / 255;
                        rgb = red << 16 | green << 8 | blue;
                    }
                    counts.merge(rgb, 1, Integer::sum);
                }
            }
        }

        List<Integer> colors = new ArrayList<>(counts.keySet());
        colors.sort(Comparator
                .<Integer>comparingInt(color -> -counts.get(color))
                .thenComparingInt(color -> color & 0xFFFFFF));
        if (colors.size() > MAX_PALETTE_COLORS) {
            return List.copyOf(colors.subList(0, MAX_PALETTE_COLORS));
        }
        return List.copyOf(colors);
    }
}
