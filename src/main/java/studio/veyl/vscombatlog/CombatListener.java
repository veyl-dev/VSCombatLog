package studio.veyl.vscombatlog;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Locale;

public final class CombatListener implements Listener {
    private final VSCombatLog plugin;
    private final CombatManager combat;
    private final MessageService messages;

    public CombatListener(VSCombatLog plugin, CombatManager combat, MessageService messages) {
        this.plugin = plugin;
        this.combat = combat;
        this.messages = messages;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker) || !(event.getEntity() instanceof Player victim)) return;
        if (plugin.getConfig().getBoolean("combat.debug", false)) {
            String debug = plugin.getConfig().getString("messages.debug-hit", "");
            Bukkit.broadcast(MiniMessage.miniMessage().deserialize(debug
                    .replace("{attacker}", attacker.getName()).replace("{victim}", victim.getName())));
        }
        combat.tag(attacker);
        combat.tag(victim);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(PlayerDeathEvent event) {
        Player dead = event.getEntity();
        combat.clearCombat(dead, false);
        Player killer = dead.getKiller();
        if (killer != null) combat.clearCombat(killer, true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onCommand(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();
        if (!plugin.getConfig().getBoolean("combat.command-blocking.enabled", true) || !combat.isInCombat(player)) return;
        String raw = event.getMessage().substring(1).trim();
        if (raw.isEmpty()) return;
        String root = raw.split("\\s+", 2)[0].toLowerCase(Locale.ROOT);
        int colon = root.lastIndexOf(':');
        String normalizedRoot = colon >= 0 ? root.substring(colon + 1) : root;
        if (plugin.getConfig().getStringList("combat.command-blocking.allowed").stream()
                .map(value -> value.toLowerCase(Locale.ROOT)).anyMatch(normalizedRoot::equals)) return;
        event.setCancelled(true);
        messages.send(player, "combat-command-blocked");
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        combat.markCombatLogout(player);
        combat.clearCombat(player, false);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (!plugin.getConfig().getBoolean("combat.logout-punishment.enabled", true)) return;
        if (!combat.consumeCombatLogout(player.getUniqueId())) return;
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!player.isOnline()) return;
            if (plugin.getConfig().getBoolean("combat.logout-punishment.message-player", true)) {
                messages.send(player, "logout-punishment");
            }
            player.setHealth(0.0);
        });
    }
}
