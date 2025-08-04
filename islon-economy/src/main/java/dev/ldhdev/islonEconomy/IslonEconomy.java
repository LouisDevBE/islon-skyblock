package dev.ldhdev.islonEconomy;

import dev.ldhdev.islonApi.IslonApi;
import dev.ldhdev.islonApi.interfaces.SkyblockModule;
import dev.ldhdev.islonApi.modules.IslonEconomyAPI;
import dev.ldhdev.islonApi.modules.economy.EconomyProvider;
import dev.ldhdev.islonEconomy.command.AdminCommand;
import dev.ldhdev.islonEconomy.command.BalanceCommand;
import dev.ldhdev.islonEconomy.provider.BuildtInProvider;
import dev.ldhdev.islonEconomy.provider.BuiltinVaultProvider;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

public final class IslonEconomy implements SkyblockModule, IslonEconomyAPI {

    private EconomyProvider provider;

    @Override
    public void register(JavaPlugin plugin) {
        this.provider = new BuildtInProvider(IslonApi.getDataSource());

        IslonApi.getCommandManager().registerCommand(new BalanceCommand(this.provider));
        IslonApi.getCommandManager().registerCommand(new AdminCommand(this.provider));

        if (Bukkit.getPluginManager().isPluginEnabled("Vault")) {
            BuiltinVaultProvider vaultEconomy = new BuiltinVaultProvider(this.provider, plugin);
            Bukkit.getServicesManager().register(Economy.class, vaultEconomy, plugin, ServicePriority.Normal);
            plugin.getLogger().info("IslonEconomy Vault provider succesvol geregistreerd!");
        } else {
            plugin.getLogger().warning("Vault niet gevonden. Economy werkt nog steeds, maar andere plugins kunnen je economie niet gebruiken.");
        }
    }

    @Override
    public void unregister(JavaPlugin plugin) {
        this.provider = null;
    }

    @Override
    public String getName() {
        return "Economy";
    }

    @Override
    public EconomyProvider getEconomyProvider() {
        return this.provider;
    }
}
