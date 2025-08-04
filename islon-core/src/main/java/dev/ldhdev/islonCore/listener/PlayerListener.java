package dev.ldhdev.islonCore.listener;

import dev.ldhdev.islonCore.IslonCore;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class PlayerListener implements Listener {

    private IslonCore plugin;

    public PlayerListener(IslonCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();

        event.setDeathMessage(null);

        if(player.getWorld() == Bukkit.getWorlds().get(0)) {
            event.setCancelled(true);
        }

    }

    @EventHandler
    public void onPlayerDeath(PlayerRespawnEvent event) {
        Player player = event.getPlayer();

        if(plugin.getIslonIslandAPI().getIsland(player) != null) {
            event.setRespawnLocation(plugin.getIslonIslandAPI().getIsland(player).getWorld().getSpawnLocation());
            return;
        }

        player.teleport(Bukkit.getWorlds().get(0).getSpawnLocation());
    }
}
