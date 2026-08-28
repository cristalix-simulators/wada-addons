package dev.matswuuu.wada.menu.minesweeper;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.event.minesweeper.PlayerGameOverMinesweeperEvent;
import dev.matswuuu.wada.menu.minesweeper.data.MinesweeperSettings;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class MinesweeperMenuTest implements Listener {

    public void init() {
        MinesweeperSettings settings = new MinesweeperSettings();
        WadaAddons.get().getMenuManager().getMinesweeperMenu().setSettings(settings);

        WadaAddons.registerBukkitEvents(this);
    }

    @EventHandler
    public void onGameOver(PlayerGameOverMinesweeperEvent event) {
        System.out.println("[Minesweeper] " + event.getPlayer().getName()
                + " finished in " + event.getTimeSeconds()
                + "s, win: " + event.isWin());
    }

}
