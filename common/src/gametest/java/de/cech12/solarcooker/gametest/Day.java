package de.cech12.solarcooker.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.world.clock.WorldClocks;

/**
 * Noon for tests that need the sun.
 */
public final class Day {

    private static final long NOON = 6000;

    private Day() {}

    /**
     * Starts a sequence at noon. The game test server ticks as fast as possible and the time goes on, so on a slow
     * machine the day can be over before the test area is loaded. Other tests of the same batch do not mind the change.
     */
    public static GameTestSequence startSequence(GameTestHelper helper) {
        return helper.startSequence()
                .thenExecute(() -> {
                    var clock = helper.getLevel().registryAccess().getOrThrow(WorldClocks.OVERWORLD);
                    helper.getLevel().getServer().clockManager().setTotalTicks(clock, NOON);
                })
                // the brightness of the sky is updated in the next tick
                .thenExecuteAfter(2, () -> helper.assertTrue(helper.getLevel().isBrightOutside(), "test setup broken: it is not day"));
    }

}
