package org.mystuff.lifes;


import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.jetbrains.annotations.NotNull;

public class GoldHelmetCommand implements CommandExecutor {

    private boolean effectsEnabled = false;


    private final String allowedUser = "DrBeast678";
    private BukkitRunnable regenTask = null;
    private final JavaPlugin plugin;

    public GoldHelmetCommand(JavaPlugin plugin) {
        this.plugin = plugin;
    }


    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {

        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command!");
            return true;
        }

        Player player = (Player) sender;

        if (!player.getName().equalsIgnoreCase(allowedUser)) {
            player.sendMessage(ChatColor.RED + "You do not have permission!");
            return true;
        }

        // --- Toggle ---
        effectsEnabled = !effectsEnabled;

        if (effectsEnabled) {
            player.sendMessage(ChatColor.GREEN + "God mode ON");

            // Start giving effects
            if (regenTask != null) regenTask.cancel();

            regenTask = new BukkitRunnable() {
                @Override
                public void run() {
                    player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 40, 10, true, false, true));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 40, 10, true, false, true));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION,40,10,true,false,true));
                }
            };

            regenTask.runTaskTimer(plugin, 0, 20);
        }
        else {
            player.sendMessage(ChatColor.RED + "God mode OFF");

            // Disable effects
            if (regenTask != null) {
                regenTask.cancel();
                regenTask = null;
            }
        }

        return true;
    }

}
