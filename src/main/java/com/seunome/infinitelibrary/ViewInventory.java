package com.seunome.infinitelibrary;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;

import java.util.Arrays;
import java.util.List;

public class ViewInventory implements Inventory {
    private final BigInventory backing;
    private final int[] map = new int[BigInventoryScreenHandler.VISIBLE];

    public ViewInventory(BigInventory backing) {
        this.backing = backing;
        Arrays.fill(map, -1);
    }

    public void setMap(List<Integer> matches, int scrollRow) {
        for (int i = 0; i < map.length; i++) {
            int idx = scrollRow * BigInventoryScreenHandler.COLUMNS + i;
            map[i] = idx < matches.size() ? matches.get(idx) : -1;
        }
    }

    public boolean isMapped(int slot) {
        return map[slot] >= 0;
    }

    @Override
    public int size() {
        return map.length;
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < map.length; i++) {
            if (!getStack(i).isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getStack(int slot) {
        return map[slot] < 0 ? ItemStack.EMPTY : backing.getStack(map[slot]);
    }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        return map[slot] < 0 ? ItemStack.EMPTY : backing.removeStack(map[slot], amount);
    }

    @Override
    public ItemStack removeStack(int slot) {
        return map[slot] < 0 ? ItemStack.EMPTY : backing.removeStack(map[slot]);
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        if (map[slot] >= 0) backing.setStack(map[slot], stack);
    }

    @Override
    public void markDirty() {
        backing.markDirty();
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        return true;
    }

    @Override
    public void clear() {
    }
}
