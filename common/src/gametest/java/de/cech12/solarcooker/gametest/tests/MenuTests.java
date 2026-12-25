package de.cech12.solarcooker.gametest.tests;

import de.cech12.solarcooker.Constants;
import de.cech12.solarcooker.blockentity.SolarCookerBlockEntity;
import de.cech12.solarcooker.gametest.Config;
import de.cech12.solarcooker.gametest.Cookers;
import de.cech12.solarcooker.gametest.KnownIssues;
import de.cech12.solarcooker.gametest.Platforms;
import de.cech12.solarcooker.gametest.SolarCookerGameTests;
import de.cech12.solarcooker.gametest.TestUtils;
import de.cech12.solarcooker.inventory.SolarCookerContainer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/**
 * The menu of the cooker: slots, shift-click, progress, experience and the lid.
 */
public final class MenuTests {

    /** first slot of the player inventory in the menu (main inventory, then hotbar) */
    private static final int PLAYER_SLOTS = 4;

    private MenuTests() {}

    public static void register(SolarCookerGameTests.TestCollector tests) {
        tests.add("menu/opens", MenuTests::opens);
        tests.add("menu/slots", MenuTests::slots);
        tests.add("menu/shift_click_input", MenuTests::shiftClickInput);
        tests.add("menu/shift_click_output", MenuTests::shiftClickOutput);
        tests.add("menu/shift_click_between_inventory_and_hotbar", MenuTests::shiftClickBetweenInventoryAndHotbar);
        tests.add("menu/shift_click_reflector", MenuTests::shiftClickReflector);
        tests.add("menu/shift_click_uses_the_whole_hotbar", MenuTests::shiftClickUsesTheWholeHotbar);
        tests.add("menu/shift_click_with_full_inventory", MenuTests::shiftClickWithFullInventory);
        tests.add("menu/shows_the_progress", MenuTests::showsTheProgress);
        tests.add("menu/closes_when_the_player_is_away", MenuTests::closesWhenThePlayerIsAway);
        tests.add("menu/result_gives_experience_and_unlocks_the_recipe", MenuTests::resultGivesExperienceAndUnlocksTheRecipe);
        tests.add("menu/lid_opens", MenuTests::lidOpens);
        tests.add("menu/lid_closes_if_the_player_disappears", MenuTests::lidClosesIfThePlayerDisappears);
        tests.add("menu/lid_closes_for_another_menu", MenuTests::lidClosesForAnotherMenu);
        tests.add("menu/lid_opens_while_cooking", MenuTests::lidOpensWhileCooking);
    }

    private static ServerPlayer open(GameTestHelper helper) {
        ServerPlayer player = TestUtils.player(helper, GameType.SURVIVAL, ItemStack.EMPTY);
        helper.useBlock(TestUtils.CENTER, player);
        helper.assertTrue(player.containerMenu instanceof SolarCookerContainer, "opened menu: " + player.containerMenu);
        return player;
    }

    /** Puts the stack into a slot of the player inventory and shift-clicks it. */
    private static void shiftClick(ServerPlayer player, int slot, ItemStack stack) {
        player.containerMenu.getSlot(slot).set(stack);
        player.containerMenu.quickMoveStack(player, slot);
    }

    public static void opens(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.placeBelowShiningBlock(helper, TestUtils.CENTER);
        ServerPlayer player = open(helper);
        SolarCookerContainer menu = (SolarCookerContainer) player.containerMenu;
        TestUtils.assertEquals(helper, BuiltInRegistries.MENU.getKey(menu.getType()), Constants.id(Constants.SOLAR_COOKER_MENU_NAME), "menu type");
        helper.assertTrue(menu.getContainer() == cooker, "the menu shows another container");
        TestUtils.assertEquals(helper, menu.slots.size(), 40, "number of slots");
        // the client creates the menu without block entity
        SolarCookerContainer clientMenu = new SolarCookerContainer(Constants.SOLAR_COOKING_RECIPE_TYPE.get(), 1, player.getInventory());
        TestUtils.assertEquals(helper, clientMenu.slots.size(), 40, "number of slots on the client");
        TestUtils.assertEquals(helper, clientMenu.getCookProgressionScaled(), 0, "progress of the new client menu");
        helper.succeed();
    }

