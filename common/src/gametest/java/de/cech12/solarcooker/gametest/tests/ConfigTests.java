package de.cech12.solarcooker.gametest.tests;

import de.cech12.solarcooker.gametest.SolarCookerGameTests;
import de.cech12.solarcooker.gametest.Config;
import de.cech12.solarcooker.gametest.GameTestPlatform;
import de.cech12.solarcooker.gametest.KnownIssues;
import de.cech12.solarcooker.gametest.Platforms;
import de.cech12.solarcooker.gametest.Resources;
import de.cech12.solarcooker.gametest.TestUtils;
import de.cech12.solarcooker.platform.Services;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.DoubleSupplier;

/**
 * Config definition and config service. What the options do is tested in the test class of the feature.
 */
public final class ConfigTests {

    /** Documented defaults (wiki, config descriptions). */
    private static final Map<String, Object> DEFAULTS = Map.of(
            "COOK_TIME_FACTOR", 4.0, "MAX_REFLECTOR_TIME_FACTOR", 0.5, "RECIPE_BLOCKED_LIST", "", "VANILLA_RECIPES_ENABLED", true,
            "VANILLA_RECIPE_TYPE", "smelting");

    /** Documented ranges of the number options with the method of the config service that reads them. */
    private record Range(double min, double max, DoubleSupplier getter) {}

    private static final Map<String, Range> RANGES = Map.of(
            "COOK_TIME_FACTOR", new Range(0, 100, Services.CONFIG::getCookTimeFactor),
            "MAX_REFLECTOR_TIME_FACTOR", new Range(0, 1, Services.CONFIG::getMaxReflectorTimeFactor));

    private ConfigTests() {}

    public static void register(SolarCookerGameTests.TestCollector tests) {
        tests.add("config/default_values", ConfigTests::defaultValues);
        tests.add("config/default_values_while_not_loaded", ConfigTests::defaultValuesWhileNotLoaded);
        tests.add("config/recipe_type_while_not_loaded", ConfigTests::recipeTypeWhileNotLoaded);
        tests.add("config/values_are_limited", ConfigTests::valuesAreLimited);
        tests.add("config/tooltips_show_defaults_and_ranges", ConfigTests::tooltipsShowDefaultsAndRanges);
    }

    /** Values that the config service of the mod returns right now, keyed like the config options. */
    private static Map<String, Object> serviceValues() {
        Map<String, Object> values = new LinkedHashMap<>();
        RANGES.forEach((option, range) -> values.put(option, range.getter().getAsDouble()));
        values.put("RECIPE_BLOCKED_LIST", Services.CONFIG.getRecipeBlockedList());
        values.put("VANILLA_RECIPES_ENABLED", Services.CONFIG.areVanillaRecipesEnabled());
        return values;
    }

    /** @return defaults without the recipe type (it is no simple value in the config service) */
    private static Map<String, Object> expected() {
        Map<String, Object> values = new LinkedHashMap<>(DEFAULTS);
        values.remove("VANILLA_RECIPE_TYPE");
        return values;
    }

    /** The defaults of the config definition are the documented ones and are used by the test environment "default". */
    public static void defaultValues(GameTestHelper helper) {
        TestUtils.assertEquals(helper, GameTestPlatform.INSTANCE.defaultConfig(), DEFAULTS, "defaults of the config definition");
        TestUtils.assertEquals(helper, serviceValues(), expected(), "values of the config service");
        TestUtils.assertEquals(helper, Services.CONFIG.getRecipeType(), RecipeType.SMELTING, "recipe type of the config service");
        helper.succeed();
    }

    /** While no config is loaded (main menu, startup), the defaults are used instead of crashing (Forge, NeoForge). */
    public static void defaultValuesWhileNotLoaded(GameTestHelper helper) {
        Map<String, Object> changed = Map.of("COOK_TIME_FACTOR", 0.5, "MAX_REFLECTOR_TIME_FACTOR", 0.25, "RECIPE_BLOCKED_LIST", "stone", "VANILLA_RECIPES_ENABLED", false);
        Config.with(changed, () -> {
            GameTestPlatform.INSTANCE.whileConfigIsNotLoaded(() -> TestUtils.assertEquals(helper, serviceValues(), expected(), "values without loaded config"));
            TestUtils.assertEquals(helper, Services.CONFIG.getCookTimeFactor(), 0.5, "cook time factor after loading the config again");
        });
        helper.succeed();
    }

    /** Also the recipe type must have a default while no config is loaded. */
    public static void recipeTypeWhileNotLoaded(GameTestHelper helper) {
        KnownIssues.run(helper, "KI-12: reading the vanilla recipe type crashes while the config is not loaded", Set.of(Platforms.FORGE, Platforms.NEOFORGE), () ->
                GameTestPlatform.INSTANCE.whileConfigIsNotLoaded(() -> TestUtils.noException(helper, "reading the recipe type", () ->
                        TestUtils.assertEquals(helper, Services.CONFIG.getRecipeType(), RecipeType.SMELTING, "recipe type without loaded config"))));
    }

    private static double valueOf(String option, Object value) {
        double[] result = new double[1];
        Config.with(option, value, () -> result[0] = RANGES.get(option).getter().getAsDouble());
        return result[0];
    }

    /** Values outside the documented ranges are never used. The nearest limit is used instead. */
    public static void valuesAreLimited(GameTestHelper helper) {
        RANGES.forEach((option, range) -> {
            TestUtils.assertEquals(helper, valueOf(option, range.min()), range.min(), option + " with its minimum");
            TestUtils.assertEquals(helper, valueOf(option, range.max()), range.max(), option + " with its maximum");
            TestUtils.assertEquals(helper, valueOf(option, 0.75), 0.75, option + " with 0.75");
            TestUtils.assertEquals(helper, valueOf(option, range.min() - 0.5), range.min(), option + " below its minimum");
            TestUtils.assertEquals(helper, valueOf(option, range.max() + 0.5), range.max(), option + " above its maximum");
        });
        helper.succeed();
    }

    /** The tooltips in the config screen (Cloth Config, Fabric) show the real defaults and ranges (as percent) in every language. */
    public static void tooltipsShowDefaultsAndRanges(GameTestHelper helper) {
        RANGES.forEach((option, range) ->
                Resources.assertConfigTooltip(helper, option, (int) (range.min() * 100), (int) (range.max() * 100), (int) ((Double) DEFAULTS.get(option) * 100)));
        Resources.assertConfigTooltip(helper, "VANILLA_RECIPES_ENABLED", "true");
        Resources.assertConfigTooltip(helper, "VANILLA_RECIPE_TYPE", "smelting", "smoking", "blasting", "campfire_cooking");
        Resources.assertConfigTooltip(helper, "RECIPE_BLOCKED_LIST");
        helper.succeed();
    }

}
