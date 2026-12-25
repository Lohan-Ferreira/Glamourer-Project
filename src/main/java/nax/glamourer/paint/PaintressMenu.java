package nax.glamourer.paint;

import java.util.ArrayList;
import java.util.List;
import nax.glamourer.transformation.AppearanceLogic;
import nax.glamourer.transformation.ModBlocks;
import nax.glamourer.transformation.ModComponents;
import nax.glamourer.transformation.ModMenus;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class PaintressMenu extends ItemCombinerMenu {
    public static final int TARGET_SLOT = 0;
    public static final int RESULT_SLOT = 1;

    public static final int TARGET_X = 44;
    public static final int RESULT_X = 124;
    public static final int SLOT_Y = 38;

    private final List<PaintOp> pendingOps = new ArrayList<>();
    private ItemStack lastTargetKey = ItemStack.EMPTY;

    /** Used by the client, where the menu is created from the menu type without a block position. */
    public PaintressMenu(int syncId, Inventory inventory) {
        this(syncId, inventory, ContainerLevelAccess.NULL);
    }

    public PaintressMenu(int syncId, Inventory inventory, ContainerLevelAccess access) {
        super(ModMenus.PAINTRESS.get(), syncId, inventory, access);
    }

    @Override
    protected ItemCombinerMenuSlotDefinition createInputSlotDefinitions() {
        return ItemCombinerMenuSlotDefinition.create()
                .withSlot(TARGET_SLOT, TARGET_X, SLOT_Y, AppearanceLogic::isSupported)
                .withResultSlot(RESULT_SLOT, RESULT_X, SLOT_Y)
                .build();
    }

    @Override
    protected boolean isValidBlock(BlockState state) {
        return state.is(ModBlocks.PAINTRESS.get());
    }

    @Override
    protected boolean mayPickup(Player player, boolean hasItem) {
        return hasItem;
    }

    @Override
    public void slotsChanged(Container container) {
        if (container == this.inputSlots && !this.player.level().isClientSide) {
            this.syncPendingFromTarget();
        }
        super.slotsChanged(container);
    }

    private void syncPendingFromTarget() {
        ItemStack target = this.inputSlots.getItem(TARGET_SLOT);
        ItemStack key = target.isEmpty() ? ItemStack.EMPTY : target.copyWithCount(1);
        if (ItemStack.isSameItemSameComponents(key, this.lastTargetKey)) {
            return;
        }

        this.lastTargetKey = key;
        this.pendingOps.clear();
        PaintData existing = AppearanceLogic.getStoredPaint(target);
        if (existing != null) {
            this.pendingOps.addAll(existing.operations());
        }
    }

    @Override
    public void createResult() {
        if (this.player.level().isClientSide) {
            // The client displays the server-synchronized result slot; pending edits live on the server.
            return;
        }

        ItemStack target = this.inputSlots.getItem(TARGET_SLOT);
        if (target.isEmpty() || !AppearanceLogic.isSupported(target)) {
            this.resultSlots.setItem(0, ItemStack.EMPTY);
            return;
        }

        ItemStack result = target.copyWithCount(1);
        if (this.pendingOps.isEmpty()) {
            result.remove(ModComponents.PAINT.get());
        } else {
            result.set(ModComponents.PAINT.get(), new PaintData(this.pendingOps));
        }
        this.resultSlots.setItem(0, result);
    }

    /**
     * Applies a validated edit request to the server-side pending operation list. The result slot
     * carrying the pending {@code glamourer:paint} component is then synchronized to the client.
     */
    public void handleEdit(int action, int fromColor, int toColor, boolean recolorSimilarShades) {
        if (this.player.level().isClientSide) {
            return;
        }

        ItemStack target = this.inputSlots.getItem(TARGET_SLOT);
        if (target.isEmpty() || !AppearanceLogic.isSupported(target)) {
            return;
        }

        int from = fromColor & PaintOp.MAX_COLOR;
        int to = toColor & PaintOp.MAX_COLOR;
        boolean changed = false;

        switch (action) {
            case PaintEditPayload.ACTION_SET -> {
                if (from == to) {
                    changed = this.pendingOps.removeIf(operation -> operation.fromColor() == from);
                } else {
                    int existing = this.findOperation(from);
                    PaintOp operation = new PaintOp(from, to, recolorSimilarShades);
                    if (existing >= 0) {
                        if (!operation.equals(this.pendingOps.get(existing))) {
                            this.pendingOps.set(existing, operation);
                            changed = true;
                        }
                    } else if (this.pendingOps.size() < PaintData.MAX_OPERATIONS) {
                        this.pendingOps.add(operation);
                        changed = true;
                    }
                }
            }
            case PaintEditPayload.ACTION_REMOVE -> changed = this.pendingOps.removeIf(operation -> operation.fromColor() == from);
            case PaintEditPayload.ACTION_CLEAR -> {
                if (!this.pendingOps.isEmpty()) {
                    this.pendingOps.clear();
                    changed = true;
                }
            }
            default -> {
                return;
            }
        }

        if (changed) {
            this.createResult();
            this.broadcastChanges();
        }
    }

    private int findOperation(int fromColor) {
        for (int i = 0; i < this.pendingOps.size(); i++) {
            if (this.pendingOps.get(i).fromColor() == fromColor) {
                return i;
            }
        }
        return -1;
    }

    @Override
    protected void onTake(Player player, ItemStack stack) {
        ItemStack target = this.inputSlots.getItem(TARGET_SLOT);
        if (!target.isEmpty()) {
            target.shrink(1);
            this.inputSlots.setItem(TARGET_SLOT, target.isEmpty() ? ItemStack.EMPTY : target);
        }

        this.access.execute((level, pos) ->
                level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0F, 1.0F));
    }
}
