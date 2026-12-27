package studio.veyl.vscombatlog;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class VSCombatLog extends JavaPlugin {
    private CombatManager combatManager;
    private MessageService messages;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        messages = new MessageService(this);
        combatManager = new CombatManager(this, messages);
        getServer().getPluginManager().registerEvents(new CombatListener(this, combatManager, messages), this);
        PluginCommand command = getCommand("combat");
        if (command != null) {
            CombatCommand executor = new CombatCommand(this, combatManager, messages);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }
        getLogger().info("VSCombatLog 1.0.1 enabled.");
    }

    @Override
    public void onDisable() {
        if (combatManager != null) combatManager.shutdown();
    }

    public void reloadPlugin() {
        reloadConfig();
        messages.reload();
        combatManager.reloadSettings();
    }
}
