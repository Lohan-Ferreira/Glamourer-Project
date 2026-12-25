package nax.glamourer.client.paint;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.List;
import org.joml.Quaternionf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import com.mojang.blaze3d.platform.Lighting;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import nax.glamourer.paint.PaintData;
import nax.glamourer.transformation.AppearanceLogic;
import org.jetbrains.annotations.Nullable;

/**
 * Client-only paint rendering: worn armor texture substitution, held tool rendering with
 * standalone recoloured textures, and the Paintress 3D preview.
 */
@Environment(EnvType.CLIENT)
public final class PaintRenderHelper {
    private static final ResourceLocation MANNEQUIN_TEXTURE = ResourceLocation.withDefaultNamespace(
            "textures/entity/player/wide/steve.png"
    );
    private static final int PREVIEW_LIGHT = 15728880;

    private static PlayerModel<LivingEntity> mannequinModel;
    private static HumanoidModel<LivingEntity> innerArmorModel;
    private static HumanoidModel<LivingEntity> outerArmorModel;

    private PaintRenderHelper() {
    }

    /**
     * Renders a painted tool in hand (or in an entity's hand) using the item's display transform
     * and standalone recoloured textures. Returns false when vanilla rendering should be used.
     */
    public static boolean renderPaintedHeldItem(
            ItemStack displayStack,
            ItemDisplayContext displayContext,
            boolean leftHand,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int light,
            @Nullable LivingEntity entity,
            @Nullable Level level,
            int seed
    ) {
        PaintData paint = AppearanceLogic.getStoredPaint(displayStack);
        AppearanceLogic.Kind kind = AppearanceLogic.getKind(displayStack);
        if (paint == null || kind == null || kind.isArmor()) {
            return false;
        }

        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        BakedModel model = itemRenderer.getModel(displayStack, level, entity, seed);
        if (model.isCustomRenderer()) {
            return false;
        }

        poseStack.pushPose();
        model.getTransforms().getTransform(displayContext).apply(leftHand, poseStack);
        poseStack.translate(-0.5F, -0.5F, -0.5F);
        renderModel(displayStack, paint, model, poseStack, bufferSource, light, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
        return true;
    }

    /**
     * Renders all quads of a model using standalone dynamic textures. Used for held tools and the
     * Paintress tool preview.
     */
    public static void renderModel(
            ItemStack stack,
            PaintData paint,
            BakedModel model,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int light,
            int overlay
    ) {
        RandomSource random = RandomSource.create();
        for (Direction direction : Direction.values()) {
            random.setSeed(42L);
            renderQuadList(stack, paint, model.getQuads(null, direction, random), poseStack, bufferSource, light, overlay);
        }
        random.setSeed(42L);
        renderQuadList(stack, paint, model.getQuads(null, null, random), poseStack, bufferSource, light, overlay);
    }

    private static void renderQuadList(
            ItemStack stack,
            PaintData paint,
            List<BakedQuad> quads,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int light,
            int overlay
    ) {
        boolean hasFoil = stack.hasFoil();
        PoseStack.Pose pose = poseStack.last();

        for (BakedQuad quad : quads) {
            TextureAtlasSprite sprite = quad.getSprite();
            if (sprite == null) {
                continue;
            }

            ResourceLocation baseTexture = spriteTexture(sprite);
            ResourceLocation paintedTexture = PaintTextureCache.getPaintedTexture(baseTexture, -1, paint);
            RenderType renderType = RenderType.entityCutoutNoCull(paintedTexture);
            VertexConsumer consumer = ItemRenderer.getFoilBufferDirect(bufferSource, renderType, true, hasFoil);
            putQuad(pose, consumer, quad, sprite, light, overlay);
        }
    }

    private static void putQuad(
            PoseStack.Pose pose,
            VertexConsumer consumer,
            BakedQuad quad,
            TextureAtlasSprite sprite,
            int light,
            int overlay
    ) {
        int[] vertices = quad.getVertices();
        int stride = 8;
        int vertexCount = vertices.length / stride;
        float uSpan = sprite.getU1() - sprite.getU0();
        float vSpan = sprite.getV1() - sprite.getV0();
        Direction direction = quad.getDirection();
        Vec3i normal = direction == null ? new Vec3i(0, 0, 1) : direction.getNormal();

        for (int i = 0; i < vertexCount; i++) {
            int index = i * stride;
            float x = Float.intBitsToFloat(vertices[index]);
            float y = Float.intBitsToFloat(vertices[index + 1]);
            float z = Float.intBitsToFloat(vertices[index + 2]);
            float u = (Float.intBitsToFloat(vertices[index + 4]) - sprite.getU0()) / uSpan;
            float v = (Float.intBitsToFloat(vertices[index + 5]) - sprite.getV0()) / vSpan;

            consumer.addVertex(pose, x, y, z)
                    .setColor(-1)
                    .setUv(u, v)
                    .setOverlay(overlay)
                    .setLight(light)
                    .setNormal(pose, normal.getX(), normal.getY(), normal.getZ());
        }
    }

    public static ResourceLocation spriteTexture(TextureAtlasSprite sprite) {
        ResourceLocation name = sprite.contents().name();
        return ResourceLocation.fromNamespaceAndPath(name.getNamespace(), "textures/" + name.getPath() + ".png");
    }

    /**
     * Renders the live Paintress preview into the given screen-space box.
     */
    public static void renderPreview(
            GuiGraphics guiGraphics,
            int x,
            int y,
            int width,
            int height,
            ItemStack result
    ) {
        AppearanceLogic.Kind kind = AppearanceLogic.getKind(result);
        if (kind == null) {
            return;
        }

        ItemStack visual = AppearanceLogic.getDisplayedAppearance(result);
        if (visual.isEmpty()) {
            return;
        }

        PaintData paint = AppearanceLogic.getStoredPaint(result);
        float yaw = (System.currentTimeMillis() % 36000L) * 0.01F;

        if (kind.isArmor()) {
            renderArmorPreview(guiGraphics, x, y, width, height, visual, paint, kind, yaw);
        } else {
            renderToolPreview(guiGraphics, x, y, width, height, visual, paint, yaw);
        }
    }

    private static void renderArmorPreview(
            GuiGraphics guiGraphics,
            int x,
            int y,
            int width,
            int height,
            ItemStack visual,
            @Nullable PaintData paint,
            AppearanceLogic.Kind kind,
            float yaw
    ) {
        ensureModels();
        guiGraphics.enableScissor(x, y, x + width, y + height);
        guiGraphics.pose().pushPose();
        float centerX = x + width / 2.0F;
        float centerY = y + height / 2.0F + 1.0F;
        float scale = Math.min(width, height) * 0.3125F;

        // Match the transform chain used by InventoryScreen's entity preview so the mannequin is
        // upright, centred and facing the viewer, then add a slow turn around its vertical axis.
        Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI);
        rotation.mul(new Quaternionf().rotateY((float) Math.toRadians(180.0F - yaw * 0.6F)));
        guiGraphics.pose().translate(centerX, centerY, 60.0);
        guiGraphics.pose().scale(scale, scale, -scale);
        guiGraphics.pose().translate(0.0F, 0.9625F, 0.0F);
        guiGraphics.pose().mulPose(rotation);
        guiGraphics.pose().scale(-1.0F, -1.0F, 1.0F);
        guiGraphics.pose().translate(0.0F, -1.501F, 0.0F);

        Lighting.setupForEntityInInventory();
        MultiBufferSource.BufferSource bufferSource = guiGraphics.bufferSource();

        mannequinModel.setAllVisible(true);
        VertexConsumer mannequinConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(MANNEQUIN_TEXTURE));
        mannequinModel.renderToBuffer(guiGraphics.pose(), mannequinConsumer, PREVIEW_LIGHT, OverlayTexture.NO_OVERLAY, -1);

