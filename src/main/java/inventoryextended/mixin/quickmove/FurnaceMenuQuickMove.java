package inventoryextended.mixin.quickmove;

import inventoryextended.InventoryExtendedConfig;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@SuppressWarnings({"overwrite", "MissingJavadoc"})
@Mixin(AbstractFurnaceMenu.class)
public abstract class FurnaceMenuQuickMove {

    @ModifyConstant(
            method = "quickMoveStack",
            constant = @Constant(intValue = 30)
    )
    private int modifyFurnaceUseRowStart(int original) {
        return original + InventoryExtendedConfig.extraSlots();
    }

    @ModifyConstant(
            method = "quickMoveStack",
            constant = @Constant(intValue = 39)
    )
    private int modifyFurnaceSlotCount(int original) {
        return original + InventoryExtendedConfig.extraSlots();
    }
}
