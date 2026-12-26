package de.cech12.solarcooker;

import de.cech12.solarcooker.client.SolarCookerBlockEntityRenderer;
import de.cech12.solarcooker.client.SolarCookerModel;
import de.cech12.solarcooker.client.SolarCookerScreen;
import de.cech12.solarcooker.compat.TOPCompat;
import de.cech12.solarcooker.init.ModBlockEntityTypes;
import de.cech12.solarcooker.init.ModBlocks;
import de.cech12.solarcooker.init.ModItems;
import de.cech12.solarcooker.init.ModMenuTypes;
import de.cech12.solarcooker.init.ModRecipeTypes;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;

@Mod(Constants.MOD_ID)
@EventBusSubscriber(modid= Constants.MOD_ID)
public class NeoForgeSolarCookerMod {

    public NeoForgeSolarCookerMod(IEventBus eventBus) {
        ModBlocks.BLOCKS.register(eventBus);
        ModBlockEntityTypes.BLOCK_ENTITY_TYPES.register(eventBus);
        ModItems.ITEMS.register(eventBus);
        ModRecipeTypes.RECIPE_TYPES.register(eventBus);
        ModRecipeTypes.RECIPE_SERIALIZERS.register(eventBus);
        ModMenuTypes.MENU_TYPES.register(eventBus);
        //Config
        CommonLoader.init();
        //The One Probe registration.
        if (ModList.get().isLoaded("theoneprobe")) {
            TOPCompat.register();
        }
    }

    @SubscribeEvent
    public static void onClientRegister(FMLClientSetupEvent event) {
        BlockEntityRenderers.register(Constants.SOLAR_COOKER_ENTITY_TYPE.get(), SolarCookerBlockEntityRenderer::new);
    }

    @SubscribeEvent
    public static void registerBlockModels(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SolarCookerBlockEntityRenderer.MODEL_LAYER_LOCATION, SolarCookerModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void onMenuScreenRegister(RegisterMenuScreensEvent event) {
        event.register(Constants.SOLAR_COOKER_MENU_TYPE.get(), SolarCookerScreen::new);
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, Constants.SOLAR_COOKER_ENTITY_TYPE.get(), WorldlyContainerWrapper::new);
    }

    @SubscribeEvent
    public static void sendRecipes(OnDatapackSyncEvent event) {
        //the clients need the recipes for JEI, Minecraft itself does not send them
        event.sendRecipes(
                Constants.SOLAR_COOKING_RECIPE_TYPE.get(),
                RecipeType.BLASTING,
                RecipeType.CAMPFIRE_COOKING,
                RecipeType.SMELTING,
                RecipeType.SMOKING
        );
    }

    @SubscribeEvent
    public static void addItemsToTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(Constants.SOLAR_COOKER_ITEM.get());
            event.accept(Constants.REFLECTOR_ITEM.get());
            event.accept(Constants.SHINING_DIAMOND_BLOCK_ITEM.get());
        }
    }
}
