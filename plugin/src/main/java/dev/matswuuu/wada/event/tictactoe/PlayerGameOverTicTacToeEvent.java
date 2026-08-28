package dev.matswuuu.wada.event.tictactoe;

import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

/**
 * Вызывается, когда игрок выиграл, проиграл боту или сыграл вничью в крестики-нолики
 */
@Getter
public class PlayerGameOverTicTacToeEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    private final boolean win;
    private final boolean draw;
    private final int moves;

    public PlayerGameOverTicTacToeEvent(Player who, boolean win, boolean draw, int moves) {
        super(who);
        this.win = win;
        this.draw = draw;
        this.moves = moves;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

}
