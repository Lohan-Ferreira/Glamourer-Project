package nax.glamourer.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import nax.glamourer.client.paint.PaintTextureCache;
import nax.glamourer.client.render.AppearanceRenderHelper;
import nax.glamourer.paint.PaintData;
import nax.glamourer.transformation.AppearanceLogic;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin {
    private static final ThreadLocal<PaintData> glamourer$currentPaint = new ThreadLocal<>();

    @Inject(method = "renderArmorPiece", at = @At("HEAD"))
    private void glamourer$resetCurrentPaint(
            PoseStack poseStack,
            MultiBufferSource multiBufferSource,
            LivingEntity livingEntity,
            EquipmentSlot equipmentSlot,
            int light,
            HumanoidModel<?> humanoidModel,
            CallbackInfo callbackInfo
    ) {
        glamourer$currentPaint.remove();
    }

    @Inject(method = "renderArmorPiece", at = @At("RETURN"))
    private void glamourer$clearCurrentPaint(
            PoseStack poseStack,
            MultiBufferSource multiBufferSource,
            LivingEntity livingEntity,
            EquipmentSlot equipmentSlot,
            int light,
            HumanoidModel<?> humanoidModel,
            CallbackInfo callbackInfo
    ) {
        glamourer$currentPaint.remove();
    }

    @ModifyVariable(method = "renderArmorPiece", at = @At("STORE"), ordinal = 0)
    private ItemStack glamourer$useStoredAppearance(ItemStack equipped) {
        glamourer$currentPaint.set(AppearanceLogic.getStoredPaint(equipped));
        return AppearanceRenderHelper.getDisplayStack(equipped);
    }

    @Inject(method = "renderModel", at = @At("HEAD"), cancellable = true)
    private void glamourer$renderPaintedArmor(
            PoseStack poseStack,
            MultiBufferSource multiBufferSource,
            int light,
            HumanoidModel<?> humanoidModel,
            int color,
            ResourceLocation resourceLocation,
            CallbackInfo callbackInfo
    ) {
        PaintData paint = glamourer$currentPaint.get();
        if (paint == null) {
            return;
        }

        int tintRgb = color == -1 ? -1 : color & 0xFFFFFF;
        ResourceLocation paintedTexture = PaintTextureCache.getPaintedTexture(resourceLocation, tintRgb, paint);
        VertexConsumer consumer = multiBufferSource.getBuffer(RenderType.armorCutoutNoCull(paintedTexture));
        humanoidModel.renderToBuffer(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, -1);
        callbackInfo.cancel();
    }
}
