package inventoryextended.mixin.core;

import inventoryextended.InventoryExtendedConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/*
 * The server's handleSetCreativeModeSlot checks slotNum >= 1 && slotNum <= 45.
 * Vanilla InventoryMenu has 46 slots (0-45), so 45 = max index.
 * Modded InventoryMenu has 46 + extraSlots slots, so max index is 45 + extraSlots.
 */
@Mixin(net.minecraft.server.network.ServerGamePacketListenerImpl.class)
public abstract class CreativeSlotRangeCheck {

    @ModifyConstant(
            method = "handleSetCreativeModeSlot",
            constant = @Constant(intValue = 45),
            require = 1
    )
    private int fixCreativeSlotRange(int original) {
        return original + InventoryExtendedConfig.extraSlots();
    }
}