    /** Input takes everything, output nothing, the reflector slots one reflector each. */
    public static void slots(GameTestHelper helper) {
        Cookers.placeBelowShiningBlock(helper, TestUtils.CENTER);
        var menu = open(helper).containerMenu;
        helper.assertTrue(menu.getSlot(Cookers.INPUT).mayPlace(new ItemStack(Items.COD)), "input does not accept cod");
        helper.assertFalse(menu.getSlot(Cookers.OUTPUT).mayPlace(new ItemStack(Items.COD)), "output accepts items");
        for (int slot : new int[]{Cookers.REFLECTOR_LEFT, Cookers.REFLECTOR_RIGHT}) {
            helper.assertTrue(menu.getSlot(slot).mayPlace(Cookers.reflector()), "slot " + slot + " does not accept a reflector");
            helper.assertFalse(menu.getSlot(slot).mayPlace(new ItemStack(Items.COD)), "slot " + slot + " accepts cod");
            TestUtils.assertEquals(helper, menu.getSlot(slot).getMaxStackSize(), 1, "stack size of slot " + slot);
        }
        helper.succeed();
    }

    /** Items with a recipe go into the input slot and back, depending on the config. */
    public static void shiftClickInput(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.placeBelowShiningBlock(helper, TestUtils.CENTER);
        ServerPlayer player = open(helper);
        shiftClick(player, PLAYER_SLOTS, new ItemStack(Items.COBBLESTONE, 10));
        TestUtils.assertEquals(helper, cooker.getItem(Cookers.INPUT).getCount(), 10, "cobblestone in the input slot");
        shiftClick(player, PLAYER_SLOTS, new ItemStack(Items.COD, 3));
        TestUtils.assertEquals(helper, player.containerMenu.getSlot(PLAYER_SLOTS).getItem().getCount(), 3, "cod in the inventory with an occupied input slot");
        player.containerMenu.getSlot(PLAYER_SLOTS).set(ItemStack.EMPTY);
        player.containerMenu.quickMoveStack(player, Cookers.INPUT);
        helper.assertTrue(cooker.getItem(Cookers.INPUT).isEmpty(), "the input cannot be shift-clicked back");
        TestUtils.assertEquals(helper, player.getInventory().countItem(Items.COBBLESTONE), 10, "cobblestone in the inventory");
        shiftClick(player, PLAYER_SLOTS + 1, new ItemStack(Items.WHEAT));
        helper.assertTrue(cooker.getItem(Cookers.INPUT).is(Items.WHEAT), "an item with a special recipe is not moved into the input slot");
        cooker.setItem(Cookers.INPUT, ItemStack.EMPTY);
        Config.with("RECIPE_BLOCKED_LIST", "baked_potato", () -> shiftClick(player, PLAYER_SLOTS + 1, new ItemStack(Items.POTATO)));
        helper.assertTrue(cooker.getItem(Cookers.INPUT).isEmpty(), "an item with a blocked recipe is moved into the input slot");
        Config.with("VANILLA_RECIPES_ENABLED", false, () -> shiftClick(player, PLAYER_SLOTS + 1, new ItemStack(Items.POTATO)));
        helper.assertTrue(cooker.getItem(Cookers.INPUT).isEmpty(), "an item is moved into the input slot although vanilla recipes are disabled");
        helper.succeed();
    }

    public static void shiftClickOutput(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.placeWith(helper, new ItemStack(Items.WHEAT, 5));
        Cookers.tick(helper, cooker, 200);
        ServerPlayer player = open(helper);
        player.containerMenu.quickMoveStack(player, Cookers.OUTPUT);
        helper.assertTrue(cooker.getItem(Cookers.OUTPUT).isEmpty(), "the output slot contains " + cooker.getItem(Cookers.OUTPUT));
        TestUtils.assertEquals(helper, player.getInventory().countItem(Items.BREAD), 5, "bread in the inventory");
        TestUtils.assertEquals(helper, experience(helper), 5, "experience");
        helper.succeed();
    }

