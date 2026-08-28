package dev.matswuuu.wada.menu.gamechess.command;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.gamechess.IGameChessMenuModule;
import dev.matswuuu.wada.menu.gamechess.data.GameChessSettings;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class GameChessCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String alias, String[] args) {
        if (!(commandSender instanceof Player player)) return false;

        IGameChessMenuModule gameChessMenu = WadaAddons.get().getMenuManager().getGameChessMenu();
        if (args.length > 0) {
            GameChessSettings settings = gameChessMenu.getSettings();
            gameChessMenu.sendSettings(settings, player);
        }
        gameChessMenu.open(player);

        return true;
    }

}
