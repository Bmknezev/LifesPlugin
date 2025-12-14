package org.mystuff.lifes;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.enchantments.Enchantment;
import org.jetbrains.annotations.NotNull;

public class KnockbackStickCommand implements CommandExecutor {

    private final String allowedUser = "DrBeast678"; // change this to your username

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

        // Create the stick
        ItemStack stick = new ItemStack(Material.STICK, 1);
        stick.addUnsafeEnchantment(Enchantment.KNOCKBACK, 15);

        player.getInventory().addItem(stick);
        player.sendMessage(ChatColor.GREEN + "You received a Knockback 15 stick!");

        return true;
    }
}
