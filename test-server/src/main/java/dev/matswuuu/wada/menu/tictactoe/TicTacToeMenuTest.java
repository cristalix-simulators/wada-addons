package dev.matswuuu.wada.menu.tictactoe;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.event.tictactoe.PlayerGameOverTicTacToeEvent;
import dev.matswuuu.wada.menu.tictactoe.data.TicTacToeSettings;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public class TicTacToeMenuTest implements Listener {

    public void init() {
        TicTacToeSettings settings = new TicTacToeSettings();
        WadaAddons.get().getMenuManager().getTicTacToeMenu().setSettings(settings);

        WadaAddons.registerBukkitEvents(this);
    }

    @EventHandler
    public void onGameOver(PlayerGameOverTicTacToeEvent event) {
        System.out.println("[TicTacToe] " + event.getPlayer().getName()
                + ", win: " + event.isWin() + ", draw: " + event.isDraw()
                + ", moves: " + event.getMoves());
    }

}
