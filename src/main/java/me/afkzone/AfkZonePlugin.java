package me.afkzone;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public final class AfkZonePlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getLogger().info("AfkZone enabled.");
    }

    private Component msg(String key) {
        String raw = getConfig().getString("messages." + key, key);
        return LegacyComponentSerializer.legacyAmpersand().deserialize(raw);
    }

    private Location loadZone() {
        ConfigurationSection s = getConfig().getConfigurationSection("afk-zone");
        if (s == null) return null;
        World world = Bukkit.getWorld(s.getString("world", ""));
        if (world == null) return null;
        return new Location(world,
                s.getDouble("x"), s.getDouble("y"), s.getDouble("z"),
                (float) s.getDouble("yaw"), (float) s.getDouble("pitch"));
    }

    private void saveZone(Location l) {
        getConfig().set("afk-zone.world", l.getWorld().getName());
        getConfig().set("afk-zone.x", l.getX());
        getConfig().set("afk-zone.y", l.getY());
        getConfig().set("afk-zone.z", l.getZ());
        getConfig().set("afk-zone.yaw", (double) l.getYaw());
        getConfig().set("afk-zone.pitch", (double) l.getPitch());
        saveConfig();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(msg("players-only"));
            return true;
        }

        switch (cmd.getName().toLowerCase()) {
            case "afk" -> {
                if (!getConfig().isConfigurationSection("afk-zone")) {
                    player.sendMessage(msg("no-zone"));
                    return true;
                }
                Location zone = loadZone();
                if (zone == null) {
                    player.sendMessage(msg("world-missing"));
                    return true;
                }
                player.teleportAsync(zone).thenAccept(ok -> {
                    if (ok) player.sendMessage(msg("teleported"));
                });
            }
            case "setafkzone" -> {
                saveZone(player.getLocation());
                player.sendMessage(msg("zone-set"));
            }
            default -> { return false; }
        }
        return true;
    }
}
