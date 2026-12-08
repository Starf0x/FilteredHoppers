package dev.hopperfilter;

import dev.hopperfilter.util.Text;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Hopper;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * The adapted hopper screen shown on a normal right-click when the hopper has
 * an active filter: the 5 real hopper slots sit inside a red frame. Items are
 * moved into the GUI while open and merged back into the tile on close.
 */
public final class FilterHopperGui implements InventoryHolder {

    public static final int GUI_SIZE = 27;
    public static final int FIRST_HOPPER_SLOT = 11;

    private final HopperFilterPlugin plugin;
    private final Block block;
    private final Inventory inventory;

    public FilterHopperGui(HopperFilterPlugin plugin, Block block) {
        this.plugin = plugin;
        this.block = block;
        this.inventory = Bukkit.createInventory(this, GUI_SIZE, Text.colorize(plugin.getSettings().message("hopper-title")));
        load();
    }

    /** Places the tile items into the GUI and decorates the red frame. */
    private void load() {
        inventory.clear();
        for (int i = 0; i < GUI_SIZE; i++) {
            if (isDecoration(i)) {
                inventory.setItem(i, createFrame());
            }
        }
        Hopper hopper = getHopper();
        if (hopper == null) {
            return;
        }
        Inventory tile = hopper.getInventory();
        for (int i = 0; i < 5; i++) {
            ItemStack item = tile.getItem(i);
            if (item != null) {
                inventory.setItem(FIRST_HOPPER_SLOT + i, item);
                tile.setItem(i, null);
            }
        }
    }

    /** Writes the GUI items back into the real hopper inventory. Items the
     *  filter rejects, or that no longer fit, go back to the player. */
    public void commit(Player player) {
        Hopper hopper = getHopper();
        Inventory tile = hopper == null ? null : hopper.getInventory();
        for (int i = 0; i < 5; i++) {
            ItemStack item = inventory.getItem(FIRST_HOPPER_SLOT + i);
            if (item == null || item.getType() == Material.AIR) {
                continue;
            }
            // Hopper broken while the screen was open: its items would vanish.
            int put = tile == null ? -1 : tile.getItem(i) == null ? i : tile.firstEmpty();
            if (put == -1 || !plugin.getFilterManager().isAllowed(FilterHolder.of(block), item)) {
                giveBack(player, item);
            } else {
                tile.setItem(put, item);
            }
            inventory.setItem(FIRST_HOPPER_SLOT + i, null);
        }
    }

    private void giveBack(Player player, ItemStack item) {
        for (ItemStack rest : player.getInventory().addItem(item).values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), rest);
        }
    }

    private Hopper getHopper() {
        return block.getState() instanceof Hopper hopper ? hopper : null;
    }

    public boolean isDecoration(int slot) {
        return slot < GUI_SIZE && (slot <= 10 || slot >= 16);
    }

    private ItemStack createFrame() {
        ItemStack item = new ItemStack(Material.RED_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Text.colorize(plugin.getSettings().message("frame-name")));
        meta.lore(plugin.getSettings().messageLines("frame-lore").stream().map(Text::colorize).toList());
        item.setItemMeta(meta);
        return item;
    }

    public Block getBlock() {
        return block;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}