package com.telepathicgrunt.the_bumblezone.fabric.mixin.mods;

import com.telepathicgrunt.the_bumblezone.fabric.configs.BzConfig;
import eu.midnightdust.lib.config.MidnightConfigScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MidnightConfigScreen.class)
public class MidnightConfigScreenMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void bumblezone$onTick(CallbackInfo ci) {
        BzConfig.copyConfigsToCommon();
    }
}
