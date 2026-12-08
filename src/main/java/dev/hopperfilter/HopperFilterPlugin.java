package dev.hopperfilter;

import dev.hopperfilter.command.HopperFilterCommand;
import dev.hopperfilter.listener.HopperFilterListener;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Level;

// Not final: MockBukkit subclasses the plugin class in the unit tests.
public class HopperFilterPlugin extends JavaPlugin {

    private static HopperFilterPlugin instance;

    private Settings settings;
    private FilterManager filterManager;
    private FilterVisual filterVisual;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        settings = new Settings(this);
        filterManager = new FilterManager(this);
        filterVisual = new FilterVisual(this);
        filterVisual.start();

        getCommand("hopperfilter").setExecutor(new HopperFilterCommand(this));
        getServer().getPluginManager().registerEvents(new HopperFilterListener(this), this);

        getLogger().log(Level.INFO, "FilteredHoppers loaded.");
    }

    @Override
    public void onDisable() {
        // Close open menus while the listener still runs: on shutdown or
        // reload the hopper screen would otherwise lose the hopper's items.
        for (Player player : getServer().getOnlinePlayers()) {
            Object holder = player.getOpenInventory().getTopInventory().getHolder(false);
            if (holder instanceof FilterGui || holder instanceof FilterHopperGui) {
                player.closeInventory();
            }
        }
        if (filterVisual != null) {
            filterVisual.stop();
        }
        instance = null;
    }

    public static HopperFilterPlugin getInstance() {
        return instance;
    }

    public Settings getSettings() {
        return settings;
    }

    public FilterManager getFilterManager() {
        return filterManager;
    }

    public FilterVisual getFilterVisual() {
        return filterVisual;
    }
}