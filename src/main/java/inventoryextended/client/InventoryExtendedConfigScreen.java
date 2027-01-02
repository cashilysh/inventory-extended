package inventoryextended.client;

import inventoryextended.InventoryExtendedConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class InventoryExtendedConfigScreen extends Screen {
    private static final int MIN = InventoryExtendedConfig.MIN_EXTRA_ROWS;
    private static final int MAX = InventoryExtendedConfig.MAX_EXTRA_ROWS;
    private static final int SLIDER_WIDTH = 240;

    private final Screen parent;
    private int selectedRows;
    private ExtraRowsSlider slider;

    public InventoryExtendedConfigScreen(Screen parent) {
        super(Component.translatable("inventoryextended.config.title"));
        this.parent = parent;
        this.selectedRows = InventoryExtendedConfig.savedExtraRows();
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        this.slider = new ExtraRowsSlider(centerX - SLIDER_WIDTH / 2, centerY - 30, SLIDER_WIDTH, 20, this.selectedRows);
        this.addRenderableWidget(this.slider);

        this.addRenderableWidget(Button.builder(
                        Component.translatable("inventoryextended.config.reset"),
                        button -> {
                            this.selectedRows = InventoryExtendedConfig.DEFAULT_EXTRA_ROWS;
                            this.slider.setSelectedRows(this.selectedRows);
                        })
                .bounds(centerX - 102, centerY + 46, 64, 20)
                .build());

        this.addRenderableWidget(Button.builder(
                        CommonComponents.GUI_CANCEL,
                        button -> this.onClose())
                .bounds(centerX - 32, centerY + 46, 64, 20)
                .build());

        this.addRenderableWidget(Button.builder(
                        CommonComponents.GUI_DONE,
                        button -> {
                            InventoryExtendedConfig.saveExtraRows(this.selectedRows);
                            this.onClose();
                        })
                .bounds(centerX + 38, centerY + 46, 64, 20)
                .build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        graphics.centeredText(this.font, this.title, centerX, Math.max(16, centerY - 62), 0xFFFFFFFF);

        int activeRows = InventoryExtendedConfig.extraRows();
        if (this.selectedRows < activeRows) {
            int removedRows = activeRows - this.selectedRows;
            int removedSlots = removedRows * InventoryExtendedConfig.SLOTS_PER_ROW;
            graphics.centeredText(
                    this.font,
                    Component.translatable("inventoryextended.config.shrink_warning", removedRows, removedSlots),
                    centerX,
                    centerY - 4,
                    0xFFFF5555);
            graphics.centeredText(
                    this.font,
                    Component.translatable("inventoryextended.config.shrink_warning_detail"),
                    centerX,
                    centerY + 8,
                    0xFFFF7777);
            graphics.centeredText(
                    this.font,
                    Component.translatable("inventoryextended.config.restart_pending", activeRows),
                    centerX,
                    centerY + 20,
                    0xFFFFAA00);
            graphics.centeredText(
                    this.font,
                    Component.translatable("inventoryextended.config.multiplayer_note"),
                    centerX,
                    centerY + 32,
                    0xFFAAAAAA);
        } else if (this.selectedRows != activeRows) {
            graphics.centeredText(
                    this.font,
                    Component.translatable("inventoryextended.config.restart_pending", activeRows),
                    centerX,
                    centerY + 2,
                    0xFFFFAA00);
            graphics.centeredText(
                    this.font,
                    Component.translatable("inventoryextended.config.multiplayer_note"),
                    centerX,
                    centerY + 14,
                    0xFFAAAAAA);
        } else {
            graphics.centeredText(
                    this.font,
                    Component.translatable("inventoryextended.config.restart_note"),
                    centerX,
                    centerY + 2,
                    0xFFAAAAAA);
            graphics.centeredText(
                    this.font,
                    Component.translatable("inventoryextended.config.multiplayer_note"),
                    centerX,
                    centerY + 14,
                    0xFFAAAAAA);
        }
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }

    private final class ExtraRowsSlider extends AbstractSliderButton {
        ExtraRowsSlider(int x, int y, int width, int height, int initialRows) {
            super(x, y, width, height, Component.empty(), toNormalized(initialRows));
            this.updateMessage();
        }

        void setSelectedRows(int rows) {
            this.setValue(toNormalized(rows));
        }

        @Override
        protected void updateMessage() {
            int extraSlots = InventoryExtendedConfigScreen.this.selectedRows * InventoryExtendedConfig.SLOTS_PER_ROW;
            int totalRows = 3 + InventoryExtendedConfigScreen.this.selectedRows;
            this.setMessage(Component.translatable(
                    "inventoryextended.config.extra_rows",
                    InventoryExtendedConfigScreen.this.selectedRows,
                    extraSlots,
                    totalRows));
        }

        @Override
        protected void applyValue() {
            InventoryExtendedConfigScreen.this.selectedRows = fromNormalized(this.value);
        }

        private static double toNormalized(int rows) {
            return (double) (rows - MIN) / (double) (MAX - MIN);
        }

        private static int fromNormalized(double normalized) {
            return MIN + (int) Math.round(normalized * (MAX - MIN));
        }
    }
}
