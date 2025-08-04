package dev.ldhdev.islonApi;

import co.aikar.commands.BukkitCommandManager;
import dev.ldhdev.islonApi.config.ConfigAPI;
import dev.ldhdev.islonApi.interfaces.SkyblockModule;
import dev.ldhdev.islonApi.modules.IslandQuestAPI;
import dev.ldhdev.islonApi.modules.IslandUpgradeAPI;
import dev.ldhdev.islonApi.modules.IslonEconomyAPI;
import dev.ldhdev.islonApi.modules.IslonIslandAPI;
import nl.odalitadevelopments.menus.OdalitaMenus;

import javax.sql.DataSource;
import java.util.List;

public interface IIslonApi {
    List<SkyblockModule> getSkyblockModules();

    DataSource getDataSource();

    BukkitCommandManager getCommandManager();

    void registerModule(SkyblockModule module);

    OdalitaMenus getOdalitaMenus();

    IslonIslandAPI getIslonIslandAPI();

    IslonEconomyAPI getIslonEconomyAPI();

    IslandQuestAPI getIslandQuestAPI();

    IslandUpgradeAPI getIslandUpgradeAPI();

    ConfigAPI getConfigAPI();
}
