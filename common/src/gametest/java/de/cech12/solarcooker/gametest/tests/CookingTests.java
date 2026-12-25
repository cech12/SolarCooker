package de.cech12.solarcooker.gametest.tests;

import de.cech12.solarcooker.Constants;
import de.cech12.solarcooker.ModTags;
import de.cech12.solarcooker.block.SolarCookerBlock;
import de.cech12.solarcooker.blockentity.SolarCookerBlockEntity;
import de.cech12.solarcooker.gametest.Config;
import de.cech12.solarcooker.gametest.Cookers;
import de.cech12.solarcooker.gametest.SolarCookerGameTests;
import de.cech12.solarcooker.gametest.TestUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;

import java.util.List;
import java.util.Map;

/**
 * Cooking: times, reflectors, recipes and the config options for them.
 */
public final class CookingTests {

    private CookingTests() {}

    public static void register(SolarCookerGameTests.TestCollector tests) {
        tests.add("cooking/default_cooking_time", CookingTests::defaultCookingTime);
        tests.add("cooking/result_slot", CookingTests::resultSlot);
        tests.add("cooking/input_without_recipe", CookingTests::inputWithoutRecipe);
        tests.add("cooking/changed_input_restarts", CookingTests::changedInputRestarts);
        tests.add("cooking/progress_is_saved", CookingTests::progressIsSaved);
        tests.add("cooking/cook_time_factor", CookingTests::cookTimeFactor);
        tests.add("cooking/cook_time_factor_zero", CookingTests::cookTimeFactorZero);
        tests.add("cooking/cook_time_factor_reduced_while_cooking", CookingTests::cookTimeFactorReducedWhileCooking);
        tests.add("cooking/reflectors", CookingTests::reflectors);
        tests.add("cooking/reflector_factor_zero", CookingTests::reflectorFactorZero);
        tests.add("cooking/reflectors_of_data_packs", CookingTests::reflectorsOfDataPacks);
        tests.add("cooking/vanilla_recipe_type", CookingTests::vanillaRecipeType);
        tests.add("cooking/time_of_fast_vanilla_recipes", CookingTests::timeOfFastVanillaRecipes);
        tests.add("cooking/vanilla_recipes_can_be_disabled", CookingTests::vanillaRecipesCanBeDisabled);
        tests.add("cooking/recipes_can_be_blocked", CookingTests::recipesCanBeBlocked);
        tests.add("cooking/invalid_blocked_recipe", CookingTests::invalidBlockedRecipe);
        tests.add("cooking/data_pack_recipes", CookingTests::dataPackRecipes);
    }

    /** By default the cooker uses the smelting recipes and needs four times as long as a furnace, for every item. */
    public static void defaultCookingTime(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.placeWith(helper, new ItemStack(Items.COBBLESTONE, 2));
        for (int item = 1; item <= 2; item++) {
            TestUtils.assertEquals(helper, Cookers.ticksUntilResult(helper, cooker, 2000), 800, "ticks for item " + item);
        }
        helper.assertTrue(cooker.getItem(Cookers.OUTPUT).is(Items.STONE) && cooker.getItem(Cookers.INPUT).isEmpty(), "result: " + cooker.getItem(Cookers.OUTPUT));
        Cookers.tick(helper, cooker);
        helper.assertFalse(Cookers.isCooking(helper, cooker), "the empty cooker is cooking");
        helper.succeed();
    }

    /** Results are stacked. Nothing is cooked if the result slot is full or contains something else. */
    public static void resultSlot(GameTestHelper helper) {
        record Case(ItemStack before, int after) {}
        for (Case c : List.of(new Case(new ItemStack(Items.BREAD, 5), 6), new Case(new ItemStack(Items.BREAD, 63), 64), new Case(new ItemStack(Items.BREAD, 64), 64), new Case(new ItemStack(Items.DIRT, 1), 1))) {
            SolarCookerBlockEntity cooker = Cookers.placeWith(helper, new ItemStack(Items.WHEAT, 1));
            cooker.setItem(Cookers.OUTPUT, c.before().copy());
            Cookers.tick(helper, cooker, 60);
            TestUtils.assertEquals(helper, cooker.getItem(Cookers.OUTPUT).getCount(), c.after(), "results with " + c.before());
            helper.assertTrue(cooker.getItem(Cookers.OUTPUT).is(c.before().getItem()), "the result slot was replaced by " + cooker.getItem(Cookers.OUTPUT));
            TestUtils.assertEquals(helper, cooker.getItem(Cookers.INPUT).getCount(), c.after() > c.before().getCount() ? 0 : 1, "remaining input with " + c.before());
            TestUtils.assertEquals(helper, cooker.getCookTime(), 0, "progress with " + c.before());
        }
        helper.succeed();
    }

