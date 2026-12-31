package com.telepathicgrunt.the_bumblezone.enchantments.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.telepathicgrunt.the_bumblezone.mixin.effects.MobEffectInstanceAccessor;
import com.telepathicgrunt.the_bumblezone.mixin.entities.LivingEntityAccessor;
import com.telepathicgrunt.the_bumblezone.modinit.BzCriterias;
import com.telepathicgrunt.the_bumblezone.modinit.BzStats;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;

public record CurativeEntityEffect(TagKey<MobEffect> curableEffectTag) implements EnchantmentEntityEffect
{
    public static final MapCodec<CurativeEntityEffect> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(
            TagKey.codec(Registries.MOB_EFFECT).fieldOf("curable_effect_tag").forGetter(CurativeEntityEffect::curableEffectTag)
    ).apply(instance, CurativeEntityEffect::new));

    @Override
    public void apply(ServerLevel serverLevel, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 position) {
        if (entity instanceof LivingEntity livingEntity) {
            if (livingEntity instanceof ServerPlayer serverPlayer) {
                BzCriterias.WEAR_CURATIVE_ARMOR.get().trigger(serverPlayer);
            }
            for (MobEffectInstance mobEffectInstance : livingEntity.getActiveEffects()) {
                if (mobEffectInstance.getEffect().is(curableEffectTag())) {
                    boolean decreased = false;
                    int durationDrain = 1 + ((enchantmentLevel - 1) * 2);
                    for (int i = 0; i < durationDrain; i++) {
                        // drain duration but never below 1 tick left to let effect remove itself
                        if (mobEffectInstance.getDuration() > 1) {
                            ((MobEffectInstanceAccessor)mobEffectInstance).bumblezone$callTickDownDuration();
                            decreased = true;

                            // Replicate effect duration updating that LivingEntity does in tickEffects
                            if (mobEffectInstance.getDuration() % 600 == 0) {
                                ((LivingEntityAccessor)livingEntity).bumblezone$updateEffectVisibility();
                                livingEntity.sendEffectToPassengers(mobEffectInstance);
                            }
                        }
                    }

                    if (decreased && serverLevel.getGameTime() % 4 == 0) {
                        if (livingEntity instanceof ServerPlayer serverPlayer) {
                            serverPlayer.connection.send(new ClientboundUpdateMobEffectPacket(serverPlayer.getId(), mobEffectInstance, false));
                        }
                    }
                }
            }
        }
    }

    public MapCodec<CurativeEntityEffect> codec() {
        return CODEC;
    }
}
