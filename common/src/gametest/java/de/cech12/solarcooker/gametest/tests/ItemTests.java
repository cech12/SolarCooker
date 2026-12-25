package de.cech12.solarcooker.gametest.tests;

import de.cech12.solarcooker.Constants;
import de.cech12.solarcooker.gametest.Resources;
import de.cech12.solarcooker.gametest.SolarCookerGameTests;
import de.cech12.solarcooker.gametest.TestUtils;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.CraftingInput;

import java.util.Arrays;
import java.util.List;

/**
 * Crafting recipes, recipe advancements, creative tab, tooltips, names and models of the three items.
 */
public final class ItemTests {

    private ItemTests() {}

    public static void register(SolarCookerGameTests.TestCollector tests) {
        tests.add("item/reflector_is_crafted", ItemTests::reflectorIsCrafted);
        tests.add("item/solar_cooker_is_crafted", ItemTests::solarCookerIsCrafted);
        tests.add("item/shining_block_can_be_converted_back", ItemTests::shiningBlockCanBeConvertedBack);
        tests.add("item/recipes_are_unlocked", ItemTests::recipesAreUnlocked);
        tests.add("item/creative_tab", ItemTests::creativeTab);
        tests.add("item/tooltips", ItemTests::tooltips);
        tests.add("item/names_are_translated", ItemTests::namesAreTranslated);
        tests.add("item/models_and_textures_exist", ItemTests::modelsAndTexturesExist);
        tests.add("item/shining_block_in_sulfur_cubes", ItemTests::shiningBlockInSulfurCubes);
    }

    private static List<Item> items() {
        return List.of(Constants.SOLAR_COOKER_ITEM.get(), Constants.REFLECTOR_ITEM.get(), Constants.SHINING_DIAMOND_BLOCK_ITEM.get());
    }

    private static ItemStack craft(GameTestHelper helper, int width, int height, Item... grid) {
        return TestUtils.craft(helper, CraftingInput.of(width, height, Arrays.stream(grid).map(ItemStack::new).toList()));
    }

    /** Glass pane (also stained), iron ingot and any wooden slab. */
    public static void reflectorIsCrafted(GameTestHelper helper) {
        for (Item pane : List.of(Items.GLASS_PANE, Items.STAINED_GLASS_PANE.red())) {
            BuiltInRegistries.ITEM.getOrThrow(ItemTags.WOODEN_SLABS).forEach(slab -> {
                ItemStack result = craft(helper, 3, 1, pane, Items.IRON_INGOT, slab.value());
                helper.assertTrue(result.is(Constants.REFLECTOR_ITEM.get()) && result.getCount() == 1, pane + " and " + slab.value() + " craft " + result);
            });
        }
        helper.assertTrue(craft(helper, 3, 1, Items.GLASS_PANE, Items.IRON_INGOT, Items.STONE_SLAB).isEmpty(), "a stone slab crafts a reflector");
        helper.succeed();
    }

    public static void solarCookerIsCrafted(GameTestHelper helper) {
        Item r = Constants.REFLECTOR_ITEM.get();
        Item i = Items.IRON_INGOT;
        ItemStack result = craft(helper, 3, 3, i, r, i, r, Items.CHEST, r, r, r, r);
        helper.assertTrue(result.is(Constants.SOLAR_COOKER_ITEM.get()) && result.getCount() == 1, "crafted " + result);
        helper.assertTrue(craft(helper, 3, 3, i, r, i, r, Items.ENDER_CHEST, r, r, r, r).isEmpty(), "an ender chest crafts a solar cooker");
        helper.succeed();
    }

    public static void shiningBlockCanBeConvertedBack(GameTestHelper helper) {
        ItemStack result = craft(helper, 1, 1, Constants.SHINING_DIAMOND_BLOCK_ITEM.get());
        helper.assertTrue(result.is(Items.DIAMOND_BLOCK) && result.getCount() == 1, "crafted " + result);
        // the diamond block itself still gives diamonds
        helper.assertTrue(craft(helper, 1, 1, Items.DIAMOND_BLOCK).is(Items.DIAMOND), "diamond blocks cannot be crafted to diamonds");
        helper.succeed();
    }

