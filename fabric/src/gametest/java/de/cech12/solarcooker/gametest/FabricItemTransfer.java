package de.cech12.solarcooker.gametest;

import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;

/**
 * Moves items with the transfer API of Fabric.
 */
public final class FabricItemTransfer implements ItemTransfer {

    private static Storage<ItemVariant> storage(ServerLevel level, BlockPos pos, Direction side) {
        return Objects.requireNonNull(ItemStorage.SIDED.find(level, pos, side), "no item storage at " + pos);
    }

    @Override
    public int insert(ServerLevel level, BlockPos pos, Direction side, ItemStack stack) {
        try (Transaction transaction = Transaction.openOuter()) {
            int inserted = (int) storage(level, pos, side).insert(ItemVariant.of(stack), stack.getCount(), transaction);
            transaction.commit();
            return inserted;
        }
    }

    @Override
    public ItemStack extractOne(ServerLevel level, BlockPos pos, Direction side) {
        try (Transaction transaction = Transaction.openOuter()) {
            for (StorageView<ItemVariant> view : storage(level, pos, side).nonEmptyViews()) {
                ItemVariant item = view.getResource();
                if (view.extract(item, 1, transaction) == 1) {
                    transaction.commit();
                    return item.toStack();
                }
            }
        }
        return ItemStack.EMPTY;
    }

}
