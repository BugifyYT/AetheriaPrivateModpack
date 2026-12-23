package com.aetheria.lock.ui;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/** Reads (never writes) the modpack version and playtime the Aetheria launcher keeps in instance.cfg. */
public final class LauncherInfo {
    private LauncherInfo() {
    }

    public static String line(File gameDirectory, String minecraftVersion) {
        String version = "", seconds = "";
        try {
            File instance = gameDirectory.getCanonicalFile().getParentFile();
            for (String line : Files.readAllLines(new File(instance, "instance.cfg").toPath(), StandardCharsets.UTF_8)) {
                if (line.startsWith("ManagedPackVersionName=")) version = line.substring(23).trim();
                if (line.startsWith("totalTimePlayed=")) seconds = line.substring(16).trim();
            }
        } catch (IOException | RuntimeException ignored) {
            // Not started by the launcher: show the Minecraft version only.
        }
        StringBuilder text = new StringBuilder(version.matches("[\\w.+-]{1,24}")
                ? "Modpack " + version + " on Minecraft " + minecraftVersion
                : "Minecraft " + minecraftVersion);
        if (seconds.matches("\\d{1,12}")) {
            long minutes = Long.parseLong(seconds) / 60;
            long amount = minutes >= 60 ? minutes / 60 : minutes;
            if (amount > 0) {
                text.append(", played for ").append(amount).append(minutes >= 60 ? " hour" : " minute")
                        .append(amount == 1 ? "" : "s");
            }
        }
        return text.toString();
    }
}
