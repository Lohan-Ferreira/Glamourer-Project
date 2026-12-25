package nax.glamourer.transformation;

import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.sounds.SoundEvents;

public class TransformationMenu extends ItemCombinerMenu {
    public static final int TARGET_SLOT = 0;
    public static final int SOURCE_SLOT = 1;
    public static final int RESULT_SLOT = 2;

    public static final int TARGET_X = 27;
    public static final int SOURCE_X = 76;
    public static final int RESULT_X = 134;
    public static final int SLOT_Y = 48;

    /** Used by the client, where the menu is created from the menu type without a block position. */
    public TransformationMenu(int syncId, Inventory inventory) {
        this(syncId, inventory, ContainerLevelAccess.NULL);
    }

    public TransformationMenu(int syncId, Inventory inventory, ContainerLevelAccess access) {
        super(ModMenus.TRANSFORMATION_TABLE.get(), syncId, inventory, access);
    }

    @Override
    protected ItemCombinerMenuSlotDefinition createInputSlotDefinitions() {
        return ItemCombinerMenuSlotDefinition.create()
                .withSlot(TARGET_SLOT, TARGET_X, SLOT_Y, AppearanceLogic::isSupported)
                .withSlot(SOURCE_SLOT, SOURCE_X, SLOT_Y, AppearanceLogic::isSupported)
                .withResultSlot(RESULT_SLOT, RESULT_X, SLOT_Y)
                .build();
    }

    @Override
    protected boolean isValidBlock(BlockState state) {
        return state.is(ModBlocks.TRANSFORMATION_TABLE.get());
    }

    @Override
    protected boolean mayPickup(Player player, boolean hasItem) {
        return hasItem;
    }

    @Override
    public void createResult() {
        AppearanceLogic.Outcome outcome = AppearanceLogic.evaluate(
                this.inputSlots.getItem(TARGET_SLOT),
                this.inputSlots.getItem(SOURCE_SLOT)
        );
        this.resultSlots.setItem(0, outcome.result());
    }

    @Override
    protected void onTake(Player player, ItemStack stack) {
        // The source is a reusable template and is deliberately left untouched.
        ItemStack target = this.inputSlots.getItem(TARGET_SLOT);
        if (!target.isEmpty()) {
            target.shrink(1);
            this.inputSlots.setItem(TARGET_SLOT, target.isEmpty() ? ItemStack.EMPTY : target);
        }

        this.access.execute((level, pos) ->
                level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F));
    }
}
