package dev.ldhdev.islonUpgrades.upgrades;

import dev.ldhdev.islonApi.interfaces.IslandUpgrade;
import dev.ldhdev.islonApi.modules.island.IslonIsland;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.UUID;

public class IslandSizeUpgrade implements IslandUpgrade {
    @Override
    public String getId() {
        return "ISLAND_SIZE";
    }

    @Override
    public String getDisplayName() {
        return "Island Size";
    }

    @Override
    public Component getDescription() {
        return Component.text("Island size");
    }

    @Override
    public int getCurrentLevel(IslonIsland island) {
        int base = 100;
        int size = island.getBorderSize();
        if (size <= base) return 1;

        int level = 1;
        int total = base;
        while (total < size) {
            total += (50 + (level * 10));
            level++;
        }
        return level;
    }


    @Override
    public int getMaxLevel() {
        return 5;
    }

    @Override
    public boolean canUpgrade(IslonIsland island) {
        return getCurrentLevel(island) < getMaxLevel();
    }

    @Override
    public int getCostForNextLevel(int currentLevel) {
        return 500 + (currentLevel * 250);
    }

    @Override
    public void apply(IslonIsland island, Player issuer, int level) {
        island.setBorderSize(island.getBorderSize() + (50 + (level * 10)));

        for (UUID uuid : island.getMembers()) {
            OfflinePlayer player = Bukkit.getOfflinePlayer(uuid);

            if(!player.isOnline()) continue;
            Player p = player.getPlayer();

            if(issuer.equals(p)) {
                issuer.sendMessage(Component.text("You have the size upgraded of the border!",  NamedTextColor.GREEN));
                continue;
            }

            p.sendMessage(Component.text(issuer.getName() + " has the size upgraded of the border!", NamedTextColor.GREEN));
        }
    }
}
