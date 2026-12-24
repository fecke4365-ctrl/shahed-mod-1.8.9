package com.shahed.pets;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public class PetFollowHandler {
    private static final double SPEED = 0.25;

    private ItemEntity currentPet;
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

        double dx = minecraft.player.getX() - currentPet.getX();
        double dy = minecraft.player.getY() + 0.5 - currentPet.getY();
        double dz = minecraft.player.getZ() - currentPet.getZ();
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

        if (distance > 16.0) {
            currentPet.setPos(minecraft.player.getX() + 1.0, minecraft.player.getY() + 1.0, minecraft.player.getZ() + 1.0);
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
        ItemEntity pet = new ItemEntity(
                minecraft.level,
                minecraft.player.getX() + 1.0,
                minecraft.player.getY() + 1.0,
                minecraft.player.getZ() + 1.0,
                new ItemStack(type.item)
        );
        pet.setNoGravity(true);
        pet.setDeltaMovement(0.0, 0.0, 0.0);
        pet.setPickUpDelay(32767);
        pet.setCustomName(Component.literal(type.displayName));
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
