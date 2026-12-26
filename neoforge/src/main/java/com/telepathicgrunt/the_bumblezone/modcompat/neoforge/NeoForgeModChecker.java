package com.telepathicgrunt.the_bumblezone.modcompat.neoforge;

import com.telepathicgrunt.the_bumblezone.modcompat.ModChecker;
import com.telepathicgrunt.the_bumblezone.modcompat.neoforge.framedblocks.FramedBlocksCompat;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;

import static com.telepathicgrunt.the_bumblezone.modcompat.ModChecker.loadupModCompat;
import static com.telepathicgrunt.the_bumblezone.modcompat.ModChecker.printErrorToLogs;

public class NeoForgeModChecker {

    /**
     * -- DO NOT TURN THE LAMBDAS INTO METHOD REFS. Method refs are not classloading safe. --
     * <p>
     * This will run the mod compat setup stuff. If it blows up, it attempts to catch the issue,
     * print it to the console, and then move on to the next mod instead of fully crashing. The compat
     * is basically optional and not necessary for Bumblezone to function. If a classloading issue occurs
     * somehow, we catch and print it so Forge doesn't silently swallow it. If this happens even with the
     * lambdas, at least it will be much easier to find and debug now although this breaks all mod compat
     * after the problematic mod line.
     * <p>
     * {@link ModChecker}
     */

    public static void setupEarlyModCompat(IEventBus modEventBus) {
        String modid = "";
        try {
            modid = "framedblocks";
            if (ModChecker.isNotOutdated(modid, "11.3.3", false)) {
                loadupModCompat(modid, () -> new FramedBlocksCompat(modEventBus));
            }
        }
        catch (Throwable e) {
            printErrorToLogs("classloading " + modid + " and so, mod compat done afterwards broke");
            e.printStackTrace();
        }
    }

    public static void setupModCompat() {
        String modid = "";
        try {
            modid = "productivebees";
            loadupModCompat(modid, () -> new ProductiveBeesCompat());

            modid = "buzzier_bees";
            loadupModCompat(modid, () -> new BuzzierBeesCompat());

            modid = "forbidden_arcanus";
            loadupModCompat(modid, () -> new ForbiddenArcanusCompat());

            modid = "potionofbees";
            loadupModCompat(modid, () -> new PotionOfBeesCompat());

            modid = "dragonenchants";
            loadupModCompat(modid, () -> new DragonEnchantsCompat());

            modid = "curios";
            loadupModCompat(modid, () -> new CuriosCompat());

            modid = "trophymanager";
            loadupModCompat(modid, () -> new JonnTrophiesCompat());

            modid = "ironjetpacks";
            loadupModCompat(modid, () -> new IronJetpacksCompat());

            // #TODO: restore functionality after Pneumaticcraft updates to 26.1.2
//            modid = "pneumaticcraft";
//            loadupModCompat(modid, () -> new PneumaticCraftCompat());

            // #TODO: restore functionality after Ars Nouveau updates to 26.1.2
//            modid = "ars_nouveau";
//            loadupModCompat(modid, () -> new ArsNouveauCompat());

            // #TODO: restore functionality after Ars Elemental updates to 26.1.2
//            modid = "ars_elemental";
//            loadupModCompat(modid, () -> new ArsElementalCompat());

            modid = "bloodmagic";
            loadupModCompat(modid, () -> new BloodMagicCompat());

            modid = "reliquary";
            loadupModCompat(modid, () -> new ReliquaryCompat());

            modid = "mekanism";
            loadupModCompat(modid, () -> new MekanismCompat());

            modid = "tropicraft";
            loadupModCompat(modid, () -> new TropicraftCompat());

            modid = "tokenenchanter";
            loadupModCompat(modid, () -> new TokenEnchanterCompat());

            modid = "tombstone";
            loadupModCompat(modid, () -> new CorailTombstoneCompat());
        }
        catch (Throwable e) {
            printErrorToLogs("classloading " + modid + " and so, mod compat done afterwards broke");
            e.printStackTrace();
        }


        try {
            if (FMLEnvironment.getDist().isClient()) {
                modid = "curios";
                loadupModCompat(modid, () -> new CuriosClientCompat());
            }
        }
        catch (Throwable e) {
            printErrorToLogs("client classloading " + modid + " and so, mod compat done afterwards broke");
            e.printStackTrace();
        }

        ModChecker.setupModCompat();
    }
}
