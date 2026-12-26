package de.cech12.solarcooker.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.Objects;

/**
 * Moves items with the item handler capability of Forge.
 */
public final class ForgeItemTransfer implements ItemTransfer {

    private static IItemHandler handler(ServerLevel level, BlockPos pos, Direction side) {
        return Objects.requireNonNull(level.getBlockEntity(pos)).getCapability(ForgeCapabilities.ITEM_HANDLER, side)
                .orElseThrow(() -> new IllegalStateException("no item handler at " + pos));
    }

    @Override
    public int insert(ServerLevel level, BlockPos pos, Direction side, ItemStack stack) {
        return stack.getCount() - ItemHandlerHelper.insertItem(handler(level, pos, side), stack.copy(), false).getCount();
    }

    @Override
    public ItemStack extractOne(ServerLevel level, BlockPos pos, Direction side) {
        IItemHandler handler = handler(level, pos, side);
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack stack = handler.extractItem(slot, 1, false);
            if (!stack.isEmpty()) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

}