    public static void inputWithoutRecipe(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.placeWith(helper, new ItemStack(Items.STICK));
        TestUtils.assertEquals(helper, Cookers.ticksUntilResult(helper, cooker, 1000), -1, "ticks until a result");
        helper.assertFalse(Cookers.isCooking(helper, cooker), "the cooker is cooking a stick");
        helper.succeed();
    }

    /** Another input restarts the progress, more of the same item does not. The block state tells clients about new items. */
    public static void changedInputRestarts(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.placeWith(helper, new ItemStack(Items.COBBLESTONE));
        Cookers.tick(helper, cooker);
        helper.assertTrue(Cookers.state(helper, cooker).getValue(SolarCookerBlock.NEW_ITEM), "the new item is not shown in the block state");
        Cookers.tick(helper, cooker, 99);
        helper.assertFalse(Cookers.state(helper, cooker).getValue(SolarCookerBlock.NEW_ITEM), "the item is still new");
        cooker.setItem(Cookers.INPUT, new ItemStack(Items.COBBLESTONE, 10));
        TestUtils.assertEquals(helper, cooker.getCookTime(), 100, "progress after adding more items");
        cooker.setItem(Cookers.INPUT, new ItemStack(Items.WHEAT));
        TestUtils.assertEquals(helper, cooker.getCookTime(), 0, "progress after changing the item");
        TestUtils.assertEquals(helper, cooker.getCookTimeTotal(), 40, "cooking time of the new item");
        Cookers.tick(helper, cooker);
        helper.assertTrue(Cookers.state(helper, cooker).getValue(SolarCookerBlock.NEW_ITEM), "the changed item is not shown in the block state");
        helper.succeed();
    }

