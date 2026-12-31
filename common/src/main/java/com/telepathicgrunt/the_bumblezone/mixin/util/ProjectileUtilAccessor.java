package com.telepathicgrunt.the_bumblezone.mixin.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.function.Predicate;

@Mixin(ProjectileUtil.class)
public interface ProjectileUtilAccessor {
    @Invoker("getHitResult")
    static HitResult bumblezone$callGetHitResult(
            Vec3 from, Entity source, Predicate<Entity> matching, Vec3 delta, Level level, float entityMargin, ClipContext.Block clipType
    ) {
        throw new UnsupportedOperationException();
    }
}
