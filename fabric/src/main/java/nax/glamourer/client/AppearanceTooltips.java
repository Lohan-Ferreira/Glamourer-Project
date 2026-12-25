package nax.glamourer.client;

import nax.glamourer.transformation.AppearanceLogic;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class AppearanceTooltips {
    private AppearanceTooltips() {
    }

    public static void register() {
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            ItemStack appearance = AppearanceLogic.getStoredAppearance(stack);
            if (!appearance.isEmpty()) {
                Component sourceName = Component.empty()
                        .append(appearance.getHoverName())
                        .withStyle(appearance.getRarity().color());

                lines.add(Component.translatable("tooltip.glamourer.altered_appearance", sourceName)
                        .withStyle(ChatFormatting.GRAY));
            }

            if (AppearanceLogic.hasPaint(stack)) {
                lines.add(Component.translatable("tooltip.glamourer.painted")
                        .withStyle(ChatFormatting.GRAY));
            }
        });
    }
}
