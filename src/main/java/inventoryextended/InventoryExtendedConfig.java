package inventoryextended;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class InventoryExtendedConfig {
    public static final int DEFAULT_EXTRA_ROWS = 3;
    public static final int MIN_EXTRA_ROWS = 0;
    public static final int MAX_EXTRA_ROWS = 6;
    public static final int SLOTS_PER_ROW = 9;
    public static final int PIXELS_PER_ROW = 18;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "inventoryextended.json";

    private static volatile boolean loaded = false;
    private static volatile int extraRows = DEFAULT_EXTRA_ROWS;

    private InventoryExtendedConfig() {}

    public static int extraRows() {
        if (!loaded) {
            load();
        }
        return extraRows;
    }

    public static int extraSlots() {
        return extraRows() * SLOTS_PER_ROW;
    }

    public static int extraPixels() {
        return extraRows() * PIXELS_PER_ROW;
    }

    public static synchronized void load() {
        if (loaded) {
            return;
        }
        loaded = true;

        Path configPath = resolveConfigPath();
        if (configPath == null) {
            extraRows = DEFAULT_EXTRA_ROWS;
            return;
        }

        if (Files.exists(configPath)) {
            extraRows = readFromFile(configPath, true);
        } else {
            extraRows = DEFAULT_EXTRA_ROWS;
            save(configPath, extraRows);
        }
    }

    /**
     * Reads the currently saved value from disk (for the config screen) without
     * mutating the active in-memory value used by already-initialized menus.
     */
    public static int savedExtraRows() {
        Path configPath = resolveConfigPath();
        if (configPath != null && Files.exists(configPath)) {
            return readFromFile(configPath, false);
        }
        return extraRows();
    }

    /**
     * Persists a new extraRows value to disk without changing the active
     * in-memory value. Changes take effect on the next game restart.
     */
    public static synchronized void saveExtraRows(int value) {
        int clamped = clamp(value);
        Path configPath = resolveConfigPath();
        if (configPath != null) {
            save(configPath, clamped);
        }
    }

    private static int clamp(int value) {
        return Math.max(MIN_EXTRA_ROWS, Math.min(MAX_EXTRA_ROWS, value));
    }

    private static int readFromFile(Path configPath, boolean rewriteIfMissing) {
        try (Reader reader = Files.newBufferedReader(configPath)) {
            JsonObject obj = GSON.fromJson(reader, JsonObject.class);
            if (obj != null && obj.has("extraRows")) {
                int value = obj.get("extraRows").getAsInt();
                int clamped = clamp(value);
                if (clamped != value) {
                    InventoryExtended.LOGGER.warn(
                            "extraRows value {} in {} is out of range ({}-{}), clamping to {}",
                            value, FILE_NAME, MIN_EXTRA_ROWS, MAX_EXTRA_ROWS, clamped);
                }
                return clamped;
            }
            if (rewriteIfMissing) {
                save(configPath, DEFAULT_EXTRA_ROWS);
            }
            return DEFAULT_EXTRA_ROWS;
        } catch (Exception e) {
            InventoryExtended.LOGGER.warn("Failed to read {}, using default extraRows={}: {}",
                    FILE_NAME, DEFAULT_EXTRA_ROWS, e.getMessage());
            return DEFAULT_EXTRA_ROWS;
        }
    }

    private static void save(Path configPath, int value) {
        try {
            Files.createDirectories(configPath.getParent());
            JsonObject obj = new JsonObject();
            obj.addProperty("extraRows", value);
            try (Writer writer = Files.newBufferedWriter(configPath)) {
                GSON.toJson(obj, writer);
            }
        } catch (IOException e) {
            InventoryExtended.LOGGER.warn("Failed to write config {}: {}", FILE_NAME, e.getMessage());
        }
    }

    private static Path resolveConfigPath() {
        try {
            FabricLoader loader = FabricLoader.getInstance();
            if (loader == null) {
                return null;
            }
            return loader.getConfigDir().resolve(FILE_NAME);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
