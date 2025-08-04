package dev.ldhdev.islonApi.interfaces;

import org.bukkit.plugin.java.JavaPlugin;

public interface SkyblockModule {
    void register(JavaPlugin plugin);
    void unregister(JavaPlugin plugin);
    String getName();
}


