package inventoryextended.mixin.core;

import inventoryextended.InventoryExtended;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(Inventory.class)
public abstract class InventoryOverflowRecovery {

    @Unique
    private static final int INVENTORYEXTENDED$MAX_RECOVERABLE_SLOT = 128;

    @Shadow
    @Final
    private NonNullList<ItemStack> items;

    @Shadow
    @Final
    public Player player;

    @Shadow
    public abstract boolean add(ItemStack stack);

    @Unique
    private final List<ItemStack> inventoryextended$overflowItems = new ArrayList<>();

    @Inject(method = "load", at = @At("HEAD"))
    private void inventoryextended$clearOverflowOnLoad(
            ValueInput.TypedInputList<ItemStackWithSlot> input,
            CallbackInfo ci
    ) {
        this.inventoryextended$overflowItems.clear();
    }

    @Redirect(
            method = "load",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/ItemStackWithSlot;isValidInContainer(I)Z"
            )
    )
    private boolean inventoryextended$captureOverflow(ItemStackWithSlot entry, int containerSize) {
        if (entry.isValidInContainer(containerSize)) {
            return true;
        }
        if (entry.slot() >= containerSize
                && entry.slot() < INVENTORYEXTENDED$MAX_RECOVERABLE_SLOT
                && !entry.stack().isEmpty()) {
            this.inventoryextended$overflowItems.add(entry.stack().copy());
        }
        return false;
    }

    @Inject(method = "save", at = @At("TAIL"))
    private void inventoryextended$preservePendingOverflow(
            ValueOutput.TypedOutputList<ItemStackWithSlot> output,
            CallbackInfo ci
    ) {
        if (this.inventoryextended$overflowItems.isEmpty()) {
            return;
        }
        int slot = this.items.size();
        for (ItemStack stack : this.inventoryextended$overflowItems) {
            if (!stack.isEmpty() && slot < INVENTORYEXTENDED$MAX_RECOVERABLE_SLOT) {
                output.add(new ItemStackWithSlot(slot++, stack));
            }
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void inventoryextended$recoverOverflowItems(CallbackInfo ci) {
        if (this.inventoryextended$overflowItems.isEmpty()) {
            return;
        }
        if (!(this.player.level() instanceof ServerLevel level)) {
            return;
        }

        List<ItemStack> pending = new ArrayList<>(this.inventoryextended$overflowItems);
        this.inventoryextended$overflowItems.clear();

        int inserted = 0;
        int dropped = 0;

        for (ItemStack stack : pending) {
            if (stack.isEmpty()) {
                continue;
            }
            int originalCount = stack.getCount();
            this.add(stack);
            if (stack.getCount() < originalCount) {
                inserted++;
            }
            if (!stack.isEmpty()) {
                ItemEntity itemEntity = new ItemEntity(
                        level,
                        this.player.getX(),
                        this.player.getY() + 0.1,
                        this.player.getZ(),
                        stack.copy()
                );
                itemEntity.setDeltaMovement(0.0, 0.0, 0.0);
                itemEntity.setDefaultPickUpDelay();
                level.addFreshEntity(itemEntity);
                dropped++;
            }
        }

        if (inserted > 0 || dropped > 0) {
            InventoryExtended.LOGGER.warn(
                    "Recovered {} overflow stack(s) from removed inventory slots for {} ({} placed in inventory, {} dropped at feet).",
                    inserted + dropped,
                    this.player.getName().getString(),
                    inserted,
                    dropped
            );
            if (this.player instanceof ServerPlayer serverPlayer) {
                serverPlayer.sendSystemMessage(Component.translatable(
                        "inventoryextended.message.overflow_recovered",
                        inserted + dropped,
                        dropped
                ));
            }
        }
    }
}
