package dev.ldhdev.islonApi;

import co.aikar.commands.BukkitCommandManager;
import dev.ldhdev.islonApi.config.ConfigAPI;
import dev.ldhdev.islonApi.interfaces.SkyblockModule;
import dev.ldhdev.islonApi.modules.IslandQuestAPI;
import dev.ldhdev.islonApi.modules.IslandUpgradeAPI;
import dev.ldhdev.islonApi.modules.IslonEconomyAPI;
import dev.ldhdev.islonApi.modules.IslonIslandAPI;
import org.bukkit.plugin.java.JavaPlugin;
import nl.odalitadevelopments.menus.OdalitaMenus;

import javax.sql.DataSource;
import java.util.List;

public final class IslonApi {

    protected static IIslonApi api;
    protected static JavaPlugin plugin;

    public static List<SkyblockModule> getSkyblockModules() {
        return api.getSkyblockModules();
    }

    public static DataSource getDataSource() {
        return api.getDataSource();
    }

    public static BukkitCommandManager getCommandManager() {
        return api.getCommandManager();
    }

    public static OdalitaMenus getOdalitaMenus() {
        return api.getOdalitaMenus();
    }

    public static IslonIslandAPI getIslonIslandAPI() {
        return api.getIslonIslandAPI();
    }

    public static IslonEconomyAPI getIslonEconomyAPI() {
        return api.getIslonEconomyAPI();
    }

    public static IslandUpgradeAPI getIslandUpgradeAPI() {
        return api.getIslandUpgradeAPI();
    }

    public static IslandQuestAPI getIslandQuestAPI() {
        return api.getIslandQuestAPI();
    }

    public static void registerModule(SkyblockModule module) {
        api.getSkyblockModules().add(module);
    }

    public static ConfigAPI getConfigAPI() {
        return api.getConfigAPI();
    }

}
