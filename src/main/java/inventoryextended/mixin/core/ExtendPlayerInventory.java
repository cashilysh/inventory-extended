package inventoryextended.mixin.core;

import inventoryextended.InventoryExtendedConfig;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@SuppressWarnings({"overwrite", "MissingJavadoc"})
@Mixin(Inventory.class)
public abstract class ExtendPlayerInventory {

	// ── <init> ────────────────────────────────────────────────────────────────
	// NonNullList.withSize(36, ItemStack.EMPTY) → 36 + extraSlots
	@ModifyConstant(method = "<init>", constant = @Constant(intValue = 36))
	private int modifyInitListSize(int original) {
		return original + InventoryExtendedConfig.extraSlots();
	}

	// ── <clinit> ──────────────────────────────────────────────────────────────
	// EquipmentSlot.FEET.getIndex(36)   ordinal 0
	@ModifyConstant(method = "<clinit>", constant = @Constant(intValue = 36, ordinal = 0))
	private static int modifyClinitFeetIndex(int original) {
		return original + InventoryExtendedConfig.extraSlots();
	}

	// EquipmentSlot.LEGS.getIndex(36)   ordinal 1
	@ModifyConstant(method = "<clinit>", constant = @Constant(intValue = 36, ordinal = 1))
	private static int modifyClinitLegsIndex(int original) {
		return original + InventoryExtendedConfig.extraSlots();
	}

	// EquipmentSlot.CHEST.getIndex(36)  ordinal 2
	@ModifyConstant(method = "<clinit>", constant = @Constant(intValue = 36, ordinal = 2))
	private static int modifyClinitChestIndex(int original) {
		return original + InventoryExtendedConfig.extraSlots();
	}

	// EquipmentSlot.HEAD.getIndex(36)   ordinal 3
	@ModifyConstant(method = "<clinit>", constant = @Constant(intValue = 36, ordinal = 3))
	private static int modifyClinitHeadIndex(int original) {
		return original + InventoryExtendedConfig.extraSlots();
	}

	// map key 40 → 40 + extraSlots (OFFHAND)
	@ModifyConstant(method = "<clinit>", constant = @Constant(intValue = 40))
	private static int modifyClinitOffhand(int original) {
		return original + InventoryExtendedConfig.extraSlots();
	}

	// map key 41 → 41 + extraSlots (BODY)
	@ModifyConstant(method = "<clinit>", constant = @Constant(intValue = 41))
	private static int modifyClinitBody(int original) {
		return original + InventoryExtendedConfig.extraSlots();
	}

	// map key 42 → 42 + extraSlots (SADDLE)
	@ModifyConstant(method = "<clinit>", constant = @Constant(intValue = 42))
	private static int modifyClinitSaddle(int original) {
		return original + InventoryExtendedConfig.extraSlots();
	}

	// ── getSlotWithRemainingSpace ─────────────────────────────────────────────
	// explicit getItem(40) offhand check → getItem(40 + extraSlots)
	@ModifyConstant(method = "getSlotWithRemainingSpace", constant = @Constant(intValue = 40))
	private int modifyOffhandSlotCheck(int original) {
		return original + InventoryExtendedConfig.extraSlots();
	}
}