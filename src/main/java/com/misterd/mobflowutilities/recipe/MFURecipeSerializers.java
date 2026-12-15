package com.misterd.mobflowutilities.recipe;

import com.misterd.mobflowutilities.MobFlowUtilities;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class MFURecipeSerializers {

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, MobFlowUtilities.MODID);

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, MobFlowUtilities.MODID);

    public static final DeferredRegister<IngredientType<?>> INGREDIENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.INGREDIENT_TYPES, MobFlowUtilities.MODID);

    public static final Supplier<RecipeSerializer<GeneticRecipe>> GENETIC_RECIPE =
            RECIPE_SERIALIZERS.register("genetic_recipe",
                    () -> new RecipeSerializer<>(GeneticRecipe.CODEC, GeneticRecipe.STREAM_CODEC));

    public static final Supplier<RecipeType<GeneticRecipe>> GENETIC_RECIPE_TYPE =
            RECIPE_TYPES.register("genetic_recipe", () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return MobFlowUtilities.MODID + ":genetic_recipe";
                }
            });

    public static final Supplier<IngredientType<FluidTagBucketIngredient>> FLUID_TAG_BUCKET =
            INGREDIENT_TYPES.register("fluid_tag_bucket",
                    () -> new IngredientType<>(FluidTagBucketIngredient.CODEC));

    public static void register(IEventBus eventBus) {
        RECIPE_SERIALIZERS.register(eventBus);
        RECIPE_TYPES.register(eventBus);
        INGREDIENT_TYPES.register(eventBus);
    }
}