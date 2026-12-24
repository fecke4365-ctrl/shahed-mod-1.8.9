package com.shahed.pets;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

public class PetFollowHandler {
    private static final double SPEED = 0.25;
    private static final double RIGHT_OFFSET = 1.5;

    private Entity currentPet;
    private PetType currentType;

    public void onClientTick(Minecraft minecraft) {
        if (minecraft.level == null || minecraft.player == null) {
            clearPet();
            return;
        }

        PetType selectedType = PetSettings.petType;
        if (currentPet == null || currentPet.isRemoved() || currentPet.level() != minecraft.level || currentType != selectedType) {
            clearPet();
            spawnPet(minecraft, selectedType);
        }

        if (currentPet == null || !PetSettings.follow) {
            return;
        }

        double yaw = minecraft.player.getYRot() * Math.PI / 180.0;
        double targetX = minecraft.player.getX() - Math.cos(yaw) * RIGHT_OFFSET;
        double targetY = minecraft.player.getY() + (currentType.flying ? 1.0 : 0.0);
        double targetZ = minecraft.player.getZ() - Math.sin(yaw) * RIGHT_OFFSET;
        double dx = targetX - currentPet.getX();
        double dy = targetY - currentPet.getY();
        double dz = targetZ - currentPet.getZ();
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

        if (distance > 16.0) {
            currentPet.setPos(targetX, targetY, targetZ);
            return;
        }
        if (distance <= 0.25) {
            return;
        }

        double step = Math.min(SPEED, distance);
        currentPet.setPos(
                currentPet.getX() + dx / distance * step,
                currentPet.getY() + dy / distance * step,
                currentPet.getZ() + dz / distance * step
        );
    }

    private void spawnPet(Minecraft minecraft, PetType type) {
        double yaw = minecraft.player.getYRot() * Math.PI / 180.0;
        double spawnX = minecraft.player.getX() - Math.cos(yaw) * RIGHT_OFFSET;
        double spawnY = minecraft.player.getY() + (type.flying ? 1.0 : 0.0);
        double spawnZ = minecraft.player.getZ() - Math.sin(yaw) * RIGHT_OFFSET;

        Entity pet;
        if (type.block != null) {
            Display.ItemDisplay display = new Display.ItemDisplay(EntityType.ITEM_DISPLAY, minecraft.level);
            display.getSlot(0).set(new ItemStack(type.block.asItem()));
            display.setNoGravity(true);
            pet = display;
        } else {
            pet = type.entityType.create(minecraft.level, EntitySpawnReason.MOB_SUMMONED);
            if (pet == null) {
                return;
            }
            if (pet instanceof Mob mob) {
                mob.setNoAi(true);
            }
            pet.setNoGravity(false);
        }

        pet.setInvulnerable(true);
        pet.setCustomName(Component.literal(type.displayName));
        pet.setPos(spawnX, spawnY, spawnZ);
        minecraft.level.addEntity(pet);
        currentPet = pet;
        currentType = type;
    }

    private void clearPet() {
        if (currentPet != null) {
            currentPet.discard();
            currentPet = null;
            currentType = null;
        }
    }
}
