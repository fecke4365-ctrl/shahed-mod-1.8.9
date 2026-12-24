package com.shahed.fabric;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class ShahedEventHandler {
    private static final double SPEED = 0.12;
    private static final int MAX_AGE = 600;

    private final List<DroneTask> tasks = new ArrayList<DroneTask>();
    private final Random random = new Random();

    public void onBlockBreak(ClientLevel world, LocalPlayer player, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof BedBlock)) {
            return;
        }

        spawnDrone(world, pos);
        player.displayClientMessage(Component.literal("§eШахед летит к кровати"), false);
    }

    private void spawnDrone(ClientLevel world, BlockPos pos) {
        double targetX = pos.getX() + 0.5;
        double targetY = pos.getY() + 0.5;
        double targetZ = pos.getZ() + 0.5;
        double angle = random.nextDouble() * Math.PI * 2.0;
        double spawnX = targetX + Math.cos(angle) * 4.0;
        double spawnY = targetY + 6.0;
        double spawnZ = targetZ + Math.sin(angle) * 4.0;

        ItemEntity icon = new ItemEntity(world, spawnX, spawnY, spawnZ, new ItemStack(Items.PAPER));
        icon.setNoGravity(true);
        icon.setDeltaMovement(0.0, 0.0, 0.0);
        icon.setPickUpDelay(32767);
        icon.setCustomName(Component.literal("Шахед"));
        tasks.add(new DroneTask(icon, targetX, targetY, targetZ));
        world.addEntity(icon);
    }

    public void onClientTick(net.minecraft.client.Minecraft minecraft) {
        if (minecraft.level == null) {
            tasks.clear();
            return;
        }

        Iterator<DroneTask> iterator = tasks.iterator();
        while (iterator.hasNext()) {
            DroneTask task = iterator.next();
            task.age++;

            ItemEntity icon = task.icon;
            if (icon.isRemoved()) {
                iterator.remove();
                continue;
            }

            double dx = task.targetX - icon.getX();
            double dy = task.targetY - icon.getY();
            double dz = task.targetZ - icon.getZ();
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

            if (distance <= 0.5 || task.age >= MAX_AGE) {
                explodeVisual(icon);
                iterator.remove();
                continue;
            }

            double step = Math.min(SPEED, distance);
            icon.setPos(
                    icon.getX() + dx / distance * step,
                    icon.getY() + dy / distance * step,
                    icon.getZ() + dz / distance * step
            );
        }
    }

    private void explodeVisual(ItemEntity icon) {
        ClientLevel world = (ClientLevel) icon.level();
        double x = icon.getX();
        double y = icon.getY();
        double z = icon.getZ();

        world.addParticle(net.minecraft.core.particles.ParticleTypes.EXPLOSION_EMITTER, x, y, z, 0.0, 0.0, 0.0);
        for (int i = 0; i < 8; i++) {
            world.addParticle(
                    net.minecraft.core.particles.ParticleTypes.EXPLOSION,
                    x + (random.nextDouble() - 0.5),
                    y + random.nextDouble(),
                    z + (random.nextDouble() - 0.5),
                    0.0,
                    0.0,
                    0.0
            );
        }
        world.playLocalSound(
                x,
                y,
                z,
                net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE.value(),
                net.minecraft.sounds.SoundSource.BLOCKS,
                1.0F,
                1.0F,
                false
        );
        icon.discard();
    }

    private static class DroneTask {
        private final ItemEntity icon;
        private final double targetX;
        private final double targetY;
        private final double targetZ;
        private int age;

        private DroneTask(ItemEntity icon, double targetX, double targetY, double targetZ) {
            this.icon = icon;
            this.targetX = targetX;
            this.targetY = targetY;
            this.targetZ = targetZ;
        }
    }
}
