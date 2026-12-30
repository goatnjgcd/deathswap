package me.deathswap;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class MenuScreen extends Screen {
    MenuScreen() {
        super(Component.literal("Death Swap"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height / 2 - 40;
        addRenderableWidget(Button.builder(
                Component.literal("On death: " + (Config.openInventory ? "Open inventory" : "Switch slot")),
                button -> {
                    Config.openInventory = !Config.openInventory;
                    Config.save();
                    rebuildWidgets();
                }).bounds(x, y, 200, 20).build());

        Button slotButton = addRenderableWidget(Button.builder(
                Component.literal("Slot: " + Config.slot),
                button -> {
                    Config.slot = Config.slot % 9 + 1;
                    Config.save();
                    rebuildWidgets();
                }).bounds(x, y + 24, 200, 20).build());
        slotButton.active = !Config.openInventory;

        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
                .bounds(x, y + 56, 200, 20).build());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
