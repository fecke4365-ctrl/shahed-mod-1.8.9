package com.shahed.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.client.player.ClientPlayerBlockBreakEvents;

public class ShahedFabricClient implements ClientModInitializer {
    private static final ShahedEventHandler EVENT_HANDLER = new ShahedEventHandler();

    @Override
    public void onInitializeClient() {
        ClientPlayerBlockBreakEvents.AFTER.register(EVENT_HANDLER::onBlockBreak);
        ClientTickEvents.END_CLIENT_TICK.register(EVENT_HANDLER::onClientTick);
    }
}
