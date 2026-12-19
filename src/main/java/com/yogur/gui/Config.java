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
 public int topOffset = 4;
 public int heldTotemScale = 100;
 public int totemActivationScale = 100;
 private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
 private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("yogurgui.json"); }
 public static Config load() {
  try {
   if (Files.exists(path())) {
    Config config = GSON.fromJson(Files.readString(path()), Config.class);
    if (config != null) {
     config.topOffset = Math.max(0, Math.min(100, config.topOffset));
     config.heldTotemScale = Math.max(25, Math.min(200, config.heldTotemScale));
     config.totemActivationScale = Math.max(25, Math.min(200, config.totemActivationScale));
     return config;
    }
   }
  } catch (Exception e) { System.err.println("[YogurGUI] Cannot read config: " + e); }
  return new Config();
 }
 public void save() { try { Files.writeString(path(), GSON.toJson(this)); } catch (Exception e) { System.err.println("[YogurGUI] Cannot save config: " + e); } }
}

