package dev.matswuuu.wada.menu.donate.command;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.donate.DonateMenuTest;
import dev.matswuuu.wada.menu.donate.IDonateMenuModule;
import dev.matswuuu.wada.menu.donate.data.DonateSettings;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class DonateCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String alias, String[] args) {
        if (!(commandSender instanceof Player player)) return false;

        IDonateMenuModule donateMenu = WadaAddons.get().getMenuManager().getDonateMenu();

        if (args.length == 0) {
            donateMenu.open(player);
            return true;
        }

        String arg = args[0];

        if (arg.equalsIgnoreCase("list")) {
            player.sendMessage(ChatColor.GREEN + "Available donate configs:");
            for (String name : DonateMenuTest.getSettingsMap().keySet()) {
                player.sendMessage(ChatColor.GRAY + " - " + ChatColor.WHITE + name);
            }
            return true;
        }

        Map<String, DonateSettings> configs = DonateMenuTest.getSettingsMap();
        DonateSettings settings = configs.get(arg);
        if (settings == null) {
            player.sendMessage(ChatColor.RED + "Unknown config: " + arg);
            player.sendMessage(ChatColor.GRAY + "Use /donate list to see available configs.");
            return true;
        }

        donateMenu.setDonateSettings(settings);
        donateMenu.sendSettings(settings, player);
        donateMenu.open(player);

        return true;
    }
}
