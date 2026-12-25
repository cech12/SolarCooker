package de.cech12.solarcooker.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

import java.util.ServiceLoader;

/**
 * Moves items through the item API of the loader like pipes of other mods do. Each loader provides an implementation
 * in its gametest source set (see META-INF/services).
 */
public interface ItemTransfer {

    ItemTransfer INSTANCE = ServiceLoader.load(ItemTransfer.class, ItemTransfer.class.getClassLoader()).findFirst().orElseThrow();

    /**
     * Inserts items into the first possible slots.
     *
     * @param side side of the block where the pipe is connected
     * @return number of inserted items
     */
    int insert(ServerLevel level, BlockPos pos, Direction side, ItemStack stack);

    /**
     * Extracts one item of the first slot that allows it.
     *
     * @param side side of the block where the pipe is connected
     * @return extracted item or an empty stack
     */
    ItemStack extractOne(ServerLevel level, BlockPos pos, Direction side);

}
