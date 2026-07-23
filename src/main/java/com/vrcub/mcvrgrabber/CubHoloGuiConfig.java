package com.vrcub.mcvrgrabber;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class CubHoloGuiConfig {
    private static final String KEY_MOD_ENABLED = "modEnabled";
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("cubhologui.properties");
    private static boolean modEnabled = true;

    private CubHoloGuiConfig() {
    }

    public static void load() {
        if (!Files.exists(FILE)) {
            return;
        }
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(FILE)) {
            properties.load(input);
            modEnabled = Boolean.parseBoolean(properties.getProperty(KEY_MOD_ENABLED, "true"));
        } catch (IOException ignored) {
        }
    }

    public static void save() {
        Properties properties = new Properties();
        properties.setProperty(KEY_MOD_ENABLED, Boolean.toString(modEnabled));
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream output = Files.newOutputStream(FILE)) {
                properties.store(output, "CubHoloGUI config");
            }
        } catch (IOException ignored) {
        }
    }

    public static boolean isModEnabled() {
        return modEnabled;
    }

    public static void setModEnabled(boolean enabled) {
        modEnabled = enabled;
    }
}
