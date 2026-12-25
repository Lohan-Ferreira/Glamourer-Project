package nax.glamourer.client.render;

import nax.glamourer.paint.PaintData;
import nax.glamourer.transformation.AppearanceLogic;
import nax.glamourer.transformation.ModComponents;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public final class AppearanceRenderHelper {
    private AppearanceRenderHelper() {
    }

    /**
     * Returns the stack that should be drawn on the wearer or in a hand. When no appearance is
     * stored, the equipped stack is returned unchanged. Enchantment glint is taken from the
     * equipped item so it continues to reflect the item's real enchantments.
     */
    public static ItemStack getDisplayStack(ItemStack equipped) {
        ItemStack stored = AppearanceLogic.getStoredAppearance(equipped);
        PaintData paint = AppearanceLogic.getStoredPaint(equipped);
        if (stored.isEmpty() && paint == null) {
            return equipped;
        }

        ItemStack visual = stored.isEmpty() ? equipped.copy() : stored;
        if (paint != null) {
            visual.set(ModComponents.PAINT, paint);
        } else {
            visual.remove(ModComponents.PAINT);
        }
        visual.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, equipped.hasFoil());
        return visual;
    }
}
