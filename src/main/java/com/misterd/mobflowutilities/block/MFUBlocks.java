package com.misterd.mobflowutilities.block;

import com.misterd.mobflowutilities.MobFlowUtilities;
import com.misterd.mobflowutilities.block.custom.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;

public class MFUBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MobFlowUtilities.MODID);

    public static final DeferredBlock<Block> FAST_FLOW_PAD = registerBlock("flow_pad_fast",
            id -> new FastFlowPadBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, id))
                    .strength(3F, 6F)
                    .requiresCorrectToolForDrops()
                    .sound(BlockSoundSets.DEEPSLATE)));

    public static final DeferredBlock<Block> FASTER_FLOW_PAD = registerBlock("flow_pad_faster",
            id -> new FasterFlowPadBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, id))
                    .strength(3F, 6F)
                    .requiresCorrectToolForDrops()
                    .sound(BlockSoundSets.DEEPSLATE)));

    public static final DeferredBlock<Block> FASTEST_FLOW_PAD = registerBlock("flow_pad_fastest",
            id -> new FastestFlowPadBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, id))
                    .strength(3F, 6F)
                    .requiresCorrectToolForDrops()
                    .sound(BlockSoundSets.DEEPSLATE)));

    public static final DeferredBlock<Block> DAMAGE_PAD = registerBlock("damage_pad",
            id -> new DamagePadBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, id))
                    .strength(3F, 6F)
                    .requiresCorrectToolForDrops()
                    .sound(BlockSoundSets.DEEPSLATE)));

    public static final DeferredBlock<Block> DARK_DIRT = registerBlock("dark_dirt",
            id -> new DarkDirtBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, id))
                    .strength(1.5F, 6F)
                    .requiresCorrectToolForDrops()
                    .sound(BlockSoundSets.GRASS)));

    public static final DeferredBlock<Block> GLIMMER_GRASS = registerBlock("glimmer_grass",
            id -> new GlimmerGrassBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, id))
                    .strength(1.5F, 6F)
                    .requiresCorrectToolForDrops()
                    .sound(BlockSoundSets.GRASS)));

    public static final DeferredBlock<Block> DARK_GLASS = registerBlock("dark_glass",
            id -> new DarkGlassBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, id))
                    .strength(2.0F, 5000000.0F)
                    .requiresCorrectToolForDrops()
                    .sound(BlockSoundSets.GLASS)
                    .noOcclusion()));

    public static final DeferredBlock<Block> GLIMMER_LAMP = registerBlock("glimmer_lamp",
            id -> new GlimmerLampBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, id))
                    .strength(2.0F, 3.0F)
                    .requiresCorrectToolForDrops()
                    .sound(BlockSoundSets.GLASS)
                    .lightLevel(state -> state.getValue(GlimmerLampBlock.LIT) ? 15 : 0)));

    public static final DeferredBlock<Block> COLLECTOR = registerBlock("collector",
            id -> new CollectorBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, id))
                    .strength(3F, 6F)
                    .requiresCorrectToolForDrops()
                    .sound(BlockSoundSets.STONE)
                    .noLootTable()
                    .noOcclusion()));

    public static final DeferredBlock<Block> CONTROLLER = registerBlock("controller",
            id -> new ControllerBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, id))
                    .strength(3F, 6F)
                    .requiresCorrectToolForDrops()
                    .sound(BlockSoundSets.STONE)
                    .noOcclusion()));

    public static final DeferredBlock<Block> FAN = registerBlock("fan",
            id -> new FanBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, id))
                    .strength(3F, 6F)
                    .requiresCorrectToolForDrops()
                    .sound(BlockSoundSets.STONE)
                    .noOcclusion()));

    public static final DeferredBlock<Block> GENESIS_CHAMBER = registerBlock("genesis_chamber",
            id -> new GenesisChamberBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, id))
                    .strength(2.0F)
                    .requiresCorrectToolForDrops()
                    .sound(BlockSoundSets.STONE)
                    .noOcclusion()));

    public static final DeferredBlock<Block> GIGATANK = registerBlock("gigatank",
            id -> new GigaTankBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, id))
                    .strength(2.0F)
                    .requiresCorrectToolForDrops()
                    .sound(BlockSoundSets.STONE)
                    .noLootTable()
                    .noOcclusion()));

    public static final DeferredBlock<Block> GENESIS_INFUSER = registerBlock("genesis_infuser",
            id -> new GenesisInfuserBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, id))
                    .strength(2.0F)
                    .requiresCorrectToolForDrops()
                    .sound(BlockSoundSets.STONE)
                    .noOcclusion()));

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Function<Identifier, T> factory) {
        DeferredBlock<T> toReturn = BLOCKS.register(name, factory);
        return toReturn;
    }

    public static void register (IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}