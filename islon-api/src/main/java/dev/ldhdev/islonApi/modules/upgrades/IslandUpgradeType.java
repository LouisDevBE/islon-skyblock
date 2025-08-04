package dev.ldhdev.islonApi.modules.upgrades;

public enum IslandUpgradeType {
    BORDER("Grensgrootte", 100, 5),
    MEMBER_SLOTS("Leden Slots", 1, 3),
    GENERATOR_SPEED("Generator Snelheid", 1.0, 4);

    private final String displayName;
    private final double baseValue;
    private final int maxLevel;

    IslandUpgradeType(String displayName, double baseValue, int maxLevel) {
        this.displayName = displayName;
        this.baseValue = baseValue;
        this.maxLevel = maxLevel;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getBaseValue() {
        return baseValue;
    }

    public int getMaxLevel() {
        return maxLevel;
    }
}
