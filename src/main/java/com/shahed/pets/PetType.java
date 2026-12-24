package com.shahed.pets;

import net.minecraft.world.entity.EntityType;

import java.util.Locale;

public enum PetType {
    DOG("Собака", EntityType.WOLF, false),
    CAT("Кошка", EntityType.CAT, false),
    DRONE("Дроны", EntityType.ALLAY, true),
    SHAHED("Шахед", EntityType.PHANTOM, true),
    HELICOPTER("Вертолёт", EntityType.ALLAY, true);

    public final String displayName;
    public final EntityType<? extends net.minecraft.world.entity.Entity> entityType;
    public final boolean flying;

    PetType(String displayName, EntityType<? extends net.minecraft.world.entity.Entity> entityType, boolean flying) {
        this.displayName = displayName;
        this.entityType = entityType;
        this.flying = flying;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static PetType byId(String id) {
        for (PetType type : values()) {
            if (type.id().equalsIgnoreCase(id)) {
                return type;
            }
        }
        return DOG;
    }
}
