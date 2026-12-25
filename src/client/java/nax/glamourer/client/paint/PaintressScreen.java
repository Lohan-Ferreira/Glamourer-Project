package nax.glamourer.client.paint;

import java.util.ArrayList;
import java.util.List;
import nax.glamourer.Glamourer;
import nax.glamourer.paint.PaintData;
import nax.glamourer.paint.PaintEditPayload;
import nax.glamourer.paint.PaintLogic;
import nax.glamourer.paint.PaintOp;
import nax.glamourer.paint.PaintressMenu;
import nax.glamourer.transformation.AppearanceLogic;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class PaintressScreen extends AbstractContainerScreen<PaintressMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Glamourer.MOD_ID, "textures/gui/container/paintress.png"
    );

    private static final int PANEL_WIDTH = 420;
    private static final int PANEL_HEIGHT = 230;

    private static final int TITLE_COLOR = 0x3F354F;
    private static final int CAPTION_COLOR = 0x625A70;
    private static final int MUTED_COLOR = 0x625A70;
    private static final int ERROR_COLOR = 0xA62A2A;
    private static final int ACCENT_COLOR = 0x8F5FC8;
    private static final int LIGHT_TEXT = 0xF6F3FC;
    private static final int DARK_BORDER = 0xFF3E364C;
    private static final int MID_BORDER = 0xFF8B8693;
    private static final int LIGHT_FILL = 0xFFF6F3FC;
    private static final int HOVER_FILL = 0x338F5FC8;
    private static final int BUTTON_FILL = 0xFF8F5FC8;
    private static final int BUTTON_HOVER = 0xFFA274D8;
    private static final int BUTTON_DISABLED = 0xFFB8B2C5;

    // Preview box
    private static final int PREVIEW_X = 180;
    private static final int PREVIEW_Y = 10;
    private static final int PREVIEW_W = 104;
    private static final int PREVIEW_H = 104;
    private static final int PREVIEW_INNER_X = 184;
    private static final int PREVIEW_INNER_Y = 14;
    private static final int PREVIEW_INNER_W = 96;
    private static final int PREVIEW_INNER_H = 96;

    // Palette panel
    private static final int PALETTE_X = 292;
    private static final int PALETTE_Y = 8;
    private static final int PALETTE_W = 120;
    private static final int PALETTE_H = 102;
    private static final int PALETTE_COLS = 6;
    private static final int PALETTE_ROWS = 4;
    private static final int PALETTE_PAGE_SIZE = PALETTE_COLS * PALETTE_ROWS;
    private static final int PALETTE_GRID_X = 304;
    private static final int PALETTE_GRID_Y = 22;
    private static final int PALETTE_CELL = 16;
    private static final int PALETTE_PREV_X = 296;
    private static final int PALETTE_PREV_Y = 89;
    private static final int PALETTE_NEXT_X = 394;
    private static final int PALETTE_NEXT_Y = 89;
    private static final int PAGER_SIZE = 13;
    private static final int PALETTE_PAGE_TEXT_Y = 92;

    // Picker panel
    private static final int PICKER_X = 292;
    private static final int PICKER_Y = 114;
    private static final int PICKER_W = 120;
    private static final int PICKER_H = 110;
    private static final int SV_X = 296;
    private static final int SV_Y = 128;
    private static final int SV_W = 46;
    private static final int SV_H = 48;
    private static final int HUE_X = 345;
    private static final int HUE_Y = 128;
    private static final int HUE_W = 9;
    private static final int HUE_H = 48;
    private static final int PICKER_SWATCH_X = 358;
    private static final int PICKER_SWATCH_Y = 128;
    private static final int PICKER_SWATCH_W = 48;
    private static final int PICKER_SWATCH_H = 22;
    private static final int HEX_BOX_X = 296;
    private static final int HEX_BOX_Y = 189;
    private static final int HEX_BOX_W = 66;
    private static final int HEX_BOX_H = 16;
    private static final int APPLY_X = 368;
    private static final int APPLY_Y = 189;
    private static final int APPLY_W = 40;
    private static final int APPLY_H = 16;
    private static final int CHECKBOX_X = 296;
    private static final int CHECKBOX_Y = 207;
    private static final int CHECKBOX_SIZE = 10;

    // Active edits panel
    private static final int EDITS_X = 178;
    private static final int EDITS_Y = 122;
    private static final int EDITS_W = 110;
    private static final int EDITS_H = 102;
    private static final int EDIT_ROW_X = 182;
    private static final int EDIT_ROW_Y = 138;
    private static final int EDIT_ROW_W = 102;
    private static final int EDIT_ROW_H = 16;
    private static final int EDIT_ROW_STEP = 18;
    private static final int EDIT_ROWS_PER_PAGE = 3;
    private static final int EDIT_REMOVE_X = 86;
    private static final int EDIT_REMOVE_W = 14;
    private static final int EDITS_PREV_X = 182;
    private static final int EDITS_NEXT_X = 232;
    private static final int EDITS_CONTROLS_Y = 200;
    private static final int EDITS_RESET_X = 250;
    private static final int EDITS_RESET_W = 34;
    private static final int CONTROL_SIZE = 14;

    private static final int NO_DRAG = 0;
    private static final int DRAG_SV = 1;
    private static final int DRAG_HUE = 2;

    private EditBox hexBox;
    private boolean syncingHex;
    private int dragging = NO_DRAG;

    private final List<Integer> paletteColors = new ArrayList<>();
    private ItemStack paletteKey = ItemStack.EMPTY;
    private int paletteGeneration = -1;
    private ItemStack selectionKey = ItemStack.EMPTY;

    private int selectedFrom = -1;
    private int pickerColor = 0xFFFFFF;
    private float pickerHue;
    private float pickerSaturation;
    private float pickerValue = 1.0F;
    private boolean recolorSimilarShades;

    private int palettePage;
    private int editsPage;

    public PaintressScreen(PaintressMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = PANEL_WIDTH;
        this.imageHeight = PANEL_HEIGHT;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 72;
    }

    @Override
    protected void init() {
        super.init();
        this.hexBox = new ShadowlessEditBox(this.font, this.leftPos + HEX_BOX_X + 1, this.topPos + HEX_BOX_Y + 3,
                HEX_BOX_W - 2, 10, Component.empty());
        this.hexBox.setBordered(false);
        this.hexBox.setMaxLength(7);
        this.hexBox.setTextColor(0x3F354F);
        this.hexBox.setTextColorUneditable(0x3F354F);
        this.hexBox.setHint(Component.literal("#RRGGBB"));
        this.hexBox.setFilter(text -> text.isEmpty() || text.matches("#?[0-9a-fA-F]{0,6}"));
        this.hexBox.setValue(PaintLogic.toHex(this.pickerColor));
        this.hexBox.setResponder(text -> {
            if (this.syncingHex) {
                return;
            }
            int parsed = PaintLogic.parseHex(text);
            if (parsed >= 0) {
                this.setPickerColor(parsed, false);
            }
        });
        this.addRenderableWidget(this.hexBox);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        this.refreshTargetState();
    }

    private ItemStack getTarget() {
        return this.menu.getSlot(PaintressMenu.TARGET_SLOT).getItem();
    }

    private ItemStack getResult() {
        return this.menu.getSlot(PaintressMenu.RESULT_SLOT).getItem();
    }

    private List<PaintOp> getPendingOps() {
        ItemStack result = this.getResult();
        if (result.isEmpty()) {
            return List.of();
        }
        PaintData paint = AppearanceLogic.getStoredPaint(result);
        return paint == null ? List.of() : paint.operations();
    }

    @Nullable
    private PaintOp findOperation(int fromColor) {
        for (PaintOp operation : this.getPendingOps()) {
            if (operation.fromColor() == fromColor) {
                return operation;
            }
        }
        return null;
    }

    private void refreshTargetState() {
        ItemStack target = this.getTarget();
        if (target.isEmpty() || !AppearanceLogic.isSupported(target)) {
            if (!this.paletteColors.isEmpty() || !this.paletteKey.isEmpty()) {
                this.paletteColors.clear();
                this.paletteKey = ItemStack.EMPTY;
                this.paletteGeneration = PaintTextureCache.getGeneration();
            }
            if (!this.selectionKey.isEmpty()) {
                this.selectionKey = ItemStack.EMPTY;
                this.resetSelectionState();
            }
            return;
        }

        ItemStack displayed = AppearanceLogic.getDisplayedAppearance(target);
        ItemStack key = displayed.copyWithCount(1);
        if (!ItemStack.isSameItemSameComponents(key, this.selectionKey)) {
            this.selectionKey = key;
            this.resetSelectionState();
        }

        int generation = PaintTextureCache.getGeneration();
        if (generation != this.paletteGeneration || !ItemStack.isSameItemSameComponents(key, this.paletteKey)) {
            this.paletteKey = key;
            this.paletteGeneration = generation;
            this.paletteColors.clear();
            this.paletteColors.addAll(PaintAppearanceTextures.extractPalette(displayed, this.minecraft.level));
            this.palettePage = Mth.clamp(this.palettePage, 0, Math.max(0, this.palettePageCount() - 1));
        }

        int operations = this.getPendingOps().size();
        int maxPage = Math.max(0, (operations - 1) / EDIT_ROWS_PER_PAGE);
        if (this.editsPage > maxPage) {
            this.editsPage = maxPage;
        }
    }

    private void resetSelectionState() {
        this.selectedFrom = -1;
        this.palettePage = 0;
        this.editsPage = 0;
        this.recolorSimilarShades = false;
    }

    private void setPickerColor(int rgb, boolean updateHexBox) {
        this.pickerColor = rgb & PaintOp.MAX_COLOR;
        PaintLogic.Hsv hsv = PaintLogic.rgbToHsv(this.pickerColor);
        this.pickerHue = hsv.hue();
        this.pickerSaturation = hsv.saturation();
        this.pickerValue = hsv.value();
        if (updateHexBox) {
            this.syncHexBox();
        }
    }

    private void updatePickerFromHsv() {
        this.pickerColor = PaintLogic.hsvToRgb(this.pickerHue, this.pickerSaturation, this.pickerValue);
        this.syncHexBox();
    }

    private void syncHexBox() {
        if (this.hexBox == null) {
            return;
        }
        this.syncingHex = true;
        this.hexBox.setValue(PaintLogic.toHex(this.pickerColor));
        this.syncingHex = false;
    }

    private void updatePickerFromMouse(double localX, double localY) {
        if (this.dragging == DRAG_SV) {
            this.pickerSaturation = Mth.clamp((float) (localX - SV_X) / (SV_W - 1), 0.0F, 1.0F);
            this.pickerValue = 1.0F - Mth.clamp((float) (localY - SV_Y) / (SV_H - 1), 0.0F, 1.0F);
            this.updatePickerFromHsv();
        } else if (this.dragging == DRAG_HUE) {
            this.pickerHue = Mth.clamp((float) (localY - HUE_Y) / (HUE_H - 1), 0.0F, 1.0F) * 360.0F;
            this.updatePickerFromHsv();
        }
    }

    private int palettePageCount() {
        return Math.max(1, (this.paletteColors.size() + PALETTE_PAGE_SIZE - 1) / PALETTE_PAGE_SIZE);
    }

    private int editsPageCount() {
        int size = this.getPendingOps().size();
        return Math.max(1, (size + EDIT_ROWS_PER_PAGE - 1) / EDIT_ROWS_PER_PAGE);
    }

    private void selectPaletteColor(int color) {
        this.selectedFrom = color;
        PaintOp existing = this.findOperation(color);
        if (existing != null) {
            this.setPickerColor(existing.toColor(), true);
            this.recolorSimilarShades = existing.recolorSimilarShades();
        } else {
            this.setPickerColor(color, true);
        }
    }

    private void applyCurrent() {
        if (this.selectedFrom < 0) {
            return;
        }
        int parsed = PaintLogic.parseHex(this.hexBox == null ? "" : this.hexBox.getValue());
        if (parsed >= 0) {
            this.setPickerColor(parsed, true);
        }
        this.sendEdit(PaintEditPayload.ACTION_SET, this.selectedFrom, this.pickerColor, this.recolorSimilarShades);
    }

    private void sendEdit(int action, int fromColor, int toColor, boolean similar) {
        ClientPlayNetworking.send(new PaintEditPayload(
                this.menu.containerId,
                action,
                fromColor & PaintOp.MAX_COLOR,
                toColor & PaintOp.MAX_COLOR,
                similar
        ));
    }

    private void toggleSimilarShades() {
        this.recolorSimilarShades = !this.recolorSimilarShades;
        if (this.selectedFrom >= 0) {
            PaintOp existing = this.findOperation(this.selectedFrom);
            if (existing != null && this.pickerColor != this.selectedFrom) {
                this.sendEdit(PaintEditPayload.ACTION_SET, this.selectedFrom, this.pickerColor, this.recolorSimilarShades);
            }
        }
    }

    private void loadEdit(PaintOp operation) {
        this.selectedFrom = operation.fromColor();
        this.setPickerColor(operation.toColor(), true);
        this.recolorSimilarShades = operation.recolorSimilarShades();
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        this.refreshTargetState();

        int x = this.leftPos;
        int y = this.topPos;
        guiGraphics.blit(TEXTURE, x, y, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 512, 256);

        // Live 3D preview (space is already framed by the background texture).
        ItemStack target = this.getTarget();
        ItemStack result = this.getResult();
        if (!target.isEmpty() && AppearanceLogic.isSupported(target)) {
            ItemStack previewStack = result.isEmpty() ? target.copyWithCount(1) : result;
            PaintRenderHelper.renderPreview(guiGraphics, x + PREVIEW_INNER_X, y + PREVIEW_INNER_Y,
                    PREVIEW_INNER_W, PREVIEW_INNER_H, previewStack);
        }

        int localMouseX = mouseX - x;
        int localMouseY = mouseY - y;

        this.renderPalette(guiGraphics, x, y, localMouseX, localMouseY);
        this.renderPicker(guiGraphics, x, y, localMouseX, localMouseY);
        this.renderEdits(guiGraphics, x, y, localMouseX, localMouseY);
    }

    private void renderPalette(GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY) {
        int pageCount = this.palettePageCount();
        this.palettePage = Mth.clamp(this.palettePage, 0, pageCount - 1);

        int start = this.palettePage * PALETTE_PAGE_SIZE;
        int end = Math.min(this.paletteColors.size(), start + PALETTE_PAGE_SIZE);
        for (int index = start; index < end; index++) {
            int local = index - start;
            int col = local % PALETTE_COLS;
            int row = local / PALETTE_COLS;
            int cellX = PALETTE_GRID_X + col * PALETTE_CELL;
            int cellY = PALETTE_GRID_Y + row * PALETTE_CELL;
            int color = this.paletteColors.get(index);
            boolean hovered = isIn(mouseX, mouseY, cellX, cellY, PALETTE_CELL, PALETTE_CELL);
            boolean selected = color == this.selectedFrom;

            int border = selected ? ACCENT_COLOR : hovered ? 0xFFFFFFFF : 0x3E364C;
            guiGraphics.fill(x + cellX - 1, y + cellY - 1, x + cellX + PALETTE_CELL - 1, y + cellY + PALETTE_CELL - 1,
                    0xFF000000 | border);
            guiGraphics.fill(x + cellX, y + cellY, x + cellX + PALETTE_CELL - 2, y + cellY + PALETTE_CELL - 2,
                    0xFF000000 | color);
        }

        drawPagerButton(guiGraphics, x + PALETTE_PREV_X, y + PALETTE_PREV_Y, "<",
                this.palettePage > 0, isIn(mouseX, mouseY, PALETTE_PREV_X, PALETTE_PREV_Y, PAGER_SIZE, PAGER_SIZE));
        drawPagerButton(guiGraphics, x + PALETTE_NEXT_X, y + PALETTE_NEXT_Y, ">",
                this.palettePage < pageCount - 1, isIn(mouseX, mouseY, PALETTE_NEXT_X, PALETTE_NEXT_Y, PAGER_SIZE, PAGER_SIZE));
        drawCentered(guiGraphics, this.font, Component.literal((this.palettePage + 1) + "/" + pageCount),
                x + PALETTE_X + PALETTE_W / 2, y + PALETTE_PAGE_TEXT_Y, MUTED_COLOR);
    }

    private void renderPicker(GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY) {
        // Saturation/value square
        int pureHue = 0xFF000000 | PaintLogic.hsvToRgb(this.pickerHue, 1.0F, 1.0F);
        guiGraphics.fill(x + SV_X, y + SV_Y, x + SV_X + SV_W, y + SV_Y + SV_H, pureHue);
        int strips = 16;
        for (int i = 0; i < strips; i++) {
            int x0 = SV_X + i * SV_W / strips;
            int x1 = SV_X + (i + 1) * SV_W / strips;
            float fraction = (i + 0.5F) / strips;
            int alpha = Math.round(255.0F * (1.0F - fraction));
            guiGraphics.fill(x + x0, y + SV_Y, x + x1, y + SV_Y + SV_H, alpha << 24 | 0xFFFFFF);
        }
        guiGraphics.fillGradient(x + SV_X, y + SV_Y, x + SV_X + SV_W, y + SV_Y + SV_H,
                0x00000000, 0xFF000000);

        // Hue bar
        int[] hues = {0xFFFF0000, 0xFFFFFF00, 0xFF00FF00, 0xFF00FFFF, 0xFF0000FF, 0xFFFF00FF, 0xFFFF0000};
        int segments = hues.length - 1;
        for (int i = 0; i < segments; i++) {
            int y0 = HUE_Y + i * HUE_H / segments;
            int y1 = HUE_Y + (i + 1) * HUE_H / segments;
            guiGraphics.fillGradient(x + HUE_X, y + y0, x + HUE_X + HUE_W, y + y1, hues[i], hues[i + 1]);
        }

        // Current replacement colour preview
        fillBordered(guiGraphics, x + PICKER_SWATCH_X, y + PICKER_SWATCH_Y, PICKER_SWATCH_W, PICKER_SWATCH_H,
                0xFF000000 | this.pickerColor, DARK_BORDER);

        // Picker cursor markers
        int markerX = SV_X + Math.round(this.pickerSaturation * (SV_W - 1));
        int markerY = SV_Y + Math.round((1.0F - this.pickerValue) * (SV_H - 1));
        drawRing(guiGraphics, x + markerX, y + markerY, 0xFFFFFFFF, 0xFF000000);

        int hueY = HUE_Y + Math.round(this.pickerHue / 360.0F * (HUE_H - 1));
        guiGraphics.fill(x + HUE_X - 1, y + hueY - 1, x + HUE_X + HUE_W + 1, y + hueY, 0xFFFFFFFF);
        guiGraphics.fill(x + HUE_X - 1, y + hueY + 1, x + HUE_X + HUE_W + 1, y + hueY + 2, 0xFFFFFFFF);

        // Hex input frame (the EditBox itself is rendered by the widget layer)
        fillBordered(guiGraphics, x + HEX_BOX_X, y + HEX_BOX_Y, HEX_BOX_W, HEX_BOX_H, LIGHT_FILL, MID_BORDER);

        // Apply button
        boolean hasSelection = this.selectedFrom >= 0;
        boolean applyHovered = isIn(mouseX, mouseY, APPLY_X, APPLY_Y, APPLY_W, APPLY_H);
        int applyFill = !hasSelection ? BUTTON_DISABLED : applyHovered ? BUTTON_HOVER : BUTTON_FILL;
        guiGraphics.fill(x + APPLY_X, y + APPLY_Y, x + APPLY_X + APPLY_W, y + APPLY_Y + APPLY_H, 0xFF000000 | applyFill);
        drawCentered(guiGraphics, this.font, Component.translatable("gui.glamourer.paint.apply"),
                x + APPLY_X + APPLY_W / 2, y + APPLY_Y + 4, LIGHT_TEXT);

        // Similar-shades checkbox
        fillBordered(guiGraphics, x + CHECKBOX_X, y + CHECKBOX_Y, CHECKBOX_SIZE, CHECKBOX_SIZE, LIGHT_FILL, DARK_BORDER);
        if (this.recolorSimilarShades) {
            guiGraphics.fill(x + CHECKBOX_X + 2, y + CHECKBOX_Y + 2,
                    x + CHECKBOX_X + CHECKBOX_SIZE - 2, y + CHECKBOX_Y + CHECKBOX_SIZE - 2, 0xFF000000 | ACCENT_COLOR);
        }
    }

    private void renderEdits(GuiGraphics guiGraphics, int x, int y, int mouseX, int mouseY) {
        List<PaintOp> operations = this.getPendingOps();

        drawPagerButton(guiGraphics, x + EDITS_PREV_X, y + EDITS_CONTROLS_Y, "<",
                this.editsPage > 0, isIn(mouseX, mouseY, EDITS_PREV_X, EDITS_CONTROLS_Y, CONTROL_SIZE, CONTROL_SIZE));
        drawPagerButton(guiGraphics, x + EDITS_NEXT_X, y + EDITS_CONTROLS_Y, ">",
                this.editsPage < this.editsPageCount() - 1,
                isIn(mouseX, mouseY, EDITS_NEXT_X, EDITS_CONTROLS_Y, CONTROL_SIZE, CONTROL_SIZE));
        drawCentered(guiGraphics, this.font,
                Component.literal((this.editsPage + 1) + "/" + this.editsPageCount()),
                x + (EDITS_PREV_X + CONTROL_SIZE + EDITS_NEXT_X) / 2, y + EDITS_CONTROLS_Y + 3, MUTED_COLOR);

        boolean resetHovered = isIn(mouseX, mouseY, EDITS_RESET_X, EDITS_CONTROLS_Y, EDITS_RESET_W, CONTROL_SIZE);
        int resetFill = operations.isEmpty() ? BUTTON_DISABLED : resetHovered ? BUTTON_HOVER : BUTTON_FILL;
        guiGraphics.fill(x + EDITS_RESET_X, y + EDITS_CONTROLS_Y,
                x + EDITS_RESET_X + EDITS_RESET_W, y + EDITS_CONTROLS_Y + CONTROL_SIZE, 0xFF000000 | resetFill);
        drawCentered(guiGraphics, this.font, Component.translatable("gui.glamourer.paint.reset"),
                x + EDITS_RESET_X + EDITS_RESET_W / 2, y + EDITS_CONTROLS_Y + 3, LIGHT_TEXT);

        int start = this.editsPage * EDIT_ROWS_PER_PAGE;
        int end = Math.min(operations.size(), start + EDIT_ROWS_PER_PAGE);
        for (int index = start; index < end; index++) {
            PaintOp operation = operations.get(index);
            int row = index - start;
            int rowY = EDIT_ROW_Y + row * EDIT_ROW_STEP;
            boolean rowHovered = isIn(mouseX, mouseY, EDIT_ROW_X, rowY, EDIT_ROW_W, EDIT_ROW_H);
            if (rowHovered) {
                guiGraphics.fill(x + EDIT_ROW_X, y + rowY, x + EDIT_ROW_X + EDIT_ROW_W, y + rowY + EDIT_ROW_H, HOVER_FILL);
            }

            fillBordered(guiGraphics, x + EDIT_ROW_X + 2, y + rowY + 2, 12, 12,
                    0xFF000000 | operation.fromColor(), DARK_BORDER);
            guiGraphics.drawString(this.font, ">", x + EDIT_ROW_X + 20, y + rowY + 4, MUTED_COLOR, false);
            fillBordered(guiGraphics, x + EDIT_ROW_X + 28, y + rowY + 2, 12, 12,
                    0xFF000000 | operation.toColor(), DARK_BORDER);

            int removeX = EDIT_ROW_X + EDIT_REMOVE_X;
            boolean removeHovered = isIn(mouseX, mouseY, removeX, rowY + 1, EDIT_REMOVE_W, EDIT_ROW_H - 2);
            if (removeHovered) {
                guiGraphics.fill(x + removeX, y + rowY + 1, x + removeX + EDIT_REMOVE_W, y + rowY + EDIT_ROW_H - 1, 0x33A62A2A);
            }
            drawCentered(guiGraphics, this.font, Component.literal("x"),
                    x + removeX + EDIT_REMOVE_W / 2, y + rowY + 4, removeHovered ? ERROR_COLOR : MID_BORDER);
        }
    }

    private static void drawPagerButton(GuiGraphics guiGraphics, int x, int y, String label,
                                        boolean enabled, boolean hovered) {
        int fill = !enabled ? BUTTON_DISABLED : hovered ? BUTTON_HOVER : BUTTON_FILL;
        guiGraphics.fill(x, y, x + PAGER_SIZE, y + PAGER_SIZE, 0xFF000000 | fill);
        drawCentered(guiGraphics, net.minecraft.client.Minecraft.getInstance().font,
                Component.literal(label), x + PAGER_SIZE / 2, y + 3, LIGHT_TEXT);
    }

    private static void fillBordered(GuiGraphics guiGraphics, int x, int y, int width, int height,
                                     int fill, int border) {
        guiGraphics.fill(x, y, x + width, y + height, border);
        guiGraphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, fill);
    }

    private static void drawRing(GuiGraphics guiGraphics, int centerX, int centerY, int outer, int inner) {
        guiGraphics.fill(centerX - 2, centerY - 2, centerX + 3, centerY + 3, outer);
        guiGraphics.fill(centerX - 1, centerY - 1, centerX + 2, centerY + 2, inner);
    }

    private static boolean isIn(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, TITLE_COLOR, false);
        drawCentered(guiGraphics, this.font, Component.translatable("gui.glamourer.target"),
                PaintressMenu.TARGET_X + 8, 27, CAPTION_COLOR);
        drawCentered(guiGraphics, this.font, Component.translatable("gui.glamourer.result"),
                PaintressMenu.RESULT_X + 8, 27, CAPTION_COLOR);
        guiGraphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY,
                TITLE_COLOR, false);

        guiGraphics.drawString(this.font, Component.translatable("gui.glamourer.paint.palette"),
                PALETTE_X + 4, PALETTE_Y + 4, TITLE_COLOR, false);
        guiGraphics.drawString(this.font, Component.translatable("gui.glamourer.paint.replacement"),
                PICKER_X + 4, PICKER_Y + 4, TITLE_COLOR, false);
        guiGraphics.drawString(this.font, Component.translatable("gui.glamourer.paint.edits"),
                EDITS_X + 4, EDITS_Y + 4, TITLE_COLOR, false);

        guiGraphics.drawString(this.font, Component.translatable("gui.glamourer.paint.hex"),
                HEX_BOX_X, 177, MUTED_COLOR, false);

        guiGraphics.drawString(this.font, Component.translatable("gui.glamourer.paint.similar.line1"),
                CHECKBOX_X + 14, CHECKBOX_Y + 1, TITLE_COLOR, false);

        int hintY = drawWrappedCentered(guiGraphics, this.font,
                Component.translatable("gui.glamourer.paint.hint.apply"),
                88, 167, 162, MUTED_COLOR);
        drawWrappedCentered(guiGraphics, this.font,
                Component.translatable("gui.glamourer.paint.hint.discard"),
                88, hintY + 2, 162, MUTED_COLOR);

        int previewCenterX = PREVIEW_X + PREVIEW_W / 2;
        if (this.getTarget().isEmpty()) {
            drawWrappedCenteredAround(guiGraphics, this.font,
                    Component.translatable("gui.glamourer.paint.place_target"),
                    previewCenterX, PREVIEW_Y + PREVIEW_H / 2 - 4, 86, 0xD3CEDC);
        } else if (!AppearanceLogic.isSupported(this.getTarget())) {
            drawWrappedCenteredAround(guiGraphics, this.font,
                    Component.translatable("gui.glamourer.paint.unsupported"),
                    previewCenterX, PREVIEW_Y + PREVIEW_H / 2 - 4, 86, 0xE2A0A0);
        } else if (this.selectedFrom < 0) {
            drawWrappedCenteredAround(guiGraphics, this.font,
                    Component.translatable("gui.glamourer.paint.pick_swatch"),
                    previewCenterX, PREVIEW_Y + PREVIEW_H - 22, 86, 0xD3CEDC);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (this.menu.getCarried().isEmpty() && (this.hoveredSlot == null || !this.hoveredSlot.hasItem())) {
            Component tooltip = this.getCustomTooltip(mouseX - this.leftPos, mouseY - this.topPos);
            if (tooltip != null) {
                guiGraphics.renderTooltip(this.font, tooltip, mouseX, mouseY);
                return;
            }
            if (this.hoveredSlot != null && !this.hoveredSlot.hasItem()) {
                if (this.hoveredSlot.index == PaintressMenu.TARGET_SLOT) {
                    guiGraphics.renderTooltip(this.font,
                            Component.translatable("tooltip.glamourer.paint_target_slot"), mouseX, mouseY);
                    return;
                }
                if (this.hoveredSlot.index == PaintressMenu.RESULT_SLOT) {
                    guiGraphics.renderTooltip(this.font,
                            Component.translatable("tooltip.glamourer.paint_result_slot"), mouseX, mouseY);
                    return;
                }
            }
        }
        super.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Nullable
    private Component getCustomTooltip(int mouseX, int mouseY) {
        int start = this.palettePage * PALETTE_PAGE_SIZE;
        int end = Math.min(this.paletteColors.size(), start + PALETTE_PAGE_SIZE);
        for (int index = start; index < end; index++) {
            int local = index - start;
            int col = local % PALETTE_COLS;
            int row = local / PALETTE_COLS;
            int cellX = PALETTE_GRID_X + col * PALETTE_CELL;
            int cellY = PALETTE_GRID_Y + row * PALETTE_CELL;
            if (isIn(mouseX, mouseY, cellX - 1, cellY - 1, PALETTE_CELL, PALETTE_CELL)) {
                return Component.translatable("gui.glamourer.paint.swatch_tooltip",
                        PaintLogic.toHex(this.paletteColors.get(index)));
            }
        }

        if (isIn(mouseX, mouseY, CHECKBOX_X - 2, CHECKBOX_Y - 4, CHECKBOX_SIZE + 4, 22)) {
            return Component.translatable("tooltip.glamourer.similar_shades");
        }
        if (isIn(mouseX, mouseY, APPLY_X, APPLY_Y, APPLY_W, APPLY_H)) {
            return Component.translatable("tooltip.glamourer.apply_color");
        }

        List<PaintOp> operations = this.getPendingOps();
        int editStart = this.editsPage * EDIT_ROWS_PER_PAGE;
        int editEnd = Math.min(operations.size(), editStart + EDIT_ROWS_PER_PAGE);
        for (int index = editStart; index < editEnd; index++) {
            PaintOp operation = operations.get(index);
            int rowY = EDIT_ROW_Y + (index - editStart) * EDIT_ROW_STEP;
            if (isIn(mouseX, mouseY, EDIT_ROW_X, rowY, EDIT_ROW_W, EDIT_ROW_H)) {
                return Component.translatable("gui.glamourer.paint.edit_tooltip",
                        PaintLogic.toHex(operation.fromColor()),
                        PaintLogic.toHex(operation.toColor()),
                        Component.translatable(operation.recolorSimilarShades()
                                ? "gui.glamourer.paint.similar.on"
                                : "gui.glamourer.paint.similar.off"));
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int localX = (int) (mouseX - this.leftPos);
        int localY = (int) (mouseY - this.topPos);

        if (button == 0) {
            // Palette swatches
            int pageCount = this.palettePageCount();
            if (localX >= PALETTE_X && localX < PALETTE_X + PALETTE_W && localY >= PALETTE_Y && localY < PALETTE_Y + PALETTE_H) {
                if (isIn(localX, localY, PALETTE_PREV_X, PALETTE_PREV_Y, PAGER_SIZE, PAGER_SIZE)) {
                    this.palettePage = Mth.clamp(this.palettePage - 1, 0, pageCount - 1);
                    this.unfocusHex();
                    return true;
                }
                if (isIn(localX, localY, PALETTE_NEXT_X, PALETTE_NEXT_Y, PAGER_SIZE, PAGER_SIZE)) {
                    this.palettePage = Mth.clamp(this.palettePage + 1, 0, pageCount - 1);
                    this.unfocusHex();
                    return true;
                }
                int start = this.palettePage * PALETTE_PAGE_SIZE;
                for (int col = 0; col < PALETTE_COLS; col++) {
                    for (int row = 0; row < PALETTE_ROWS; row++) {
                        int index = start + row * PALETTE_COLS + col;
                        if (index >= this.paletteColors.size()) {
                            break;
                        }
                        int cellX = PALETTE_GRID_X + col * PALETTE_CELL;
                        int cellY = PALETTE_GRID_Y + row * PALETTE_CELL;
                        if (isIn(localX, localY, cellX, cellY, PALETTE_CELL, PALETTE_CELL)) {
                            this.selectPaletteColor(this.paletteColors.get(index));
                            this.unfocusHex();
                            return true;
                        }
                    }
                }
            }

            // Picker controls
            if (isIn(localX, localY, SV_X, SV_Y, SV_W, SV_H)) {
                this.dragging = DRAG_SV;
                this.updatePickerFromMouse(localX, localY);
                this.unfocusHex();
                return true;
            }
            if (isIn(localX, localY, HUE_X, HUE_Y, HUE_W, HUE_H)) {
                this.dragging = DRAG_HUE;
                this.updatePickerFromMouse(localX, localY);
                this.unfocusHex();
                return true;
            }
            if (isIn(localX, localY, APPLY_X, APPLY_Y, APPLY_W, APPLY_H)) {
                this.unfocusHex();
                this.applyCurrent();
                return true;
            }
            if (isIn(localX, localY, CHECKBOX_X - 1, CHECKBOX_Y - 1, CHECKBOX_SIZE + 2, CHECKBOX_SIZE + 2)) {
                this.unfocusHex();
                this.toggleSimilarShades();
                return true;
            }

            // Active edits controls
            if (localX >= EDITS_X && localX < EDITS_X + EDITS_W && localY >= EDITS_Y && localY < EDITS_Y + EDITS_H) {
                List<PaintOp> operations = this.getPendingOps();
                if (isIn(localX, localY, EDITS_PREV_X, EDITS_CONTROLS_Y, CONTROL_SIZE, CONTROL_SIZE)) {
                    this.editsPage = Mth.clamp(this.editsPage - 1, 0, this.editsPageCount() - 1);
                    return true;
                }
                if (isIn(localX, localY, EDITS_NEXT_X, EDITS_CONTROLS_Y, CONTROL_SIZE, CONTROL_SIZE)) {
                    this.editsPage = Mth.clamp(this.editsPage + 1, 0, this.editsPageCount() - 1);
                    return true;
                }
                if (isIn(localX, localY, EDITS_RESET_X, EDITS_CONTROLS_Y, EDITS_RESET_W, CONTROL_SIZE)) {
                    if (!operations.isEmpty()) {
                        this.sendEdit(PaintEditPayload.ACTION_CLEAR, 0, 0, false);
                    }
                    return true;
                }

                int start = this.editsPage * EDIT_ROWS_PER_PAGE;
                int end = Math.min(operations.size(), start + EDIT_ROWS_PER_PAGE);
                for (int index = start; index < end; index++) {
                    int rowY = EDIT_ROW_Y + (index - start) * EDIT_ROW_STEP;
                    if (isIn(localX, localY, EDIT_ROW_X, rowY, EDIT_ROW_W, EDIT_ROW_H)) {
                        PaintOp operation = operations.get(index);
                        if (isIn(localX, localY, EDIT_ROW_X + EDIT_REMOVE_X, rowY + 1, EDIT_REMOVE_W, EDIT_ROW_H - 2)) {
                            this.sendEdit(PaintEditPayload.ACTION_REMOVE, operation.fromColor(), 0, false);
                        } else {
                            this.loadEdit(operation);
                        }
                        this.unfocusHex();
                        return true;
                    }
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void unfocusHex() {
        if (this.hexBox != null && this.hexBox.isFocused()) {
            this.hexBox.setFocused(false);
            this.setFocused(null);
        }
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.dragging != NO_DRAG) {
            this.updatePickerFromMouse(mouseX - this.leftPos, mouseY - this.topPos);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        this.dragging = NO_DRAG;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int localX = (int) (mouseX - this.leftPos);
        int localY = (int) (mouseY - this.topPos);
        if (scrollY != 0.0) {
            if (localX >= PALETTE_X && localX < PALETTE_X + PALETTE_W && localY >= PALETTE_Y && localY < PALETTE_Y + PALETTE_H) {
                int delta = scrollY > 0.0 ? -1 : 1;
                this.palettePage = Mth.clamp(this.palettePage + delta, 0, this.palettePageCount() - 1);
                return true;
            }
            if (localX >= EDITS_X && localX < EDITS_X + EDITS_W && localY >= EDITS_Y && localY < EDITS_Y + EDITS_H) {
                int delta = scrollY > 0.0 ? -1 : 1;
                this.editsPage = Mth.clamp(this.editsPage + delta, 0, this.editsPageCount() - 1);
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.hexBox != null && this.hexBox.isFocused() && (keyCode == 257 || keyCode == 335)) {
            this.applyCurrent();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private static void drawCentered(GuiGraphics guiGraphics, Font font, Component text,
                                     int centerX, int y, int color) {
        guiGraphics.drawString(font, text, centerX - font.width(text) / 2, y, color, false);
    }

    private static int drawWrappedCentered(GuiGraphics guiGraphics, Font font, Component text,
                                           int centerX, int startY, int maxWidth, int color) {
        int y = startY;
        for (var line : font.split(text, maxWidth)) {
            guiGraphics.drawString(font, line, centerX - font.width(line) / 2, y, color, false);
            y += 10;
        }
        return y;
    }

    private static void drawWrappedCenteredAround(GuiGraphics guiGraphics, Font font, Component text,
                                                  int centerX, int centerY, int maxWidth, int color) {
        int lineCount = font.split(text, maxWidth).size();
        int startY = centerY - lineCount * 10 / 2;
        drawWrappedCentered(guiGraphics, font, text, centerX, startY, maxWidth, color);
    }

    /**
     * Edit box that renders its text without Minecraft's default drop shadow so the GUI labels and
     * the hex field stay visually consistent.
     */
    private static final class ShadowlessEditBox extends EditBox {
        private final Font font;
        @Nullable
        private Component hintText;

        private ShadowlessEditBox(Font font, int x, int y, int width, int height, Component narration) {
            super(font, x, y, width, height, narration);
            this.font = font;
        }

        @Override
        public void setHint(Component hint) {
            this.hintText = hint;
            // The base class hint is not rendered by this subclass, so avoid double rendering there.
            super.setHint(null);
        }

        @Override
        public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            if (!this.isVisible()) {
                return;
            }

            int x = this.getX();
            int y = this.getY();
            int color = 0x3F354F;
            String value = this.getValue();

            if (value.isEmpty() && !this.isFocused() && this.hintText != null) {
                guiGraphics.drawString(this.font, this.hintText, x, y, 0x9A94A8, false);
                return;
            }

            guiGraphics.drawString(this.font, value, x, y, color, false);
            if (this.isFocused() && (System.currentTimeMillis() / 300L) % 2L == 0L) {
                int cursor = Mth.clamp(this.getCursorPosition(), 0, value.length());
                int cursorX = x + this.font.width(value.substring(0, cursor));
                guiGraphics.fill(net.minecraft.client.renderer.RenderType.guiOverlay(),
                        cursorX, y - 1, cursorX + 1, y + 9, 0xFF3F354F);
            }
        }
    }
}
