package dev.matswuuu.wada.menu.tictactoe.command;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.tictactoe.ITicTacToeMenuModule;
import dev.matswuuu.wada.menu.tictactoe.data.TicTacToeDifficulty;
import dev.matswuuu.wada.menu.tictactoe.data.TicTacToeSettings;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TicTacToeCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String alias, String[] args) {
        if (!(commandSender instanceof Player player)) return false;

        ITicTacToeMenuModule ticTacToeMenu = WadaAddons.get().getMenuManager().getTicTacToeMenu();
        if (args.length >= 1) {
            try {
                int gridSize = Math.max(3, Math.min(Integer.parseInt(args[0]), 9));
                TicTacToeSettings settings = new TicTacToeSettings()
                        .setGridSize(gridSize)
                        .setWinLength(Math.min(3, gridSize));
                if (args.length >= 2) {
                    settings.setDifficulty(TicTacToeDifficulty.valueOf(args[1].toUpperCase()));
                }
                if (args.length >= 3 && ("endless".equalsIgnoreCase(args[2]) || Boolean.parseBoolean(args[2]))) {
                    settings.setEndless(true);
                }
                ticTacToeMenu.sendSettings(settings, player);
            } catch (IllegalArgumentException ignored) {
            }
        }
        ticTacToeMenu.open(player);

        return true;
    }

}