        HumanoidModel<LivingEntity> armorModel = kind == AppearanceLogic.Kind.LEGGINGS ? innerArmorModel : outerArmorModel;
        armorModel.setAllVisible(false);
        switch (kind) {
            case HELMET -> {
                armorModel.head.visible = true;
                armorModel.hat.visible = true;
            }
            case CHESTPLATE -> {
                armorModel.body.visible = true;
                armorModel.rightArm.visible = true;
                armorModel.leftArm.visible = true;
            }
            case LEGGINGS -> {
                armorModel.body.visible = true;
                armorModel.rightLeg.visible = true;
                armorModel.leftLeg.visible = true;
            }
            case BOOTS -> {
                armorModel.rightLeg.visible = true;
                armorModel.leftLeg.visible = true;
            }
            default -> {
            }
        }
        renderArmorLayers(guiGraphics.pose(), bufferSource, PREVIEW_LIGHT, armorModel, visual, paint, kind);

        guiGraphics.flush();
        guiGraphics.pose().popPose();
        guiGraphics.disableScissor();
        Lighting.setupFor3DItems();
    }

    private static void renderToolPreview(
            GuiGraphics guiGraphics,
            int x,
            int y,
            int width,
            int height,
            ItemStack visual,
            @Nullable PaintData paint,
            float yaw
    ) {
        Minecraft minecraft = Minecraft.getInstance();
        BakedModel model = minecraft.getItemRenderer().getModel(visual, minecraft.level, null, 0);
        PaintData effectivePaint = paint == null ? PaintData.empty() : paint;

        guiGraphics.enableScissor(x, y, x + width, y + height);
        guiGraphics.pose().pushPose();
        float centerX = x + width / 2.0F;
        float centerY = y + height / 2.0F;
        float scale = Math.min(width, height) * 0.62F;

        guiGraphics.pose().translate(centerX, centerY, 80.0);
        guiGraphics.pose().mulPose(Axis.YP.rotationDegrees(yaw * 0.8F));
        guiGraphics.pose().mulPose(Axis.XP.rotationDegrees(-18.0F));
        guiGraphics.pose().scale(scale, -scale, scale);
        model.getTransforms().getTransform(ItemDisplayContext.GUI).apply(false, guiGraphics.pose());
        guiGraphics.pose().translate(-0.5, -0.5, -0.5);

        boolean flat = !model.usesBlockLight();
        if (flat) {
            Lighting.setupForFlatItems();
        } else {
            Lighting.setupFor3DItems();
        }
        renderModel(visual, effectivePaint, model, guiGraphics.pose(), guiGraphics.bufferSource(), PREVIEW_LIGHT, OverlayTexture.NO_OVERLAY);
        guiGraphics.flush();
        guiGraphics.pose().popPose();
        guiGraphics.disableScissor();
        Lighting.setupFor3DItems();
    }

    /**
     * Renders the visible armor layers for a humanoid model. When paint is present, dye tints are
     * baked into the recoloured result and the layer is rendered untinted.
     */
    public static void renderArmorLayers(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int light,
            HumanoidModel<?> armorModel,
            ItemStack visual,
            @Nullable PaintData paint,
            AppearanceLogic.Kind kind
    ) {
        if (!(visual.getItem() instanceof ArmorItem armorItem)) {
            return;
        }

        boolean inner = kind == AppearanceLogic.Kind.LEGGINGS;
        ArmorMaterial material = armorItem.getMaterial().value();
        boolean dyeableItem = visual.is(ItemTags.DYEABLE);
        int dyeRgb = dyeableItem
                ? DyedItemColor.getOrDefault(visual, DyedItemColor.LEATHER_COLOR) & 0xFFFFFF
                : -1;

        for (ArmorMaterial.Layer layer : material.layers()) {
            int tint = dyeableItem && layer.dyeable() ? dyeRgb : -1;
            ResourceLocation baseTexture = layer.texture(inner);
            ResourceLocation texture = baseTexture;
            int color = -1;
            if (paint != null) {
                texture = PaintTextureCache.getPaintedTexture(baseTexture, tint, paint);
            } else if (tint >= 0) {
                color = 0xFF000000 | tint;
            }

            VertexConsumer consumer = bufferSource.getBuffer(RenderType.armorCutoutNoCull(texture));
            armorModel.renderToBuffer(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, color);
        }
    }

    private static void ensureModels() {
        if (mannequinModel != null) {
            return;
        }

        EntityModelSet modelSet = Minecraft.getInstance().getEntityModels();
        mannequinModel = new PlayerModel<>(modelSet.bakeLayer(ModelLayers.PLAYER), false);
        mannequinModel.leftSleeve.visible = true;
        mannequinModel.rightSleeve.visible = true;
        mannequinModel.leftPants.visible = true;
        mannequinModel.rightPants.visible = true;
        mannequinModel.jacket.visible = true;
        innerArmorModel = new HumanoidModel<>(modelSet.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR));
        outerArmorModel = new HumanoidModel<>(modelSet.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR));
    }
}
