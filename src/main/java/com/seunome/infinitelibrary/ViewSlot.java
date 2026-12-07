package com.seunome.infinitelibrary;

import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

public class ViewSlot extends Slot {
    public ViewSlot(Inventory inventory, int index, int x, int y) {
        super(inventory, index, x, y);
    }

    @Override
    public boolean canInsert(ItemStack stack) {
        return !(inventory instanceof ViewInventory v) || v.isMapped(getIndex());
    }
}
