package inventoryextended.mixin.compat.ipn;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Pseudo
@Mixin(targets = "org.anti_ad.mc.ipnext.ingame.InventoryKt", remap = false)
public abstract class IpnInventoryKtMixin {
    private static final int EXTRA_SLOTS = 27;

    @ModifyConstant(method = "vPlayerSlotOf", constant = @Constant(intValue = 36), require = 0, remap = false)
    private static int inventoryextended$shiftCreativeHotbarMap(int original) {
        return original + EXTRA_SLOTS;
    }

    @ModifyConstant(method = "vPlayerSlotOf", constant = @Constant(intValue = 46), require = 0, remap = false)
    private static int inventoryextended$shiftCreativeSlotWrapperBound(int original) {
        return original + EXTRA_SLOTS;
    }
}
