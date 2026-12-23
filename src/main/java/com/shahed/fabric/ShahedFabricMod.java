package com.shahed.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public class ShahedFabricMod implements ModInitializer {
    public static final String MOD_ID = "shahed";

    private final ShahedEventHandler eventHandler = new ShahedEventHandler();

    @Override
    public void onInitialize() {
        PlayerBlockBreakEvents.AFTER.register(eventHandler::onBlockBreak);
        ServerTickEvents.END_SERVER_TICK.register(server -> eventHandler.onServerTick());
    }
}
