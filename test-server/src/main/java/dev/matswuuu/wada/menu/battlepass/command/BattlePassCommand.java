package dev.matswuuu.wada.menu.battlepass.command;

import dev.matswuuu.wada.WadaAddons;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class BattlePassCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String alias, String[] args) {
        if (!(commandSender instanceof Player player)) return false;

        var battlePassMenu = WadaAddons.get().getMenuManager().getBattlePassMenu();
        if (args.length > 0) {
            var settings = battlePassMenu.getBattlePassSettings();
            battlePassMenu.sendSettings(settings, player);
        }
        battlePassMenu.open(player);

        return true;
    }


}
