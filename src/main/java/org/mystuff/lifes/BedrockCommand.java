package org.mystuff.lifes;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class BedrockCommand implements CommandExecutor {

    private final String allowedUser = "DrBeast678"; // change to your username

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {

        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command!");
            return true;
        }

        Player player = (Player) sender;

        if (!player.getName().equalsIgnoreCase(allowedUser)) {
            player.sendMessage(ChatColor.RED + "You do not have permission to use this command!");
            return true;
        }

        // Give 64 bedrock
        ItemStack bedrock = new ItemStack(Material.BEDROCK, 64);
        player.getInventory().addItem(bedrock);

        player.sendMessage(ChatColor.GREEN + "You have been given 64 bedrock!");
        return true;
    }
}
