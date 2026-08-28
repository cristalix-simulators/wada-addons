package dev.matswuuu.wada.menu.gamechess;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.event.gamechess.PlayerGameOverChessEvent;
import dev.matswuuu.wada.menu.gamechess.data.GameChessSettings;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class GameChessMenuTest implements Listener {

    public void init() {
        GameChessSettings settings = new GameChessSettings();
        WadaAddons.get().getMenuManager().getGameChessMenu().setSettings(settings);

        WadaAddons.registerBukkitEvents(this);
    }

    @EventHandler
    public void onGameOver(PlayerGameOverChessEvent event) {
        System.out.println("[Chess] " + event.getPlayer().getName()
                + " result: " + event.getResult()
                + ", reason: " + event.getReason()
                + ", moves: " + event.getMoves());
    }

}
