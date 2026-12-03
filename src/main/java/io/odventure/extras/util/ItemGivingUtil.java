package io.odventure.extras.util;

import io.odventure.extras.data.BonusPackage;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class ItemGivingUtil {

    public static void giveItemsToPlayer(Player player, List<BonusPackage.ItemEntry> items) {
        List<ItemStack> overflow = new ArrayList<>();

        for (BonusPackage.ItemEntry entry : items) {
            ItemStack stack = entry.createStack();
            if (stack.isEmpty()) continue;

            if (!player.getInventory().add(stack)) {
                overflow.add(stack);
            }
        }

        Level level = player.level();
        BlockPos pos = player.blockPosition();
        for (ItemStack stack : overflow) {
            player.drop(stack, false);
        }
    }

    /**
     * Read items from any container BlockEntity (chest, barrel, etc.).
     * Populates the provided list with ItemEntry objects.
     */
    public static void readItemsFromContainer(BlockEntity blockEntity, List<BonusPackage.ItemEntry> items) {
        if (!(blockEntity instanceof Container container)) return;

        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty()) {
                items.add(new BonusPackage.ItemEntry(stack));
            }
        }
    }
}