package dev.ldhdev.islonEconomy.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import dev.ldhdev.islonApi.IslonApi;
import dev.ldhdev.islonApi.modules.economy.EconomyProvider;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

@CommandAlias("balance|bal")
@CommandPermission("islon.commands.economy.balance")
public class BalanceCommand extends BaseCommand {

    private EconomyProvider provider;

    public BalanceCommand(EconomyProvider provider) {
        this.provider = provider;
    }

    @Default
    public void onDefault(Player player) {
        double current = provider.getBalance(player.getUniqueId());
        player.sendMessage(Component.text("You have $" + current, NamedTextColor.GREEN));
    }
}
