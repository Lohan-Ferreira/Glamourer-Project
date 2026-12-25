package nax.glamourer.client;

import java.util.List;
import nax.glamourer.transformation.AppearanceLogic;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

public final class AppearanceTooltips {
    private AppearanceTooltips() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener((ItemTooltipEvent event) -> addTooltips(event.getItemStack(), event.getToolTip()));
    }

    private static void addTooltips(ItemStack stack, List<Component> lines) {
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
    }
}
