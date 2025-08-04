package dev.ldhdev.islonCore;

import co.aikar.commands.BukkitCommandManager;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import dev.ldhdev.islonAchievements.IslonAchievements;
import dev.ldhdev.islonApi.IIslonApi;
import dev.ldhdev.islonApi.IslonApi;
import dev.ldhdev.islonApi.config.ConfigAPI;
import dev.ldhdev.islonApi.interfaces.SkyblockModule;
import dev.ldhdev.islonApi.modules.IslandQuestAPI;
import dev.ldhdev.islonApi.modules.IslandUpgradeAPI;
import dev.ldhdev.islonApi.modules.IslonEconomyAPI;
import dev.ldhdev.islonApi.modules.IslonIslandAPI;
import dev.ldhdev.islonCommon.reflection.JavaReflections;
import dev.ldhdev.islonCore.listener.PlayerListener;
import dev.ldhdev.islonCrates.IslonCrates;
import dev.ldhdev.islonEconomy.IslonEconomy;
import dev.ldhdev.islonEvents.IslonEvents;
import dev.ldhdev.islonIslands.IslonIslands;
import dev.ldhdev.islonMinions.IslonMinions;
import dev.ldhdev.islonPvp.IslonPvp;
import dev.ldhdev.islonQuests.IslonQuests;
import dev.ldhdev.islonRobots.IslonRobots;
import dev.ldhdev.islonShops.IslonShops;
import dev.ldhdev.islonUpgrades.IslonUpgrades;
import lombok.Getter;
import nl.odalitadevelopments.menus.OdalitaMenus;
import org.bukkit.plugin.java.JavaPlugin;

import javax.sql.DataSource;
import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;


@Getter
public final class IslonCore extends JavaPlugin implements IIslonApi {
    private final List<SkyblockModule> modules = new ArrayList<>();

    private IslonAchievements islonAchievements;
    private IslonCrates islonCrates;
    private IslonEconomy islonEconomy;
    private IslonEvents islonEvents;
    private IslonIslands islonIslands;
    private IslonMinions islonMinions;
    private IslonPvp islonPvp;
    private IslonQuests islonQuests;
    private IslonRobots islonRobots;
    private IslonShops islonShops;
    private IslonUpgrades islonUpgrades;

    private BukkitCommandManager commandManager;
    private HikariDataSource dataSource;
    private OdalitaMenus odalitaMenus;
    private ConfigAPI configAPI;


    @Override
    public void onLoad() {
        JavaReflections.getField(IslonApi.class, IIslonApi.class, "api").set(null, this);
        JavaReflections.getField(IslonApi.class, JavaPlugin.class, "plugin").set(null, this);

    }

    @Override
    public void onEnable() {
        this.commandManager = new BukkitCommandManager(this);
        this.setupDatabase();

        this.registerModule(this.islonAchievements = new IslonAchievements());
        this.registerModule(this.islonEconomy = new IslonEconomy());
        this.registerModule(this.islonCrates = new IslonCrates());
        this.registerModule(this.islonEvents = new IslonEvents());
        this.registerModule(this.islonIslands = new IslonIslands());
        this.registerModule(this.islonMinions = new IslonMinions());
        this.registerModule(this.islonQuests = new IslonQuests());
        this.registerModule(this.islonRobots = new IslonRobots());
        this.registerModule(this.islonShops = new IslonShops());
        this.registerModule(this.islonUpgrades = new IslonUpgrades());
        this.registerModule(this.islonPvp = new IslonPvp());

        this.loadExternalModules();

        this.getLogger().info("Total registerd modules " + this.modules.size());

        this.getServer().getPluginManager().registerEvents(new PlayerListener(this), this);

    }

    public void registerModule(SkyblockModule module) {
        this.modules.add(module);
        module.register(this);
        getLogger().info("Registerd module: " + module.getName());
    }

    private void setupDatabase() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://localhost:3306/islon");
        config.setUsername("root");
        config.setPassword("");
        config.setMaximumPoolSize(10);
        config.setPoolName("IslonMainPool");

        this.dataSource = new HikariDataSource(config);
    }

    private void loadExternalModules() {
        File modulesDir = new File(getDataFolder(), "modules");
        if (!modulesDir.exists()) modulesDir.mkdirs();

        File[] files = modulesDir.listFiles((dir, name) -> name.endsWith(".jar"));
        if (files == null) return;

        for (File file : files) {
            try {
                URLClassLoader classLoader = new URLClassLoader(
                        new URL[]{file.toURI().toURL()},
                        this.getClass().getClassLoader()
                );

                try (JarFile jar = new JarFile(file)) {
                    Enumeration<JarEntry> entries = jar.entries();
                    while (entries.hasMoreElements()) {
                        JarEntry entry = entries.nextElement();
                        if (entry.getName().endsWith(".class")) {
                            String className = entry.getName()
                                    .replace("/", ".").replace(".class", "");
                            Class<?> clazz = classLoader.loadClass(className);
                            if (SkyblockModule.class.isAssignableFrom(clazz)) {
                                SkyblockModule module = (SkyblockModule) clazz.getDeclaredConstructor().newInstance();
                                registerModule(module);
                                break;
                            }
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onDisable() {
        for (SkyblockModule module : this.modules) {
            module.unregister(this);
        }
        this.modules.clear();
    }

    @Override
    public List<SkyblockModule> getSkyblockModules() {
        return this.modules;
    }

    @Override
    public DataSource getDataSource() {
        return this.dataSource;
    }

    @Override
    public BukkitCommandManager getCommandManager() {
        return commandManager;
    }

    @Override
    public IslonIslandAPI getIslonIslandAPI() {
        return this.islonIslands;
    }

    @Override
    public IslonEconomyAPI getIslonEconomyAPI() {
        return this.islonEconomy;
    }

    @Override
    public IslandQuestAPI getIslandQuestAPI() {
        return this.islonQuests;
    }

    @Override
    public IslandUpgradeAPI getIslandUpgradeAPI() {
        return this.islonUpgrades.getIslandUpgradeAPI();
    }

    @Override
    public OdalitaMenus getOdalitaMenus() {
        return this.odalitaMenus;
    }

    @Override
    public ConfigAPI getConfigAPI() {
        return this.configAPI;
    }

}
