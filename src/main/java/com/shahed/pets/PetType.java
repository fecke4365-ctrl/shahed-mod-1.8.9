package com.shahed.pets;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.Locale;

public enum PetType {
    DOG("Собака", EntityType.WOLF, null, false),
    CAT("Кошка", EntityType.CAT, null, false),
    DRUNY("Друны", null, Items.FIREWORK_ROCKET, true),
    SHAHED("Шахед", null, Items.PAPER, true),
    HELICOPTER("Вертолёт", null, Items.MINECART, true);

    public final String displayName;
    public final EntityType<? extends Entity> entityType;
    public final Item item;
    public final boolean flying;

    PetType(String displayName, EntityType<? extends Entity> entityType, Item item, boolean flying) {
        this.displayName = displayName;
        this.entityType = entityType;
        this.item = item;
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
