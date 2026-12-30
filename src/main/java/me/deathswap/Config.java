package me.deathswap;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

// saved as config/deathswap.txt: 0 = open inventory, 1-9 = hotbar slot
final class Config {
    static boolean openInventory = false;
    static int slot = 9;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("deathswap.txt");
    }

    static void load() {
        try {
            int value = Integer.parseInt(Files.readString(file()).trim());
            openInventory = value == 0;
            if (value >= 1 && value <= 9) slot = value;
        } catch (IOException | NumberFormatException e) {
            // no saved choice yet: keep the defaults
        }
    }

    static void save() {
        try {
            Files.writeString(file(), Integer.toString(openInventory ? 0 : slot));
        } catch (IOException e) {
            System.err.println("Death Swap could not save its setting: " + e);
        }
    }
}
