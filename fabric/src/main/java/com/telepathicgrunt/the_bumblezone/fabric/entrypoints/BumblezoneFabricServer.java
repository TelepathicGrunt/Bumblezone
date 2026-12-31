package com.telepathicgrunt.the_bumblezone.fabric.entrypoints;

import com.telepathicgrunt.the_bumblezone.fabric.eventmanagers.FabricEventManager;
import com.telepathicgrunt.the_bumblezone.fabric.modcompat.FabricModChecker;
import net.fabricmc.api.DedicatedServerModInitializer;

public class BumblezoneFabricServer implements DedicatedServerModInitializer {

    @Override
    public void onInitializeServer() {
        // Mod compat has to run after all mod's main init.
        FabricModChecker.setupModCompat();
        FabricEventManager.afterModInit();
    }
}
