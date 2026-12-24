package com.shahed.pets;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class ShahedPetsClient implements ClientModInitializer {
    private static final PetFollowHandler HANDLER = new PetFollowHandler();

    @Override
    public void onInitializeClient() {
        PetSettings.load();
        ClientTickEvents.END_CLIENT_TICK.register(HANDLER::onClientTick);
    }
}
