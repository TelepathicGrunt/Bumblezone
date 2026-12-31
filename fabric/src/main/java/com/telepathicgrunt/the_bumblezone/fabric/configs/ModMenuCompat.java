package com.telepathicgrunt.the_bumblezone.fabric.configs;

import com.telepathicgrunt.the_bumblezone.Bumblezone;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import eu.midnightdust.lib.config.MidnightConfig;

public class ModMenuCompat implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> MidnightConfig.getScreen(parent, Bumblezone.MODID);
    }
}
