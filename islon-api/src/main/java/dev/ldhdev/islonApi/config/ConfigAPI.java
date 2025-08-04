package dev.ldhdev.islonApi.config;

import dev.ldhdev.islonApi.interfaces.SkyblockModule;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public interface ConfigAPI {

    FileConfiguration load(JavaPlugin plugin, SkyblockModule moduleName, String fileName);


}
