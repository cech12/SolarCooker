package de.cech12.solarcooker.rei;

import de.cech12.solarcooker.Constants;
import de.cech12.solarcooker.crafting.SolarCookingRecipe;
import de.cech12.solarcooker.platform.Services;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.DisplaySerializerRegistry;
import me.shedaniel.rei.api.common.plugins.REICommonPlugin;
import me.shedaniel.rei.api.common.registry.display.ServerDisplayRegistry;
import me.shedaniel.rei.forge.REIPluginCommon;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;

@SuppressWarnings("unused")
@REIPluginCommon
public class SolarCookerReiCommonPlugin implements REICommonPlugin {

    //must not be part of the category, because the category is a client class that does not exist on dedicated servers
    public static final CategoryIdentifier<SolarCookingReiDisplay> SOLAR_COOKING_ID = CategoryIdentifier.of(Constants.MOD_ID, Constants.SOLAR_COOKING_NAME);

    @Override
    public void registerDisplays(ServerDisplayRegistry registry) {
        registry.beginRecipeFiller(SolarCookingRecipe.class).filterType(Constants.SOLAR_COOKING_RECIPE_TYPE.get()).fill(SolarCookingReiDisplay::new);
        if (Services.CONFIG.areVanillaRecipesEnabled()) {
            registry.beginRecipeFiller(AbstractCookingRecipe.class)
                    .filterType((RecipeType<? super AbstractCookingRecipe>) Services.CONFIG.getRecipeType())
                    .filter(recipeHolder -> Services.CONFIG.isRecipeAllowed(recipeHolder.id().identifier()))
                    .fill(SolarCookingReiDisplay::new);
        }
    }

    @Override
    public void registerDisplaySerializer(DisplaySerializerRegistry registry) {
        registry.register(Constants.id(Constants.SOLAR_COOKING_NAME), SolarCookingReiDisplay.SERIALIZER);
    }

}
