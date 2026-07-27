package com.minlight.studio.skywars.listener;

import com.minlight.studio.skywars.SkyWarsPlugin;
import com.minlight.studio.skywars.manager.BoxManager;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;

public class BoxListener implements Listener {

    private final SkyWarsPlugin plugin;
    private final BoxManager boxManager;

    public BoxListener(SkyWarsPlugin plugin) {
        this.plugin = plugin;
        this.boxManager = plugin.getBoxManager();
    }

    @EventHandler
    public void onChestOpen(PlayerInteractEvent event) {
        if (!event.getAction().isRightClick()) {
            return;
        }

        Block block = event.getClickedBlock();
        if (block == null) {
            return;
        }

        if (block.getState() instanceof Chest) {
            Player player = event.getPlayer();
            String boxKey = BoxManager.getBoxKey(block.getLocation());

            if (plugin.getPlayerData().isBoxLocked(boxKey)) {
                event.setCancelled(true);
                player.sendMessage(boxManager.getBoxLockedMessage());
                return;
            }

            if (plugin.getPlayerData().hasClaimed(player.getUniqueId(), boxKey)) {
                event.setCancelled(true);
                player.sendMessage(boxManager.getAlreadyClaimedMessage());
            }
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        Inventory inventory = event.getInventory();
        if (inventory.getHolder() instanceof Chest chest) {
            String boxKey = BoxManager.getBoxKey(chest.getLocation());

            if (plugin.getPlayerData().isBoxLocked(boxKey)) {
                event.setCancelled(true);
                player.sendMessage(boxManager.getBoxLockedMessage());
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }

        Inventory inventory = event.getInventory();
        if (inventory.getHolder() instanceof Chest chest) {
            String boxKey = BoxManager.getBoxKey(chest.getLocation());

            if (!plugin.getPlayerData().isBoxLocked(boxKey)
                    && !plugin.getPlayerData().hasClaimed(player.getUniqueId(), boxKey)) {
                plugin.getPlayerData().markClaimed(player.getUniqueId(), boxKey);

                if (boxManager.isInventoryEmpty(inventory)) {
                    plugin.getPlayerData().lockBox(boxKey);
                }
            }
        }
    }
}
