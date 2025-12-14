package org.mystuff.lifes;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SetHeartsCommand implements CommandExecutor {

    private final String allowedUser = "DrBeast678"; // Change to your Minecraft username

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        // Only allow the specific username to use the command
        if (!sender.getName().equalsIgnoreCase(allowedUser)) {
            sender.sendMessage(ChatColor.RED + "You do not have permission to use this command!");
            return true;
        }

        // Check that a player name is specified
        if (args.length != 1) {
            sender.sendMessage(ChatColor.RED + "Usage: /sethearts <player>");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[0]);

        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Player not found!");
            return true;
        }

        // Set the target's max health to 20 (10 hearts)
        target.getAttribute(Attribute.MAX_HEALTH).setBaseValue(20.0);
        target.setHealth(20.0); // restore to full health

        sender.sendMessage(ChatColor.GREEN + "Set " + target.getName() + "'s health to 10 hearts!");
        target.sendMessage(ChatColor.YELLOW + "Your max health has been set to 10 hearts!");

        return true;
    }
}
