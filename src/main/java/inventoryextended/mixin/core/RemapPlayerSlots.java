package inventoryextended.mixin.core;

import inventoryextended.InventoryExtendedConfig;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;

import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Constant;




@SuppressWarnings({"overwrite", "MissingJavadoc"})
//@Environment(EnvType.CLIENT)
@Mixin(InventoryMenu.class)
public abstract class RemapPlayerSlots {

	  @ModifyConstant(
    method = {"<clinit>", "isHotbarSlot", "quickMoveStack"}, // Correct array syntax
        constant = @Constant(intValue = 36),
        require = 1
    )
    private static int modify36(int original) {
        return original + InventoryExtendedConfig.extraSlots();
    }

    // Change 45 → 45 + extraSlots in all methods
    @ModifyConstant(
    method = {"<clinit>", "isHotbarSlot", "quickMoveStack"}, // Correct array syntax
        constant = @Constant(intValue = 45),
        require = 1
    )
    private static int modify45(int original) {
        return original + InventoryExtendedConfig.extraSlots();
    }
	
	// Change 46 → 46 + extraSlots in all methods
	    @ModifyConstant(
    method = {"<clinit>", "isHotbarSlot", "quickMoveStack"}, // Correct array syntax
        constant = @Constant(intValue = 46),
        require = 1
    )
    private static int modify46(int original) {
        return original + InventoryExtendedConfig.extraSlots();
    }
	
	


 // Changes GUI armor slot indices (39 → 39+extraSlots) at constructor
    @ModifyConstant(
        method = "<init>",
        constant = @Constant(intValue = 39)
    )
    private int modifyArmorSlotIndex(int original) {
        return original + InventoryExtendedConfig.extraSlots();
    }

    // Changes offhand slot index (40 → 40+extraSlots) at constructor
    @ModifyConstant(
        method = "<init>",
        constant = @Constant(intValue = 40)
    )
    private int modifyOffhandSlotIndex(int original) {
        return original + InventoryExtendedConfig.extraSlots();
    }
	


}