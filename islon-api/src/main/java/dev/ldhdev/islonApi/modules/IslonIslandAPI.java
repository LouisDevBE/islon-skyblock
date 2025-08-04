package dev.ldhdev.islonApi.modules;

import dev.ldhdev.islonApi.modules.island.IslonIsland;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.UUID;

public interface IslonIslandAPI {

    void loadIslands();

    void saveIsland(IslonIsland island);

    void createIsland(UUID uuid, Player owner);

    boolean removeIsland(UUID uuid);

    IslonIsland getIsland(Player player);

    boolean hasIsland(UUID uuid);

    Collection<IslonIsland> getAllIslands();

    void addBorderSize(UUID uuid, int size);

    void removeBorderSize(UUID uuid, int size);
}
