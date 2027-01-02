package inventoryextended.mixin.core;

import inventoryextended.InventoryExtendedConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@SuppressWarnings({"overwrite", "MissingJavadoc"})
@Mixin(net.minecraft.client.gui.screens.inventory.BookEditScreen.class)
public abstract class BookEditScreenOffhand {

    @ModifyConstant(
            method = "saveChanges",
            constant = @Constant(intValue = 40),
            require = 1
    )
    private int fixEditBookOffhandSlot(int original) {
        return original + InventoryExtendedConfig.extraSlots();
    }
}
