package inventoryextended.mixin.quickmove;

import inventoryextended.InventoryExtendedConfig;
import net.minecraft.world.inventory.StonecutterMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@SuppressWarnings({"overwrite", "MissingJavadoc"})
@Mixin(StonecutterMenu.class)
public abstract class StonecutterMenuQuickMove {

    @ModifyConstant(
            method = "quickMoveStack",
            constant = @Constant(intValue = 29)
    )
    private int modifyStonecutterUseRowStart(int original) {
        return original + InventoryExtendedConfig.extraSlots();
    }

    @ModifyConstant(
            method = "quickMoveStack",
            constant = @Constant(intValue = 38)
    )
    private int modifyStonecutterSlotCount(int original) {
        return original + InventoryExtendedConfig.extraSlots();
    }
}
