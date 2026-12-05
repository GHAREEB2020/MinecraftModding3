package com.example.examplemod.fruit;

import com.example.examplemod.ExampleMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Adds fruit to newly generated vanilla-tree canopies. Several fruits may
 * attach to one canopy. Existing chunks are intentionally left untouched.
 */
@Mod.EventBusSubscriber(modid = ExampleMod.MODID)
public final class AgeFruitWorldGen {
    private static final int COLUMN_SAMPLES = 28;
    private static final Queue<PendingChunk> PENDING_CHUNKS = new ConcurrentLinkedQueue<>();

    private AgeFruitWorldGen() {
    }

    @SubscribeEvent
    public static void onNewChunk(ChunkEvent.Load event) {
        if (!event.isNewChunk() || !(event.getLevel() instanceof ServerLevel level)
                || !(event.getChunk() instanceof LevelChunk chunk)) {
            return;
        }
        // ChunkEvent.Load can run before promotion to FULL; defer world reads/writes.
        PENDING_CHUNKS.add(new PendingChunk(level, chunk.getPos().x, chunk.getPos().z));
    }

    @SubscribeEvent
    public static void processPendingChunks(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        for (int processed = 0; processed < 4; processed++) {
            PendingChunk pending = PENDING_CHUNKS.poll();
            if (pending == null) {
                return;
            }
            if (pending.level.hasChunk(pending.chunkX, pending.chunkZ)) {
                addFruitsToChunk(pending.level, pending.level.getChunk(pending.chunkX, pending.chunkZ));
            }
        }
    }

    private static void addFruitsToChunk(ServerLevel level, LevelChunk chunk) {
        ChunkPos chunkPos = chunk.getPos();
        RandomSource random = RandomSource.create(level.getSeed()
                ^ chunkPos.toLong() ^ 0x6A09E667F3BCC909L);
        int placed = 0;

        for (int sample = 0; sample < COLUMN_SAMPLES; sample++) {
            int localX = random.nextInt(16);
            int localZ = random.nextInt(16);
            int surfaceY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, localX, localZ) - 1;
            BlockPos leaf = findLeaf(chunk, chunkPos.getMinBlockX() + localX, surfaceY,
                    chunkPos.getMinBlockZ() + localZ);
            if (leaf == null || random.nextFloat() > 0.28F) {
                continue;
            }

            // A small cluster gives the same tree a chance to carry several fruits.
            int clusterSize = 1 + random.nextInt(3);
            for (int attempt = 0; attempt < clusterSize && placed < 12; attempt++) {
                int dx = random.nextInt(5) - 2;
                int dz = random.nextInt(5) - 2;
                BlockPos support = leaf.offset(dx, 0, dz);
                if (support.getX() < chunkPos.getMinBlockX() || support.getX() > chunkPos.getMaxBlockX()
                        || support.getZ() < chunkPos.getMinBlockZ() || support.getZ() > chunkPos.getMaxBlockZ()) {
                    continue;
                }
                if (!chunk.getBlockState(support).is(BlockTags.LEAVES)) {
                    continue;
                }
                BlockPos fruitPos = support.below();
                if (!chunk.getBlockState(fruitPos).isAir()) {
                    continue;
                }

                AgeFruitRegistry.Fruit fruit = pickFruit(random);
                int age = rollAge(random);
                BlockState fruitState = fruit.block().get().defaultBlockState()
                        .setValue(AgeFruitBlock.AGE, age);
                if (fruitState.canSurvive(level, fruitPos)) {
                    level.setBlock(fruitPos, fruitState, net.minecraft.world.level.block.Block.UPDATE_ALL);
                    placed++;
                }
            }
        }
    }

    private static BlockPos findLeaf(LevelChunk chunk, int x, int surfaceY, int z) {
        int minY = chunk.getMinBuildHeight();
        for (int offset = 0; offset <= 12 && surfaceY - offset >= minY; offset++) {
            BlockPos candidate = new BlockPos(x, surfaceY - offset, z);
            if (chunk.getBlockState(candidate).is(BlockTags.LEAVES)) {
                return candidate;
            }
        }
        return null;
    }

    private static AgeFruitRegistry.Fruit pickFruit(RandomSource random) {
        List<AgeFruitRegistry.Fruit> fruits = AgeFruitRegistry.ALL;
        return fruits.get(random.nextInt(fruits.size()));
    }

    private static int rollAge(RandomSource random) {
        float rarityRoll = random.nextFloat();
        if (rarityRoll < 0.01F) {
            return 1000 + random.nextInt(501);
        }
        if (rarityRoll < 0.20F) {
            return 351 + random.nextInt(649);
        }
        return 1 + random.nextInt(350);
    }

    private record PendingChunk(ServerLevel level, int chunkX, int chunkZ) {
    }
}
