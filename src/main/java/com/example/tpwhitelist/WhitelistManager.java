package com.example.tpwhitelist;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public class WhitelistManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_DIR = Path.of("config", "tpwhitelist");
    private static final Path WHITELIST_FILE = CONFIG_DIR.resolve("whitelist.json");

    private Set<String> whitelist = new HashSet<>();

    public WhitelistManager() {
        load();
    }

    public boolean isWhitelisted(String playerName) {
        return whitelist.contains(playerName.toLowerCase());
    }

    public boolean addPlayer(String playerName) {
        return whitelist.add(playerName.toLowerCase());
    }

    public boolean removePlayer(String playerName) {
        return whitelist.remove(playerName.toLowerCase());
    }

    public Set<String> getWhitelist() {
        return Set.copyOf(whitelist);
    }

    public void load() {
        try {
            if (Files.exists(WHITELIST_FILE)) {
                String json = Files.readString(WHITELIST_FILE);
                whitelist = GSON.fromJson(json, new TypeToken<HashSet<String>>() {}.getType());
                if (whitelist == null) whitelist = new HashSet<>();
            }
        } catch (Exception e) {
            TpWhitelistAddon.LOG.error("Failed to load whitelist", e);
        }
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_DIR);
            Files.writeString(WHITELIST_FILE, GSON.toJson(whitelist));
        } catch (Exception e) {
            TpWhitelistAddon.LOG.error("Failed to save whitelist", e);
        }
    }
}
