package inventoryextended.mixin.compat.ipn;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Pseudo
@Mixin(targets = "org.anti_ad.mc.ipnext.gui.inject.SortingButtonCollectionWidget$InitWidgets", remap = false)
public abstract class IpnSortingButtonMixin {
    // Matches upstream's +60 height increase on standard 166px screens (keeps buttons 3px above row 0).
    private static final int EXTRA_PIXELS = 60;

    @ModifyConstant(method = "reHint", constant = @Constant(intValue = 85), require = 0, remap = false)
    private int inventoryextended$shiftPlayerButtonsBottom(int original) {
        return original + EXTRA_PIXELS;
    }

    @ModifyConstant(method = "reHint", constant = @Constant(intValue = 113), require = 0, remap = false)
    private int inventoryextended$shiftPlayerCheckboxBottom(int original) {
        return original + EXTRA_PIXELS;
    }

    @ModifyConstant(method = "reHint", constant = @Constant(intValue = 100), require = 0, remap = false)
    private int inventoryextended$shiftStonecutterCheckboxBottom(int original) {
        return original + EXTRA_PIXELS;
    }

    @ModifyConstant(method = "reHint", constant = @Constant(intValue = 110), require = 0, remap = false)
    private int inventoryextended$shiftAnvilCheckboxBottom(int original) {
        return original + EXTRA_PIXELS;
    }

    @ModifyConstant(method = "reHint", constant = @Constant(intValue = 96), require = 0, remap = false)
    private int inventoryextended$shiftCraftingCheckboxBottom(int original) {
        return original + EXTRA_PIXELS;
    }
}
