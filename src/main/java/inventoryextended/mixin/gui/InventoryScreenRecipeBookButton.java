package inventoryextended.mixin.gui;


import inventoryextended.InventoryExtendedConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenRecipeBookButton extends AbstractContainerScreen<InventoryMenu> {

    public InventoryScreenRecipeBookButton(InventoryMenu screenHandler, Inventory inventory, Component title) {
        super(screenHandler, inventory, title);
    }

    // Shift recipe book button up by half the added height so it stays aligned with the crafting grid.
    @ModifyConstant(method = "getRecipeBookButtonPosition", constant = @Constant(intValue = 22), require = 1)
    private static int recipeBookButtonYmod(int recipeBookButtonY) {
        return recipeBookButtonY + (InventoryExtendedConfig.extraPixels() / 2);
    }
}