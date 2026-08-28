package dev.matswuuu.wada.menu.minesweeper.command;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.minesweeper.IMinesweeperMenuModule;
import dev.matswuuu.wada.menu.minesweeper.data.MinesweeperSettings;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class MinesweeperCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String alias, String[] args) {
        if (!(commandSender instanceof Player player)) return false;

        IMinesweeperMenuModule minesweeperMenu = WadaAddons.get().getMenuManager().getMinesweeperMenu();
        if (args.length >= 3) {
            try {
                int width = Integer.parseInt(args[0]);
                int height = Integer.parseInt(args[1]);
                int minesCount = Integer.parseInt(args[2]);
                MinesweeperSettings settings = new MinesweeperSettings(width, height, minesCount);
                minesweeperMenu.sendSettings(settings, player);
            } catch (NumberFormatException ignored) {
            }
        }
        minesweeperMenu.open(player);

        return true;
    }

}
