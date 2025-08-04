package dev.ldhdev.islonUpgrades.manager;

import dev.ldhdev.islonApi.IslonApi;
import dev.ldhdev.islonApi.interfaces.IslandUpgrade;
import dev.ldhdev.islonApi.modules.IslandUpgradeAPI;
import dev.ldhdev.islonApi.modules.island.IslonIsland;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class UpgradeManager implements IslandUpgradeAPI {

    private final Map<String, IslandUpgrade> upgrades = new HashMap<>();
    private final Map<UUID, Map<String, Integer>> islandLevels = new HashMap<>();

    private JavaPlugin plugin;

    public UpgradeManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void registerUpgrade(IslandUpgrade upgrade) {
        upgrades.put(upgrade.getId(), upgrade);
    }

    @Override
    public Collection<IslandUpgrade> getAllUpgrades() {
        return upgrades.values();
    }

    @Override
    public IslandUpgrade getUpgrade(String id) {
        return upgrades.get(id);
    }

    @Override
    public int getCurrentLevel(IslonIsland island, IslandUpgrade upgrade) {
        return islandLevels
                .computeIfAbsent(island.getOwner(), k -> new HashMap<>())
                .getOrDefault(upgrade.getId(), 0);
    }

    @Override
    public void upgrade(IslonIsland island, Player issuer, IslandUpgrade upgrade) {
        Map<String, Integer> levels = islandLevels.computeIfAbsent(island.getOwner(), k -> new HashMap<>());
        int current = levels.getOrDefault(upgrade.getId(), 0);
        if (current >= upgrade.getMaxLevel()) {
            issuer.sendMessage(Component.text("You have reached the maximum level of " + upgrade.getDisplayName(), NamedTextColor.RED));
            return;
        }

        int newLevel = current + 1;
        int cost = upgrade.getCostForNextLevel(newLevel);

        if(IslonApi.getIslonEconomyAPI().getEconomyProvider().getBalance(issuer.getUniqueId()) < cost) {
            issuer.sendMessage(Component.text("You have not enough money. You must be " +cost + " to upgrade.", NamedTextColor.RED));
            return;
        }

        IslonApi.getIslonEconomyAPI().getEconomyProvider().remove(issuer.getUniqueId(), cost);

        levels.put(upgrade.getId(), newLevel);

       // this.plugin.getServer().getPluginManager().callEvent(new IslandUpgradeEvent(upgrade, newLevel, cost, issuer, island));
        upgrade.apply(island, issuer, newLevel);
    }
}
