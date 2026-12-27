package studio.veyl.vscombatlog;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class CombatManager {
    private final VSCombatLog plugin;
    private final MessageService messages;
    private final Map<UUID, Long> combatExpiry = new HashMap<>();
    private final Set<UUID> bypass = new HashSet<>();
    private final Set<UUID> combatLogged = new HashSet<>();
    private final File dataFile;
    private final YamlConfiguration data;
    private BukkitTask ticker;
    private long durationMillis;
    private int updateInterval;
    private boolean actionBarEnabled;
    private boolean glowingEnabled;

    public CombatManager(VSCombatLog plugin, MessageService messages) {
        this.plugin = plugin;
        this.messages = messages;
        dataFile = new File(plugin.getDataFolder(), "data.yml");
        if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
        data = YamlConfiguration.loadConfiguration(dataFile);
        loadUuidSet("combat-logged", combatLogged);
        loadUuidSet("bypass", bypass);
        reloadSettings();
    }

    public void reloadSettings() {
        durationMillis = Math.max(1, plugin.getConfig().getLong("combat.duration-seconds", 15)) * 1000L;
        updateInterval = Math.max(1, plugin.getConfig().getInt("combat.update-interval-ticks", 10));
        actionBarEnabled = plugin.getConfig().getBoolean("combat.actionbar.enabled", true);
        glowingEnabled = plugin.getConfig().getBoolean("combat.glowing.enabled", true);
        if (ticker != null) ticker.cancel();
        ticker = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, updateInterval, updateInterval);
    }

    public boolean isInCombat(Player player) {
        Long expiry = combatExpiry.get(player.getUniqueId());
        return expiry != null && expiry > System.currentTimeMillis();
    }

    public boolean isBypassing(Player player) {
        return bypass.contains(player.getUniqueId());
    }

    public void toggleBypass(Player player) {
        UUID id = player.getUniqueId();
        if (bypass.remove(id)) {
            persist();
            messages.actionBar(player, "bypass-disabled");
        } else {
            bypass.add(id);
            persist();
            clearCombat(player, false);
            messages.actionBar(player, "bypass-enabled");
        }
    }

    public void tag(Player player) {
        if (!player.isOnline() || isBypassing(player)) return;
        combatExpiry.put(player.getUniqueId(), System.currentTimeMillis() + durationMillis);
        if (glowingEnabled && !player.isGlowing()) player.setGlowing(true);
    }

    public void setCombat(Player player) {
        tag(player);
    }

    public void clearCombat(Player player, boolean notify) {
        combatExpiry.remove(player.getUniqueId());
        if (glowingEnabled && player.isGlowing()) player.setGlowing(false);
        if (notify && player.isOnline()) messages.actionBar(player, "combat-ended");
    }

    public void markCombatLogout(Player player) {
        if (!isInCombat(player)) return;
        combatLogged.add(player.getUniqueId());
        persist();
    }

    public boolean consumeCombatLogout(UUID id) {
        boolean removed = combatLogged.remove(id);
        if (removed) persist();
        return removed;
    }

    private void tick() {
        long now = System.currentTimeMillis();
        for (var entry : Map.copyOf(combatExpiry).entrySet()) {
            Player player = Bukkit.getPlayer(entry.getKey());
            if (player == null || !player.isOnline()) {
                combatExpiry.remove(entry.getKey());
                continue;
            }
            long remaining = entry.getValue() - now;
            if (remaining <= 0) {
                clearCombat(player, true);
            } else if (actionBarEnabled) {
                long seconds = Math.max(1, (remaining + 999) / 1000);
                messages.actionBar(player, "combat-actionbar", "seconds", Long.toString(seconds));
            }
        }
    }

    private void loadUuidSet(String path, Set<UUID> target) {
        for (String value : data.getStringList(path)) {
            try {
                target.add(UUID.fromString(value));
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("Ignoring invalid UUID in data.yml: " + value);
            }
        }
    }

    private void persist() {
        data.set("combat-logged", combatLogged.stream().map(UUID::toString).toList());
        data.set("bypass", bypass.stream().map(UUID::toString).toList());
        try {
            data.save(dataFile);
        } catch (IOException exception) {
            plugin.getLogger().severe("Could not save combat logout data: " + exception.getMessage());
        }
    }

    public void shutdown() {
        if (ticker != null) ticker.cancel();
        for (UUID id : combatExpiry.keySet()) {
            Player player = Bukkit.getPlayer(id);
            if (player != null && player.isGlowing()) player.setGlowing(false);
        }
        combatExpiry.clear();
        persist();
    }
}
