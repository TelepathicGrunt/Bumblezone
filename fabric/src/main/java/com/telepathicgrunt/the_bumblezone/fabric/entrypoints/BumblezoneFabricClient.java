package com.telepathicgrunt.the_bumblezone.fabric.entrypoints;

import com.telepathicgrunt.the_bumblezone.client.BumblezoneClient;
import com.telepathicgrunt.the_bumblezone.fabric.eventmanagers.FabricClientEventManager;
import com.telepathicgrunt.the_bumblezone.fabric.eventmanagers.FabricEventManager;
import com.telepathicgrunt.the_bumblezone.fabric.modcompat.FabricModChecker;
import net.fabricmc.api.ClientModInitializer;

public class BumblezoneFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        BumblezoneClient.init();
        FabricClientEventManager.init();

        // Mod compat has to run after all mod's main init.
        FabricModChecker.setupModCompat();
        FabricEventManager.afterModInit();
    }
}
