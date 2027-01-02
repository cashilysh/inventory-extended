package inventoryextended.mixin.core;

import inventoryextended.InventoryExtendedConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@SuppressWarnings({"overwrite", "MissingJavadoc"})
@Mixin(net.minecraft.server.network.ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerEditBook {

    @ModifyConstant(
            method = "handleEditBook",
            constant = @Constant(intValue = 40),
            require = 1
    )
    private int fixEditBookOffhandSlot(int original) {
        return original + InventoryExtendedConfig.extraSlots();
    }
}
