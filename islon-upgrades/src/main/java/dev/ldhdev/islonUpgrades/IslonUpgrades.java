package dev.ldhdev.islonUpgrades;

import dev.ldhdev.islonApi.IslonApi;
import dev.ldhdev.islonApi.interfaces.SkyblockModule;
import dev.ldhdev.islonApi.modules.IslandUpgradeAPI;
import dev.ldhdev.islonUpgrades.command.SizeAddCommand;
import dev.ldhdev.islonUpgrades.manager.UpgradeManager;
import dev.ldhdev.islonUpgrades.upgrades.IslandSizeUpgrade;
import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public final class IslonUpgrades implements SkyblockModule {

    IslandUpgradeAPI islandUpgradeAPI;
    IslandSizeUpgrade islandSizeUpgrade;

    @Override
    public void register(JavaPlugin plugin) {
        this.islandUpgradeAPI = new UpgradeManager(plugin);
        this.islandSizeUpgrade = new IslandSizeUpgrade();

        this.islandUpgradeAPI.registerUpgrade(islandSizeUpgrade);
        IslonApi.getCommandManager().registerCommand(new SizeAddCommand(islandUpgradeAPI, islandSizeUpgrade));
    }

    @Override
    public void unregister(JavaPlugin plugin) {

    }

    @Override
    public String getName() {
        return "Upgrades";
    }
}
