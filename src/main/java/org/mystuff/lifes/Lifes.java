package org.mystuff.lifes;

import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.world.LootGenerateEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;



import java.util.Arrays;
import java.util.UUID;

public class Lifes extends JavaPlugin implements Listener {

    private static final double DEFAULT_MAX_HEALTH = 20.0;           // 10 hearts
    private static final double MIN_MAX_HEALTH_AFTER_FULL_SACRIFICE = 0.5; // tiny max hp baseline

    private ItemStack lifeCrystal;
    private FileConfiguration config;


    // Loot table -> chance mapping for Life Crystal drops
    // Keys are full loot table names like "minecraft:chests/ancient_city"
    private static final Map<String, Double> LIFE_CRYSTAL_LOOT_CHANCES = new HashMap<>();

    static {
            // Ancient city – 25%
            LIFE_CRYSTAL_LOOT_CHANCES.put("minecraft:chests/ancient_city", 0.25);
    // Woodland mansion – 15%
        LIFE_CRYSTAL_LOOT_CHANCES.put("minecraft:chests/woodland_mansion", 0.15);
    // buired treasure
        LIFE_CRYSTAL_LOOT_CHANCES.put("minecraft:chests/buried_treasure", 0.10);


    //6.7%
    // Stronghold library
        LIFE_CRYSTAL_LOOT_CHANCES.put("minecraft:chests/stronghold_library", 0.067);
    // Bastion treasure
        LIFE_CRYSTAL_LOOT_CHANCES.put("minecraft:chests/bastion_treasure", 0.067);
    // Desert pyramid
        LIFE_CRYSTAL_LOOT_CHANCES.put("minecraft:chests/desert_pyramid", 0.067);
    // End city treasure
        LIFE_CRYSTAL_LOOT_CHANCES.put("minecraft:chests/end_city_treasure", 0.067);
    //shipwrck treasure
        LIFE_CRYSTAL_LOOT_CHANCES.put("minecraft:chests/shipwreck_treasure", 0.067);
    //simple dungeon
        LIFE_CRYSTAL_LOOT_CHANCES.put("minecraft:chests/simple_dungeon", 0.067);
    //nether fortress
        LIFE_CRYSTAL_LOOT_CHANCES.put("minecraft:chests/nether_bridge", 0.067);
    //pillager outpost
        LIFE_CRYSTAL_LOOT_CHANCES.put("minecraft:chests/pillager_outpost", 0.067);
    //jungle
        LIFE_CRYSTAL_LOOT_CHANCES.put("minecraft:chests/jungle_temple", 0.067);
    //igloo
        LIFE_CRYSTAL_LOOT_CHANCES.put("minecraft:chests/igloo_chest", 0.067);

    // low
    //ruined portal
        LIFE_CRYSTAL_LOOT_CHANCES.put("minecraft:chests/ruined_portal", 0.03);
    //mineshaft
        LIFE_CRYSTAL_LOOT_CHANCES.put("minecraft:chests/abandoned_mineshaft", 0.02);


    //trial chambers
        LIFE_CRYSTAL_LOOT_CHANCES.put("minecraft:chests/trial_chambers/reward", 0.20);
        LIFE_CRYSTAL_LOOT_CHANCES.put("minecraft:chests/trial_chambers/supply", 0.067);
        LIFE_CRYSTAL_LOOT_CHANCES.put("minecraft:chests/trial_chambers/ominous", 0.40);
}

    private boolean isKingly(Player player) {
        return player.getName().equalsIgnoreCase("kingly7");
    }


    @Override
    public void onEnable() {
        saveResource("config.yml", /* replace */ false);
        saveDefaultConfig();
        config = getConfig();

        createLifeCrystal();

        // Register this plugin's own event handlers (join, death)
        Bukkit.getPluginManager().registerEvents(this, this);

        // Register loot and life crystal usage listeners
        registerLootListener();
        registerLifeCrystalUseListener();
        registerResetHealthCommand();

        // Reapply stored max health to any online players (e.g., on /reload)
        for (Player player : Bukkit.getOnlinePlayers()) {
            double storedMax = getStoredMaxHealth(player);
            applyMaxHealth(player, storedMax);
        }

        // Register devil-admin heart donation command
        registerDevilDealCommand();

        this.getCommand("smite").setExecutor(new SmiteCommand());
        this.getCommand("bedrock").setExecutor(new BedrockCommand());
        this.getCommand("goldhelmet").setExecutor(new GoldHelmetCommand(this));
        this.getCommand("knockbackstick").setExecutor(new KnockbackStickCommand());
        this.getCommand("UnmovableHelmet").setExecutor(new UnmovableHelmet(this));



    }



    // --- Core mechanics: one life -> spectator on death ---

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        Bukkit.broadcastMessage("DEBUG: " + event.getEntity().getName() + " died");

        // Reset their stored max health so future donations start from 0
        storeMaxHealth(player, 0.0);

