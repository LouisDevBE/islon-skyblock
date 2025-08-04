package dev.ldhdev.islonQuests;

import dev.ldhdev.islonApi.interfaces.SkyblockModule;
import dev.ldhdev.islonApi.modules.IslandQuestAPI;
import dev.ldhdev.islonApi.modules.island.IslonIsland;
import dev.ldhdev.islonApi.modules.quests.QuestType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class IslonQuests implements SkyblockModule, IslandQuestAPI {
    @Override
    public void register(JavaPlugin plugin) {

    }

    @Override
    public void unregister(JavaPlugin plugin) {

    }

    @Override
    public String getName() {
        return "Quests";
    }

    @Override
    public QuestType getType() {
        return null;
    }

    @Override
    public int getGoal() {
        return 0;
    }

    @Override
    public int getProgress(IslonIsland island) {
        return 0;
    }

    @Override
    public void addProgress(IslonIsland island, int amount) {

    }

    @Override
    public boolean isComplete(IslonIsland island) {
        return false;
    }

    @Override
    public void reward(Player player, IslonIsland island) {

    }
}
