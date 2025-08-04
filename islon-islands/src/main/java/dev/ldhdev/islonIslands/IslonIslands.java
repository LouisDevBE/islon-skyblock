package dev.ldhdev.islonIslands;

import dev.ldhdev.islonApi.IslonApi;
import dev.ldhdev.islonApi.interfaces.SkyblockModule;
import dev.ldhdev.islonApi.modules.IslonIslandAPI;
import dev.ldhdev.islonApi.modules.island.IslonIsland;
import dev.ldhdev.islonIslands.command.IslandCommand;
import dev.ldhdev.islonIslands.command.SpawnCommand;
import dev.ldhdev.islonIslands.island.IslandManager;
import dev.ldhdev.islonIslands.listener.PlayerListener;
import dev.ldhdev.islonIslands.schematic.SchematicRegistry;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collection;
import java.util.UUID;

@Getter
public final class IslonIslands implements SkyblockModule, IslonIslandAPI {

    private IslandManager islandManager;
    private SchematicRegistry schematicRegistry;

    @Override
    public void register(JavaPlugin plugin) {
        this.islandManager = new IslandManager();
        this.schematicRegistry = new SchematicRegistry();

        this.schematicRegistry.loadFromResources("normal.schem");
        this.islandManager.setSchematicRegistry(schematicRegistry);

        IslonApi.getCommandManager().registerCommand(new IslandCommand(this.islandManager));
        IslonApi.getCommandManager().registerCommand(new SpawnCommand());

        plugin.getServer().getPluginManager().registerEvents(new PlayerListener(this.islandManager), plugin);

    }

    @Override
    public void unregister(JavaPlugin plugin) {
        for (IslonIsland island : this.islandManager.getAllIslands()) {
            this.islandManager.saveIsland(island);
        }
    }

    @Override
    public String getName() {
        return "Islands";
    }

    @Override
    public void loadIslands() {
        this.islandManager.loadIslands();
    }

    @Override
    public void saveIsland(IslonIsland island) {
    this.islandManager.saveIsland(island);
    }

    @Override
    public void createIsland(UUID uuid, Player owner) {
        this.islandManager.createIsland(uuid, owner);
    }

    @Override
    public boolean removeIsland(UUID uuid) {
        return this.islandManager.removeIsland(uuid);
    }

    @Override
    public IslonIsland getIsland(Player player) {
        return this.islandManager.getIsland(player.getUniqueId());
    }

    @Override
    public boolean hasIsland(UUID uuid) {
        return this.islandManager.hasIsland(uuid);
    }

    @Override
    public Collection<IslonIsland> getAllIslands() {
        return this.islandManager.getAllIslands();
    }

    @Override
    public void addBorderSize(UUID uuid, int size) {
        this.islandManager.addBorderSize(uuid, size);
    }

    @Override
    public void removeBorderSize(UUID uuid, int size) {
        this.islandManager.removeBorderSize(uuid, size);
    }
}
