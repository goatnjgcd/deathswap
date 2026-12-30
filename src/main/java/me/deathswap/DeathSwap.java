package me.deathswap;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.player.Player;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class DeathSwap implements ClientModInitializer {
    // distance in blocks
    private static final double RADIUS = 10.0;

    // players already seen dead, so each death triggers only once
    private final Set<UUID> dead = new HashSet<>();

    private KeyMapping menuKey;

    @Override
    public void onInitializeClient() {
        Config.load();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.deathswap.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft client) {
        if (client.player == null || client.level == null) {
            dead.clear();
            return;
        }
        while (menuKey.consumeClick()) {
            if (client.screen == null) client.setScreen(new MenuScreen());
        }
        for (Player other : client.level.players()) {
            if (other == client.player) continue;
            if (!other.isDeadOrDying()) {
                dead.remove(other.getUUID());
                continue;
            }
            if (dead.add(other.getUUID())
                    && client.player.isAlive()
                    && client.player.distanceToSqr(other) <= RADIUS * RADIUS) {
                react(client);
            }
        }
    }

    private void react(Minecraft client) {
        // do nothing if a chat, chest or menu is already open
        if (client.screen != null) return;
        if (Config.openInventory) {
            client.setScreen(new InventoryScreen(client.player));
        } else {
            client.player.getInventory().setSelectedSlot(Config.slot - 1); // slots count from 0
        }
    }
}
