package com.telepathicgrunt.the_bumblezone.neoforge.entrypoints;

import com.telepathicgrunt.the_bumblezone.Bumblezone;
import com.telepathicgrunt.the_bumblezone.neoforge.configs.BzConfigHandler;
import com.telepathicgrunt.the_bumblezone.neoforge.eventmanagers.NeoForgeEventManager;
import com.telepathicgrunt.the_bumblezone.neoforge.modcompat.NeoForgeModChecker;
import com.telepathicgrunt.the_bumblezone.neoforge.modinit.BzAttachmentTypes;
import com.telepathicgrunt.the_bumblezone.neoforge.modinit.BzBiomeModifiers;
import com.telepathicgrunt.the_bumblezone.neoforge.modinit.BzGlobalLootModifier;
import com.telepathicgrunt.the_bumblezone.neoforge.modules.NeoForgeModuleInitializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.NeoForgeMod;

@Mod(Bumblezone.MODID)
public class BumblezoneNeoForge {

    public BumblezoneNeoForge(ModContainer modContainer, IEventBus modEventBus) {
        BzConfigHandler.setup(modContainer, modEventBus);

        NeoForgeModuleInitializer.init();

        Bumblezone.earlyInit();
        Bumblezone.init();

        BzGlobalLootModifier.GLM.register(modEventBus);
        BzBiomeModifiers.BIOME_MODIFIERS.register(modEventBus);
        BzAttachmentTypes.ATTACHMENT_TYPES.register(modEventBus);

        IEventBus eventBus = NeoForge.EVENT_BUS;
        NeoForgeEventManager.init(modEventBus, eventBus);

        NeoForgeMod.enableProperFilenameValidation();

        NeoForgeModChecker.setupEarlyModCompat(modEventBus);
    }
}
