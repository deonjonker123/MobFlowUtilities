package com.misterd.mobflowutilities.datagen;

import com.misterd.mobflowutilities.MobFlowUtilities;
import com.misterd.mobflowutilities.datagen.custom.*;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

@EventBusSubscriber(modid = MobFlowUtilities.MODID)
public class DataGenerators {

    @SubscribeEvent
    public static void gatherRegistryEntries(GatherDataRegistryEntriesEvent event) {
        event.lootTable(new LootTableProvider.SubProviderEntry(MFULootTableProvider::new, LootContextParamSets.BLOCK)).recipe(MFURecipeProvider::new);
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        addProviders(event);
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Server event) {
        addProviders(event);
    }

    private static void addProviders(GatherDataEvent event) {
        event.addProvider(MFUBlockTagProvider::new);
        event.addProvider(MFUItemModelProvider::new);
        event.addProvider(MFUItemTagProvider::new);
        event.addProvider(MFUFluidTagsProvider::new);
        event.addProvider(MFUEntityTagsProvider::new);
    }
}