package dev.matswuuu.wada.menu.tutorial;

import dev.matswuuu.wada.menu.tutorial.data.TutorialPlayerData;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface TutorialPlayerDataProvider {

    @NotNull
    TutorialPlayerData getPlayerData(@NotNull Player player);

}
