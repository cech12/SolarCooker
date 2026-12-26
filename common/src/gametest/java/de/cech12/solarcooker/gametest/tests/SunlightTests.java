package de.cech12.solarcooker.gametest.tests;

import de.cech12.solarcooker.Constants;
import de.cech12.solarcooker.ModTags;
import de.cech12.solarcooker.blockentity.SolarCookerBlockEntity;
import de.cech12.solarcooker.gametest.Cookers;
import de.cech12.solarcooker.gametest.Day;
import de.cech12.solarcooker.gametest.SolarCookerGameTests;
import de.cech12.solarcooker.gametest.Night;
import de.cech12.solarcooker.gametest.TestUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;

/**
 * The cooker needs sunlight or a shining block of diamond above it.
 */
public final class SunlightTests {

    private static final BlockPos POS = TestUtils.CENTER;
    /** ticks in which the light engine usually processes changed blocks; it has its own thread, so a busy machine needs more */
    private static final int LIGHT_UPDATE = 20;

    private SunlightTests() {}

    public static void register(SolarCookerGameTests.TestCollector tests) {
        tests.add("sunlight/cooks_in_the_world", SunlightTests::cooksInTheWorld);
        tests.add("sunlight/glass_roof", helper -> roof(helper, Blocks.GLASS, true));
        tests.add("sunlight/stone_roof", helper -> roof(helper, Blocks.STONE, false));
        tests.add("sunlight/rain", SunlightTests::rain);
        tests.add("sunlight/night", helper -> Night.run(helper, () -> night(helper)));
        tests.add("sunlight/shining_block_distance", SunlightTests::shiningBlockDistance);
        tests.add("sunlight/blocks_below_the_shining_block", SunlightTests::blocksBelowTheShiningBlock);
        tests.add("sunlight/shining_blocks_of_data_packs", SunlightTests::shiningBlocksOfDataPacks);
        tests.add("sunlight/progress_decreases_without_sun", SunlightTests::progressDecreasesWithoutSun);
    }

    /** The placed block really ticks and cooks in the sun (recipe of the test data pack: 40 ticks). */
    public static void cooksInTheWorld(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.place(helper, POS);
        Day.startSequence(helper)
                .thenWaitUntil(() -> helper.assertTrue(Cookers.isSunlit(helper, cooker), "the cooker is not sunlit"))
                .thenExecute(() -> {
                    helper.assertFalse(Cookers.isCooking(helper, cooker), "the empty cooker is cooking");
                    cooker.setItem(Cookers.INPUT, new ItemStack(Items.WHEAT));
                })
                .thenExecuteAfter(35, () -> {
                    helper.assertTrue(Cookers.isCooking(helper, cooker), "the cooker does not cook");
                    helper.assertTrue(cooker.getItem(Cookers.OUTPUT).isEmpty(), "the item is already cooked");
                })
                .thenExecuteAfter(10, () -> {
                    helper.assertTrue(cooker.getItem(Cookers.OUTPUT).is(Items.BREAD), "result slot contains " + cooker.getItem(Cookers.OUTPUT));
                    helper.assertFalse(Cookers.isCooking(helper, cooker), "the cooker is still cooking");
                })
                .thenSucceed();
    }

    private static void roof(GameTestHelper helper, Block block, boolean sunlit) {
        SolarCookerBlockEntity cooker = Cookers.place(helper, POS);
        for (BlockPos pos : BlockPos.betweenClosed(0, 3, 0, 4, 3, 4)) {
            helper.setBlock(pos, block);
        }
        if (!sunlit) {
            // walls, because the light must not come from the side
            for (BlockPos pos : BlockPos.betweenClosed(POS.offset(-1, 0, -1), POS.offset(1, 2, 1))) {
                if (pos.getX() != POS.getX() || pos.getZ() != POS.getZ()) {
                    helper.setBlock(pos, block);
                }
            }
        }
        Day.startSequence(helper).thenIdle(LIGHT_UPDATE).thenWaitUntil(() -> {
            TestUtils.assertEquals(helper, cooker.isSunlit(), sunlit, "sunlit below " + block);
            TestUtils.assertEquals(helper, Cookers.isSunlit(helper, cooker), sunlit, "sunlit state below " + block);
        }).thenSucceed();
    }

    /** Rain stops the cooker, but not below a shining block. */
    public static void rain(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.place(helper, POS);
        Day.startSequence(helper).thenWaitUntil(() ->
            helper.assertTrue(cooker.isSunlit(), "test setup broken: not sunlit without rain")
        ).thenExecute(() -> {
            boolean inRain;
            boolean inRainWithShiningBlock;
            helper.getLevel().setRainLevel(1);
            try {
                inRain = cooker.isSunlit();
                inRainWithShiningBlock = Cookers.placeBelowShiningBlock(helper, POS).isSunlit();
            } finally {
                helper.getLevel().setRainLevel(0);
            }
            helper.assertFalse(inRain, "the cooker is sunlit in the rain");
            helper.assertTrue(inRainWithShiningBlock, "the shining block does not work in the rain");
        }).thenSucceed();
    }

    /** At night only the shining block works (environment "night"). */
    public static void night(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.place(helper, POS);
        SolarCookerBlockEntity withShiningBlock = Cookers.placeBelowShiningBlock(helper, POS.offset(2, 0, 2));
        helper.runAfterDelay(LIGHT_UPDATE, () -> {
            helper.assertFalse(helper.getLevel().isBrightOutside(), "test setup broken: it is not night");
            helper.assertFalse(Cookers.isSunlit(helper, cooker), "the cooker is sunlit at night");
            helper.assertTrue(Cookers.isSunlit(helper, withShiningBlock), "the shining block does not work at night");
            helper.succeed();
        });
    }

