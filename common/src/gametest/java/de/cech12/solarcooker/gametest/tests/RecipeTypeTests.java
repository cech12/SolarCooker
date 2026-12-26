package de.cech12.solarcooker.gametest.tests;

import com.mojang.serialization.JsonOps;
import de.cech12.solarcooker.Constants;
import de.cech12.solarcooker.crafting.SolarCookingRecipe;
import de.cech12.solarcooker.gametest.Config;
import de.cech12.solarcooker.gametest.GameTestPlatform;
import de.cech12.solarcooker.gametest.Platforms;
import de.cech12.solarcooker.gametest.SolarCookerGameTests;
import de.cech12.solarcooker.gametest.TestUtils;
import io.netty.buffer.Unpooled;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.display.FurnaceRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;

import java.util.List;

/**
 * The recipe type solarcooker:solarcooking and the conversion of vanilla recipes for recipe viewers.
 */
public final class RecipeTypeTests {

    private RecipeTypeTests() {}

    public static void register(SolarCookerGameTests.TestCollector tests) {
        tests.add("recipe_type/vanilla_recipes_are_converted", RecipeTypeTests::vanillaRecipesAreConverted);
        tests.add("recipe_type/serializer", RecipeTypeTests::serializer);
        tests.add("recipe_type/shown_cooking_time", RecipeTypeTests::shownCookingTime);
        tests.add("recipe_type/recipes_are_sent_to_clients", RecipeTypeTests::recipesAreSentToClients);
    }

    private static SolarCookingRecipe recipe(GameTestHelper helper, String name) {
        return (SolarCookingRecipe) helper.getLevel().recipeAccess().byKey(ResourceKey.create(Registries.RECIPE, Constants.id(name))).orElseThrow().value();
    }

    /** Recipe viewers show the vanilla recipes as recipes of the solar cooker with the configured cooking time. */
    public static void vanillaRecipesAreConverted(GameTestHelper helper) {
        int converted = 0;
        for (var holder : helper.getLevel().recipeAccess().getRecipes()) {
            if (!(holder.value() instanceof AbstractCookingRecipe recipe) || recipe instanceof SolarCookingRecipe) {
                continue;
            }
            SolarCookingRecipe solar = SolarCookingRecipe.convert(recipe);
            SingleRecipeInput input = new SingleRecipeInput(new ItemStack(recipe.input().items().findFirst().orElseThrow()));
            helper.assertTrue(solar.matches(input, helper.getLevel()) && ItemStack.matches(solar.assemble(input), recipe.assemble(input)), "wrong result of " + holder.id());
            // the recipes of smokers and blast furnaces contain the time of a furnace, these blocks need half of it
            int factor = recipe.getType() == RecipeType.SMOKING || recipe.getType() == RecipeType.BLASTING ? 2 : 4;
            TestUtils.assertEquals(helper, solar.cookingTime(), recipe.cookingTime() * factor, "cooking time of " + holder.id());
            TestUtils.assertEquals(helper, solar.experience(), recipe.experience(), "experience of " + holder.id());
            TestUtils.assertEquals(helper, solar.category(), recipe.category(), "category of " + holder.id());
            TestUtils.assertEquals(helper, solar.group(), recipe.group(), "group of " + holder.id());
            converted++;
        }
        helper.assertTrue(converted > 100, "test setup broken: only " + converted + " vanilla recipes");
        AbstractCookingRecipe first = helper.getLevel().recipeAccess().getRecipes().stream().filter(holder -> holder.value().getType() == RecipeType.SMELTING).map(holder -> (AbstractCookingRecipe) holder.value()).findFirst().orElseThrow();
        Config.with("COOK_TIME_FACTOR", 0.5, () -> TestUtils.assertEquals(helper, SolarCookingRecipe.convert(first).cookingTime(), first.cookingTime() / 2, "cooking time with factor 0.5"));
        helper.succeed();
    }

    /** Ids, and the recipe can be written and read as json (data packs) and as network data. */
    public static void serializer(GameTestHelper helper) {
        SolarCookingRecipe recipe = recipe(helper, "shining_diamond_block");
        TestUtils.assertEquals(helper, BuiltInRegistries.RECIPE_SERIALIZER.getKey(recipe.getSerializer()), Constants.id("solarcooking"), "id of the serializer");
        TestUtils.assertEquals(helper, BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType()), Constants.id("solarcooking"), "id of the recipe type");
        helper.assertTrue(recipe.isSpecial(), "the recipe is not special (it must not be shown in the vanilla recipe book)");
        TestUtils.assertEquals(helper, recipe.recipeBookCategory(), RecipeBookCategories.FURNACE_MISC, "recipe book category");
        var registries = helper.getLevel().registryAccess();
        var ops = RegistryOps.create(JsonOps.INSTANCE, registries);
        var json = Recipe.DIRECT_CODEC.encodeStart(ops, recipe).getOrThrow();
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), registries);
        Recipe.STREAM_CODEC.encode(buffer, recipe);
        for (Recipe<?> copy : List.of(Recipe.DIRECT_CODEC.parse(ops, json).getOrThrow(), Recipe.STREAM_CODEC.decode(buffer))) {
            TestUtils.assertEquals(helper, copy.getClass(), SolarCookingRecipe.class, "class of the loaded recipe");
            TestUtils.assertEquals(helper, Recipe.DIRECT_CODEC.encodeStart(ops, copy).getOrThrow(), json, "json of the loaded recipe");
        }
        helper.succeed();
    }

    /** The recipe display shows the time that the cooker really needs (special recipes do not use the cook time factor). */
    public static void shownCookingTime(GameTestHelper helper) {
        SolarCookingRecipe recipe = recipe(helper, "shining_diamond_block");
        TestUtils.assertEquals(helper, recipe.display().size(), 1, "number of displays");
        FurnaceRecipeDisplay display = (FurnaceRecipeDisplay) recipe.display().getFirst();
        TestUtils.assertEquals(helper, display.craftingStation(), new SlotDisplay.ItemSlotDisplay(Constants.SOLAR_COOKER_ITEM.get()), "shown crafting station");
        TestUtils.assertEquals(helper, display.fuel(), SlotDisplay.Empty.INSTANCE, "shown fuel");
        TestUtils.assertEquals(helper, display.experience(), 0.3F, "shown experience");
        TestUtils.assertEquals(helper, display.duration(), 3000, "shown cooking time of the shining block");
        helper.succeed();
    }

    /** Regression test for issue #51: JEI showed no recipes on dedicated servers, because the clients did not get them. */
    public static void recipesAreSentToClients(GameTestHelper helper) {
        if (Platforms.FORGE.equals(Platforms.current())) {
            helper.succeed(); // no JEI integration
            return;
        }
        var server = helper.getLevel().getServer();
        for (RecipeType<?> type : List.<RecipeType<?>>of(Constants.SOLAR_COOKING_RECIPE_TYPE.get(), RecipeType.BLASTING, RecipeType.CAMPFIRE_COOKING, RecipeType.SMELTING, RecipeType.SMOKING)) {
            var recipe = helper.getLevel().recipeAccess().getRecipes().stream().filter(holder -> holder.value().getType() == type).findFirst();
            helper.assertTrue(recipe.isPresent(), "test setup broken: no recipe of the type " + type);
            helper.assertTrue(GameTestPlatform.INSTANCE.isSentToClients(server, recipe.get().value()), "the recipe " + recipe.get().id() + " is not sent to the clients");
        }
        helper.succeed();
    }

}
