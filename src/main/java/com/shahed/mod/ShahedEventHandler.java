package com.shahed.mod;

import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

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

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.world.isRemote || event.isCanceled() || event.state.getBlock() != Blocks.bed) {
            return;
        }

        EntityPlayer player = event.getPlayer();
        spawnDrone(event.world, event.pos.getX() + 0.5, event.pos.getY() + 0.5, event.pos.getZ() + 0.5, null);
        spawnDrone(event.world, player.posX, player.posY + 1.0, player.posZ, player);
        player.addChatMessage(new ChatComponentText("§cШахед атакует!"));
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Iterator<DroneTask> iterator = tasks.iterator();
        while (iterator.hasNext()) {
            DroneTask task = iterator.next();
            task.age++;

            EntityFireworkRocket rocket = task.rocket;
            if (rocket.isDead || rocket.worldObj.isRemote) {
                iterator.remove();
                continue;
            }

            double targetX = task.targetX;
            double targetY = task.targetY;
            double targetZ = task.targetZ;

            if (task.targetPlayer != null) {
                EntityPlayer player = task.targetPlayer;
                if (player.isDead || !player.isEntityAlive() || player.worldObj != rocket.worldObj) {
                    rocket.setDead();
                    iterator.remove();
                    continue;
                }
                targetX = player.posX;
                targetY = player.posY + 1.0;
                targetZ = player.posZ;
            }

            double dx = targetX - rocket.posX;
            double dy = targetY - rocket.posY;
            double dz = targetZ - rocket.posZ;
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

            if (distance <= 1.25 || task.age >= MAX_AGE) {
                explode(rocket);
                iterator.remove();
                continue;
            }

            rocket.motionX = dx / distance * SPEED;
            rocket.motionY = dy / distance * SPEED;
            rocket.motionZ = dz / distance * SPEED;
        }
    }

    private void spawnDrone(World world, double targetX, double targetY, double targetZ, EntityPlayer targetPlayer) {
        double angle = random.nextDouble() * Math.PI * 2.0;
        double spawnX = targetX + Math.cos(angle) * 8.0;
        double spawnY = targetY + 6.0;
        double spawnZ = targetZ + Math.sin(angle) * 8.0;

        ItemStack firework = new ItemStack(Items.fireworks);
        NBTTagCompound fireworks = new NBTTagCompound();
        fireworks.setByte("Flight", (byte) 10);
        NBTTagCompound tag = new NBTTagCompound();
        tag.setTag("Fireworks", fireworks);
        firework.setTagCompound(tag);

        EntityFireworkRocket rocket = new EntityFireworkRocket(world, spawnX, spawnY, spawnZ, firework);
        rocket.setCustomNameTag("Шахед");
        tasks.add(new DroneTask(rocket, targetPlayer, targetX, targetY, targetZ));
        world.spawnEntityInWorld(rocket);
    }

    private static void explode(EntityFireworkRocket rocket) {
        if (!rocket.worldObj.isRemote) {
            rocket.worldObj.newExplosion(rocket, rocket.posX, rocket.posY, rocket.posZ, EXPLOSION_POWER, false, false);
        }
        rocket.setDead();
    }

    private static class DroneTask {
        private final EntityFireworkRocket rocket;
        private final EntityPlayer targetPlayer;
        private final double targetX;
        private final double targetY;
        private final double targetZ;
        private int age;

        private DroneTask(EntityFireworkRocket rocket, EntityPlayer targetPlayer, double targetX, double targetY, double targetZ) {
            this.rocket = rocket;
            this.targetPlayer = targetPlayer;
            this.targetX = targetX;
            this.targetY = targetY;
            this.targetZ = targetZ;
        }
    }
}
