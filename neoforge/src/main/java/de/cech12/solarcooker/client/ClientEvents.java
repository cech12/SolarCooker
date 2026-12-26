package de.cech12.solarcooker.client;

import de.cech12.solarcooker.Constants;
import net.minecraft.client.core.registries.ClientRegistries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void onRegister(RegisterEvent event) {
        event.register(ClientRegistries.MENU_SCREEN, Constants.id(Constants.SOLAR_COOKER_MENU_NAME), () -> SolarCookerScreen.CONSTRUCTOR);
        event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, Constants.id(Constants.SOLAR_COOKER_NAME), () -> SolarCookerBlockEntityRenderer.PROVIDER);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SolarCookerBlockEntityRenderer.MODEL_LAYER_LOCATION, SolarCookerModel::createBodyLayer);
    }

}
