package inventoryextended.mixin.compat.ipn;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Pseudo
@Mixin(targets = "org.anti_ad.mc.ipnext.event.autorefill.AutoRefillHandler", remap = false)
public abstract class IpnAutoRefillMixin {
    private static final int EXTRA_SLOTS = 27;

    @ModifyConstant(method = "getAllIds", constant = @Constant(intValue = 36), require = 0, remap = false)
    private int inventoryextended$shiftArmorRangeStart(int original) {
        return original + EXTRA_SLOTS;
    }

    @ModifyConstant(method = "getAllIds", constant = @Constant(intValue = 40), require = 0, remap = false)
    private int inventoryextended$shiftOffhandRangeEnd(int original) {
        return original + EXTRA_SLOTS;
    }
}
