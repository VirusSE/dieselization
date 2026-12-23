package mods.dieselization;

import mods.dieselization.api.core.DieselizationConstants;
import mods.dieselization.block.DieselizationBlocks;
import mods.dieselization.data.maps.DieselizationDataMaps;
import net.minecraft.client.renderer.BiomeColors;
import mods.dieselization.capability.DieselizationCapabilities;
import mods.dieselization.screen.tender.SteamTenderScreen;
import mods.dieselization.client.renderer.entity.cart.SteamTenderRenderer;
import mods.railcraft.world.item.LocomotiveItem;
import net.minecraft.util.FastColor;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import mods.dieselization.client.model.DieselizationLayerDefinition;
import mods.dieselization.client.renderer.entity.cart.DieselLocomotiveRenderer;
import mods.dieselization.client.renderer.entity.cart.DieselShunterLocomotiveRenderer;
import mods.dieselization.item.DieselizationCreativeModeTabs;
import mods.dieselization.item.DieselizationItems;
import mods.dieselization.screen.DieselizationMenuTypes;
import mods.dieselization.screen.locomotive.DieselLocomotiveScreen;
import mods.dieselization.world.entity.DieselizationEntities;
import mods.railcraft.client.gui.screen.inventory.LocomotiveScreen;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(DieselizationConstants.MODID)
public class Dieselization {

    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public Dieselization(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(DieselizationCapabilities::register);

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (ExampleMod) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);

        DieselizationCreativeModeTabs.register(modEventBus);

        DieselizationItems.register(modEventBus);
        DieselizationBlocks.register(modEventBus);
        DieselizationDataMaps.register(modEventBus);
        //DieselizationBlocks.register(modEventBus);

        //DieselizationDataComponents.register(modEventBus);
        //DieselizationSounds.register(modEventBus);

        //DieselizationEffects.register(modEventBus);
        //DieselizationPotions.register(modEventBus);
        //DieselizationEnchantmentEffects(modEventBus);

        DieselizationEntities.register(modEventBus);
        //DieselizationBlockEntities.reigster(modEventBus);
        //DieselizationParticles.register(modEventBus);
        DieselizationMenuTypes.register(modEventBus);

        //DieselizationRecipes.reigster(modEventBus);

        // register the item to a creative tab
        modEventBus.addListener(this::addCreative);
        // register ModConfigSpec os that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, DieselizationConfig.COMMON_SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, DieselizationConfig.CLIENT_SPEC);
        modContainer.registerConfig(ModConfig.Type.SERVER, DieselizationConfig.SERVER_SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {}

    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(DieselizationItems.FUEL_FILTER);
            event.accept(DieselizationItems.DIESEL_LOCOMOTIVE);
            event.accept(DieselizationItems.DIESEL_SHUNTER_LOCOMOTIVE);
            event.accept(DieselizationItems.STEAM_TENDER);
            event.accept(DieselizationItems.LOCOMOTIVE_WRENCH);
        }
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        // Do something when the server starts
        LOGGER.info("HELLO from server starting");
    }

    @EventBusSubscriber(modid = DieselizationConstants.MODID, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            //DieselizationItemProperties.addCustomItemProperties();

            EntityRenderers.register(DieselizationEntities.DIESEL_LOCOMOTIVE.get(), DieselLocomotiveRenderer::new);
            EntityRenderers.register(DieselizationEntities.DIESEL_SHUNTER_LOCOMOTIVE.get(), DieselShunterLocomotiveRenderer::new);
        }

        @SubscribeEvent
        public static void registerLayer(EntityRenderersEvent.RegisterLayerDefinitions event) {
            DieselizationLayerDefinition.createRoots(event::registerLayerDefinition);
        }

        @SubscribeEvent
        public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
            //event.registerSpriteSet(DieselizationParticles.DIESEL_SMOKE_PARTICLE.get(), DieselSmokeParticle.Provider::new);
        }

        @SubscribeEvent
        public static void registerBlockEntityRenderer(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(DieselizationEntities.STEAM_TENDER.get(), SteamTenderRenderer::new);
        }

        @SubscribeEvent
        public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
            // Same biome water tint as the vanilla water cauldron.
            event.register((state, level, pos, tintIndex) ->
                            level != null && pos != null ? BiomeColors.getAverageWaterColor(level, pos) : -1,
                    DieselizationBlocks.BOILING_CAULDRON.get());
        }

        @SubscribeEvent
        public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
            // Same mapping as Railcraft locomotives: layer0 = primary color, layer1 = secondary color.
            event.register((stack, tintIndex) -> {
                var colors = LocomotiveItem.getColor(stack);
                return switch (tintIndex) {
                    case 0 -> FastColor.ARGB32.opaque(colors.primary().getMapColor().col);
                    case 1 -> FastColor.ARGB32.opaque(colors.secondary().getMapColor().col);
                    default -> -1;
                };
            }, DieselizationItems.DIESEL_LOCOMOTIVE.get(), DieselizationItems.DIESEL_SHUNTER_LOCOMOTIVE.get(),
                    DieselizationItems.STEAM_TENDER.get());
        }

        @SubscribeEvent
        public static void registerScreens(RegisterMenuScreensEvent event) {
            event.register(DieselizationMenuTypes.DIESEL_LOCOMOTIVE.get(), DieselLocomotiveScreen::new);
            event.register(DieselizationMenuTypes.STEAM_TENDER.get(), SteamTenderScreen::new);
        }
    }
}
