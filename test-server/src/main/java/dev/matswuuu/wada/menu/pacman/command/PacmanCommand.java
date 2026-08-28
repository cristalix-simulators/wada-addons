package dev.matswuuu.wada.menu.pacman.command;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.pacman.IPacmanMenuModule;
import dev.matswuuu.wada.menu.pacman.data.PacmanSettings;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PacmanCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String alias, String[] args) {
        if (!(commandSender instanceof Player player)) return false;

        IPacmanMenuModule pacmanMenu = WadaAddons.get().getMenuManager().getPacmanMenu();
        if (args.length >= 1) {
            try {
                int winLevels = Math.max(1, Math.min(Integer.parseInt(args[0]), 10));
                PacmanSettings settings = new PacmanSettings()
                        .setWinLevels(winLevels);
                if (args.length >= 2) {
                    settings.setLives(Math.max(1, Math.min(Integer.parseInt(args[1]), 9)));
                }
                pacmanMenu.sendSettings(settings, player);
            } catch (IllegalArgumentException ignored) {
            }
        }
        pacmanMenu.open(player);

        return true;
    }

}
