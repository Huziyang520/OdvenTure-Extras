package io.odventure.extras.data;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

public class BonusPackage {
    private final String name;
    private final List<ItemEntry> items;
    private String key;
    private final boolean isModPackage;
    private String modId;

    public BonusPackage(String name, List<ItemEntry> items) {
        this.name = name;
        this.items = new ArrayList<>(items);
        this.key = null;
        this.isModPackage = false;
        this.modId = null;
    }

    public BonusPackage(String name, String modId) {
        this.name = name;
        this.items = new ArrayList<>();
        this.key = null;
        this.isModPackage = true;
        this.modId = modId;
    }

    public String getName() {
        return name;
    }

    public List<ItemEntry> getItems() {
        return items;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public boolean isLocked() {
        return key != null && !key.isEmpty();
    }

    public boolean isModPackage() {
        return isModPackage;
    }

    public String getModId() {
        return modId;
    }

    /**
     * The items to hand out right now.
     *
     * <p>A normal package returns its stored list. A mod pool ({@code build mod}) is
     * expanded on demand: every item the mod registers at this moment is collected,
     * minus the KubeJS blacklist. Nothing is frozen at command time.
     */
    public List<ItemEntry> resolveItems() {
        if (!isModPackage || modId == null || modId.isBlank()) {
            return items;
        }
        List<ItemEntry> resolved = new ArrayList<>();
        for (net.minecraft.world.item.Item item : ForgeRegistries.ITEMS.getValues()) {
            ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
            if (id == null || !modId.equals(id.getNamespace())) {
                continue;
            }
            if (BonusPackageBlacklist.isExcluded(id)) {
                continue;
            }
            resolved.add(new ItemEntry(new ItemStack(item)));
        }
        return resolved;
    }

    public static class ItemEntry {
        private final String itemId;
        private final int count;
        private final CompoundTag nbt;

        public ItemEntry(String itemId, int count, CompoundTag nbt) {
            this.itemId = itemId;
            this.count = count;
            this.nbt = nbt;
        }

        public ItemEntry(ItemStack stack) {
            this.itemId = ForgeRegistries.ITEMS.getKey(stack.getItem()).toString();
            this.count = stack.getCount();
            this.nbt = stack.hasTag() ? stack.getTag().copy() : null;
        }

        public String getItemId() {
            return itemId;
        }

        public int getCount() {
            return count;
        }

        public CompoundTag getNbt() {
            return nbt;
        }

        public ItemStack createStack() {
            int colon = itemId.indexOf(':');
            ResourceLocation loc;
            if (colon == -1) {
                loc = new ResourceLocation("minecraft", itemId);
            } else {
                loc = new ResourceLocation(itemId.substring(0, colon), itemId.substring(colon + 1));
            }
            net.minecraft.world.item.Item item = ForgeRegistries.ITEMS.getValue(loc);
            if (item == null || item == Items.AIR) {
                return ItemStack.EMPTY;
            }
            ItemStack stack = new ItemStack(item, count);
            if (nbt != null) {
                stack.setTag(nbt.copy());
            }
            return stack;
        }
    }
}