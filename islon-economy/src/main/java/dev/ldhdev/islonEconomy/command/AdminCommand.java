package dev.ldhdev.islonEconomy.command;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Name;
import co.aikar.commands.annotation.Subcommand;
import dev.ldhdev.islonApi.modules.economy.EconomyProvider;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

@CommandAlias("economy-admin")
@CommandPermission("islon.commands.economy.admin")
public class AdminCommand extends BaseCommand {

    EconomyProvider economyProvider;

    public AdminCommand(EconomyProvider provider) {
        economyProvider = provider;
    }

    @Subcommand("pay")
    public void onPay(Player player, @Name("target") Player target, @Name("amount") double amount) {
        if(economyProvider.getBalance(player.getUniqueId()) < amount) {
            player.sendMessage(Component.text("You do not have enough money to pay $" + amount + " to " + target.getName(), NamedTextColor.RED));
            return;
        }

        economyProvider.remove(player.getUniqueId(), amount);
        economyProvider.add(target.getUniqueId(), amount);

        target.sendMessage(Component.text("You received $" + amount + " from " + player.getName(), NamedTextColor.GREEN));
    }

    @Subcommand("add")
    public void onAdd(Player player, @Name("target") Player target, @Name("amount") double amount) {
        economyProvider.add(target.getUniqueId(), amount);
        target.sendMessage(Component.text("You received $" + amount + " from an operator", NamedTextColor.GREEN));
    }

    @Subcommand("remove")
    public void onRemove(Player player, @Name("target") Player target, @Name("amount") double amount) {
        economyProvider.remove(target.getUniqueId(), amount);
        target.sendMessage(Component.text("An operator removed $" + amount + " of you!", NamedTextColor.RED));
    }
}
