package dev.matswuuu.wada.menu.tutorial.command;

import dev.matswuuu.sprukkit.command.annotations.Command;
import dev.matswuuu.sprukkit.command.annotations.CommandHandler;
import dev.matswuuu.sprukkit.command.annotations.validation.DefaultValue;
import dev.matswuuu.sprukkit.command.annotations.validation.Sender;
import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.tutorial.TutorialMenuTest;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.entity.Player;
import org.springframework.stereotype.Component;

@Command(aliases = "tts")
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TutorialCommand {

    TutorialMenuTest tutorialMenuTest;
    WadaAddons wadaAddons;

    @CommandHandler
    public void execute(@Sender Player player,
                        String topicId,
                        @DefaultValue boolean forceLoad) {
        val menu = wadaAddons.getMenuManager().getTutorialMenu();
        if (forceLoad) menu.sendSettings(tutorialMenuTest.getTutorialSettings(), player);
        menu.openTutorial(topicId, player);
    }

}
