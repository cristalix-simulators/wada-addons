package dev.matswuuu.wada.menu.donate.command;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.donate.IDonateMenuModule;
import dev.matswuuu.wada.menu.donate.data.DonateSettings;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class DonateCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String alias, String[] args) {
        if (!(commandSender instanceof Player player)) return false;

        IDonateMenuModule donateMenu = WadaAddons.get().getMenuManager().getDonateMenu();
        if (args.length > 0) {
            DonateSettings settings = donateMenu.getDonateSettings();
            donateMenu.sendSettings(settings, player);
        }
        donateMenu.open(player);

        return true;
    }


}
