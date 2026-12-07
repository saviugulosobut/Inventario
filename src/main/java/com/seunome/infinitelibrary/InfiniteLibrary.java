package com.seunome.infinitelibrary;

import net.fabricmc.api.ModInitializer;

public class InfiniteLibrary implements ModInitializer {
    public static final String MOD_ID = "infinitelibrary";

    @Override
    public void onInitialize() {
        ModAttachments.init();
        ModScreens.init();
        ModNetworking.init();
    }
}
