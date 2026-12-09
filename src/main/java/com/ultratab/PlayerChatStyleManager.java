package com.ultratab;

import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.UUID;

public final class PlayerChatStyleManager {
    private final UltraTAB plugin;
    private final File file;
    private final YamlConfiguration data;

    public PlayerChatStyleManager(UltraTAB plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "player-chat-styles.yml");
        this.data = YamlConfiguration.loadConfiguration(file);
    }

    public boolean set(OfflinePlayer player, String colorName, boolean glowing) {
        ChatColor color;
        try { color = ChatColor.valueOf(colorName.toUpperCase(Locale.ROOT)); }
        catch (IllegalArgumentException ex) { return false; }
        if (!color.isColor()) return false;
        String path = player.getUniqueId().toString();
        data.set(path + ".color", color.name());
        data.set(path + ".glowing", glowing);
        return save();
    }

    public String messagePrefix(UUID playerId) {
        String path = playerId.toString();
        String name = data.getString(path + ".color");
        if (name == null) return "";
        ChatColor color;
        try { color = ChatColor.valueOf(name); }
        catch (IllegalArgumentException ex) { return ""; }
        StringBuilder prefix = new StringBuilder(color.toString());
        if (data.getBoolean(path + ".glowing", false))
            prefix.append(ChatColor.BOLD).append(ChatColor.UNDERLINE);
        return prefix.toString();
    }

    private boolean save() {
        try { data.save(file); return true; }
        catch (IOException ex) {
            plugin.getLogger().severe("Could not save player chat styles: " + ex.getMessage());
            return false;
        }
    }
}
