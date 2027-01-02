package inventoryextended.mixin.quickmove;

import inventoryextended.InventoryExtendedConfig;
import net.minecraft.world.inventory.CartographyTableMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@SuppressWarnings({"overwrite", "MissingJavadoc"})
@Mixin(CartographyTableMenu.class)
public abstract class CartographyTableMenuQuickMove {

    @ModifyConstant(
            method = "quickMoveStack",
            constant = @Constant(intValue = 30)
    )
    private int modifyCartographyUseRowStart(int original) {
        return original + InventoryExtendedConfig.extraSlots();
    }

    @ModifyConstant(
            method = "quickMoveStack",
            constant = @Constant(intValue = 39)
    )
    private int modifyCartographySlotCount(int original) {
        return original + InventoryExtendedConfig.extraSlots();
    }
}
