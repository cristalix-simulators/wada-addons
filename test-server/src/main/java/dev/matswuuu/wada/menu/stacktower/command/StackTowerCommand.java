package dev.matswuuu.wada.menu.stacktower.command;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.stacktower.IStackTowerMenuModule;
import dev.matswuuu.wada.menu.stacktower.data.StackTowerSettings;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class StackTowerCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String alias, String[] args) {
        if (!(commandSender instanceof Player player)) return false;

        IStackTowerMenuModule stackTowerMenu = WadaAddons.get().getMenuManager().getStackTowerMenu();
        if (args.length >= 1) {
            try {
                int height = Math.max(8, Math.min(Integer.parseInt(args[0]), 20));
                StackTowerSettings settings = new StackTowerSettings()
                        .setHeight(height);
                if (args.length >= 2) {
                    long interval = Long.parseLong(args[1]);
                    settings.setStartIntervalMs(Math.max(40L, Math.min(interval, 400L)));
                }
                stackTowerMenu.sendSettings(settings, player);
            } catch (IllegalArgumentException ignored) {
            }
        }
        stackTowerMenu.open(player);

        return true;
    }

}
