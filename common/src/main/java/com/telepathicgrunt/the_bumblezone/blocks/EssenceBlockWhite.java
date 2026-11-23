package com.telepathicgrunt.the_bumblezone.blocks;

import com.mojang.serialization.MapCodec;
import com.telepathicgrunt.the_bumblezone.Bumblezone;
import com.telepathicgrunt.the_bumblezone.blocks.blockentities.EssenceBlockEntity;
import com.telepathicgrunt.the_bumblezone.bossbars.ServerEssenceEvent;
import com.telepathicgrunt.the_bumblezone.configs.BzGeneralConfigs;
import com.telepathicgrunt.the_bumblezone.entities.living.CosmicCrystalEntity;
import com.telepathicgrunt.the_bumblezone.entities.living.CosmicCrystalState;
import com.telepathicgrunt.the_bumblezone.modinit.BzEntities;
import com.telepathicgrunt.the_bumblezone.modinit.BzSounds;
import com.telepathicgrunt.the_bumblezone.modinit.BzStats;
import com.telepathicgrunt.the_bumblezone.packets.MusicPacketFromServer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


public class EssenceBlockWhite extends EssenceBlock {

    public static final MapCodec<EssenceBlockWhite> CODEC = Block.simpleCodec(EssenceBlockWhite::new);

    public EssenceBlockWhite() {
        this(Properties.of()
                .mapColor(MapColor.SNOW)
                .strength(-1.0f, 3600000.8f)
                .lightLevel((blockState) -> 15)
                .noLootTable()
                .forceSolidOn()
                .isValidSpawn((blockState, blockGetter, blockPos, entityType) -> false)
                .isViewBlocking((blockState, blockGetter, blockPos) -> false)
                .pushReaction(PushReaction.BLOCK));
    }

