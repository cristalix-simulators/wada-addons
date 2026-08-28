package dev.matswuuu.wada.menu.tutorial.command;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.tutorial.ITutorialMenuModule;
import dev.matswuuu.wada.menu.tutorial.data.TutorialSettings;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TutorialCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String alias, String[] args) {
        if (!(commandSender instanceof Player player)) return false;

        ITutorialMenuModule tutorialMenu = WadaAddons.get().getMenuManager().getTutorialMenu();
        if (args.length > 0) {
            TutorialSettings settings = tutorialMenu.getTutorialSettings();
            tutorialMenu.sendSettings(settings, player);
        }

        String topic = args[0];
        tutorialMenu.openTutorial(topic, player);

        return true;
    }


}
