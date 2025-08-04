package dev.ldhdev.islonApi.modules.quests;

public enum QuestType {
    REAK_BLOCK("Breek blokken"),
    EARN_MONEY("Verdien geld"),
    KILL_MOBS("Versla mobs"),
    PLACE_BLOCK("Plaats blokken");

    private final String description;

    QuestType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
