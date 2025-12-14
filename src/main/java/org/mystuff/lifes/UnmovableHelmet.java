package org.mystuff.lifes;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

public class UnmovableHelmet implements CommandExecutor {

    private final String allowedUser = "DrBeast678"; // change this to your username
    private BukkitRunnable regenTask = null;
    private final JavaPlugin plugin;

    public UnmovableHelmet(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command!");
            return true;
        }

        Player player = (Player) sender;

        if (!player.getName().equalsIgnoreCase(allowedUser)) {
            player.sendMessage(ChatColor.RED + "You do not have permission to use this command!");
            return true;
        }

        // Create gold helmet
        ItemStack helmet = new ItemStack(Material.GOLDEN_HELMET);
        ItemMeta meta = helmet.getItemMeta();
        if (meta != null) {
            meta.setUnbreakable(true);
            meta.addEnchant(Enchantment.MENDING, 1, true);
            meta.addEnchant(Enchantment.UNBREAKING, 3, true);
            meta.addEnchant(Enchantment.PROTECTION, 4, true);
            meta.addEnchant(Enchantment.BINDING_CURSE,1,true);
            meta.setDisplayName(ChatColor.GOLD + "Helmet of Eternal Stillness");
            helmet.setItemMeta(meta);
        }

        // Give helmet to player
        player.getInventory().addItem(helmet);
        player.sendMessage(ChatColor.GREEN + "You received the Regenerating Gold Helmet!");

        // Start regeneration effect if helmet is worn
        if (regenTask != null) regenTask.cancel();

        regenTask = new BukkitRunnable() {
            @Override
            public void run() {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    ItemStack worn = p.getInventory().getHelmet();
                    if (worn != null && worn.getType() == Material.GOLDEN_HELMET) {
                        ItemMeta meta = worn.getItemMeta();
                        if (meta != null && meta.hasDisplayName() &&
                                meta.getDisplayName().equals(ChatColor.GOLD + "Helmet of Eternal Stillness")) {
                            // Apply effects
                            p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 40, 10, true, false, true));
                            p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 40, 10, true, false, true));
                            p.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS,40,10,true,false,true));
                        }
                    }
                }
            }
        };




        regenTask.runTaskTimer(plugin, 0, 20); // check every second
        return true;
    }
}
