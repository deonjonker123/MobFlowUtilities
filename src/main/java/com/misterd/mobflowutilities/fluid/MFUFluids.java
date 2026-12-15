package com.misterd.mobflowutilities.fluid;

import com.misterd.mobflowutilities.MobFlowUtilities;
import com.misterd.mobflowutilities.fluid.custom.MFUXpFluidBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MFUFluids {

    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(Registries.FLUID, MobFlowUtilities.MODID);

    public static final DeferredRegister<Block> FLUID_BLOCKS =
            DeferredRegister.create(Registries.BLOCK, MobFlowUtilities.MODID);

    public static final DeferredRegister<Item> FLUID_ITEMS =
            DeferredRegister.create(Registries.ITEM, MobFlowUtilities.MODID);

    public static final DeferredHolder<Fluid, BaseFlowingFluid> LIQUID_XP =
            FLUIDS.register("liquid_xp", () -> new BaseFlowingFluid(Fluid.Properties.of()
                    .bucketItem(MFUFluids.LIQUID_XP_BUCKET.key())
                    .soundEvent(SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
                    .canDrown(false)
                    .canPushEntity(false)
                    .canExtinguish(false)
                    .supportsBoating(false),
                    MFUFluids.LIQUID_XP_BLOCK));

    public static final DeferredHolder<Block, MFUXpFluidBlock> LIQUID_XP_BLOCK =
            FLUID_BLOCKS.register("liquid_xp_block",
                    id -> new MFUXpFluidBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
                            .setId(ResourceKey.create(Registries.BLOCK, id))
                            .noLootTable()));

    public static final DeferredHolder<Item, BucketItem> LIQUID_XP_BUCKET =
            FLUID_ITEMS.register("liquid_xp_bucket",
                    id -> new BucketItem(LIQUID_XP.get(),
                            new Item.Properties()
                                    .setId(ResourceKey.create(Registries.ITEM, id))
                                    .craftRemainder(Items.BUCKET)
                                    .stacksTo(1)));

    public static void register(IEventBus eventBus) {
        FLUIDS.register(eventBus);
        FLUID_BLOCKS.register(eventBus);
        FLUID_ITEMS.register(eventBus);
    }
}