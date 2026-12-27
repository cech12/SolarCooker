package de.cech12.solarcooker.client;

import de.cech12.solarcooker.Constants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public class FabricSolarCookerClientMod implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        Registry.register(BuiltInClientRegistries.MENU_SCREEN, BuiltInRegistries.MENU.getKey(Constants.SOLAR_COOKER_MENU_TYPE.get()), SolarCookerScreen.CONSTRUCTOR);
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(Constants.SOLAR_COOKER_ENTITY_TYPE.get()), SolarCookerBlockEntityRenderer.PROVIDER);
        ModelLayerRegistry.registerModelLayer(SolarCookerBlockEntityRenderer.MODEL_LAYER_LOCATION, SolarCookerModel::createBodyLayer);
    }

}
