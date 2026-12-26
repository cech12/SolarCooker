package de.cech12.solarcooker.client;

import de.cech12.solarcooker.Constants;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegisterEvent;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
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
