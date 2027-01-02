package inventoryextended;

import inventoryextended.compat.IpnSlotCompat;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class InventoryExtendedClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        if (FabricLoader.getInstance().isModLoaded("inventoryprofilesnext")) {
            IpnSlotCompat.apply();
        }
    }
}