    /** Items without recipe are moved between main inventory and hotbar. */
    public static void shiftClickBetweenInventoryAndHotbar(GameTestHelper helper) {
        Cookers.placeBelowShiningBlock(helper, TestUtils.CENTER);
        ServerPlayer player = open(helper);
        shiftClick(player, PLAYER_SLOTS + 27, new ItemStack(Items.DIRT, 7));
        TestUtils.assertEquals(helper, hotbarCount(player, new ItemStack(Items.DIRT)), 0, "dirt in the hotbar");
        TestUtils.assertEquals(helper, player.getInventory().countItem(Items.DIRT), 7, "dirt in the inventory");
        shiftClick(player, PLAYER_SLOTS + 5, new ItemStack(Items.STICK, 7));
        TestUtils.assertEquals(helper, player.getInventory().countItem(Items.STICK), 7, "sticks in the inventory");
        KnownIssues.run(helper, KI_SHIFT_CLICK, Platforms.ALL, () -> {
            TestUtils.assertEquals(helper, hotbarCount(player, new ItemStack(Items.STICK)), 7, "sticks in the hotbar");
            TestUtils.assertEquals(helper, player.containerMenu.getSlot(Cookers.REFLECTOR_LEFT).getItem().isEmpty(), true, "the dirt is not in the reflector slot");
        });
    }

