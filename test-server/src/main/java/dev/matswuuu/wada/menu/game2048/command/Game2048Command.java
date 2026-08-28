package dev.matswuuu.wada.menu.game2048.command;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.game2048.IGame2048MenuModule;
import dev.matswuuu.wada.menu.game2048.data.Game2048Settings;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class Game2048Command implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String alias, String[] args) {
        if (!(commandSender instanceof Player player)) return false;

        IGame2048MenuModule game2048Menu = WadaAddons.get().getMenuManager().getGame2048Menu();
        if (args.length > 0) {
            Game2048Settings settings = game2048Menu.getSettings();
            game2048Menu.sendSettings(settings, player);
        }
        game2048Menu.open(player);

        return true;
    }

}
