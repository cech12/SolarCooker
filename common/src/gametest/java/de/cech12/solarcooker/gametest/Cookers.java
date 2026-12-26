package de.cech12.solarcooker.gametest;

import de.cech12.solarcooker.Constants;
import de.cech12.solarcooker.block.SolarCookerBlock;
import de.cech12.solarcooker.blockentity.SolarCookerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Places, fills and runs solar cookers.
 */
public final class Cookers {

    public static final int INPUT = SolarCookerBlockEntity.INPUT;
    public static final int OUTPUT = SolarCookerBlockEntity.OUTPUT;
    public static final int REFLECTOR_LEFT = SolarCookerBlockEntity.REFLECTOR_LEFT;
    public static final int REFLECTOR_RIGHT = SolarCookerBlockEntity.REFLECTOR_RIGHT;

    private Cookers() {}

    /** Places a new solar cooker, a cooker that was there before is removed. It only cooks if the sun shines. */
    public static SolarCookerBlockEntity place(GameTestHelper helper, BlockPos pos) {
        helper.setBlock(pos, Blocks.AIR);
        helper.setBlock(pos, Constants.SOLAR_COOKER_BLOCK.get());
        return helper.getBlockEntity(pos, SolarCookerBlockEntity.class);
    }

    /** Places a new solar cooker below a shining block of diamond, so that it works independently of time, weather and light updates. */
    public static SolarCookerBlockEntity placeBelowShiningBlock(GameTestHelper helper, BlockPos pos) {
        helper.setBlock(pos.above(2), Constants.SHINING_DIAMOND_BLOCK_BLOCK.get());
        return place(helper, pos);
    }

    /** Places a cooker that works with the given input. */
    public static SolarCookerBlockEntity placeWith(GameTestHelper helper, ItemStack input) {
        SolarCookerBlockEntity cooker = placeBelowShiningBlock(helper, TestUtils.CENTER);
        cooker.setItem(INPUT, input.copy());
        return cooker;
    }

    public static ItemStack reflector() {
        return new ItemStack(Constants.REFLECTOR_ITEM.get());
    }

    /**
     * Runs one tick of the cooker immediately. So a test can run a cooker for a long time without waiting and with
     * changed config values.
     */
    public static void tick(GameTestHelper helper, SolarCookerBlockEntity cooker) {
        SolarCookerBlockEntity.tick(helper.getLevel(), cooker.getBlockPos(), state(helper, cooker), cooker);
    }

    public static void tick(GameTestHelper helper, SolarCookerBlockEntity cooker, int ticks) {
        for (int tick = 0; tick < ticks; tick++) {
            tick(helper, cooker);
        }
    }

    /** Runs the cooker until its result slot changes. Returns the number of ticks or -1 after the given maximum. */
    public static int ticksUntilResult(GameTestHelper helper, SolarCookerBlockEntity cooker, int maxTicks) {
        int before = cooker.getItem(OUTPUT).getCount();
        for (int tick = 1; tick <= maxTicks; tick++) {
            tick(helper, cooker);
            if (cooker.getItem(OUTPUT).getCount() != before) {
                return tick;
            }
        }
        return -1;
    }

    /** @return ticks that a new cooker needs for one item, -1 if it is not cooked within 5000 ticks */
    public static int cookingTicks(GameTestHelper helper, Item input) {
        return ticksUntilResult(helper, placeWith(helper, new ItemStack(input)), 5000);
    }

    public static BlockState state(GameTestHelper helper, SolarCookerBlockEntity cooker) {
        return helper.getLevel().getBlockState(cooker.getBlockPos());
    }

    public static boolean isSunlit(GameTestHelper helper, SolarCookerBlockEntity cooker) {
        return state(helper, cooker).getValue(SolarCookerBlock.SUNLIT);
    }

    public static boolean isCooking(GameTestHelper helper, SolarCookerBlockEntity cooker) {
        return state(helper, cooker).getValue(SolarCookerBlock.BURNING);
    }

}
