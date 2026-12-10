package dev.voidrescue;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public final class VoidRescue extends JavaPlugin implements Listener, TabExecutor {

    private enum Mode { VOID, BEDROCK }

    private static final String DEFAULT_MESSAGE = "<yellow>You fell into the void and were brought back.</yellow>";

    private Mode mode;
    private double depth;
    private int bedrockY;
    private Set<String> worlds;
    private boolean resetFall;
    private String message;

    /** Players with a teleport already in flight, so they are not sent twice. */
    private final Set<UUID> pending = new HashSet<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadSettings();
        getServer().getPluginManager().registerEvents(this, this);
        var cmd = getCommand("voidrescue");
        if (cmd != null) {
            cmd.setExecutor(this);
            cmd.setTabCompleter(this);
        }
    }

    private void loadSettings() {
        reloadConfig();
        try {
            mode = Mode.valueOf(getConfig().getString("mode", "VOID").toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            getLogger().warning("Unknown mode in config.yml, using VOID.");
            mode = Mode.VOID;
        }
        depth = Math.max(0, getConfig().getDouble("depth", 40));
        bedrockY = getConfig().getInt("bedrock-y", -64);
        worlds = new HashSet<>(getConfig().getStringList("worlds"));
        resetFall = getConfig().getBoolean("reset-fall-damage", true);
        message = getConfig().getString("messages.teleported", "");
    }

    private double triggerY(World world) {
        double ref = mode == Mode.BEDROCK ? bedrockY : world.getMinHeight();
        return ref - depth;
    }

    /** The configured destination, or null if none is set or its world isn't loaded. */
    private Location destination() {
        String worldName = getConfig().getString("destination.world", "");
        if (worldName == null || worldName.isBlank()) return null;
        World world = Bukkit.getWorld(worldName);
        if (world == null) return null;
        return new Location(world,
                getConfig().getDouble("destination.x"),
                getConfig().getDouble("destination.y"),
                getConfig().getDouble("destination.z"),
                (float) getConfig().getDouble("destination.yaw"),
                (float) getConfig().getDouble("destination.pitch"));
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Location to = event.getTo();
        World world = to.getWorld();
        if (to.getY() >= triggerY(world)) return;
        if (!worlds.isEmpty() && !worlds.contains(world.getName())) return;

        Player player = event.getPlayer();
        if (player.hasPermission("voidrescue.bypass")) return;
        if (!pending.add(player.getUniqueId())) return;

        Location dest = destination();
        if (dest == null) {
            dest = world.getSpawnLocation();
        }

        player.teleportAsync(dest).whenComplete((ok, err) -> Bukkit.getScheduler().runTask(this, () -> {
            pending.remove(player.getUniqueId());
            if (err != null || !Boolean.TRUE.equals(ok)) return;
            if (resetFall) {
                player.setFallDistance(0f);
                player.setVelocity(new Vector(0, 0, 0));
            }
            if (message != null && !message.isBlank()) {
                player.sendMessage(MiniMessage.miniMessage().deserialize(message));
            }
        }));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        pending.remove(event.getPlayer().getUniqueId());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String sub = args.length > 0 ? args[0].toLowerCase(Locale.ROOT) : "info";
        switch (sub) {
            case "set" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("Only players can use /voidrescue set.");
                    return true;
                }
                Location loc = player.getLocation();
                getConfig().set("destination.world", loc.getWorld().getName());
                getConfig().set("destination.x", loc.getX());
                getConfig().set("destination.y", loc.getY());
                getConfig().set("destination.z", loc.getZ());
                getConfig().set("destination.yaw", (double) loc.getYaw());
                getConfig().set("destination.pitch", (double) loc.getPitch());
                saveConfig();
                sender.sendMessage(String.format("Rescue location set to %s %.1f %.1f %.1f.",
                        loc.getWorld().getName(), loc.getX(), loc.getY(), loc.getZ()));
                if (loc.getY() < triggerY(loc.getWorld())) {
                    sender.sendMessage("Warning: that spot is below the trigger height, so players would be sent again immediately.");
                }
            }
            case "reload" -> {
                loadSettings();
                sender.sendMessage("VoidRescue config reloaded.");
            }
            case "message" -> {
                if (args.length < 2) {
                    sender.sendMessage("Usage: /" + label + " message <on|off|your text>");
                    sender.sendMessage("Currently: " + (message == null || message.isBlank() ? "off" : message));
                    return true;
                }
                String value = String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length));
                if (value.equalsIgnoreCase("off")) {
                    getConfig().set("messages.teleported", "");
                    sender.sendMessage("Teleport message turned off.");
                } else if (value.equalsIgnoreCase("on")) {
                    getConfig().set("messages.teleported", DEFAULT_MESSAGE);
                    sender.sendMessage("Teleport message turned on.");
                } else {
                    getConfig().set("messages.teleported", value);
                    sender.sendMessage("Teleport message updated.");
                }
                saveConfig();
                loadSettings();
            }
            case "info" -> {
                Location dest = destination();
                sender.sendMessage("Mode: " + mode + ", depth: " + depth
                        + (mode == Mode.BEDROCK ? ", bedrock-y: " + bedrockY : ""));
                for (World w : Bukkit.getWorlds()) {
                    if (worlds.isEmpty() || worlds.contains(w.getName())) {
                        sender.sendMessage(" " + w.getName() + ": triggers below Y " + triggerY(w));
                    }
                }
                sender.sendMessage(dest == null
                        ? "Destination: not set (players go to the spawn of the world they fell in)."
                        : String.format("Destination: %s %.1f %.1f %.1f",
                                dest.getWorld().getName(), dest.getX(), dest.getY(), dest.getZ()));
            }
            default -> sender.sendMessage("Usage: /" + label + " <set|info|reload|message>");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("set", "info", "reload", "message").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase(Locale.ROOT))).toList();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("message")) {
            return List.of("on", "off").stream()
                    .filter(s -> s.startsWith(args[1].toLowerCase(Locale.ROOT))).toList();
        }
        return List.of();
    }
}
