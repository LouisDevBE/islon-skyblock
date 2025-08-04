package dev.ldhdev.islonApi.modules;

import dev.ldhdev.islonApi.interfaces.IslandUpgrade;
import dev.ldhdev.islonApi.modules.island.IslonIsland;
import org.bukkit.entity.Player;

import java.util.Collection;

public interface IslandUpgradeAPI {

    void registerUpgrade(IslandUpgrade upgrade);

    Collection<IslandUpgrade> getAllUpgrades();

    IslandUpgrade getUpgrade(String id);

    int getCurrentLevel(IslonIsland island, IslandUpgrade upgrade);

    void upgrade(IslonIsland island, Player issuer, IslandUpgrade upgrade);

}
