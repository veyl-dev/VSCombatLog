package studio.veyl.vscombatlog;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

public final class CombatCommand implements CommandExecutor, TabCompleter {
    private final VSCombatLog plugin;
    private final CombatManager combat;
    private final MessageService messages;

    public CombatCommand(VSCombatLog plugin, CombatManager combat, MessageService messages) {
        this.plugin = plugin;
        this.combat = combat;
        this.messages = messages;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String permission = plugin.getConfig().getString("permissions.admin", "vscombatlog.admin");
        if (!sender.hasPermission(permission)) {
            messages.send(sender, "no-permission");
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("bypass")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Only players can toggle combat bypass.");
                return true;
            }
            combat.toggleBypass(player);
            return true;
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("set")) {
            Player target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                messages.send(sender, "player-not-found");
                return true;
            }
            combat.setCombat(target);
            messages.send(sender, "admin-combat-set", "player", target.getName());
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            plugin.reloadPlugin();
            sender.sendMessage(messages.component("reload-success"));
            return true;
        }
        messages.send(sender, "usage");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("set", "bypass", "reload").stream()
                    .filter(value -> value.startsWith(args[0].toLowerCase())).toList();
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("set")) {
            return Bukkit.getOnlinePlayers().stream().map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(args[1].toLowerCase())).toList();
        }
        return List.of();
    }
}
