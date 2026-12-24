package com.shahed.pets;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.Locale;

public enum PetType {
    DOG("Собака", EntityType.WOLF, null, false),
    CAT("Кошка", EntityType.CAT, null, false),
    DRUNY("Друны", null, Blocks.BARRIER, true),
    SHAHED("Шахед", null, Blocks.STRUCTURE_BLOCK, true),
    HELICOPTER("Вертолёт", null, Blocks.COMMAND_BLOCK, true);

    public final String displayName;
    public final EntityType<? extends Entity> entityType;
    public final Block block;
    public final boolean flying;

    PetType(String displayName, EntityType<? extends Entity> entityType, Block block, boolean flying) {
        this.displayName = displayName;
        this.entityType = entityType;
        this.block = block;
        this.flying = flying;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static PetType byId(String id) {
        if (id.equalsIgnoreCase("drone")) {
            return DRUNY;
        }
        for (PetType type : values()) {
            if (type.id().equalsIgnoreCase(id)) {
                return type;
            }
        }
        return DOG;
    }
}
