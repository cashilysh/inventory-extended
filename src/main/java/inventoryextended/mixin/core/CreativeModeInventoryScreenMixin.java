package inventoryextended.mixin.core;

import inventoryextended.InventoryExtended;
import inventoryextended.InventoryExtendedConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen.ItemPickerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import net.minecraft.client.gui.components.inventory.SlotWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenMixin {

    @Shadow
    private Slot destroyItemSlot;

    @Shadow
    private TabNavigationBar tabBarTop;

    @Shadow
    private TabNavigationBar tabBarBottom;

    @Shadow
    private EditBox searchBox;

    private static final int HEIGHT_VANILLA = 136;

    @Invoker("updateSlotWidgets")
    protected abstract void inventoryextended$updateSlotWidgets();

    @ModifyArg(
            method = "handleHotbarLoadOrSave",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;handleCreativeModeItemAdd(Lnet/minecraft/world/item/ItemStack;I)V"
            ),
            index = 1
    )
    private static int fixCreativeHotbarSync(int slot) {
        return slot + InventoryExtendedConfig.extraSlots();
    }

    @Inject(
            method = "slotClicked",
            at = @At("TAIL")
    )
    private void syncCreativeHotbarSlot(
            SlotWidget slotWidget,
            int slotIndex,
            int button,
            ContainerInput clickType,
            CallbackInfo ci
    ) {
        CreativeModeInventoryScreen self =
                (CreativeModeInventoryScreen) (Object) this;
        if (self.isInventoryOpen()) return;
        if (slotWidget == null) return;

        Slot slot = slotWidget.slot();
        if (slot == null) return;

        Minecraft mc = Minecraft.getInstance();
        if (slot.container != mc.player.getInventory()) return;

        int containerSlot = slot.getContainerSlot();
        if (containerSlot >= 0 && containerSlot < 9) {
            ItemStack stack = slot.getItem().copy();
            mc.gameMode.handleCreativeModeItemAdd(
                    stack, 36 + InventoryExtendedConfig.extraSlots() + containerSlot);
        }
    }

    @Inject(
            method = "slotClicked",
            at = @At("HEAD")
    )
    private void debugSlotClicked(
            SlotWidget slotWidget,
            int slotIndex,
            int button,
            ContainerInput clickType,
            CallbackInfo ci
    ) {
        CreativeModeInventoryScreen self =
                (CreativeModeInventoryScreen) (Object) this;
        if (self.isInventoryOpen()) return;

        String slotClass = slotWidget != null
                ? slotWidget.slot().getClass().getSimpleName()
                : "null";
        boolean hasCarried = !self.getMenu().getCarried().isEmpty();

        if (InventoryExtended.debug) {
            System.out.println("[InventoryExtended] slotClicked: slotIndex=" + slotIndex
                    + " slotClass=" + slotClass
                    + " action=" + clickType
                    + " carried=" + hasCarried);
        }
    }

    @Inject(
            method = "showTab",
            at = @At("TAIL")
    )
    private void repositionExtendedSlots(
            CreativeModeTab tab,
            CallbackInfo ci
    ) {
        CreativeModeInventoryScreen self =
                (CreativeModeInventoryScreen) (Object) this;
        AbstractContainerScreenAccessor screen =
                (AbstractContainerScreenAccessor) this;

        boolean isInventory = self.isInventoryOpen();
        int extraSlots = InventoryExtendedConfig.extraSlots();
        int extraPx = InventoryExtendedConfig.extraPixels();
        int targetHeight = isInventory ? HEIGHT_VANILLA + extraPx : HEIGHT_VANILLA;
        int targetTop = (self.height - targetHeight) / 2;

        screen.setImageHeight(targetHeight);
        screen.setTopPos(targetTop);

        if (isInventory) {
            ItemPickerMenu menu = (ItemPickerMenu) self.getMenu();

            if (InventoryExtended.debug) {
                System.out.println("[InventoryExtended] showTab inventory reposition: "
                        + menu.slots.size() + " slots");
            }

            int mainEnd = 35 + extraSlots;
            int hotbarStart = 36 + extraSlots;
            int hotbarEnd = 44 + extraSlots;
            int offhandIdx = 45 + extraSlots;
            int hotbarY = 112 + extraPx;

            for (Slot slot : menu.slots) {
                if (slot == this.destroyItemSlot) {
                    SlotAccessor a = (SlotAccessor) (Object) slot;
                    a.setX(173);
                    a.setY(hotbarY);
                    continue;
                }

                int ix = slot.getContainerSlot();
                int x;
                int y;

                if (ix >= 9 && ix <= mainEnd) {
                    int pos = ix - 9;
                    int row = pos / 9;
                    int col = pos % 9;
                    x = 9 + col * 18;
                    y = 54 + row * 18;
                } else if (ix >= hotbarStart && ix <= hotbarEnd) {
                    int col = ix - hotbarStart;
                    x = 9 + col * 18;
                    y = hotbarY;
                } else if (ix == offhandIdx) {
                    x = 35;
                    y = 20;
                } else {
                    // Armor slots 5-8 keep their vanilla creative positions.
                    continue;
                }

                SlotAccessor a = (SlotAccessor) (Object) slot;
                a.setX(x);
                a.setY(y);
            }
        }

        this.inventoryextended$updateSlotWidgets();

        int left = screen.getLeftPos();
        int width = screen.getImageWidth();
        if (this.tabBarTop != null) {
            this.tabBarTop.setX(left);
            this.tabBarTop.setY(targetTop - 32 + 4);
            this.tabBarTop.arrangeElements(width);
        }
        if (this.tabBarBottom != null) {
            this.tabBarBottom.setX(left);
            this.tabBarBottom.setY(targetTop + targetHeight - 4);
            this.tabBarBottom.arrangeElements(width);
        }
        if (this.searchBox != null) {
            this.searchBox.setX(left + 82);
            this.searchBox.setY(targetTop + 6);
        }
    }
}
