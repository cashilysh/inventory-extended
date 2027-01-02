package inventoryextended.mixin.core;

import inventoryextended.InventoryExtendedConfig;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@SuppressWarnings({"overwrite", "MissingJavadoc"})
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenOffhandSwap {

    @ModifyConstant(
        method = "checkHotbarSwap",
        constant = @Constant(intValue = 40)
    )
    private int modifySwapOffhandAction(int original) {
        return original + InventoryExtendedConfig.extraSlots();
    }
}
