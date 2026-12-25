package nax.glamourer.client.transformation;

import nax.glamourer.Glamourer;
import nax.glamourer.transformation.AppearanceLogic;
import nax.glamourer.transformation.TransformationMenu;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class TransformationScreen extends ItemCombinerScreen<TransformationMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Glamourer.MOD_ID, "textures/gui/container/transformation_table.png"
    );

    private static final int TITLE_COLOR = 0x3F354F;
    private static final int CAPTION_COLOR = 0x625A70;
    private static final int APPLY_COLOR = 0x5B2D8E;
    private static final int REMOVE_COLOR = 0x2D5B8E;
    private static final int ERROR_COLOR = 0xA62A2A;
    private static final int HINT_COLOR = 0x66606E;

    private static final int TITLE_Y = 5;
    private static final int CAPTION_Y = 35;
    private static final int APPLY_LABEL_Y = 15;
    private static final int APPLY_SOURCE_Y = 24;
    private static final int STATUS_Y = 19;

    public TransformationScreen(TransformationMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, TEXTURE);
        this.titleLabelX = 8;
        this.titleLabelY = TITLE_Y;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 72;
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        super.renderLabels(guiGraphics, mouseX, mouseY);

        int centerX = this.imageWidth / 2;
        drawCentered(guiGraphics, Component.translatable("gui.glamourer.target"),
                TransformationMenu.TARGET_X + 8, CAPTION_Y, CAPTION_COLOR);
        drawCentered(guiGraphics, Component.translatable("gui.glamourer.source"),
                TransformationMenu.SOURCE_X + 8, CAPTION_Y, CAPTION_COLOR);

        AppearanceLogic.Outcome outcome = AppearanceLogic.evaluate(
                this.menu.getSlot(TransformationMenu.TARGET_SLOT).getItem(),
                this.menu.getSlot(TransformationMenu.SOURCE_SLOT).getItem()
        );

        switch (outcome.status()) {
            case APPLY -> {
                drawCentered(guiGraphics, Component.translatable("gui.glamourer.status.apply"),
                        centerX, APPLY_LABEL_Y, APPLY_COLOR);
                drawCentered(guiGraphics, outcome.visual().getHoverName(),
                        centerX, APPLY_SOURCE_Y, APPLY_COLOR);
            }
            case REMOVE -> drawCentered(guiGraphics,
                    Component.translatable("gui.glamourer.status.remove"), centerX, STATUS_Y, REMOVE_COLOR);
            case MISMATCH -> drawCentered(guiGraphics,
                    Component.translatable("gui.glamourer.status.mismatch"), centerX, STATUS_Y, ERROR_COLOR);
            case SAME -> drawCentered(guiGraphics,
                    Component.translatable("gui.glamourer.status.same"), centerX, STATUS_Y, HINT_COLOR);
            case NEED_SOURCE -> drawCentered(guiGraphics,
                    Component.translatable("gui.glamourer.status.need_source"), centerX, STATUS_Y, HINT_COLOR);
            case NEED_TARGET -> drawCentered(guiGraphics,
                    Component.translatable("gui.glamourer.status.need_target"), centerX, STATUS_Y, HINT_COLOR);
            case EMPTY -> {
            }
        }
    }

    @Override
    protected void renderTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (this.menu.getCarried().isEmpty() && this.hoveredSlot != null && !this.hoveredSlot.hasItem()) {
            if (this.hoveredSlot.index == TransformationMenu.TARGET_SLOT) {
                guiGraphics.renderTooltip(this.font, Component.translatable("tooltip.glamourer.target_slot"), mouseX, mouseY);
                return;
            }
            if (this.hoveredSlot.index == TransformationMenu.SOURCE_SLOT) {
                guiGraphics.renderTooltip(this.font, Component.translatable("tooltip.glamourer.source_slot"), mouseX, mouseY);
                return;
            }
        }

        super.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderErrorIcon(GuiGraphics guiGraphics, int x, int y) {
        // Invalid combinations are explained by the status line instead of an overlay icon.
    }

    private void drawCentered(GuiGraphics guiGraphics, Component text, int centerX, int y, int color) {
        Font font = this.font;
        guiGraphics.drawString(font, text, centerX - font.width(text) / 2, y, color, false);
    }
}
