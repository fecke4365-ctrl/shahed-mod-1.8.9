package com.shahed.pets;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class PetsConfigScreen extends Screen {
    private final Screen parent;

    public PetsConfigScreen(Screen parent) {
        super(Component.literal("Shahed Pets"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int y = 35;
        for (PetType type : PetType.values()) {
            String marker = PetSettings.petType == type ? " ✓" : "";
            addButton(Component.literal(type.displayName + marker), y, button -> {
                PetSettings.petType = type;
                PetSettings.save();
                rebuild();
            });
            y += 24;
        }

        addButton(Component.literal("Следовать: " + (PetSettings.follow ? "вкл" : "выкл")), y, button -> {
            PetSettings.follow = !PetSettings.follow;
            PetSettings.save();
            rebuild();
        });
        y += 24;

        addButton(Component.literal("Назад"), y, button -> onClose());
    }

    private void addButton(Component label, int y, Button.OnPress onPress) {
        addRenderableWidget(Button.builder(label, onPress)
                .bounds(this.width / 2 - 100, y, 200, 20)
                .build());
    }

    private void rebuild() {
        clearWidgets();
        init();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFF);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(parent);
        }
    }
}
