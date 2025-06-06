package dev.matswuuu.wada.menu.battlepass.command;

import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.wada.WadaAddons;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Command(aliases = "bp")
@Component
public class BattlePassCommand {

    @CommandHandler
    public void execute(@Sender Player player) {
        WadaAddons.get().getMenuManager().getBattlePassMenu().open(player);
    }

}