        // One-life rule: any death sends them to spectator after the death completes
        Bukkit.getScheduler().runTask(this, () -> {
            player.setGameMode(GameMode.SPECTATOR);
        });
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        double storedMax = getStoredMaxHealth(player);
        applyMaxHealth(player, storedMax);
    }

    // --- Life Crystal item setup & usage ---

    private void createLifeCrystal() {
        lifeCrystal = new ItemStack(Material.AMETHYST_SHARD);
        ItemMeta meta = lifeCrystal.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("§d§lLife Crystal");
            meta.setLore(Arrays.asList(
                    "§7A rare artifact found in the Deep Dark.",
                    "§aRight-click to gain +3 Heart"
            ));
            lifeCrystal.setItemMeta(meta);
        }
    }

    private void registerLootListener() {
        Bukkit.getPluginManager().registerEvents(new Listener() {
            @EventHandler
            public void onLoot(LootGenerateEvent event) {
                NamespacedKey key = event.getLootTable().getKey();
                if (key == null) {
                    return;
                }

                String fullKey = key.toString(); // e.g. "minecraft:chests/ancient_city"

                // Optional debug to see what tables are firing:
                // Bukkit.broadcastMessage("DEBUG LootGenerateEvent: " + fullKey);

                Double chance = LIFE_CRYSTAL_LOOT_CHANCES.get(fullKey);
                if (chance == null) {
                    // This loot table isn't configured to drop Life Crystals
                    return;
                }

                if (Math.random() < chance) {
                    event.getLoot().add(lifeCrystal.clone());

                    // Optional debug:
                    // Bukkit.broadcastMessage("DEBUG: Added Life Crystal to " + fullKey + " (chance " + chance + ")");
                }
            }
        }, this);
    }


    private void registerLifeCrystalUseListener() {
        Bukkit.getPluginManager().registerEvents(new Listener() {
            @EventHandler
            public void onUse(PlayerInteractEvent event) {
                ItemStack item = event.getItem();
                if (item == null) return;
                if (!item.isSimilar(lifeCrystal)) return;

                Player player = event.getPlayer();

                double bonus = 0.0;
                if (isKingly(player)) {
                    bonus = 2.0; // +1 extra heart = +2 health
                }

                double currentMax = getStoredMaxHealth(player);
                double newMax = currentMax + 6.0 + bonus; // normal +3 hearts = 6 health, plus extra if Kingly7

                applyMaxHealth(player, newMax);
                storeMaxHealth(player, newMax);

                player.sendMessage("§dYou feel your life force grow stronger... §a(+3 Heart)");
                // Consume one crystal
                item.setAmount(item.getAmount() - 1);
                event.setCancelled(true);
            }
        }, this);
    }

    // --- Devil-admin heart donation command (/devildeal) ---

    private void registerResetHealthCommand() {
        if (getCommand("resethealth") == null) {
            getLogger().warning("Command 'resethealth' is not defined in plugin.yml.");
            return;
        }

        getCommand("resethealth").setExecutor((sender, command, label, args) -> {
            // Only allow OPs to run this
            if (!sender.isOp()) {
                sender.sendMessage("§cOnly server operators can reset player health.");
                return true;
            }

            for (Player player : Bukkit.getOnlinePlayers()) {
                double defaultHealth = DEFAULT_MAX_HEALTH;

                // Apply max health and store in config
                applyMaxHealth(player, defaultHealth);
                storeMaxHealth(player, defaultHealth);

                // Set current health to full
                player.setHealth(defaultHealth);
            }

            Bukkit.broadcastMessage("§aAll players' max health has been reset to full!");
            sender.sendMessage("§aYou have reset all players' max health.");
            return true;
        });
    }



    private void registerDevilDealCommand() {
        if (getCommand("devildeal") == null) {
            getLogger().warning("Command 'devildeal' is not defined in plugin.yml.");
            return;
        }

        getCommand("devildeal").setExecutor((sender, command, label, args) -> {
            if (!sender.hasPermission("lifesplugin.devil")) {
                sender.sendMessage("§cOnly the devil may seal such deals.");
                return true;
            }

            if (args.length != 3) {
                sender.sendMessage("§cUsage: /devildeal <fromPlayer> <toPlayer> <hearts>");
                return true;
            }

            Player from = Bukkit.getPlayer(args[0]);
            Player to   = Bukkit.getPlayer(args[1]);

            if (from == null) {
                sender.sendMessage("§cDonor player '" + args[0] + "' is not online.");
                return true;
            }
            if (to == null) {
                sender.sendMessage("§cTarget player '" + args[1] + "' is not online.");
                return true;
            }

            if (from.getUniqueId().equals(to.getUniqueId())) {
                sender.sendMessage("§cThe devil refuses pointless deals. You cannot donate hearts to yourself.");
                return true;
            }

            if (from.getGameMode() == GameMode.SPECTATOR) {
                sender.sendMessage("§cThe dead have no hearts left to bargain with.");
                return true;
            }

            int heartsRequested;
            try {
                heartsRequested = Integer.parseInt(args[2]);
            } catch (NumberFormatException e) {
                sender.sendMessage("§cHearts must be a whole number.");
                return true;
            }

            if (heartsRequested <= 0) {
                sender.sendMessage("§cHearts must be a positive number.");
                return true;
            }

            double donorMax      = getStoredMaxHealth(from);
            double receiverMax   = getStoredMaxHealth(to);

            // Hearts available = floor(maxHealth / 2)
            int availableHearts  = (int) Math.floor(donorMax / 2.0);

            if (availableHearts <= 0) {
                sender.sendMessage("§c" + from.getName() + " has no hearts left to give.");
                return true;
            }

            boolean fullSacrifice = heartsRequested >= availableHearts;
            int heartsGiven       = fullSacrifice ? availableHearts : heartsRequested;

            double healthToTransfer = heartsGiven * 2.0; // 2 health per heart

            double newDonorMax    = donorMax - healthToTransfer;
            double newReceiverMax = receiverMax + healthToTransfer;

            double kingBonus = 0.0;
            if (isKingly(to)) {
                kingBonus = 2.0; // +1 extra heart
                newReceiverMax += kingBonus;
            }

            if (fullSacrifice) {
                // Donor gives everything; leave them with a tiny max HP value for future revives
                newDonorMax = MIN_MAX_HEALTH_AFTER_FULL_SACRIFICE;
            }

            // Apply new max health and store
            applyMaxHealth(from, newDonorMax);
            storeMaxHealth(from, newDonorMax);

            applyMaxHealth(to, newReceiverMax);
            storeMaxHealth(to, newReceiverMax);

            // Handle receiver (can be alive or in spectator)
            if (to.getGameMode() == GameMode.SPECTATOR) {
                // Bring them back to life
                to.setGameMode(GameMode.SURVIVAL);

                // Revive health = donated hearts only (0 + donated hearts)
                double reviveHealth = (heartsGiven * 2.0) + kingBonus;

                // Clamp to max, and make sure it's at least 1 HP so they don't insta-die
                if (reviveHealth > newReceiverMax) {
                    reviveHealth = newReceiverMax;
                }
                if (reviveHealth <= 0.0) {
                    reviveHealth = 1.0;
                }

                to.setHealth(reviveHealth);

            } else {
                // Alive receiver: heal by the donated amount, capped at their new max
                double newHealth = Math.min(newReceiverMax, to.getHealth() + healthToTransfer + kingBonus);
                if (newHealth <= 0.0) newHealth = 1.0;
                to.setHealth(newHealth);
            }

            if (fullSacrifice) {
                // Kill donor and put them into spectator as part of the deal
                from.sendMessage("§4§lYour soul is forfeit... §cYou have given all your hearts to §e"
                        + to.getName() + "§c.");
                to.sendMessage("§4A terrible price was paid... §e" + from.getName()
                        + " §chas given their life to grant you §e" + heartsGiven + "§c heart(s).");
                sender.sendMessage("§aDevil deal: §e" + from.getName() + " §7fully sacrificed themselves for §e"
                        + to.getName() + "§7 (" + heartsGiven + " heart(s)).");

                from.setHealth(0.0); // kill them

                Bukkit.getScheduler().runTask(this, () -> {
                    from.setGameMode(GameMode.SPECTATOR);
                });
            } else {
                // Partial sacrifice: donor survives with reduced max health
                if (from.getHealth() > newDonorMax) {
                    double newHealth = Math.max(1.0, newDonorMax);
                    from.setHealth(newHealth);
                }

                from.sendMessage("§4§lThe devil grins... §cYou have sacrificed §e" + heartsGiven
                        + "§c heart(s) to empower §e" + to.getName() + "§c.");
                to.sendMessage("§4A chill runs down your spine... §e" + from.getName()
                        + " §chas given you §e" + heartsGiven + "§c heart(s).");
                sender.sendMessage("§aDevil deal complete: §e" + from.getName() + " §7-> §e"
                        + to.getName() + " §7(" + heartsGiven + " heart(s)).");
            }

            return true;
        });
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Bukkit.broadcastMessage("DEBUG: " + event.getPlayer().getName() + " respawned, setting spectator");

    }

    // --- Helper methods for max health persistence ---

    private String basePath(UUID uuid) {
        return "players." + uuid.toString() + ".";
    }

    private double getStoredMaxHealth(Player player) {
        String path = basePath(player.getUniqueId()) + "maxHealth";
        return config.getDouble(path, DEFAULT_MAX_HEALTH);
    }

    private void storeMaxHealth(Player player, double value) {
        String path = basePath(player.getUniqueId()) + "maxHealth";
        config.set(path, value);
        saveConfig();
    }

    private void applyMaxHealth(Player player, double value) {
        if (value <= 0.0) {
            value = MIN_MAX_HEALTH_AFTER_FULL_SACRIFICE;
        }

        var attr = player.getAttribute(Attribute.MAX_HEALTH);
        if (attr != null) {
            attr.setBaseValue(value);
        }

        // Ensure current health is within [1, max]
        double max = value;
        double current = player.getHealth();
        if (current > max) {
            current = max;
        }
        if (current <= 0.0) {
            current = Math.min(max, 20.0); // safe default if they somehow had 0
        }
        player.setHealth(current);
    }
}
