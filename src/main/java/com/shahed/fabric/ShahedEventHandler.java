package com.shahed.fabric;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class ShahedEventHandler {
    private static final double SPEED = 0.55;
    private static final float EXPLOSION_POWER = 2.0F;
    private static final int MAX_AGE = 100;

    private final List<DroneTask> tasks = new ArrayList<DroneTask>();
    private final Random random = new Random();

    public void onBlockBreak(Level world, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (!(world instanceof ServerLevel serverLevel) || !(state.getBlock() instanceof BedBlock)) {
            return;
        }

        spawnDrone(serverLevel, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, null);
        spawnDrone(serverLevel, player.getX(), player.getY() + 1.0, player.getZ(), player);
        player.displayClientMessage(Component.literal("§cШахед атакует!"), false);
    }

    public void onServerTick() {
        Iterator<DroneTask> iterator = tasks.iterator();
        while (iterator.hasNext()) {
            DroneTask task = iterator.next();
            task.age++;

            FireworkRocketEntity rocket = task.rocket;
            if (rocket.level().isClientSide()) {
                iterator.remove();
                continue;
            }
            if (rocket.isRemoved()) {
                explode(rocket);
                iterator.remove();
                continue;
            }

            double targetX = task.targetX;
            double targetY = task.targetY;
            double targetZ = task.targetZ;

            if (task.targetPlayer != null) {
                Player player = task.targetPlayer;
                if (player.isRemoved() || !player.isAlive() || player.level() != rocket.level()) {
                    rocket.discard();
                    iterator.remove();
                    continue;
                }
                targetX = player.getX();
                targetY = player.getY() + 1.0;
                targetZ = player.getZ();
            }

            double dx = targetX - rocket.getX();
            double dy = targetY - rocket.getY();
            double dz = targetZ - rocket.getZ();
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

            if (distance <= 1.25 || task.age >= MAX_AGE) {
                explode(rocket);
                iterator.remove();
                continue;
            }

            rocket.setDeltaMovement(new Vec3(dx / distance * SPEED, dy / distance * SPEED, dz / distance * SPEED));
        }
    }

    private void spawnDrone(ServerLevel world, double targetX, double targetY, double targetZ, Player targetPlayer) {
        double angle = random.nextDouble() * Math.PI * 2.0;
        double spawnX = targetX + Math.cos(angle) * 8.0;
        double spawnY = targetY + 6.0;
        double spawnZ = targetZ + Math.sin(angle) * 8.0;

        FireworkRocketEntity rocket = new FireworkRocketEntity(world, spawnX, spawnY, spawnZ, new ItemStack(Items.FIREWORK_ROCKET));
        rocket.setCustomName(Component.literal("Шахед"));
        tasks.add(new DroneTask(rocket, targetPlayer, targetX, targetY, targetZ));
        world.addFreshEntity(rocket);
    }

    private static void explode(FireworkRocketEntity rocket) {
        Level world = rocket.level();
        if (!world.isClientSide()) {
            world.explode(rocket, rocket.getX(), rocket.getY(), rocket.getZ(), EXPLOSION_POWER, Level.ExplosionInteraction.NONE);
        }
        rocket.discard();
    }

    private static class DroneTask {
        private final FireworkRocketEntity rocket;
        private final Player targetPlayer;
        private final double targetX;
        private final double targetY;
        private final double targetZ;
        private int age;

        private DroneTask(FireworkRocketEntity rocket, Player targetPlayer, double targetX, double targetY, double targetZ) {
            this.rocket = rocket;
            this.targetPlayer = targetPlayer;
            this.targetX = targetX;
            this.targetY = targetY;
            this.targetZ = targetZ;
        }
    }
}