    private static SolarCookerBlockEntity saveAndLoad(GameTestHelper helper, SolarCookerBlockEntity cooker) {
        var saved = cooker.saveWithoutMetadata(helper.getLevel().registryAccess());
        SolarCookerBlockEntity loaded = Cookers.placeBelowShiningBlock(helper, TestUtils.CENTER);
        loaded.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), saved));
        TestUtils.assertEquals(helper, loaded.saveWithoutMetadata(helper.getLevel().registryAccess()), saved, "loaded data");
        return loaded;
    }

    /** Leaving the world while cooking: items and progress are kept. */
    public static void progressIsSaved(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.placeWith(helper, new ItemStack(Items.COBBLESTONE, 2));
        cooker.setItem(Cookers.REFLECTOR_LEFT, Cookers.reflector());
        Cookers.tick(helper, cooker, 300);
        SolarCookerBlockEntity loaded = saveAndLoad(helper, cooker);
        TestUtils.assertEquals(helper, Cookers.ticksUntilResult(helper, loaded, 1000), 300, "remaining ticks after loading");
        helper.assertTrue(loaded.hasLeftReflector(), "the reflector is lost");
        // the client gets the same data
        TestUtils.assertEquals(helper, loaded.getUpdateTag(helper.getLevel().registryAccess()), loaded.saveWithoutMetadata(helper.getLevel().registryAccess()), "data for the client");
        helper.assertTrue(loaded.getUpdatePacket() != null, "no update packet");
        helper.succeed();
    }

    /** The factor changes the cooking time in relation to a furnace. */
    public static void cookTimeFactor(GameTestHelper helper) {
        for (double factor : new double[]{0.5, 1, 2, 10}) {
            Config.with("COOK_TIME_FACTOR", factor, () ->
                    TestUtils.assertEquals(helper, Cookers.cookingTicks(helper, Items.COBBLESTONE), (int) (200 * factor), "cooking ticks with factor " + factor));
        }
        helper.succeed();
    }

    public static void cookTimeFactorZero(GameTestHelper helper) {
        Config.with("COOK_TIME_FACTOR", 0, () -> helper.assertTrue(Cookers.cookingTicks(helper, Items.COBBLESTONE) > 0, "nothing was cooked"));
        helper.succeed();
    }

    public static void cookTimeFactorReducedWhileCooking(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.placeWith(helper, new ItemStack(Items.COBBLESTONE, 3));
        TestUtils.assertEquals(helper, Cookers.ticksUntilResult(helper, cooker, 700), -1, "ticks until the result with the default config");
        Config.with("COOK_TIME_FACTOR", 1, () -> {
            TestUtils.assertEquals(helper, Cookers.ticksUntilResult(helper, cooker, 2000), 100, "remaining ticks of the current item");
            TestUtils.assertEquals(helper, Cookers.ticksUntilResult(helper, cooker, 2000), 200, "ticks of the next item with the new config");
        });
        helper.succeed();
    }

    private static int ticksWithReflectors(GameTestHelper helper, Item input, int reflectors) {
        SolarCookerBlockEntity cooker = Cookers.placeBelowShiningBlock(helper, TestUtils.CENTER);
        for (int slot = 0; slot < reflectors; slot++) {
            cooker.setItem(slot == 0 ? Cookers.REFLECTOR_RIGHT : Cookers.REFLECTOR_LEFT, Cookers.reflector());
        }
        cooker.setItem(Cookers.INPUT, new ItemStack(input));
        int ticks = Cookers.ticksUntilResult(helper, cooker, 5000);
        BlockState state = Cookers.state(helper, cooker);
        TestUtils.assertEquals(helper, cooker.hasRightReflector(), reflectors > 0, "right reflector");
        TestUtils.assertEquals(helper, cooker.hasLeftReflector(), reflectors > 1, "left reflector");
        TestUtils.assertEquals(helper, state.getValue(SolarCookerBlock.RIGHT_REFLECTOR), reflectors > 0, "right reflector in the block state");
        TestUtils.assertEquals(helper, state.getValue(SolarCookerBlock.LEFT_REFLECTOR), reflectors > 1, "left reflector in the block state");
        return ticks;
    }

    /** Two reflectors halve the time (configurable), one has half of the effect. They also work for special recipes. */
    public static void reflectors(GameTestHelper helper) {
        Map<Double, int[]> expected = Map.of(0.5, new int[]{800, 600, 400}, 1.0, new int[]{800, 800, 800}, 0.25, new int[]{800, 500, 200});
        expected.forEach((factor, ticks) -> Config.with("MAX_REFLECTOR_TIME_FACTOR", factor, () -> {
            for (int reflectors = 0; reflectors <= 2; reflectors++) {
                TestUtils.assertEquals(helper, ticksWithReflectors(helper, Items.COBBLESTONE, reflectors), ticks[reflectors], "ticks with " + reflectors + " reflectors and factor " + factor);
            }
        }));
        TestUtils.assertEquals(helper, ticksWithReflectors(helper, Items.WHEAT, 2), 20, "ticks of a special recipe with 2 reflectors");
        helper.succeed();
    }

    public static void reflectorFactorZero(GameTestHelper helper) {
        Config.with("MAX_REFLECTOR_TIME_FACTOR", 0, () -> helper.assertTrue(ticksWithReflectors(helper, Items.COBBLESTONE, 2) > 0, "nothing was cooked"));
        helper.succeed();
    }

    /** Data packs can add other reflectors with the tag solarcooker:solar_cooker_reflector. */
    public static void reflectorsOfDataPacks(GameTestHelper helper) {
        TestUtils.withTag(BuiltInRegistries.ITEM, ModTags.Items.SOLAR_COOKER_REFLECTOR, Items.GOLD_INGOT, () -> {
            SolarCookerBlockEntity cooker = Cookers.placeBelowShiningBlock(helper, TestUtils.CENTER);
            cooker.setItem(Cookers.REFLECTOR_LEFT, new ItemStack(Items.GOLD_INGOT));
            cooker.setItem(Cookers.INPUT, new ItemStack(Items.COBBLESTONE));
            TestUtils.assertEquals(helper, cooker.getCookTimeTotal(), 600, "cooking time with one reflector of a data pack");
        });
        helper.succeed();
    }

    /** The option chooses the vanilla recipes. An unknown type is handled like the default. */
    public static void vanillaRecipeType(GameTestHelper helper) {
        // input items with the recipe types that know them
        Map<Item, List<String>> inputs = Map.of(
                Items.COBBLESTONE, List.of("smelting", "unknown", ""),
                Items.RAW_IRON, List.of("smelting", "blasting", "unknown", ""),
                Items.COD, List.of("smelting", "smoking", "campfire_cooking", "unknown", ""));
        for (String type : List.of("smelting", "smoking", "blasting", "campfire_cooking", "unknown", "")) {
            Config.with("VANILLA_RECIPE_TYPE", type, () -> inputs.forEach((input, types) ->
                    TestUtils.assertEquals(helper, Cookers.cookingTicks(helper, input) > 0, types.contains(type), "'" + type + "' cooks " + input)));
        }
        Config.with("VANILLA_RECIPE_TYPE", "campfire_cooking", () ->
                TestUtils.assertEquals(helper, Cookers.cookingTicks(helper, Items.COD), 2400, "cooking ticks with campfire recipes"));
        helper.succeed();
    }

    /** The factor is documented as relation to the corresponding vanilla furnace. Smoker and blast furnace need 100 ticks. */
    public static void timeOfFastVanillaRecipes(GameTestHelper helper) {
        Map.of("smoking", Items.COD, "blasting", Items.RAW_IRON).forEach((type, input) ->
                Config.with("VANILLA_RECIPE_TYPE", type, () ->
                        TestUtils.assertEquals(helper, Cookers.cookingTicks(helper, input), 400, "cooking ticks with " + type + " recipes")));
        helper.succeed();
    }

    public static void vanillaRecipesCanBeDisabled(GameTestHelper helper) {
        Config.with("VANILLA_RECIPES_ENABLED", false, () -> {
            TestUtils.assertEquals(helper, Cookers.cookingTicks(helper, Items.COBBLESTONE), -1, "ticks with a vanilla recipe");
            TestUtils.assertEquals(helper, Cookers.cookingTicks(helper, Items.WHEAT), 40, "ticks with a special recipe");
        });
        helper.succeed();
    }

    /** Single vanilla recipes can be blocked by their id. */
    public static void recipesCanBeBlocked(GameTestHelper helper) {
        for (String list : List.of("baked_potato", "minecraft:baked_potato", " baked_potato ", "stone,baked_potato", "stone , minecraft:baked_potato , othermod:other_baked_food")) {
            Config.with("RECIPE_BLOCKED_LIST", list, () -> {
                TestUtils.assertEquals(helper, Cookers.cookingTicks(helper, Items.POTATO), -1, "ticks with the blocked list '" + list + "'");
                helper.assertTrue(Cookers.cookingTicks(helper, Items.COD) > 0, "another recipe is blocked by '" + list + "'");
            });
        }
        Config.with("RECIPE_BLOCKED_LIST", "othermod:baked_potato,solarcooker:gametest/fast", () -> {
            helper.assertTrue(Cookers.cookingTicks(helper, Items.POTATO) > 0, "the vanilla recipe is blocked by a recipe of another mod with the same name");
            helper.assertTrue(Cookers.cookingTicks(helper, Items.WHEAT) > 0, "the list blocks a special recipe");
        });
        helper.succeed();
    }

    /** A typo in the blocked list must not crash the game, and the other recipes of the list are still blocked. */
    public static void invalidBlockedRecipe(GameTestHelper helper) {
        int ticks = Cookers.cookingTicks(helper, Items.COBBLESTONE);
        helper.assertTrue(ticks > 0, "test setup broken: cobblestone is not cooked");
        Config.with("RECIPE_BLOCKED_LIST", "Baked Potato", () -> TestUtils.noException(helper, "cooking with an invalid id in the blocked list", () ->
                TestUtils.assertEquals(helper, Cookers.cookingTicks(helper, Items.COBBLESTONE), ticks, "ticks with an invalid id in the blocked list")));
        Config.with("RECIPE_BLOCKED_LIST", "Baked Potato,minecraft:stone", () -> TestUtils.noException(helper, "cooking with an invalid id in the blocked list", () ->
                TestUtils.assertEquals(helper, Cookers.cookingTicks(helper, Items.COBBLESTONE), -1, "ticks of a blocked recipe after an invalid id")));
        helper.succeed();
    }

    /** Recipes of the type solarcooker:solarcooking: own time without cook time factor, priority over vanilla recipes. */
    public static void dataPackRecipes(GameTestHelper helper) {
        TestUtils.assertEquals(helper, Cookers.cookingTicks(helper, Items.WHEAT), 40, "ticks of the special recipe");
        SolarCookerBlockEntity cooker = Cookers.placeWith(helper, new ItemStack(Items.CACTUS));
        TestUtils.assertEquals(helper, Cookers.ticksUntilResult(helper, cooker, 2000), 40, "ticks of a recipe that replaces a vanilla recipe");
        helper.assertTrue(cooker.getItem(Cookers.OUTPUT).is(Items.SLIME_BALL), "result: " + cooker.getItem(Cookers.OUTPUT));
        // recipe of the mod
        cooker = Cookers.placeWith(helper, new ItemStack(Items.DIAMOND_BLOCK));
        TestUtils.assertEquals(helper, Cookers.ticksUntilResult(helper, cooker, 5000), 3000, "ticks of the shining block of diamond");
        helper.assertTrue(cooker.getItem(Cookers.OUTPUT).is(Constants.SHINING_DIAMOND_BLOCK_ITEM.get()), "result: " + cooker.getItem(Cookers.OUTPUT));
        helper.succeed();
    }

}
