package dev.ldhdev.islonIslands.listener;

import dev.ldhdev.islonIslands.island.IslandManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.server.ServerLoadEvent;

public class PlayerListener implements Listener {

    private IslandManager islandManager;

    public PlayerListener(IslandManager islandManager) {
        this.islandManager = islandManager;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        player.teleport(Bukkit.getWorlds().get(0).getSpawnLocation());
    }

    @EventHandler
    public void onServerLoad(ServerLoadEvent event) {
        islandManager.loadIslands();
    }
}
