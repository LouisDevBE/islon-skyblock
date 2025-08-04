package dev.ldhdev.islonApi.modules.economy;

import java.util.UUID;

public interface EconomyProvider {
    double getBalance(UUID uuid);
    void setBalance(UUID uuid, double amount);
    void add(UUID uuid, double amount);
    void remove(UUID uuid, double amount);
}
