package dev.timoholm.infinitedamage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sheep;
import org.bukkit.entity.Wolf;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public final class InfiniteDamagePlugin extends JavaPlugin implements Listener, CommandExecutor, TabCompleter {
    // Minecraft rechnet intern mit float. Werte über Float.MAX_VALUE laufen zu
    // Infinity und werden von der Schadensberechnung ignoriert (getestet in Paper 26.2).
    private static final double DEFAULT_DAMAGE = Float.MAX_VALUE;
    private static final double MAX_SAFE_DAMAGE = Float.MAX_VALUE;

    private NamespacedKey swordKey;
    private double damage;
    private boolean pvp;
    private boolean ignoreCreative;
    private boolean mobDamagers;
    private boolean debug;
    private String displayName;
    private List<String> lore;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        swordKey = new NamespacedKey(this, "infinite_sword");
        reloadSettings();

        getServer().getPluginManager().registerEvents(this, this);

        PluginCommand command = getCommand("infinitedamage");
        if (command != null) {
            command.setExecutor(this);
            command.setTabCompleter(this);
        }

        getLogger().info("InfiniteDamage ist aktiv. Schaden: " + damage);
    }

    @Override
    public void onDisable() {
        getLogger().info("InfiniteDamage wurde deaktiviert.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("give")) {
            return giveSword(sender, args);
        }

        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("infinitedamage.reload")) {
                sender.sendMessage("§cKeine Berechtigung: §finfinitedamage.reload");
                return true;
            }
            reloadSettings();
            sender.sendMessage("§aInfiniteDamage: Konfiguration neu geladen.");
            return true;
        }

        if (args[0].equalsIgnoreCase("info")) {
            sender.sendMessage("§6InfiniteDamage §7v" + getDescription().getVersion());
            sender.sendMessage("§7Schaden: §f" + damage);
            sender.sendMessage("§7PvP: §f" + pvp);
            sender.sendMessage("§7Creative ignorieren: §f" + ignoreCreative);
            sender.sendMessage("§7Wirkt auch für Kreaturen: §f" + mobDamagers);
            return true;
        }

        if (args[0].equalsIgnoreCase("selftest")) {
            if (!sender.hasPermission("infinitedamage.selftest")) {
                sender.sendMessage("§cKeine Berechtigung: §finfinitedamage.selftest");
                return true;
            }
            return selfTest(sender);
        }

        sender.sendMessage("§7Benutzung: §f/" + label + " [give|reload|info|selftest] [Spieler]");
        return true;
    }

    /**
     * Prüft ohne zweiten Spieler, ob Schwert-Erkennung und Schadens-Override funktionieren.
     * Erzeugt kurzzeitig einen Wolf und zwei Schafe, verletzt sie gezielt und entfernt sie wieder.
     */
    private boolean selfTest(CommandSender sender) {
        World world;
        Location loc;
        if (sender instanceof Player player) {
            world = player.getWorld();
            loc = player.getLocation();
        } else {
            world = Bukkit.getWorlds().get(0);
            loc = world.getSpawnLocation();
        }

        ItemStack magic = createSword();
        ItemMeta magicMeta = magic.getItemMeta();
        String keys = magicMeta == null ? "?" : String.valueOf(magicMeta.getPersistentDataContainer().getKeys());
        sender.sendMessage("§7Erzeugtes Schwert: §f" + magic.getType() + " §7PDC-Keys: §f" + keys);

        Wolf wolf = world.spawn(loc.clone().add(2, 0, 0), Wolf.class);
        Sheep target = world.spawn(loc, Sheep.class);
        Sheep control = world.spawn(loc.clone().add(0, 0, 4), Sheep.class);

        boolean magicKill = false;
        boolean controlSurvives = false;

        if (wolf != null && wolf.getEquipment() != null && target != null && control != null) {
            wolf.getEquipment().setItemInMainHand(createSword());
            target.damage(5, wolf);
            magicKill = target.isDead() || target.getHealth() <= 0;

            wolf.getEquipment().setItemInMainHand(new ItemStack(Material.NETHERITE_SWORD));
            control.damage(5, wolf);
            controlSurvives = !control.isDead() && control.getHealth() > 0;
        }

        if (wolf != null) {
            wolf.remove();
        }
        if (target != null) {
            target.remove();
        }
        if (control != null) {
            control.remove();
        }

        sender.sendMessage((magicKill ? "§aPASS " : "§cFAIL ") + "§7Schwert mit Marker tötet in einem Treffer");
        sender.sendMessage((controlSurvives ? "§aPASS " : "§cFAIL ") + "§7normales Schwert (Kontrolle) tötet nicht");
        boolean ok = magicKill && controlSurvives;
        sender.sendMessage(ok ? "§aSelftest erfolgreich." : "§cSelftest fehlgeschlagen — siehe Log.");
        getLogger().info("Selftest: Marker-Schwert toetet=" + magicKill + ", Kontrolle ueberlebt=" + controlSurvives);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            String prefix = args[0].toLowerCase(Locale.ROOT);
            for (String option : new String[] {"give", "reload", "info", "selftest"}) {
                if (option.startsWith(prefix)) {
                    out.add(option);
                }
            }
            return out;
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            String prefix = args[1].toLowerCase(Locale.ROOT);
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.getName().toLowerCase(Locale.ROOT).startsWith(prefix)) {
                    out.add(player.getName());
                }
            }
        }
        return out;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof LivingEntity damager)) {
            return;
        }

        if (!(damager instanceof Player) && !mobDamagers) {
            return;
        }

        if (damage <= 0) {
            return;
        }

        if (!pvp && event.getEntity() instanceof Player) {
            return;
        }

        if (ignoreCreative && event.getEntity() instanceof Player target && target.getGameMode() == GameMode.CREATIVE) {
            return;
        }

        EntityEquipment equipment = damager.getEquipment();
        if (equipment == null) {
            return;
        }

        ItemStack item = equipment.getItemInMainHand();
        if (debug) {
            String keys = "?";
            if (item != null && item.getItemMeta() != null) {
                keys = String.valueOf(item.getItemMeta().getPersistentDataContainer().getKeys());
            }
            getLogger().info("Treffer: " + damager.getType() + " -> " + event.getEntity().getType()
                    + " | Grundschaden=" + event.getDamage()
                    + " | Item=" + (item == null ? "null" : item.getType())
                    + " | PDC-Keys=" + keys
                    + " | Unendliches-Schwert=" + isInfiniteSword(item));
        }
        if (!isInfiniteSword(item)) {
            return;
        }

        event.setDamage(Math.max(event.getDamage(), damage));
    }

    private boolean giveSword(CommandSender sender, String[] args) {
        if (!sender.hasPermission("infinitedamage.give")) {
            sender.sendMessage("§cKeine Berechtigung: §finfinitedamage.give");
            return true;
        }

        Player target;
        if (args.length >= 2) {
            target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                sender.sendMessage("§cSpieler nicht gefunden oder nicht online: §f" + args[1]);
                return true;
            }
        } else if (sender instanceof Player player) {
            target = player;
        } else {
            sender.sendMessage("§cAls Konsole bitte einen Spieler angeben: §f/infinitedamage give <Spieler>");
            return true;
        }

        ItemStack sword = createSword();
        HashMap<Integer, ItemStack> leftover = target.getInventory().addItem(sword);
        World world = target.getWorld();
        for (ItemStack remaining : leftover.values()) {
            world.dropItemNaturally(target.getLocation(), remaining);
        }

        target.sendMessage("§aDu hast das §6Unendliche Schwert §aerhalten.");
        if (!sender.equals(target)) {
            sender.sendMessage("§aSchwert an §f" + target.getName() + "§a übergeben.");
        }
        return true;
    }

    private ItemStack createSword() {
        ItemStack item = new ItemStack(Material.NETHERITE_SWORD);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(displayName);
            meta.setLore(lore);
            meta.setUnbreakable(true);
            meta.getPersistentDataContainer().set(swordKey, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);
        }
        return item;
    }

    private boolean isInfiniteSword(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(swordKey, PersistentDataType.BYTE);
    }

    private void reloadSettings() {
        reloadConfig();
        FileConfiguration config = getConfig();

        double configured = config.getDouble("damage", DEFAULT_DAMAGE);
        if (!Double.isFinite(configured) || configured <= 0) {
            configured = DEFAULT_DAMAGE;
        }
        damage = Math.min(configured, MAX_SAFE_DAMAGE);

        pvp = config.getBoolean("pvp", true);
        ignoreCreative = config.getBoolean("ignore-creative", true);
        mobDamagers = config.getBoolean("mob-damagers", true);
        debug = config.getBoolean("debug", false);
        displayName = config.getString("display-name", "§6Unendliches Schwert");

        List<String> configuredLore = config.getStringList("lore");
        if (configuredLore.isEmpty()) {
            configuredLore = List.of("§7Unendlicher Schaden", "§8Ein Treffer genügt");
        }
        lore = configuredLore;
    }
}
