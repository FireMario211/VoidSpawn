package dev.firee;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

import java.io.IOException;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class Manager {
    private final VoidSpawn plugin;
    public double teleportAtY = 0;
    public int spawnIndex = -1;

    public Manager(VoidSpawn plugin) {
        this.plugin = plugin;
        plugin.getLogger().atInfo().log("Initialized Manager");
        if (load("config.json")) {
            plugin.getLogger().atInfo().log("Loaded config.json");
        } else {
            plugin.getLogger().atWarning().log("Couldn't load config.json");
        }
    }

    public boolean load(String fileName) {
        try {
            Path file = plugin.getDataDirectory().resolve(fileName);
            if (!Files.exists(file)) {
                save(fileName);
                plugin.getLogger().atInfo().log("tptoggled.json doesn't exist, creating");
                return true;
            }
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            
            BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file.toFile())));
            ConfigData data = gson.fromJson(reader, ConfigData.class);
            teleportAtY = data.teleportAtY;
            spawnIndex = data.spawnIndex;
            return true;
        } catch (IOException any) {
            return false;
        }
	}
    public boolean save(String fileName) {
        try {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            Path dataFolder = plugin.getDataDirectory();
            Path file = plugin.getDataDirectory().resolve(fileName);
            ConfigData data = new ConfigData();
            data.teleportAtY = teleportAtY;
            data.spawnIndex = spawnIndex;
            Files.createDirectories(dataFolder);
            String jsonConfig = gson.toJson(data);
            Files.writeString(file, jsonConfig);
            return true;
        } catch (IOException any) {
            return false;
        }
    }
}

