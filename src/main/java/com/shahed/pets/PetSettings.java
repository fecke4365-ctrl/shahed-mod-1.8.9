package com.shahed.pets;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class PetSettings {
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("shahed-pets.properties");

    public static PetType petType = PetType.DOG;
    public static boolean follow = true;

    private PetSettings() {
    }

    public static void load() {
        if (!Files.exists(PATH)) {
            return;
        }
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(PATH)) {
            properties.load(input);
            petType = PetType.byId(properties.getProperty("pet", PetType.DOG.id()));
            follow = Boolean.parseBoolean(properties.getProperty("follow", "true"));
        } catch (IOException ignored) {
        }
    }

    public static void save() {
        Properties properties = new Properties();
        properties.setProperty("pet", petType.id());
        properties.setProperty("follow", Boolean.toString(follow));
        try {
            Files.createDirectories(PATH.getParent());
            try (OutputStream output = Files.newOutputStream(PATH)) {
                properties.store(output, null);
            }
        } catch (IOException ignored) {
        }
    }
}
