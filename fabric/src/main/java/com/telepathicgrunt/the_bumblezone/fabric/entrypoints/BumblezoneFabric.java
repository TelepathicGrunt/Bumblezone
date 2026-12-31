package com.telepathicgrunt.the_bumblezone.fabric.entrypoints;

import com.telepathicgrunt.the_bumblezone.Bumblezone;
import com.telepathicgrunt.the_bumblezone.fabric.configs.BzConfig;
import com.telepathicgrunt.the_bumblezone.fabric.eventmanagers.FabricEventManager;
import com.telepathicgrunt.the_bumblezone.fabric.modules.FabricModuleInitializer;
import net.fabricmc.api.ModInitializer;

public class BumblezoneFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        BzConfig.setup();
        Bumblezone.earlyInit();
        FabricEventManager.earlyInit();
        Bumblezone.init();

        FabricEventManager.init();
        FabricEventManager.lateInit();
        FabricModuleInitializer.init();
    }
}
