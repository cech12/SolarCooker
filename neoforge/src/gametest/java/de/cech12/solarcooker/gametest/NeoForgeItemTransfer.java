package de.cech12.solarcooker.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.Objects;

/**
 * Moves items with the transfer API of NeoForge.
 */
public final class NeoForgeItemTransfer implements ItemTransfer {

    private static ResourceHandler<ItemResource> handler(ServerLevel level, BlockPos pos, Direction side) {
        return Objects.requireNonNull(level.getCapability(Capabilities.Item.BLOCK, pos, side), "no item handler at " + pos);
    }

    @Override
    public int insert(ServerLevel level, BlockPos pos, Direction side, ItemStack stack) {
        try (Transaction transaction = Transaction.openRoot()) {
            int inserted = handler(level, pos, side).insert(ItemResource.of(stack), stack.getCount(), transaction);
            transaction.commit();
            return inserted;
        }
    }

    @Override
    public ItemStack extractOne(ServerLevel level, BlockPos pos, Direction side) {
        ResourceHandler<ItemResource> handler = handler(level, pos, side);
        try (Transaction transaction = Transaction.openRoot()) {
            for (int slot = 0; slot < handler.size(); slot++) {
                ItemResource item = handler.getResource(slot);
                if (!item.isEmpty() && handler.extract(slot, item, 1, transaction) == 1) {
                    transaction.commit();
                    return item.toStack();
                }
            }
        }
        return ItemStack.EMPTY;
    }

}
