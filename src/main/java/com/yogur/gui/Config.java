package com.yogur.gui;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    public boolean enabled = true;
    public boolean hotbar = true;
    public boolean health = true;
    public boolean hunger = true;
    public boolean armor = true;
    public boolean statusEffects = true;
    public boolean equipmentHud = true;
    public DurabilityMode equipmentDurability = DurabilityMode.BAR;
    public boolean equipmentWarning = true;
    public int equipmentWarningValue = 20;
    public double equipmentWarningFraction = 0.1;
    public enum DurabilityMode { BAR, NUMERIC }
    public int topOffset = 4;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("yogurgui.json"); }
    public static Config load() {
        try {
            if (Files.exists(path())) {
                Config config = GSON.fromJson(Files.readString(path()), Config.class);
                if (config != null) {
                    if (config.equipmentDurability == null) config.equipmentDurability = DurabilityMode.BAR;
                    config.equipmentWarningValue = Math.max(1, Math.min(100, config.equipmentWarningValue));
                    config.equipmentWarningFraction = Math.max(0.01, Math.min(1.0, config.equipmentWarningFraction));
                    config.topOffset = Math.max(0, Math.min(100, config.topOffset));
                    return config;
                }
            }
        } catch (Exception e) { System.err.println("[YogurGUI] Cannot read config: " + e); }
        return new Config();
    }
    public void save() { try { Files.writeString(path(), GSON.toJson(this)); } catch (Exception e) { System.err.println("[YogurGUI] Cannot save config: " + e); } }
}
