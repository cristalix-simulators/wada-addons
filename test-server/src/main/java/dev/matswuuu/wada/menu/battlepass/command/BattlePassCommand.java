package dev.matswuuu.wada.menu.battlepass.command;

import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.wada.WadaAddons;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Command(aliases = "bp")
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BattlePassCommand {

    WadaAddons wadaAddons;

    @CommandHandler
    public void execute(@Sender Player player) {
        wadaAddons.getMenuManager().getBattlePassMenu().open(player);
    }

}
