package de.cech12.solarcooker.client;

import de.cech12.solarcooker.Constants;
import net.minecraft.world.item.crafting.RecipeMap;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;

/**
 * Holds the recipes that were sent by the server (see {@link net.neoforged.neoforge.event.OnDatapackSyncEvent}).
 * JEI listens to the same event with the lowest priority, so they are already stored when JEI starts.
 */
@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public class ClientRecipes {

    private static RecipeMap recipes = RecipeMap.EMPTY;

    private ClientRecipes() {}

    public static RecipeMap get() {
        return recipes;
    }

    @SubscribeEvent
    public static void onRecipesReceived(RecipesReceivedEvent event) {
        recipes = event.getRecipeMap();
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        recipes = RecipeMap.EMPTY;
    }

}
