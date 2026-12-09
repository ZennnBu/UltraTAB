package com.ultratab.commands;

import com.ultratab.UltraTAB;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class SpawnCommand implements CommandExecutor {
    private final UltraTAB plugin;
    public SpawnCommand(UltraTAB plugin) { this.plugin = plugin; }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by a player.");
            return true;
        }
        if (command.getName().equalsIgnoreCase("setspawn")) {
            if (!player.hasPermission("ultratab.setspawn")) {
                player.sendMessage(plugin.color("&cYou don't have permission."));
                return true;
            }
            player.sendMessage(plugin.color(plugin.spawnManager().set(player.getLocation())
                    ? "&aSpawn location saved." : "&cCould not save spawn location."));
            return true;
        }
        player.sendMessage(plugin.color(plugin.spawnManager().teleport(player)
                ? "&aTeleported to spawn." : "&cSpawn is not set yet."));
        return true;
    }
}
