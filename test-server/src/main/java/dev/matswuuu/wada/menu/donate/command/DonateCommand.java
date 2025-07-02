package dev.matswuuu.wada.menu.donate.command;

import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.DefaultValue;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.donate.DonateMenuTest;
import dev.matswuuu.wada.menu.tutorial.TutorialMenuTest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Command(aliases = "donate")
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DonateCommand {

    DonateMenuTest donateMenuTest;
    WadaAddons wadaAddons;

    @CommandHandler
    public void execute(@Sender Player player,
                        @DefaultValue boolean forceLoad) {
        val menu = wadaAddons.getMenuManager().getDonateMenu();
        if (forceLoad) menu.sendSettings(donateMenuTest.getDonateSettings(), player);
        menu.open(player);
    }

}
