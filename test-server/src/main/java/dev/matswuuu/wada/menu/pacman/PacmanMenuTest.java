package dev.matswuuu.wada.menu.pacman;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.event.pacman.PlayerGameOverPacmanEvent;
import dev.matswuuu.wada.menu.pacman.data.PacmanSettings;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class PacmanMenuTest implements Listener {

    public void init() {
        PacmanSettings settings = new PacmanSettings();
        WadaAddons.get().getMenuManager().getPacmanMenu().setSettings(settings);

        WadaAddons.registerBukkitEvents(this);
    }

    @EventHandler
    public void onGameOver(PlayerGameOverPacmanEvent event) {
        System.out.println("[Pacman] " + event.getPlayer().getName()
                + " finished with score " + event.getScore()
                + ", level " + event.getLevel()
                + ", win: " + event.isWin());
    }

}
