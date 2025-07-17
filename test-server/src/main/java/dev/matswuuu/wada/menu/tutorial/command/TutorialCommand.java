package dev.matswuuu.wada.menu.tutorial.command;

import dev.matswuuu.wada.WadaAddons;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TutorialCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String alias, String[] args) {
        if (!(commandSender instanceof Player player)) return false;

        var tutorialMenu = WadaAddons.get().getMenuManager().getTutorialMenu();
        if (args.length > 0) {
            var settings = tutorialMenu.getTutorialSettings();
            tutorialMenu.sendSettings(settings, player);
        }

        var topic = args[0];
        tutorialMenu.openTutorial(topic, player);

        return true;
    }


}
