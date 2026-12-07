package com.seunome.infinitelibrary;

import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureSet;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

public class ModScreens {
    public static final ScreenHandlerType<BigInventoryScreenHandler> BIG_INVENTORY = Registry.register(
            Registries.SCREEN_HANDLER,
            Identifier.of(InfiniteLibrary.MOD_ID, "big_inventory"),
            new ScreenHandlerType<>(BigInventoryScreenHandler::new, FeatureSet.empty())
    );

    public static void init() {
    }
}
