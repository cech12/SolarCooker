package de.cech12.solarcooker.gametest.tests;

import de.cech12.solarcooker.blockentity.SolarCookerBlockEntity;
import de.cech12.solarcooker.gametest.Cookers;
import de.cech12.solarcooker.gametest.ItemTransfer;
import de.cech12.solarcooker.gametest.SolarCookerGameTests;
import de.cech12.solarcooker.gametest.TestUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Hoppers and pipes of other mods: the input can be inserted and the result extracted from every side except the lid.
 */
public final class AutomationTests {

    private static final BlockPos POS = TestUtils.CENTER.above();

    private AutomationTests() {}

    public static void register(SolarCookerGameTests.TestCollector tests) {
        tests.add("automation/hoppers_run_the_cooker", AutomationTests::hoppersRunTheCooker);
        tests.add("automation/hopper_above_does_not_insert", AutomationTests::hopperAboveDoesNotInsert);
        tests.add("automation/pipes_can_run_the_cooker", AutomationTests::pipesCanRunTheCooker);
        tests.add("automation/pipes_replace_the_input", AutomationTests::pipesReplaceTheInput);
        tests.add("automation/pipes_respect_the_lid", AutomationTests::pipesRespectTheLid);
        tests.add("automation/pipes_only_extract_the_result", AutomationTests::pipesOnlyExtractTheResult);
    }

