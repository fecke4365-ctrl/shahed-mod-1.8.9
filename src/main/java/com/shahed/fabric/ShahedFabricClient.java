package com.shahed.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.BedBlock;

public class ShahedFabricClient implements ClientModInitializer {
    private static final ShahedEventHandler EVENT_HANDLER = new ShahedEventHandler();

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(EVENT_HANDLER::onClientTick);
    }

    public static void onBlockBreak(BlockPos pos) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }
        if (minecraft.level.getBlockState(pos).getBlock() instanceof BedBlock) {
            EVENT_HANDLER.spawnDrone(minecraft.level, pos);
            minecraft.player.displayClientMessage(Component.literal("§eШахед летит к кровати"), false);
        }
    }
}
