package dev.ldhdev.islonIslands.island;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.function.operation.Operation;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.session.ClipboardHolder;
import dev.ldhdev.islonApi.IslonApi;
import dev.ldhdev.islonApi.modules.island.IslonIsland;
import dev.ldhdev.islonIslands.schematic.SchematicRegistry;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class IslandManager {

    private final Map<UUID, IslonIsland> islands = new HashMap<>();
    @Setter private SchematicRegistry schematicRegistry;

    private final Plugin plugin = Bukkit.getPluginManager().getPlugin("islon-skyblock");

    public void loadIslands() {
        try (Connection conn = IslonApi.getDataSource().getConnection()) {
            try (PreparedStatement stmt = conn.prepareStatement("SELECT * FROM islands")) {
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    UUID owner = UUID.fromString(rs.getString("owner"));

                    String worldName = rs.getString("world");
                    World world = Bukkit.getWorld(worldName);

                    if (world == null) {
                        File worldFolder = new File(Bukkit.getWorldContainer(), worldName);
                        if (worldFolder.exists()) {
                            plugin.getLogger().info("📂 Laden van bestaande wereld: " + worldName);
                            world = Bukkit.createWorld(new WorldCreator(worldName));
                        } else {
                            plugin.getLogger().severe("❌ Wereldmap '" + worldName + "' bestaat niet op schijf. Eiland wordt overgeslagen.");
                            continue;
                        }
                    }

                    IslonIsland island = new IslonIsland(owner, world);
                    island.setExp(rs.getDouble("exp"));
                    island.setLevel(rs.getInt("level"));
                    island.setBankMoney(rs.getDouble("bank_money"));
                    island.setMemberSlots(rs.getInt("member_slots"));
                    island.setBorderSize(rs.getInt("border_size"));

                    islands.put(owner, island);
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement("SELECT * FROM island_members")) {
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    UUID owner = UUID.fromString(rs.getString("owner"));
                    UUID member = UUID.fromString(rs.getString("member_uuid"));
                    IslonIsland island = islands.get(owner);
                    if (island != null) island.addMember(member);
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Fout bij laden van eilanden uit de database.");
            e.printStackTrace();
        }
    }

    public void saveIsland(IslonIsland island) {
        try (Connection conn = IslonApi.getDataSource().getConnection()) {
            try (PreparedStatement stmt = conn.prepareStatement(
                    "REPLACE INTO islands (owner, world, exp, level, bank_money) VALUES (?, ?, ?, ?, ?)")) {
                stmt.setString(1, island.getOwner().toString());
                stmt.setString(2, island.getWorld().getName());
                stmt.setDouble(3, island.getExp());
                stmt.setInt(4, island.getLevel());
                stmt.setDouble(5, island.getBankMoney());
                stmt.setInt(6, island.getMemberSlots());
                stmt.setInt(7, island.getBorderSize());
                stmt.executeUpdate();
            }

            try (PreparedStatement del = conn.prepareStatement("DELETE FROM island_members WHERE owner = ?")) {
                del.setString(1, island.getOwner().toString());
                del.executeUpdate();
            }

            try (PreparedStatement ins = conn.prepareStatement("INSERT INTO island_members (owner, member_uuid) VALUES (?, ?)")) {
                for (UUID member : island.getMembers()) {
                    ins.setString(1, island.getOwner().toString());
                    ins.setString(2, member.toString());
                    ins.addBatch();
                }
                ins.executeBatch();
            }

        } catch (SQLException e) {
            plugin.getLogger().severe("Fout bij opslaan van eiland: " + island.getOwner());
            e.printStackTrace();
        }
    }

    public void createIsland(UUID uuid, Player owner) {
        final String worldName = "islon_island_" + uuid.toString().substring(0, 8);
        World world = Bukkit.createWorld(new WorldCreator(worldName).generator(new VoidChunkGenerator()));

        IslonIsland island = new IslonIsland(uuid, world);
        islands.put(uuid, island);
        saveIsland(island);

        Location pasteAt = new Location(world, 0, 100, 0);
        pasteSchematic(world, pasteAt, "normal");

        Location worldLoc = new Location(world, -48, 101, -49, -180, 0);

        world.setSpawnLocation(worldLoc);
        world.getWorldBorder().setCenter(worldLoc);
        world.getWorldBorder().setSize(100);

        owner.teleport(worldLoc);
        owner.sendMessage(Component.text("Je eiland is aangemaakt!", NamedTextColor.GREEN));
    }

    public void addBorderSize(UUID uuid, int size) {
           Player player = Bukkit.getPlayer(uuid);
           IslonIsland island = islands.get(uuid);

           int currentSize = island.getBorderSize();
           int newSize = currentSize + size;

           island.getWorld().getWorldBorder().setSize(newSize);

           island.setBorderSize(newSize);
           saveIsland(island);
    }

    public void removeBorderSize(UUID uuid, int size) {
        Player player = Bukkit.getPlayer(uuid);
        IslonIsland island = islands.get(uuid);

        int currentSize = island.getBorderSize();
        int newSize = currentSize - size;

        island.getWorld().getWorldBorder().setSize(newSize);

        island.setBorderSize(newSize);
        saveIsland(island);
    }

    public boolean removeIsland(UUID uuid) {
        IslonIsland island = getIsland(uuid);
        if (island == null) return false;

        World world = island.getWorld();
        if (world != null) {
            for (Player player : world.getPlayers()) {
                player.teleport(Bukkit.getWorlds().get(0).getSpawnLocation());
                player.sendMessage(Component.text("Je eiland is verwijderd.", NamedTextColor.RED));
            }
            Bukkit.unloadWorld(world, false);
        }

        deleteIslandFromDB(uuid);
        islands.remove(uuid);
        return deleteWorldFolder(new File(Bukkit.getWorldContainer(), world.getName()));
    }

    private void deleteIslandFromDB(UUID uuid) {
        try (Connection conn = IslonApi.getDataSource().getConnection();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM islands WHERE owner = ?")) {
            stmt.setString(1, uuid.toString());
            stmt.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().severe("Fout bij verwijderen van eiland uit DB voor: " + uuid);
            e.printStackTrace();
        }
    }

    private boolean deleteWorldFolder(File path) {
        if (!path.exists()) return false;
        File[] files = path.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) deleteWorldFolder(file);
                else file.delete();
            }
        }
        return path.delete();
    }

    public void pasteSchematic(World world, Location loc, String schematicName) {
        Clipboard clipboard = schematicRegistry.get(schematicName);
        if (clipboard == null) {
            plugin.getLogger().warning("Kan schematic '" + schematicName + "' niet vinden.");
            return;
        }

        Bukkit.getScheduler().runTask(plugin, () -> {
            try (EditSession session = WorldEdit.getInstance().newEditSession(BukkitAdapter.adapt(world))) {
                Operation op = new ClipboardHolder(clipboard)
                        .createPaste(session)
                        .to(BlockVector3.at(loc.getBlockX(), loc.getBlockY(), loc.getBlockZ()))
                        .ignoreAirBlocks(false)
                        .build();
                Operations.complete(op);
                plugin.getLogger().info("✅ Schematic geplakt: " + schematicName + " op " + loc);
            } catch (Exception e) {
                plugin.getLogger().severe("❌ Fout bij plakken van schematic: " + schematicName);
                e.printStackTrace();
            }
        });
    }

    public IslonIsland getIsland(UUID uuid) {
        IslonIsland direct = islands.get(uuid);
        if (direct != null) return direct;
        return islands.values().stream()
                .filter(i -> i.getMembers().contains(uuid))
                .findFirst().orElse(null);
    }

    public boolean hasIsland(UUID uuid) {
        return getIsland(uuid) != null;
    }

    public Collection<IslonIsland> getAllIslands() {
        return islands.values();
    }
}
