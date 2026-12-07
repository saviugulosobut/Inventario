package com.seunome.infinitelibrary;

import com.mojang.serialization.Codec;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;

public class BigInventory extends SimpleInventory {
    public static final int SIZE = 270;

    public static final Codec<BigInventory> CODEC = ItemStack.OPTIONAL_CODEC.listOf().xmap(
            list -> {
                BigInventory inv = new BigInventory();
                for (int i = 0; i < Math.min(list.size(), SIZE); i++) {
                    inv.setStack(i, list.get(i));
                }
                return inv;
            },
            inv -> inv.getHeldStacks()
    );

    public BigInventory() {
        super(SIZE);
    }
}