    private static int hotbarCount(ServerPlayer player, ItemStack stack) {
        int count = 0;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack content = player.getInventory().getItem(slot);
            count += content.is(stack.getItem()) ? content.getCount() : 0;
        }
        return count;
    }

    private static final String KI_SHIFT_CLICK = "KI-5: shift-click uses wrong slots";

    /** Reflectors go into the reflector slots. */
    public static void shiftClickReflector(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.placeBelowShiningBlock(helper, TestUtils.CENTER);
        ServerPlayer player = open(helper);
        shiftClick(player, PLAYER_SLOTS + 27, Cookers.reflector());
        helper.assertTrue(cooker.getItem(Cookers.REFLECTOR_LEFT).is(Constants.REFLECTOR_ITEM.get()), "a reflector of the hotbar is not moved into the reflector slot");
        shiftClick(player, PLAYER_SLOTS, Cookers.reflector());
        KnownIssues.run(helper, KI_SHIFT_CLICK, Platforms.ALL, () ->
                helper.assertTrue(cooker.getItem(Cookers.REFLECTOR_RIGHT).is(Constants.REFLECTOR_ITEM.get()), "a reflector of the main inventory is not moved into the reflector slot"));
    }

    /** If only the last hotbar slot is free, the result is moved there. */
    public static void shiftClickUsesTheWholeHotbar(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.placeBelowShiningBlock(helper, TestUtils.CENTER);
        cooker.setItem(Cookers.OUTPUT, new ItemStack(Items.BREAD));
        ServerPlayer player = open(helper);
        for (int slot = 0; slot < 36; slot++) {
            player.getInventory().setItem(slot, new ItemStack(Items.DIRT, 64));
        }
        player.getInventory().setItem(8, ItemStack.EMPTY);
        player.containerMenu.quickMoveStack(player, Cookers.OUTPUT);
        KnownIssues.run(helper, KI_SHIFT_CLICK, Platforms.ALL, () ->
                helper.assertTrue(player.getInventory().getItem(8).is(Items.BREAD), "the last hotbar slot contains " + player.getInventory().getItem(8)));
    }

    /** Nothing is lost or moved if there is no space. */
    public static void shiftClickWithFullInventory(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.placeBelowShiningBlock(helper, TestUtils.CENTER);
        for (int slot : new int[]{Cookers.REFLECTOR_LEFT, Cookers.REFLECTOR_RIGHT}) {
            cooker.setItem(slot, Cookers.reflector());
        }
        cooker.setItem(Cookers.INPUT, new ItemStack(Items.COD, 3));
        cooker.setItem(Cookers.OUTPUT, new ItemStack(Items.BREAD, 3));
        ServerPlayer player = open(helper);
        for (int slot = 0; slot < 36; slot++) {
            player.getInventory().setItem(slot, new ItemStack(Items.DIRT, 64));
        }
        for (int slot = 0; slot < player.containerMenu.slots.size(); slot++) {
            ItemStack before = player.containerMenu.getSlot(slot).getItem().copy();
            helper.assertTrue(player.containerMenu.quickMoveStack(player, slot).isEmpty(), "slot " + slot + " was moved");
            helper.assertTrue(ItemStack.matches(player.containerMenu.getSlot(slot).getItem(), before), "slot " + slot + " changed to " + player.containerMenu.getSlot(slot).getItem());
        }
        player.getInventory().clearContent();
        helper.assertTrue(player.containerMenu.quickMoveStack(player, PLAYER_SLOTS).isEmpty(), "an empty slot was moved");
        helper.succeed();
    }

    /** The data for the arrow and the sun in the screen. */
    public static void showsTheProgress(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.placeWith(helper, new ItemStack(Items.COBBLESTONE));
        SolarCookerContainer menu = (SolarCookerContainer) open(helper).containerMenu;
        helper.assertTrue(menu.isSunlit(), "not sunlit");
        helper.assertFalse(menu.isBurning(), "cooking before the first tick");
        TestUtils.assertEquals(helper, menu.getCookProgressionScaled(), 0, "arrow at the start");
        Cookers.tick(helper, cooker, 400);
        helper.assertTrue(menu.isBurning(), "not cooking");
        TestUtils.assertEquals(helper, menu.getCookProgressionScaled(), 12, "arrow (24 pixels) after half of the time");
        // the client receives the values and stores them
        menu.setData(SolarCookerBlockEntity.CONTAINER_COOK_TIME, 200);
        menu.setData(SolarCookerBlockEntity.CONTAINER_COOK_TIME_TOTAL, 300);
        TestUtils.assertEquals(helper, menu.getCookProgressionScaled(), 16, "arrow after setting other values");
        helper.succeed();
    }

    public static void closesWhenThePlayerIsAway(GameTestHelper helper) {
        Cookers.placeBelowShiningBlock(helper, TestUtils.CENTER);
        ServerPlayer player = open(helper);
        helper.assertTrue(player.containerMenu.stillValid(player), "the menu is not valid next to the cooker");
        var pos = player.position();
        player.setPos(pos.add(20, 0, 0));
        helper.assertFalse(player.containerMenu.stillValid(player), "the menu is valid 20 blocks away");
        player.setPos(pos);
        Cookers.place(helper, TestUtils.CENTER);
        helper.assertFalse(player.containerMenu.stillValid(player), "the menu is valid for a removed cooker");
        helper.succeed();
    }

    private static int experience(GameTestHelper helper) {
        return helper.getEntities(EntityTypes.EXPERIENCE_ORB).stream().mapToInt(ExperienceOrb::getValue).sum();
    }

    /** Taking the result gives the experience of the recipe once and unlocks it in the recipe book. */
    public static void resultGivesExperienceAndUnlocksTheRecipe(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.placeWith(helper, new ItemStack(Items.WHEAT, 12));
        Cookers.tick(helper, cooker, 12 * 40);
        ServerPlayer player = open(helper);
        Slot slot = player.containerMenu.getSlot(Cookers.OUTPUT);
        slot.onTake(player, slot.remove(6));
        TestUtils.assertEquals(helper, experience(helper), 12, "experience of 12 breads");
        slot.onTake(player, slot.remove(6));
        TestUtils.assertEquals(helper, experience(helper), 12, "experience after taking the rest");
        var recipe = ResourceKey.<Recipe<?>>create(Registries.RECIPE, Constants.id("gametest/fast"));
        helper.assertTrue(player.getRecipeBook().contains(recipe) || cooker.getRecipesToAwardAndPopExperience(helper.getLevel(), player.position()).isEmpty(), "the used recipes were not awarded");
        // recipes with fractions of experience (0.7 per ingot, 0.1 per stone) and vanilla recipes
        cooker = Cookers.placeWith(helper, new ItemStack(Items.RAW_IRON, 10));
        Cookers.tick(helper, cooker, 10 * 800);
        player = open(helper);
        slot = player.containerMenu.getSlot(Cookers.OUTPUT);
        slot.onTake(player, slot.remove(10));
        TestUtils.assertEquals(helper, experience(helper), 12 + 7, "experience after 10 iron ingots");
        helper.assertTrue(player.getRecipeBook().contains(ResourceKey.<Recipe<?>>create(Registries.RECIPE, Identifier.withDefaultNamespace("iron_ingot_from_smelting_raw_iron"))), "the recipe was not unlocked");
        // the recipe book can count the items of the cooker
        StackedItemContents contents = new StackedItemContents();
        cooker.setItem(Cookers.INPUT, new ItemStack(Items.RAW_IRON));
        cooker.fillStackedContents(contents);
        helper.assertTrue(cooker.getRecipeUsed() == null, "unexpected used recipe");
        helper.succeed();
    }

    /** Opens or closes the lid completely like the client does. */
    private static float openness(GameTestHelper helper, SolarCookerBlockEntity cooker) {
        for (int tick = 0; tick < 20; tick++) {
            SolarCookerBlockEntity.lidAnimateTick(helper.getLevel(), cooker.getBlockPos(), Cookers.state(helper, cooker), cooker);
        }
        return cooker.getOpenNess(1);
    }

    /** The lid is open while a player uses the cooker. */
    public static void lidOpens(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.placeBelowShiningBlock(helper, TestUtils.CENTER);
        TestUtils.assertEquals(helper, openness(helper, cooker), 0F, "lid of the unused cooker");
        ServerPlayer player = open(helper);
        // block events are executed at the end of the tick
        helper.runAfterDelay(2, () -> {
            TestUtils.assertEquals(helper, openness(helper, cooker), 1F, "lid of the used cooker");
            player.doCloseContainer();
            helper.runAfterDelay(2, () -> {
                TestUtils.assertEquals(helper, openness(helper, cooker), 0F, "lid after closing the menu");
                helper.succeed();
            });
        });
    }

    /** The game regularly checks whether the player is still there (e.g. after a lost connection). */
    public static void lidClosesIfThePlayerDisappears(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.placeBelowShiningBlock(helper, TestUtils.CENTER);
        ServerPlayer player = open(helper);
        helper.runAfterDelay(2, () -> {
            TestUtils.assertEquals(helper, openness(helper, cooker), 1F, "lid of the used cooker");
            player.containerMenu = player.inventoryMenu;
            helper.runAfterDelay(10, () -> {
                TestUtils.assertEquals(helper, openness(helper, cooker), 0F, "lid after the player disappeared");
                helper.succeed();
            });
        });
    }

    /** The regular check counts players in the level who use this cooker, but not players nearby with another menu. */
    public static void lidClosesForAnotherMenu(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.placeBelowShiningBlock(helper, TestUtils.CENTER);
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        Vec3 pos = helper.absoluteVec(Vec3.atBottomCenterOf(TestUtils.CENTER.north()));
        player.snapTo(pos.x, pos.y, pos.z, 0, 0);
        helper.useBlock(TestUtils.CENTER, player);
        helper.assertTrue(player.containerMenu instanceof SolarCookerContainer, "opened menu: " + player.containerMenu);
        // longer than the interval of the check (5 ticks)
        helper.runAfterDelay(12, () -> {
            TestUtils.assertEquals(helper, openness(helper, cooker), 1F, "lid while the player uses the cooker");
            player.containerMenu = player.inventoryMenu;
            helper.runAfterDelay(12, () -> {
                helper.getLevel().getServer().getPlayerList().remove(player);
                TestUtils.assertEquals(helper, openness(helper, cooker), 0F, "lid while the player uses another menu");
                helper.succeed();
            });
        });
    }

    /** The lid is also open while the cooker works. */
    public static void lidOpensWhileCooking(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.placeWith(helper, new ItemStack(Items.WHEAT));
        helper.runAfterDelay(10, () -> {
            TestUtils.assertEquals(helper, openness(helper, cooker), 1F, "lid while cooking");
            helper.runAfterDelay(40, () -> {
                helper.assertTrue(cooker.getItem(Cookers.OUTPUT).is(Items.BREAD), "test setup broken: not finished");
                TestUtils.assertEquals(helper, openness(helper, cooker), 0F, "lid after the last item");
                helper.assertFalse(cooker.triggerEvent(99, 0), "unknown block event was accepted");
                helper.succeed();
            });
        });
    }

}
