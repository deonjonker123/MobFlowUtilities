package com.misterd.mobflowutilities.block.custom;

import java.util.ArrayList;
import java.util.List;

import com.misterd.mobflowutilities.block.MFUBlocks;
import com.misterd.mobflowutilities.config.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

public class DarkDirtBlock extends Block {

    public DarkDirtBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide()) {
            level.scheduleTick(pos, this, Config.getDarkDirtCheckInterval());
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.tick(state, level, pos, random);

        boolean inDirectSunlight = level.canSeeSky(pos.above()) && level.isDay();
        if (inDirectSunlight) {
            level.setBlock(pos, Blocks.DIRT.defaultBlockState(), 3);
            return;
        }

        int lightLevel = level.getMaxLocalRawBrightness(pos.above());
        if (lightLevel == 0) {
            this.attemptMobSpawning(level, pos, random, 1);
        }

        level.scheduleTick(pos, this, Config.getDarkDirtCheckInterval());
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (Config.isDarkDirtParticlesEnabled() && random.nextInt(10) == 0) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + 1.0D;
            double z = pos.getZ() + random.nextDouble();
            DustParticleOptions grayDust = new DustParticleOptions(new Vector3f(0.3F, 0.3F, 0.3F), 1.0F);
            level.addParticle(grayDust, x, y, z, 0.0D, 0.05D, 0.0D);
        }
    }

    private void attemptMobSpawning(ServerLevel level, BlockPos pos, RandomSource random, int attempts) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) return;
        for (int i = 0; i < attempts; i++) {
            this.spawnOnce(level, pos, random);
        }
    }

    private void spawnOnce(ServerLevel level, BlockPos pos, RandomSource random) {
        int searchRadius = 16;
        BlockPos spawnPos = this.findSpawnPosition(
                level,
                pos.getX() - searchRadius, pos.getX() + searchRadius,
                pos.getZ() - searchRadius, pos.getZ() + searchRadius,
                pos.getY(), random
        );
        if (spawnPos == null) return;

        AABB countArea = new AABB(spawnPos).inflate(7.5D, 2.0D, 7.5D);
        int nearbyMobs = level.getEntitiesOfClass(Mob.class, countArea, mob -> mob.getType().getCategory() == MobCategory.MONSTER).size();
        if (nearbyMobs >= Config.getDarkDirtMobsPerArea()) return;

        List<SpawnerData> spawners = new ArrayList<>(level.getBiome(spawnPos).value().getMobSettings().getMobs(MobCategory.MONSTER).unwrap());
        boolean hasSlime = spawners.stream().anyMatch(s -> s.type == EntityType.SLIME);
        if (!hasSlime) {
            spawners.add(new SpawnerData(EntityType.SLIME, 10, 1, 3));
        }

        int totalWeight = spawners.stream().mapToInt(data -> data.getWeight().asInt()).sum();
        int randomWeight = random.nextInt(totalWeight);
        int cumulativeWeight = 0;

        for (SpawnerData spawner : spawners) {
            cumulativeWeight += spawner.getWeight().asInt();
            if (randomWeight >= cumulativeWeight) continue;

            EntityType<?> entityType = spawner.type;
            try {
                Mob mob = (Mob) entityType.create(level);
                if (mob != null) {
                    mob.moveTo(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D, random.nextFloat() * 360.0F, 0.0F);

                    if (SpawnPlacements.checkSpawnRules(entityType, level, MobSpawnType.NATURAL, spawnPos, random)
                            || entityType == EntityType.SLIME) {
                        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.NATURAL, null);
                        level.addFreshEntity(mob);
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            break;
        }
    }

    private BlockPos findSpawnPosition(ServerLevel level, int minX, int maxX, int minZ, int maxZ, int baseY, RandomSource random) {
        for (int attempts = 0; attempts < 10; attempts++) {
            int x = random.nextIntBetweenInclusive(minX, maxX);
            int z = random.nextIntBetweenInclusive(minZ, maxZ);

            for (int yOffset = -2; yOffset <= 2; yOffset++) {
                BlockPos checkPos = new BlockPos(x, baseY + yOffset, z);
                BlockPos abovePos = checkPos.above();

                if (level.getBlockState(checkPos).getBlock() == this &&
                        (level.getBlockState(abovePos).isAir() || this.flowPadsAllowed(level.getBlockState(abovePos).getBlock())) &&
                        level.getBlockState(abovePos.above()).isAir() &&
                        level.getBlockState(checkPos).isFaceSturdy(level, checkPos, Direction.UP)) {

                    int lightLevel = level.getMaxLocalRawBrightness(abovePos);
                    if (lightLevel == 0) {
                        return abovePos;
                    }
                }
            }
        }
        return null;
    }

    private boolean flowPadsAllowed(Block block) {
        return block == MFUBlocks.FAST_FLOW_PAD.get() ||
                block == MFUBlocks.FASTER_FLOW_PAD.get() ||
                block == MFUBlocks.FASTEST_FLOW_PAD.get();
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (!(level instanceof ServerLevel serverLevel) || !level.hasNeighborSignal(pos)) return;
        if (level.isDay() && level.canSeeSky(pos.above())) return;
        if (level.getMaxLocalRawBrightness(pos.above()) == 0) {
            this.attemptMobSpawning(serverLevel, pos, level.getRandom(), 4);
        }
    }
}