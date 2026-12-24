package com.shahed.pets;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.Locale;

public enum PetType {
    DOG("Собака", Items.WOLF_SPAWN_EGG),
    CAT("Кошка", Items.CAT_SPAWN_EGG),
    DRONE("Дрон", Items.FIREWORK_ROCKET),
    SHAHED("Шахед", Items.PAPER),
    HELICOPTER("Вертолёт", Items.MINECART);

    public final String displayName;
    public final Item item;

    PetType(String displayName, Item item) {
        this.displayName = displayName;
        this.item = item;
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
