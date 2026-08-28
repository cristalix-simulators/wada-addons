package dev.matswuuu.wada.menu.battlepass.command;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.battlepass.IBattlePassMenuModule;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassSettings;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class BattlePassCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String alias, String[] args) {
        if (!(commandSender instanceof Player player)) return false;

        IBattlePassMenuModule battlePassMenu = WadaAddons.get().getMenuManager().getBattlePassMenu();
        if (args.length > 0) {
            BattlePassSettings settings = battlePassMenu.getBattlePassSettings();
            battlePassMenu.sendSettings(settings, player);
        }
        battlePassMenu.open(player);

        return true;
    }


}
