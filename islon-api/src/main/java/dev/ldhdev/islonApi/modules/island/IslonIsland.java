package dev.ldhdev.islonApi.modules.island;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.World;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
public class IslonIsland {

    private final UUID owner;
    private final World world;
    private final Set<UUID> members = new HashSet<>();

    private double exp;
    private int level = 1;
    private double bankMoney;

    private int memberSlots = 3;
    private int borderSize = 100;

    public IslonIsland(UUID owner, World world) {
        this.owner = owner;
        this.world = world;
    }

    public void addMember(UUID uuid) {
        members.add(uuid);
    }

    public void removeMember(UUID uuid) {
        members.remove(uuid);
    }

    public void addExp(double amount) {
        this.exp += amount;
    }

    public void removeExp(double amount) {
        this.exp -= amount;
    }
}