    public static void recipesAreUnlocked(GameTestHelper helper) {
        ItemStack other = new ItemStack(Items.COBBLESTONE);
        TestUtils.assertUnlockedBy(helper, Constants.id("recipes/decorations/reflector"), Constants.id("reflector"), new ItemStack(Items.CHEST), other);
        TestUtils.assertUnlockedBy(helper, Constants.id("recipes/decorations/solar_cooker"), Constants.id("solar_cooker"), new ItemStack(Items.CHEST), other);
        TestUtils.assertUnlockedBy(helper, Constants.id("recipes/building_blocks/shining_diamond_block"), Constants.id("shining_diamond_block"), new ItemStack(Items.DIAMOND_BLOCK), other);
        TestUtils.assertUnlockedBy(helper, Constants.id("recipes/building_blocks/diamond_block"), Constants.id("diamond_block"), new ItemStack(Constants.SHINING_DIAMOND_BLOCK_ITEM.get()), other);
        helper.succeed();
    }

    public static void creativeTab(GameTestHelper helper) {
        var tab = TestUtils.creativeTab(helper, "functional_blocks");
        for (Item item : items()) {
            TestUtils.assertEquals(helper, tab.stream().filter(stack -> stack.is(item)).count(), 1L, "entries of " + item);
        }
        helper.succeed();
    }

    /** Reflector and shining block explain what they are for. */
    public static void tooltips(GameTestHelper helper) {
        for (Item item : items()) {
            List<Component> lines = new ItemStack(item).getTooltipLines(Item.TooltipContext.of(helper.getLevel()), null, TooltipFlag.NORMAL);
            String key = item.getDescriptionId() + ".description";
            String expected = item == Constants.SHINING_DIAMOND_BLOCK_ITEM.get() ? "item.solarcooker.shining_diamond_block.description" : key;
            boolean found = lines.stream().anyMatch(line -> line.getContents() instanceof TranslatableContents contents && contents.getKey().equals(expected));
            TestUtils.assertEquals(helper, found, item != Constants.SOLAR_COOKER_ITEM.get(), "description in the tooltip of " + item);
        }
        helper.assertTrue(Resources.english(Component.translatable("item.solarcooker.reflector.description")).contains("Solar Cooker"), "the description of the reflector is not translated");
        helper.succeed();
    }

    public static void namesAreTranslated(GameTestHelper helper) {
        List<String> names = List.of("Solar Cooker", "Reflector", "Shining Block of Diamond");
        for (Item item : items()) {
            Resources.assertTranslated(helper, List.of(item.getDescriptionId()));
            TestUtils.assertEquals(helper, Resources.english(new ItemStack(item).getItemName()), names.get(items().indexOf(item)), "english name");
        }
        helper.succeed();
    }

    /** The item of the cooker uses the chest renderer of vanilla with an own texture. */
    public static void modelsAndTexturesExist(GameTestHelper helper) {
        for (Item item : List.of(Constants.REFLECTOR_ITEM.get(), Constants.SHINING_DIAMOND_BLOCK_ITEM.get())) {
            Resources.assertAllModels(helper, Resources.readAsset(helper, "items/" + BuiltInRegistries.ITEM.getKey(item).getPath() + ".json"));
        }
        for (String block : List.of("solar_cooker", "shining_diamond_block")) {
            Resources.assertAllModels(helper, Resources.readAsset(helper, "blockstates/" + block + ".json"));
        }
        var model = Resources.readAsset(helper, "items/solar_cooker.json").getAsJsonObject("model").getAsJsonObject("model");
        TestUtils.assertEquals(helper, model.get("type").getAsString(), "minecraft:chest", "type of the special item model");
        Resources.assertTexture(helper, Identifier.parse(model.get("texture").getAsString()).withPrefix("entity/chest/").toString());
        helper.succeed();
    }

    /** Sulfur cubes accept the shining block like the block of diamond. */
    public static void shiningBlockInSulfurCubes(GameTestHelper helper) {
        TagKey<Item> tag = TagKey.create(Registries.ITEM, Identifier.withDefaultNamespace("sulfur_cube_archetype/slow_bouncy"));
        for (Item item : List.of(Items.DIAMOND_BLOCK, Constants.SHINING_DIAMOND_BLOCK_ITEM.get())) {
            helper.assertTrue(new ItemStack(item).is(tag), item + " is not in the tag " + tag);
        }
        helper.succeed();
    }

}
