package inventoryextended.client;

import inventoryextended.InventoryExtendedConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

public final class DynamicContainerBackground {
    private static final int ROW_HEIGHT = 18;
    private static final int BOTTOM_HEIGHT = 29;
    private static final Map<Identifier, SliceSpec> SPECS = new HashMap<>();
    private static final ThreadLocal<Boolean> IN_DYNAMIC_DRAW = ThreadLocal.withInitial(() -> Boolean.FALSE);

    static {
        String[] standard = {
                "textures/gui/container/anvil.png",
                "textures/gui/container/blast_furnace.png",
                "textures/gui/container/brewing_stand.png",
                "textures/gui/container/cartography_table.png",
                "textures/gui/container/crafter.png",
                "textures/gui/container/crafting_table.png",
                "textures/gui/container/dispenser.png",
                "textures/gui/container/enchanting_table.png",
                "textures/gui/container/furnace.png",
                "textures/gui/container/grindstone.png",
                "textures/gui/container/horse.png",
                "textures/gui/container/inventory.png",
                "textures/gui/container/loom.png",
                "textures/gui/container/nautilus.png",
                "textures/gui/container/shulker_box.png",
                "textures/gui/container/smithing.png",
                "textures/gui/container/smoker.png",
                "textures/gui/container/stonecutter.png"
        };
        for (String path : standard) {
            SPECS.put(Identifier.withDefaultNamespace(path), new SliceSpec(166, 137, 256, 256, 0));
        }
        SPECS.put(Identifier.withDefaultNamespace("textures/gui/container/beacon.png"),
                new SliceSpec(219, 190, 256, 256, 0));
        SPECS.put(Identifier.withDefaultNamespace("textures/gui/container/hopper.png"),
                new SliceSpec(133, 104, 256, 256, 0));
        SPECS.put(Identifier.withDefaultNamespace("textures/gui/container/creative_inventory/tab_inventory.png"),
                new SliceSpec(136, 107, 256, 256, 0));
        SPECS.put(Identifier.withDefaultNamespace("textures/gui/container/villager.png"),
                new SliceSpec(166, 137, 512, 256, 100));
    }

    private DynamicContainerBackground() {}

    public static boolean tryDrawExtended(
            GuiGraphicsExtractor graphics,
            GuiPipeline pipeline,
            Identifier texture,
            int x,
            int y,
            float u,
            float v,
            int width,
            int height,
            int textureWidth,
            int textureHeight
    ) {
        int extraRows = InventoryExtendedConfig.extraRows();
        if (extraRows <= 0 || u != 0.0F || v != 0.0F || Boolean.TRUE.equals(IN_DYNAMIC_DRAW.get())) {
            return false;
        }
        SliceSpec spec = SPECS.get(texture);
        if (spec == null) {
            return false;
        }
        int extraPx = extraRows * ROW_HEIGHT;
        if (height != spec.vanillaHeight + extraPx) {
            return false;
        }

        IN_DYNAMIC_DRAW.set(Boolean.TRUE);
        try {
            int splitY = spec.splitY;
            int stripY = splitY - ROW_HEIGHT;
            int bottomH = spec.vanillaHeight - splitY;

            // Top portion including the 3 vanilla inventory rows.
            graphics.blit(pipeline, texture, x, y, 0.0F, 0.0F, width, splitY, textureWidth, textureHeight);

            if (spec.leftCutoutX > 0) {
                int cutX = spec.leftCutoutX;
                int rightW = width - cutX;

                // Keep the trade list panel at vanilla height on the left.
                graphics.blit(pipeline, texture, x, y + splitY, 0.0F, (float) splitY, cutX, bottomH, textureWidth, textureHeight);

                // Repeat the last inventory slot row on the right panel only.
                for (int r = 0; r < extraRows; r++) {
                    int rowY = y + splitY + r * ROW_HEIGHT;
                    graphics.blit(pipeline, texture, x + cutX, rowY, (float) cutX, (float) stripY, rightW, ROW_HEIGHT, textureWidth, textureHeight);
                }

                // Shift the right panel gap, hotbar, and bottom border down.
                graphics.blit(pipeline, texture, x + cutX, y + splitY + extraPx, (float) cutX, (float) splitY, rightW, bottomH, textureWidth, textureHeight);

                // Draw the crisp left edge border for the extended right panel below the left trade panel.
                int borderTop = y + spec.vanillaHeight - 1;
                int borderBottom = y + spec.vanillaHeight + extraPx - 2;
                graphics.fill(x + cutX, borderTop, x + cutX + 1, borderBottom + 1, 0xFF000000);
                graphics.fill(x + cutX + 1, borderTop, x + cutX + 3, borderBottom, 0xFF555555);
            } else {
                for (int r = 0; r < extraRows; r++) {
                    graphics.blit(pipeline, texture, x, y + splitY + r * ROW_HEIGHT, 0.0F, (float) stripY, width, ROW_HEIGHT, textureWidth, textureHeight);
                }
                graphics.blit(pipeline, texture, x, y + splitY + extraPx, 0.0F, (float) splitY, width, bottomH, textureWidth, textureHeight);
            }
            return true;
        } finally {
            IN_DYNAMIC_DRAW.set(Boolean.FALSE);
        }
    }

    public static void drawExtendedChestBottom(
            GuiGraphicsExtractor graphics,
            GuiPipeline pipeline,
            Identifier texture,
            int x,
            int y,
            float u,
            float v,
            int width,
            int height,
            int textureWidth,
            int textureHeight
    ) {
        int extraRows = InventoryExtendedConfig.extraRows();
        if (extraRows <= 0) {
            graphics.blit(pipeline, texture, x, y, u, v, width, height, textureWidth, textureHeight);
            return;
        }

        // generic_54.png bottom section (96px starting at v=126):
        //   v=126..193 (67px) = gap + label + 3 vanilla player inventory rows
        //   v=175..193 (18px) = last inventory row (repeatable strip)
        //   v=193..222 (29px) = 4px gap + 18px hotbar + 7px bottom border
        int topPart = height - BOTTOM_HEIGHT;
        int extraPx = extraRows * ROW_HEIGHT;

        graphics.blit(pipeline, texture, x, y, u, v, width, topPart, textureWidth, textureHeight);
        for (int r = 0; r < extraRows; r++) {
            graphics.blit(pipeline, texture, x, y + topPart + r * ROW_HEIGHT, u, v + topPart - ROW_HEIGHT, width, ROW_HEIGHT, textureWidth, textureHeight);
        }
        graphics.blit(pipeline, texture, x, y + topPart + extraPx, u, v + topPart, width, BOTTOM_HEIGHT, textureWidth, textureHeight);
    }

    private record SliceSpec(int vanillaHeight, int splitY, int texWidth, int texHeight, int leftCutoutX) {}
}
