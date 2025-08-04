package dev.ldhdev.islonIslands.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

@CommandAlias("spawn")
public class SpawnCommand extends BaseCommand {

    @Default
    public void onDefault(Player player) {
        player.teleport(Bukkit.getWorlds().get(0).getSpawnLocation());
    }
}
