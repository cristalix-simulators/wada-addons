package dev.matswuuu.wada.menu.stacktower;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.event.stacktower.PlayerGameOverStackTowerEvent;
import dev.matswuuu.wada.menu.stacktower.data.StackTowerSettings;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class StackTowerMenuTest implements Listener {

    public void init() {
        StackTowerSettings settings = new StackTowerSettings();
        WadaAddons.get().getMenuManager().getStackTowerMenu().setSettings(settings);

        WadaAddons.registerBukkitEvents(this);
    }

    @EventHandler
    public void onGameOver(PlayerGameOverStackTowerEvent event) {
        System.out.println("[StackTower] " + event.getPlayer().getName()
                + " finished with score " + event.getScore()
                + ", win: " + event.isWin());
    }

}
