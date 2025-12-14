package org.mystuff.lifes;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class SmiteCommand implements CommandExecutor {

    private final String allowedUser = "DrBeast678"; // Change this to the allowed username

    @Override
    public boolean onCommand(CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {

        // Only allow the specific username
        if (!sender.getName().equalsIgnoreCase(allowedUser)) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to use this command!");
            return true;
        }

        // Check for target player
        if (args.length != 1) {
            sender.sendMessage(ChatColor.RED + "Usage: /smite <player>");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[0]);

        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Player not found!");
            return true;
        }

        // Strike lightning at the target
        target.getWorld().strikeLightning(target.getLocation());
        sender.sendMessage(ChatColor.GREEN + "You have smitten " + target.getName() + "!");
        return true;
    }
}
