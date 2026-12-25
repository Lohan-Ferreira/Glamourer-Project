package nax.glamourer.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import nax.glamourer.client.paint.PaintRenderHelper;
import nax.glamourer.client.render.AppearanceRenderHelper;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @ModifyVariable(method = "renderItem", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private ItemStack glamourer$useStoredAppearance(ItemStack itemStack) {
        return AppearanceRenderHelper.getDisplayStack(itemStack);
    }

    @Inject(method = "renderItem", at = @At("HEAD"), cancellable = true)
    private void glamourer$renderPaintedItem(
            LivingEntity livingEntity,
            ItemStack itemStack,
            ItemDisplayContext displayContext,
            boolean leftHand,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int light,
            CallbackInfo callbackInfo
    ) {
        ItemStack displayStack = AppearanceRenderHelper.getDisplayStack(itemStack);
        int seed = livingEntity.getId() + displayContext.ordinal();
        if (PaintRenderHelper.renderPaintedHeldItem(
                displayStack, displayContext, leftHand, poseStack, bufferSource, light,
                livingEntity, livingEntity.level(), seed
        )) {
            callbackInfo.cancel();
        }
    }
}
