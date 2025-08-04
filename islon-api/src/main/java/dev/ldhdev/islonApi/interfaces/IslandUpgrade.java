package dev.ldhdev.islonApi.interfaces;

import dev.ldhdev.islonApi.modules.island.IslonIsland;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

public interface IslandUpgrade {

    String getId();
    String getDisplayName();
    Component getDescription();
    int getCurrentLevel(IslonIsland island);
    int getMaxLevel();
    boolean canUpgrade(IslonIsland island);
    int getCostForNextLevel(int currentLevel);
    void apply(IslonIsland island, Player issuer, int level);
}
