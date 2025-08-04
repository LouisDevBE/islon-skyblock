package dev.ldhdev.islonIslands.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Subcommand;
import dev.ldhdev.islonIslands.island.IslandManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

@CommandAlias("island|is")
@CommandPermission("islon.commands.island")
public class IslandCommand extends BaseCommand {

    private IslandManager manager;

    public IslandCommand(IslandManager islandManager) {
        this.manager = islandManager;
    }

    @Default
    public void onCommand(Player player) {
        if(!this.manager.hasIsland(player.getUniqueId())) {
            player.sendMessage(Component.text("You haven't an island!", NamedTextColor.RED));
            return;
        }

        player.teleport(this.manager.getIsland(player.getUniqueId()).getWorld().getSpawnLocation());
    }

    @Subcommand("create")
    @CommandPermission("islon.island.create")
    public void onCreate(Player player) {
        UUID uuid = player.getUniqueId();
        if (manager.hasIsland(uuid)) {
            player.sendMessage(Component.text("Je hebt al een eiland!", NamedTextColor.RED));
            return;
        }

        manager.createIsland(uuid, player);
    }

    @Subcommand("home")
    @CommandPermission("islon.commands.island.home")
    public void home(Player player) {
        if(!this.manager.hasIsland(player.getUniqueId())) {
            player.sendMessage(Component.text("You haven't an island!", NamedTextColor.RED));
            return;
        }

        player.teleport(this.manager.getIsland(player.getUniqueId()).getWorld().getSpawnLocation());
    }

    @Subcommand("delete")
    @CommandPermission("islon.commands.island.delete")
    public void delete(Player player) {
        if(!this.manager.hasIsland(player.getUniqueId())) {
            player.sendMessage(Component.text("You haven't an island!", NamedTextColor.RED));
            return;
        }

        this.manager.removeIsland(player.getUniqueId());
    }

    @Subcommand("bank")
    @CommandPermission("islon.commands.island.bank")
    public void bank(Player player) {
        if(!this.manager.hasIsland(player.getUniqueId())) {
            player.sendMessage(Component.text("You haven't an island!", NamedTextColor.RED));
            return;
        }

        player.sendMessage(Component.text("$" + this.manager.getIsland(player.getUniqueId()).getBankMoney(), NamedTextColor.GREEN));
    }

}
