package inventoryextended.mixin.gui;


import inventoryextended.InventoryExtendedConfig;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@SuppressWarnings({"overwrite", "MissingJavadoc"})
@Mixin(CraftingScreen.class)
public abstract class CraftingScreenRecipeBookButton {

    @ModifyConstant(method = "getRecipeBookButtonPosition", constant = @Constant(intValue = 49), require = 1)
    private static int recipeBookButtonYmod(int recipeBookButtonY) {
        return recipeBookButtonY + (InventoryExtendedConfig.extraPixels() / 2);
    }
}