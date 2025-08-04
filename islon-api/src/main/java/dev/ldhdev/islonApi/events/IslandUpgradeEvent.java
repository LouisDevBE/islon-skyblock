package dev.ldhdev.islonApi.events;

import dev.ldhdev.islonApi.interfaces.IslandUpgrade;
import dev.ldhdev.islonApi.modules.island.IslonIsland;
import dev.ldhdev.islonCommon.utils.IslonEvent;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;

@Getter
@Setter
@AllArgsConstructor
public class IslandUpgradeEvent extends IslonEvent {

    private IslandUpgrade islandUpgrade;
    private int level;
    private int cost;
    private Player issuer;
    private IslonIsland island;
}
