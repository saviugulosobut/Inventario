package com.seunome.infinitelibrary;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.util.Identifier;

public class ModAttachments {
    public static final AttachmentType<BigInventory> BIG_INVENTORY =
            AttachmentRegistry.<BigInventory>builder()
                    .persistent(BigInventory.CODEC)
                    .copyOnDeath()
                    .initializer(BigInventory::new)
                    .buildAndRegister(Identifier.of(InfiniteLibrary.MOD_ID, "big_inventory"));

    public static void init() {
    }
}
