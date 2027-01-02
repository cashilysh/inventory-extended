package inventoryextended.compat;

import inventoryextended.InventoryExtended;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class IpnSlotCompat {
    private static final int EXTRA_SLOTS = 27;

    private IpnSlotCompat() {}

    public static void apply() {
        try {
            Class<?> areaTypesClass = Class.forName("org.anti_ad.mc.ipnext.inventory.AreaTypes");
            Field instanceField = areaTypesClass.getField("INSTANCE");
            Object areaTypes = instanceField.get(null);

            Method getPlayerSlotIds = areaTypesClass.getMethod("getPlayerSlotIds");
            Object currentIds = getPlayerSlotIds.invoke(areaTypes);

            Class<?> playerSlotIdsClass = Class.forName("org.anti_ad.mc.ipnext.inventory.PlayerSlotIds");
            Method getHotbar = playerSlotIdsClass.getMethod("getHotbarInvSlots");
            Method getMainhand = playerSlotIdsClass.getMethod("getMainhandInvSlot");

            Object hotbarRange = getHotbar.invoke(currentIds);
            Object mainhandSupplier = getMainhand.invoke(currentIds);

            Class<?> intRangeClass = Class.forName("kotlin.ranges.IntRange");
            Constructor<?> intRangeCtor = intRangeClass.getConstructor(int.class, int.class);
            int storageEnd = 35 + EXTRA_SLOTS;
            Object storageRange = intRangeCtor.newInstance(9, storageEnd);

            Class<?> function0Class = Class.forName("kotlin.jvm.functions.Function0");
            Constructor<?> playerSlotIdsCtor = playerSlotIdsClass.getConstructor(
                    intRangeClass, intRangeClass, int.class, function0Class);

            int offhandSlot = 40 + EXTRA_SLOTS;
            Object updatedIds = playerSlotIdsCtor.newInstance(
                    hotbarRange, storageRange, offhandSlot, mainhandSupplier);

            Method setPlayerSlotIds = areaTypesClass.getMethod("setPlayerSlotIds", playerSlotIdsClass);
            setPlayerSlotIds.invoke(areaTypes, updatedIds);

            InventoryExtended.LOGGER.info(
                    "Updated Inventory Profiles Next player slot layout (storage 9..{}, offhand {})",
                    storageEnd, offhandSlot);
        } catch (Throwable t) {
            InventoryExtended.LOGGER.warn(
                    "Failed to apply Inventory Profiles Next slot compatibility: {}", t.getMessage());
        }
    }
}