    /** Runs code with other blocks above the cooker (also above the test area) and restores the blocks afterward. */
    private static boolean isSunlitWith(GameTestHelper helper, Map<Integer, Block> blocksAbove) {
        Map<BlockPos, BlockState> previous = new HashMap<>();
        // stone directly above the highest possible position, so that the sun never shines
        Map<Integer, Block> blocks = new HashMap<>(Map.of(9, Blocks.STONE));
        blocks.putAll(blocksAbove);
        try {
            for (int distance = 1; distance <= 9; distance++) {
                BlockPos pos = POS.above(distance);
                previous.put(pos, helper.getBlockState(pos));
                helper.setBlock(pos, blocks.getOrDefault(distance, Blocks.AIR));
            }
            SolarCookerBlockEntity cooker = Cookers.place(helper, POS);
            // the sun does not count here: light updates need some time
            helper.getLevel().setRainLevel(1);
            return cooker.isSunlit();
        } finally {
            helper.getLevel().setRainLevel(0);
            previous.forEach(helper::setBlock);
        }
    }

    /** The shining block works with one to five blocks distance to the cooker (the lid needs one block). */
    public static void shiningBlockDistance(GameTestHelper helper) {
        for (int distance = 1; distance <= 8; distance++) {
            boolean sunlit = isSunlitWith(helper, Map.of(distance, Constants.SHINING_DIAMOND_BLOCK_BLOCK.get()));
            TestUtils.assertEquals(helper, sunlit, distance >= 2 && distance <= 6, "sunlit with a shining block " + distance + " blocks above");
        }
        helper.assertFalse(isSunlitWith(helper, Map.of()), "sunlit without shining block");
        helper.assertFalse(isSunlitWith(helper, Map.of(2, Blocks.DIAMOND_BLOCK, 3, Blocks.GLOWSTONE)), "sunlit by another block");
        helper.succeed();
    }

    /** Transparent blocks may be between cooker and shining block, solid blocks not. */
    public static void blocksBelowTheShiningBlock(GameTestHelper helper) {
        Block shining = Constants.SHINING_DIAMOND_BLOCK_BLOCK.get();
        helper.assertTrue(isSunlitWith(helper, Map.of(1, Blocks.GLASS, 2, Blocks.GLASS, 3, shining)), "glass blocks the shining block");
        helper.assertFalse(isSunlitWith(helper, Map.of(1, Blocks.STONE, 3, shining)), "sunlit with stone directly above the cooker");
        helper.assertFalse(isSunlitWith(helper, Map.of(2, Blocks.STONE, 3, shining)), "sunlit with stone below the shining block");
        helper.succeed();
    }

    /** Data packs can add other shining blocks with the tag solarcooker:solar_cooker_shining. */
    public static void shiningBlocksOfDataPacks(GameTestHelper helper) {
        helper.assertTrue(Constants.SHINING_DIAMOND_BLOCK_BLOCK.get().defaultBlockState().is(ModTags.Blocks.SOLAR_COOKER_SHINING), "the shining block is not in the tag");
        boolean[] sunlit = new boolean[1];
        TestUtils.withTag(BuiltInRegistries.BLOCK, ModTags.Blocks.SOLAR_COOKER_SHINING, Blocks.GLOWSTONE, () -> sunlit[0] = isSunlitWith(helper, Map.of(3, Blocks.GLOWSTONE)));
        helper.assertTrue(sunlit[0], "a block added to the tag does not work");
        helper.succeed();
    }

    /** Without sun the progress is lost twice as fast as it was made, afterward cooking continues. */
    public static void progressDecreasesWithoutSun(GameTestHelper helper) {
        SolarCookerBlockEntity cooker = Cookers.placeWith(helper, new ItemStack(Items.COBBLESTONE));
        Cookers.tick(helper, cooker, 101);
        TestUtils.assertEquals(helper, cooker.getCookTime(), 101, "cook time in the sun");
        // rain, because the sky light is not updated immediately after placing a block
        helper.getLevel().setRainLevel(1);
        try {
            progressBelowStone(helper, cooker);
        } finally {
            helper.getLevel().setRainLevel(0);
        }
        helper.succeed();
    }

    private static void progressBelowStone(GameTestHelper helper, SolarCookerBlockEntity cooker) {
        helper.setBlock(POS.above(), Blocks.STONE);
        Cookers.tick(helper, cooker, 10);
        TestUtils.assertEquals(helper, cooker.getCookTime(), 81, "cook time after 10 ticks without sun");
        helper.assertFalse(Cookers.isSunlit(helper, cooker), "sunlit below stone");
        helper.setBlock(POS.above(), Blocks.AIR);
        Cookers.tick(helper, cooker, 1);
        TestUtils.assertEquals(helper, cooker.getCookTime(), 82, "cook time after 1 tick in the sun again");
        helper.setBlock(POS.above(), Blocks.STONE);
        Cookers.tick(helper, cooker, 100);
        TestUtils.assertEquals(helper, cooker.getCookTime(), 0, "cook time after a long time without sun");
        helper.assertFalse(Cookers.isCooking(helper, cooker), "still cooking");
    }

}
