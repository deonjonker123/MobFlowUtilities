package com.misterd.mobflowutilities;

import com.misterd.mobflowutilities.block.MFUBlocks;
import com.misterd.mobflowutilities.blockentity.MFUBlockEntities;
import com.misterd.mobflowutilities.client.MobCatcherOccupiedProperty;
import com.misterd.mobflowutilities.client.renderer.ber.FanBlockEntityRenderer;
import com.misterd.mobflowutilities.client.renderer.ber.GenesisChamberBlockEntityRenderer;
import com.misterd.mobflowutilities.client.renderer.ber.GenesisInfuserBlockEntityRenderer;
import com.misterd.mobflowutilities.client.renderer.ber.GigaTankBlockEntityRenderer;
import com.misterd.mobflowutilities.component.MFUDataComponents;
import com.misterd.mobflowutilities.config.Config;
import com.misterd.mobflowutilities.fluid.MFUFluids;
import com.misterd.mobflowutilities.gui.MFUMenuTypes;
import com.misterd.mobflowutilities.gui.custom.*;
import com.misterd.mobflowutilities.item.MFUCreativeTab;
import com.misterd.mobflowutilities.item.MFUItems;
import com.misterd.mobflowutilities.network.MFUNetwork;
import com.misterd.mobflowutilities.recipe.MFURecipeSerializers;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSources;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(MobFlowUtilities.MODID)
public class MobFlowUtilities {
    public static final String MODID = "mobflowutilities";

    public MobFlowUtilities(IEventBus modEventBus, ModContainer modContainer) {

        modEventBus.addListener(this::commonSetup);

        NeoForge.EVENT_BUS.register(this);

        MFUItems.register(modEventBus);
        MFUBlocks.register(modEventBus);
        MFUCreativeTab.register(modEventBus);
        MFURecipeSerializers.register(modEventBus);
        MFUBlockEntities.register(modEventBus);
        MFUMenuTypes.register(modEventBus);
        MFUNetwork.register(modEventBus);
        MFUDataComponents.register(modEventBus);
        MFUFluids.register(modEventBus);
        Config.register(modContainer);
    }

    private void commonSetup(FMLCommonSetupEvent event) {

    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {

    }

    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {

        }

        @SubscribeEvent
        public static void registerClientObjects(RegisterEvent event) {
            event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, helper -> {
                ber(helper, "genesis_chamber_be", GenesisChamberBlockEntityRenderer::new);
                ber(helper, "giga_tank_be", GigaTankBlockEntityRenderer::new);
                ber(helper, "genesis_infuser_be", GenesisInfuserBlockEntityRenderer::new);
                ber(helper, "fan_be", FanBlockEntityRenderer::new);
            });
            event.register(ClientRegistries.MENU_SCREEN, helper -> {
                screen(helper, MFUMenuTypes.COLLECTOR_MENU, CollectorScreen::new);
                screen(helper, MFUMenuTypes.CONTROLLER_MENU, ControllerScreen::new);
                screen(helper, MFUMenuTypes.GENESIS_CHAMBER_MENU, GenesisChamberScreen::new);
                screen(helper, MFUMenuTypes.FAN_MENU, FanScreen::new);
                screen(helper, MFUMenuTypes.GENESIS_INFUSER_MENU, GenesisInfuserScreen::new);
            });
            event.register(ClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE,
                    Identifier.fromNamespaceAndPath(MODID, "mob_catcher_occupied"),
                    () -> MobCatcherOccupiedProperty.MAP_CODEC);
        }

        private static <B extends BlockEntity, S extends BlockEntityRenderState> void ber(RegisterEvent.RegisterHelper<BlockEntityRendererProvider<?, ?>> helper, String name, BlockEntityRendererProvider<B, S> provider) {
            helper.register(Identifier.fromNamespaceAndPath(MODID, name), provider);
        }

        private static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void screen(RegisterEvent.RegisterHelper<MenuScreens.ScreenConstructor<?, ?>> helper, DeferredHolder<MenuType<?>, MenuType<M>> menu, MenuScreens.ScreenConstructor<M, U> constructor) {
            helper.register(menu.getId(), constructor);
        }

        @SubscribeEvent
        public static void registerStandaloneModels(ModelEvent.RegisterStandalone event) {
            event.register(FanBlockEntityRenderer.FAN_PROP, SimpleUnbakedStandaloneModel.simpleModelWrapper(FanBlockEntityRenderer.FAN_PROP_MODEL));
        }

        @SubscribeEvent
        public static void registerFluidModels(RegisterFluidModelsEvent event) {
            Material still = new Material(Identifier.fromNamespaceAndPath(MobFlowUtilities.MODID, "block/xp_still"));
            Material flowing = new Material(Identifier.fromNamespaceAndPath(MobFlowUtilities.MODID, "block/xp_flow"));
            Material overlay = new Material(Identifier.fromNamespaceAndPath(MobFlowUtilities.MODID, "block/xp_overlay"));

            FluidModel.Unbaked model = new FluidModel.Unbaked(still, flowing, overlay, FluidTintSources.constant(0xFF8ddcbb));

            event.register(MFUFluids.LIQUID_XP, model);
        }
    }
}