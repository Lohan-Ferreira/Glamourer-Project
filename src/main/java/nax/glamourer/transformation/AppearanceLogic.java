package nax.glamourer.transformation;

import java.util.Objects;
import nax.glamourer.paint.PaintData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.component.DyedItemColor;
import org.jetbrains.annotations.Nullable;

/**
 * Shared rules for copying and removing armor and tool appearances. Both the server menu and the
 * client screen use this class so that validation and previews always agree.
 */
public final class AppearanceLogic {
    public enum Status {
        EMPTY,
        NEED_TARGET,
        NEED_SOURCE,
        MISMATCH,
        SAME,
        APPLY,
        REMOVE
    }

    /**
     * The categories that can receive a copied appearance. Armor pieces only match the same
     * equipment slot, and tools only match the same tool type (pickaxe to pickaxe, sword to sword,
     * etc.), regardless of material.
     */
    public enum Kind {
        HELMET,
        CHESTPLATE,
        LEGGINGS,
        BOOTS,
        SWORD,
        PICKAXE,
        AXE,
        SHOVEL,
        HOE;

        public boolean isArmor() {
            return this.ordinal() <= BOOTS.ordinal();
        }
    }

    public record Outcome(ItemStack result, Status status, ItemStack visual) {
        static final Outcome EMPTY = new Outcome(ItemStack.EMPTY, Status.EMPTY, ItemStack.EMPTY);
    }

    private AppearanceLogic() {
    }

    /**
     * Player-wearable armor only. BODY armor (such as wolf armor) has no humanoid worn layer and is
     * deliberately excluded. Tools are grouped by vanilla tool tags so datapack/modded entries in
     * those tags are handled consistently too.
     */
    @Nullable
    public static Kind getKind(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }

        if (stack.getItem() instanceof ArmorItem armorItem && armorItem.getType().hasTrims()) {
            return switch (armorItem.getEquipmentSlot()) {
                case HEAD -> Kind.HELMET;
                case CHEST -> Kind.CHESTPLATE;
                case LEGS -> Kind.LEGGINGS;
                case FEET -> Kind.BOOTS;
                default -> null;
            };
        }

        if (stack.is(ItemTags.SWORDS)) {
            return Kind.SWORD;
        }
        if (stack.is(ItemTags.PICKAXES)) {
            return Kind.PICKAXE;
        }
        if (stack.is(ItemTags.AXES)) {
            return Kind.AXE;
        }
        if (stack.is(ItemTags.SHOVELS)) {
            return Kind.SHOVEL;
        }
        if (stack.is(ItemTags.HOES)) {
            return Kind.HOE;
        }

        return null;
    }

    public static boolean isSupported(ItemStack stack) {
        return getKind(stack) != null;
    }

    /**
     * Creates the compact stack that is actually stored. Only the source item, its dye and its
     * armor trim affect the worn/held model; stats, names, enchantments and other data are not
     * copied.
     */
    public static ItemStack sanitize(ItemStack source) {
        Kind kind = getKind(source);
        if (kind == null) {
            return ItemStack.EMPTY;
        }

        ItemStack visual = new ItemStack(source.getItem());
        if (kind.isArmor()) {
            if (source.is(ItemTags.DYEABLE)) {
                DyedItemColor dye = source.get(DataComponents.DYED_COLOR);
                if (dye != null) {
                    visual.set(DataComponents.DYED_COLOR, dye);
                }
            }

            ArmorTrim trim = source.get(DataComponents.TRIM);
            if (trim != null) {
                visual.set(DataComponents.TRIM, trim);
            }
        }

        return visual;
    }

    /**
     * Returns the valid copied appearance stored on a stack, or an empty stack if none is present.
     */
    public static ItemStack getStoredAppearance(ItemStack stack) {
        Kind kind = getKind(stack);
        if (kind == null) {
            return ItemStack.EMPTY;
        }

        AppearanceData data = stack.get(ModComponents.APPEARANCE.get());
        if (data == null) {
            return ItemStack.EMPTY;
        }

        ItemStack stored = data.toStack();
        if (stored.isEmpty() || getKind(stored) != kind) {
            return ItemStack.EMPTY;
        }

        return sanitize(stored);
    }

    public static boolean hasAlteredAppearance(ItemStack stack) {
        return !getStoredAppearance(stack).isEmpty();
    }

    /**
     * Returns the valid paint data stored on a stack, or null when the stack has no paint edits.
     */
    @Nullable
    public static PaintData getStoredPaint(ItemStack stack) {
        if (getKind(stack) == null) {
            return null;
        }

        PaintData paint = stack.get(ModComponents.PAINT.get());
        return paint == null || paint.isEmpty() ? null : paint;
    }

    public static boolean hasPaint(ItemStack stack) {
        return getStoredPaint(stack) != null;
    }

    /**
     * The look an armor piece or tool currently has: its copied look when present, otherwise its
     * own look. Paint is stored separately on the stack and is deliberately not part of this
     * sanitized appearance stack.
     */
    public static ItemStack getDisplayedAppearance(ItemStack stack) {
        ItemStack stored = getStoredAppearance(stack);
        return stored.isEmpty() ? sanitize(stack) : stored;
    }

    public static ItemStack withoutAppearance(ItemStack stack) {
        ItemStack result = stack.copy();
        result.remove(ModComponents.APPEARANCE.get());
        result.remove(ModComponents.PAINT.get());
        return result;
    }

    public static Outcome evaluate(ItemStack target, ItemStack source) {
        if (target.isEmpty()) {
            return source.isEmpty() ? Outcome.EMPTY : new Outcome(ItemStack.EMPTY, Status.NEED_TARGET, ItemStack.EMPTY);
        }

        Kind targetKind = getKind(target);
        if (targetKind == null) {
            return Outcome.EMPTY;
        }

        if (source.isEmpty()) {
            ItemStack stored = getStoredAppearance(target);
            PaintData paint = getStoredPaint(target);
            if (!stored.isEmpty() || paint != null) {
                ItemStack visual = stored.isEmpty() ? sanitize(target) : stored;
                return new Outcome(withoutAppearance(target).copyWithCount(1), Status.REMOVE, visual);
            }
            return new Outcome(ItemStack.EMPTY, Status.NEED_SOURCE, ItemStack.EMPTY);
        }

        Kind sourceKind = getKind(source);
        if (sourceKind == null) {
            return new Outcome(ItemStack.EMPTY, Status.NEED_SOURCE, ItemStack.EMPTY);
        }

        if (targetKind != sourceKind) {
            return new Outcome(ItemStack.EMPTY, Status.MISMATCH, ItemStack.EMPTY);
        }

        ItemStack visual = getDisplayedAppearance(source);
        if (visual.isEmpty() || getKind(visual) != targetKind) {
            return new Outcome(ItemStack.EMPTY, Status.MISMATCH, ItemStack.EMPTY);
        }

        PaintData sourcePaint = getStoredPaint(source);
        ItemStack current = getDisplayedAppearance(target);
        PaintData targetPaint = getStoredPaint(target);
        if (ItemStack.isSameItemSameComponents(visual, current) && Objects.equals(sourcePaint, targetPaint)) {
            return new Outcome(ItemStack.EMPTY, Status.SAME, ItemStack.EMPTY);
        }

        ItemStack result = target.copyWithCount(1);
        result.set(ModComponents.APPEARANCE.get(), AppearanceData.fromStack(visual));
        if (sourcePaint != null) {
            result.set(ModComponents.PAINT.get(), sourcePaint);
        } else {
            result.remove(ModComponents.PAINT.get());
        }
        return new Outcome(result, Status.APPLY, visual);
    }
}
