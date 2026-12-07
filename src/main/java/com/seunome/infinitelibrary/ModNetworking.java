package com.seunome.infinitelibrary;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class ModNetworking {
    public static void init() {
        PayloadTypeRegistry.playC2S().register(OpenPayload.ID, OpenPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ViewPayload.ID, ViewPayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(OpenPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            BigInventory inv = player.getAttachedOrCreate(ModAttachments.BIG_INVENTORY);
            player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                    (syncId, playerInv, p) ->
                            new BigInventoryScreenHandler(syncId, playerInv, new ViewInventory(inv), inv),
                    Text.translatable("container.infinitelibrary.big_inventory")
            ));
        });

        ServerPlayNetworking.registerGlobalReceiver(ViewPayload.ID, (payload, context) -> {
            if (context.player().currentScreenHandler instanceof BigInventoryScreenHandler handler) {
                String q = payload.query();
                if (q.length() > 32) q = q.substring(0, 32);
                handler.setView(payload.scroll(), q);
            }
        });
    }
}
