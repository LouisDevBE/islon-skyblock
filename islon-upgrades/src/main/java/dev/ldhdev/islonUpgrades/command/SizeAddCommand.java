package dev.ldhdev.islonUpgrades.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import dev.ldhdev.islonApi.IslonApi;
import dev.ldhdev.islonApi.modules.IslandUpgradeAPI;
import dev.ldhdev.islonApi.modules.island.IslonIsland;
import dev.ldhdev.islonUpgrades.upgrades.IslandSizeUpgrade;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

@CommandAlias("testsizeadd")
public class SizeAddCommand extends BaseCommand {

    private final IslandUpgradeAPI islandUpgradeAPI;
    private final IslandSizeUpgrade islandSizeUpgrade;

    public SizeAddCommand(IslandUpgradeAPI islandUpgradeAPI, IslandSizeUpgrade islandSizeUpgrade) {
        this.islandUpgradeAPI = islandUpgradeAPI;
        this.islandSizeUpgrade = islandSizeUpgrade;
    }

    @Default
    public void onDefault(Player player) {
        IslonIsland island = IslonApi.getIslonIslandAPI().getIsland(player);

        if(island == null) {
            player.sendMessage(Component.text("You don't have an island!", NamedTextColor.RED));
            return;
        }

        this.islandUpgradeAPI.upgrade(island, player, islandSizeUpgrade);
    }
}
