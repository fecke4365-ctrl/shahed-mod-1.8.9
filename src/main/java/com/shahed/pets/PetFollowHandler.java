package com.shahed.pets;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public class PetFollowHandler {
    private static final double SPEED = 0.25;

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

        double targetY = minecraft.player.getY() + (currentType.flying ? 1.0 : 0.0);
        double dx = minecraft.player.getX() - currentPet.getX();
        double dy = targetY - currentPet.getY();
        double dz = minecraft.player.getZ() - currentPet.getZ();
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

        if (distance > 16.0) {
            currentPet.setPos(minecraft.player.getX() + 1.0, targetY, minecraft.player.getZ() + 1.0);
            return;
        }
        if (distance <= 1.5) {
            return;
        }

        double step = Math.min(SPEED, distance - 1.0);
        currentPet.setPos(
                currentPet.getX() + dx / distance * step,
                currentPet.getY() + dy / distance * step,
                currentPet.getZ() + dz / distance * step
        );
    }

    private void spawnPet(Minecraft minecraft, PetType type) {
        Entity pet;
        if (type.item != null) {
            ItemEntity icon = new ItemEntity(
                    minecraft.level,
                    minecraft.player.getX() + 1.0,
                    minecraft.player.getY() + 1.0,
                    minecraft.player.getZ() + 1.0,
                    new ItemStack(type.item)
            );
            icon.setNoGravity(true);
            icon.setDeltaMovement(0.0, 0.0, 0.0);
            icon.setPickUpDelay(32767);
            pet = icon;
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
        pet.setPos(
                minecraft.player.getX() + 1.0,
                minecraft.player.getY() + (type.flying ? 1.0 : 0.0),
                minecraft.player.getZ() + 1.0
        );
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
