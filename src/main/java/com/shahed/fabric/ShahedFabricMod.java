package com.shahed.fabric;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

public class ShahedFabricMod implements ModInitializer {
    public static final String MOD_ID = "shahed";
    public static Item SHAHED_ICON;

    @Override
    public void onInitialize() {
        SHAHED_ICON = Registry.register(
                BuiltInRegistries.ITEM,
                Identifier.fromNamespaceAndPath(MOD_ID, "shahed_icon"),
                new Item(new Item.Properties())
        );
    }
}
