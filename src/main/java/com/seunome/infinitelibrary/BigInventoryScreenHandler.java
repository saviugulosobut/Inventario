package com.seunome.infinitelibrary;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.Property;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BigInventoryScreenHandler extends ScreenHandler {
    public static final int COLUMNS = 9;
    public static final int ROWS = 6;
    public static final int VISIBLE = COLUMNS * ROWS;

    private final BigInventory backing;
    private final ViewInventory serverView;
    private final Property totalRows = Property.create();
    private int scrollRow = 0;
    private String query = "";

    public BigInventoryScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, new SimpleInventory(VISIBLE), null);
    }

    public BigInventoryScreenHandler(int syncId, PlayerInventory playerInventory, Inventory view, BigInventory backing) {
        super(ModScreens.BIG_INVENTORY, syncId);
        checkSize(view, VISIBLE);
        this.backing = backing;
        this.serverView = view instanceof ViewInventory v ? v : null;
        addProperty(totalRows);

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                addSlot(new ViewSlot(view, col + row * COLUMNS, 8 + col * 18, 18 + row * 18));
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 139 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 197));
        }

        if (serverView != null) refreshView();
    }

    public int getTotalRows() {
        return totalRows.get();
    }

    public void setView(int scroll, String query) {
        if (serverView == null) return;
        this.scrollRow = scroll;
        this.query = query == null ? "" : query;
        refreshView();
    }

    private void refreshView() {
        String q = query.toLowerCase(Locale.ROOT).trim();
        List<Integer> matches = new ArrayList<>();
        for (int i = 0; i < backing.size(); i++) {
            ItemStack stack = backing.getStack(i);
            if (q.isEmpty() || (!stack.isEmpty() && matchesQuery(stack, q))) {
                matches.add(i);
            }
        }
        int rows = (matches.size() + COLUMNS - 1) / COLUMNS;
        int maxScroll = Math.max(0, rows - ROWS);
        scrollRow = Math.max(0, Math.min(scrollRow, maxScroll));
        serverView.setMap(matches, scrollRow);
        totalRows.set(rows);
    }

    private static boolean matchesQuery(ItemStack stack, String q) {
        String name = stack.getName().getString().toLowerCase(Locale.ROOT);
        String id = Registries.ITEM.getId(stack.getItem()).getPath().replace('_', ' ');
        return name.contains(q) || id.contains(q);
    }

    private boolean insertIntoBacking(ItemStack stack) {
        boolean moved = false;
        for (int pass = 0; pass < 2 && !stack.isEmpty(); pass++) {
            for (int i = 0; i < backing.size() && !stack.isEmpty(); i++) {
                ItemStack target = backing.getStack(i);
                if (pass == 0 && !target.isEmpty() && ItemStack.areItemsAndComponentsEqual(target, stack)) {
                    int space = Math.min(target.getMaxCount(), backing.getMaxCountPerStack()) - target.getCount();
                    int move = Math.min(space, stack.getCount());
                    if (move > 0) {
                        target.increment(move);
                        stack.decrement(move);
                        moved = true;
                    }
                } else if (pass == 1 && target.isEmpty()) {
                    int move = Math.min(stack.getCount(), stack.getMaxCount());
                    backing.setStack(i, stack.split(move));
                    moved = true;
                }
            }
        }
        if (moved) backing.markDirty();
        return moved;
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasStack()) return ItemStack.EMPTY;

        ItemStack stack = slot.getStack();
        ItemStack copy = stack.copy();

        if (index < VISIBLE) {
            if (!insertItem(stack, VISIBLE, this.slots.size(), true)) return ItemStack.EMPTY;
        } else {
            if (backing == null || !insertIntoBacking(stack)) return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) slot.setStack(ItemStack.EMPTY);
        else slot.markDirty();
        return copy;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return true;
    }
                  }