    public EssenceBlockWhite(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends EssenceBlockWhite> codec() {
        return CODEC;
    }

    @Override
    public ResourceLocation getArenaNbt() {
        return ResourceLocation.fromNamespaceAndPath(Bumblezone.MODID, "essence/white_arena");
    }

    @Override
    public int getEventTimeFrame() {
        return BzGeneralConfigs.whiteArenaTimeFrameInTicks;
    }

    @Override
    public ServerEssenceEvent getServerEssenceEvent() {
        return (ServerEssenceEvent) new ServerEssenceEvent(
                "essence.the_bumblezone.white_essence_event",
                BossEvent.BossBarColor.WHITE,
                BossEvent.BossBarOverlay.NOTCHED_6
        ).setDarkenScreen(true);
    }

    @Override
    public ResourceLocation getEssenceItemReward() {
        return ResourceLocation.fromNamespaceAndPath(Bumblezone.MODID, "gameplay/rewards/white_arena_victory");
    }

    @Override
    public int getEssenceXpReward() {
        return 3000;
    }

    @Override
    public boolean hasMiningFatigue() {
        return true;
    }

    @Override
    public void awardPlayerWinStat(ServerPlayer serverPlayer) {
        serverPlayer.awardStat(BzStats.CONTINUITY_EVENT_DEFEATED_RL.get());
    }

    @Override
    public void performUniqueArenaTick(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState, EssenceBlockEntity essenceBlockEntity) {
        if (essenceBlockEntity.getPlayerInArena().isEmpty()) {
            return;
        }

        if (essenceBlockEntity.getEventTimer() > this.getEventTimeFrame() - 50) {
            return;
        }

        List<EssenceBlockEntity.EventEntities> eventEntitiesInArena = essenceBlockEntity.getEventEntitiesInArena();
        int totalCrystals = eventEntitiesInArena.size();
        float totalhealth = 0;
        float totalMaxHealth = 6 * BzGeneralConfigs.cosmicCrystalHealth;

        if (totalCrystals == 0 && essenceBlockEntity.getEventTimer() > this.getEventTimeFrame() - 100) {
            spawnNewCrystal(serverLevel, blockPos, essenceBlockEntity, 0, 1, eventEntitiesInArena);
            spawnNewCrystal(serverLevel, blockPos, essenceBlockEntity, 60, 1, eventEntitiesInArena);
            spawnNewCrystal(serverLevel, blockPos, essenceBlockEntity, 120, 1, eventEntitiesInArena);
            spawnNewCrystal(serverLevel, blockPos, essenceBlockEntity, 180, 1, eventEntitiesInArena);
            spawnNewCrystal(serverLevel, blockPos, essenceBlockEntity, 240, 1, eventEntitiesInArena);
            spawnNewCrystal(serverLevel, blockPos, essenceBlockEntity, 300, 1, eventEntitiesInArena);
            totalCrystals = 6;
        }
        else {
            List<CosmicCrystalEntity> crystals = new ArrayList<>();
            boolean crystalsAreIdleLongEnough = true;
            boolean respawnedCrystal = false;

            // update how many entities are alive
            for (int i = eventEntitiesInArena.size() - 1; i >= 0; i--) {
                UUID entityToCheck = eventEntitiesInArena.get(i).uuid();
                Entity entity = serverLevel.getEntity(entityToCheck);

                if (entity == null) {
                    List<CosmicCrystalEntity> nearbyCosmicCrystalEntities = serverLevel.getEntitiesOfClass(
                            CosmicCrystalEntity.class,
                            new AABB(
                                blockPos.getX() - (essenceBlockEntity.getArenaSize().getX() * 0.5f),
                                blockPos.getY() - (essenceBlockEntity.getArenaSize().getY() * 0.5f),
                                blockPos.getZ() - (essenceBlockEntity.getArenaSize().getZ() * 0.5f),
                                blockPos.getX() + (essenceBlockEntity.getArenaSize().getX() * 0.5f),
                                blockPos.getY() + (essenceBlockEntity.getArenaSize().getY() * 0.5f),
                                blockPos.getZ() + (essenceBlockEntity.getArenaSize().getZ() * 0.5f)
                        ));

                    for (CosmicCrystalEntity nearbyCrystal : nearbyCosmicCrystalEntities) {
                        if (nearbyCrystal.getUUID().equals(entityToCheck) && nearbyCrystal.getEssenceController().equals(essenceBlockEntity.getUUID())) {
                            entity = nearbyCrystal;
                            break;
                        }
                    }
                }

                if (entity == null) {
                    eventEntitiesInArena.remove(i);
                    CosmicCrystalEntity cosmicCrystalEntity = spawnNewCrystal(serverLevel, blockPos, essenceBlockEntity, 1, 1, eventEntitiesInArena);
                    if (cosmicCrystalEntity != null) {
                        crystals.add(cosmicCrystalEntity);
                        respawnedCrystal = true;
                    }
                }

                if (entity instanceof CosmicCrystalEntity cosmicCrystalEntity) {
                    if (blockState.getBlock() instanceof EssenceBlock essenceBlock &&
                        essenceBlockEntity.getEventTimer() > essenceBlock.getEventTimeFrame() - 70)
                    {
                        return;
                    }
                    totalhealth += cosmicCrystalEntity.getHealth();

                    if (cosmicCrystalEntity.getCosmicCrystalState() != CosmicCrystalState.NORMAL ||
                        cosmicCrystalEntity.currentStateTimeTick < 50)
                    {
                        crystalsAreIdleLongEnough = false;
                    }

                    crystals.add(cosmicCrystalEntity);
                }
            }

            // Delete excess crystals
            if (crystals.size() > 6) {
                for (int i = crystals.size() - 1; crystals.size() > 6; i--) {
                    CosmicCrystalEntity cosmicCrystalEntity = crystals.remove(i);
                    eventEntitiesInArena.removeIf(eventEntities -> eventEntities.uuid().equals(cosmicCrystalEntity.getUUID()));
                    cosmicCrystalEntity.remove(Entity.RemovalReason.DISCARDED);
                }
            }

            if (respawnedCrystal) {
                repositionCrystals(crystals);
            }

            float healthPercent = Math.round((totalhealth / totalMaxHealth) * 10f) / 10f;
            int shieldThreshold = (int) Math.ceil(healthPercent / 0.166D);
            int reductionInTicks = 30 * 20 * (6 - shieldThreshold);
            boolean shield = shieldThreshold > 0 && essenceBlockEntity.getEventTimer() + reductionInTicks > this.getEventTimeFrame();
            crystals.forEach(c -> c.setShield(shield));

            // Set commands here
            if (crystalsAreIdleLongEnough && !crystals.isEmpty()) {
                CosmicCrystalState chosenAttack;

                do {
                    chosenAttack = CosmicCrystalState.values()[serverLevel.getRandom().nextInt(CosmicCrystalState.values().length)];
                }
                while (crystals.getFirst().pastStates.contains(chosenAttack) || chosenAttack == CosmicCrystalState.NORMAL);

                float threshold;
                if (healthPercent > 0.75f) {
                    threshold = 0;
                }
                else if (healthPercent > 0.5f) {
                    threshold = 0.333f;
                }
                else if (healthPercent > 0.25f) {
                    threshold = 0.666f;
                }
                else {
                    threshold = 1;
                }

                CosmicCrystalState finalChosenAttack = chosenAttack;
                crystals.forEach(c -> c.setCosmicCrystalState(finalChosenAttack));
                //crystals.forEach(c -> c.setCosmicCrystalState(CosmicCrystalState.SWEEP_LASER)); // for debugging

                boolean missingCrystal = false;
                for (int i = 0; i < crystals.size(); i++) {
                    CosmicCrystalEntity crystalEntity = crystals.get(i);
                    int orbitOffset = crystalEntity.getOrbitOffsetDegrees();

                    if (orbitOffset % (360 / crystals.size()) != 0) {
                        missingCrystal = true;
                    }

                    float difficultyBuff = (float) (1 + (Math.pow(threshold, 2) * 0.35f));
                    float newDifficulty = (1 + (0.025f * (6 - totalCrystals))) * difficultyBuff;
                    if (newDifficulty != crystalEntity.getDifficultyBoost()) {
                        crystalEntity.setDifficultyBoost(newDifficulty);
                    }
                }

                if (missingCrystal) {
                    repositionCrystals(crystals);
                }
            }
        }

        // Check if any crystal was removed too early

        if (totalCrystals == 0) {
            EssenceBlockEntity.EndEvent(serverLevel, blockPos, blockState, essenceBlockEntity, true);
        }

        essenceBlockEntity.getEventBar().setProgress(totalhealth / totalMaxHealth);
    }

    private static void repositionCrystals(List<CosmicCrystalEntity> crystals) {
        for (int i = 0; i < crystals.size(); i++) {
            CosmicCrystalEntity crystalEntity = crystals.get(i);
            crystalEntity.setOrbitOffsetDegrees(i * (360 / crystals.size()));
            crystalEntity.currentTickCount = 0;
            crystalEntity.tickCount = 0;
        }
    }

    private CosmicCrystalEntity spawnNewCrystal(ServerLevel serverLevel, BlockPos blockPos, EssenceBlockEntity essenceBlockEntity, int orbitOffset, float difficultyBoost, List<EssenceBlockEntity.EventEntities> eventEntitiesInArena) {
        CosmicCrystalEntity entity = BzEntities.COSMIC_CRYSTAL_ENTITY.get().spawn(serverLevel, blockPos, MobSpawnType.TRIGGERED);
        if (entity != null) {
            entity.addTag("the_bumblezone.white_essence_arena");
            entity.setEssenceControllerDimension(serverLevel.dimension());
            entity.setEssenceController(essenceBlockEntity.getUUID());
            entity.setEssenceControllerBlockPos(essenceBlockEntity.getBlockPos());
            entity.setOrbitOffsetDegrees(orbitOffset);
            entity.setDifficultyBoost(difficultyBoost);
            eventEntitiesInArena.add(new EssenceBlockEntity.EventEntities(entity.getUUID()));
        }
        return entity;
    }

    public void crystalKilled(CosmicCrystalEntity cosmicCrystalEntity, EssenceBlockEntity essenceBlockEntity) {
        essenceBlockEntity.getEventEntitiesInArena().removeIf(e -> e.uuid().equals(cosmicCrystalEntity.getUUID()));
    }

    @Override
    public void onPlayerEnter(ServerLevel serverLevel, ServerPlayer serverPlayer, EssenceBlockEntity essenceBlockEntity) {
        MusicPacketFromServer.sendToClient(serverPlayer, BzSounds.CONTINUITY_EVENT.get().getLocation(), true);
        super.onPlayerEnter(serverLevel, serverPlayer, essenceBlockEntity);
    }

    @Override
    public void onPlayerLeave(ServerLevel serverLevel, ServerPlayer serverPlayer, EssenceBlockEntity essenceBlockEntity) {
        MusicPacketFromServer.sendToClient(serverPlayer, BzSounds.CONTINUITY_EVENT.get().getLocation(), false);
        super.onPlayerLeave(serverLevel, serverPlayer, essenceBlockEntity);
    }
}
