package dev.ldhdev.islonApi.modules;

import dev.ldhdev.islonApi.modules.island.IslonIsland;
import dev.ldhdev.islonApi.modules.quests.QuestType;
import org.bukkit.entity.Player;

public interface IslandQuestAPI {
    QuestType getType();

    int getGoal();

    int getProgress(IslonIsland island);

    void addProgress(IslonIsland island, int amount);

    boolean isComplete(IslonIsland island);

    void reward(Player player, IslonIsland island);
}