    private static HopperBlockEntity hopper(GameTestHelper helper, BlockPos pos, Direction facing, ItemStack content) {
        helper.setBlock(pos, Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, facing));
        HopperBlockEntity hopper = helper.getBlockEntity(pos, HopperBlockEntity.class);
        hopper.setItem(0, content);
        return hopper;
    }

    public static void hoppersRunTheCooker(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.placeBelowShiningBlock(helper, POS);
        cooker.setItem(Cookers.REFLECTOR_LEFT, Cookers.reflector());
        HopperBlockEntity output = hopper(helper, POS.below(), Direction.NORTH, ItemStack.EMPTY);
        hopper(helper, POS.east(), Direction.WEST, new ItemStack(Items.WHEAT, 2));
        helper.succeedWhen(() -> {
            TestUtils.assertEquals(helper, output.countItem(Items.BREAD), 2, "breads in the hopper below");
            helper.assertTrue(output.hasAnyOf(Set.of(Items.BREAD)) && output.getItem(1).isEmpty(), "the hopper extracted something else");
            helper.assertFalse(cooker.getItem(Cookers.REFLECTOR_LEFT).isEmpty(), "the hopper extracted the reflector");
        });
    }

    /** The lid is at the top. */
    public static void hopperAboveDoesNotInsert(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.place(helper, POS);
        HopperBlockEntity hopper = hopper(helper, POS.above(), Direction.DOWN, new ItemStack(Items.WHEAT));
        helper.runAfterDelay(30, () -> {
            helper.assertTrue(cooker.isEmpty() && !hopper.isEmpty(), "the hopper inserted items from above");
            helper.succeed();
        });
    }

    private static List<String> content(SolarCookerBlockEntity cooker) {
        List<String> content = new ArrayList<>();
        for (int slot = 0; slot < cooker.getContainerSize(); slot++) {
            content.add(cooker.getItem(slot).toString());
        }
        return content;
    }

    /** Pipes of other mods use the item API of the loader. */
    public static void pipesCanRunTheCooker(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(POS);
        for (Direction side : Direction.values()) {
            if (side == Direction.UP) {
                continue;
            }
            SolarCookerBlockEntity cooker = Cookers.placeBelowShiningBlock(helper, POS);
            TestUtils.assertEquals(helper, ItemTransfer.INSTANCE.insert(helper.getLevel(), pos, side, new ItemStack(Items.WHEAT)), 1, "inserted items from " + side);
            helper.assertTrue(cooker.getItem(Cookers.INPUT).is(Items.WHEAT), "content after inserting from " + side + ": " + content(cooker));
            int ticks = Cookers.ticksUntilResult(helper, cooker, 100);
            TestUtils.assertEquals(helper, ticks, 40, "cooking ticks of the inserted item");
            cooker.clearContent();
            cooker.setItem(Cookers.OUTPUT, new ItemStack(Items.BREAD));
            ItemStack extracted = ItemTransfer.INSTANCE.extractOne(helper.getLevel(), pos, side);
            helper.assertTrue(extracted.is(Items.BREAD) && cooker.isEmpty(), "extracted " + extracted + " from " + side);
        }
        helper.succeed();
    }

    /** Pipes without a side can replace the input. The new item must not profit from the progress of the old one. */
    public static void pipesReplaceTheInput(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(POS);
        SolarCookerBlockEntity cooker = Cookers.placeBelowShiningBlock(helper, POS);
        cooker.setItem(Cookers.INPUT, new ItemStack(Items.COBBLESTONE));
        Cookers.tick(helper, cooker, 30);
        TestUtils.assertEquals(helper, cooker.getCookTime(), 30, "cook time of the first item");
        ItemStack extracted = ItemTransfer.INSTANCE.extractOne(helper.getLevel(), pos, null);
        helper.assertTrue(extracted.is(Items.COBBLESTONE), "extracted " + extracted);
        TestUtils.assertEquals(helper, ItemTransfer.INSTANCE.insert(helper.getLevel(), pos, null, new ItemStack(Items.WHEAT)), 1, "inserted items");
        TestUtils.assertEquals(helper, Cookers.ticksUntilResult(helper, cooker, 100), 40, "cooking ticks of the new item");
        // an empty cooker is not cooking anymore
        cooker.clearContent();
        cooker.setItem(Cookers.INPUT, new ItemStack(Items.COBBLESTONE));
        Cookers.tick(helper, cooker, 30);
        ItemTransfer.INSTANCE.extractOne(helper.getLevel(), pos, null);
        Cookers.tick(helper, cooker, 1);
        helper.assertTrue(cooker.isEmpty() && !Cookers.isCooking(helper, cooker) && cooker.getCookTime() == 0, "the empty cooker is still cooking: " + cooker.getCookTime());
        helper.succeed();
    }

    /** Nothing can be inserted or extracted through the lid. */
    public static void pipesRespectTheLid(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(POS);
        SolarCookerBlockEntity cooker = Cookers.place(helper, POS);
        int inserted;
        try {
            inserted = ItemTransfer.INSTANCE.insert(helper.getLevel(), pos, Direction.UP, new ItemStack(Items.WHEAT));
        } catch (NullPointerException e) {
            inserted = 0; // the loader offers no access from this side
        }
        TestUtils.assertEquals(helper, inserted, 0, "items inserted through the lid");
        cooker.clearContent();
        cooker.setItem(Cookers.OUTPUT, new ItemStack(Items.BREAD));
        ItemStack extracted;
        try {
            extracted = ItemTransfer.INSTANCE.extractOne(helper.getLevel(), pos, Direction.UP);
        } catch (NullPointerException e) {
            extracted = ItemStack.EMPTY;
        }
        helper.assertTrue(extracted.isEmpty(), "extracted " + extracted + " through the lid");
        helper.succeed();
    }

    /** Input and reflectors stay in the cooker. */
    public static void pipesOnlyExtractTheResult(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(POS);
        for (Direction side : new Direction[]{Direction.DOWN, Direction.NORTH, Direction.EAST}) {
            SolarCookerBlockEntity cooker = Cookers.place(helper, POS);
            cooker.setItem(Cookers.INPUT, new ItemStack(Items.WHEAT));
            cooker.setItem(Cookers.OUTPUT, new ItemStack(Items.BREAD));
            cooker.setItem(Cookers.REFLECTOR_RIGHT, Cookers.reflector());
            List<String> extracted = new ArrayList<>();
            ItemStack stack;
            while (!(stack = ItemTransfer.INSTANCE.extractOne(helper.getLevel(), pos, side)).isEmpty()) {
                extracted.add(stack.toString());
            }
            TestUtils.assertEquals(helper, extracted, List.of(new ItemStack(Items.BREAD).toString()), "items extracted from " + side);
        }
        helper.succeed();
    }

}
