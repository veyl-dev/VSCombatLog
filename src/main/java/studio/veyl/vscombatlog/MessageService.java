package studio.veyl.vscombatlog;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class MessageService {
    private final VSCombatLog plugin;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    public MessageService(VSCombatLog plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        // Messages are read from the current configuration on demand.
    }

    public Component component(String path) {
        String prefix = plugin.getConfig().getString("messages.prefix", "");
        String message = plugin.getConfig().getString("messages." + path, "");
        return miniMessage.deserialize(prefix + message);
    }

    public Component component(String path, String... replacements) {
        String prefix = plugin.getConfig().getString("messages.prefix", "");
        String message = plugin.getConfig().getString("messages." + path, "");
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            message = message.replace("{" + replacements[i] + "}", replacements[i + 1]);
        }
        return miniMessage.deserialize(prefix + message);
    }

    public void send(CommandSender sender, String path) {
        sender.sendMessage(component(path));
    }

    public void send(CommandSender sender, String path, String... replacements) {
        sender.sendMessage(component(path, replacements));
    }

    public void actionBar(Player player, String path, String... replacements) {
        player.sendActionBar(component(path, replacements));
    }
}
