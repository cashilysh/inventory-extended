package inventoryextended.mixin.quickmove;

import inventoryextended.InventoryExtendedConfig;
import net.minecraft.world.inventory.BrewingStandMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@SuppressWarnings({"overwrite", "MissingJavadoc"})
@Mixin(BrewingStandMenu.class)
public abstract class BrewingStandMenuQuickMove {

    @ModifyConstant(
            method = "quickMoveStack",
            constant = @Constant(intValue = 32)
    )
    private int modifyBrewingUseRowStart(int original) {
        return original + InventoryExtendedConfig.extraSlots();
    }

    @ModifyConstant(
            method = "quickMoveStack",
            constant = @Constant(intValue = 41)
    )
    private int modifyBrewingSlotCount(int original) {
        return original + InventoryExtendedConfig.extraSlots();
    }
}
