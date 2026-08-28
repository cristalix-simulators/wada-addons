package dev.matswuuu.wada.event.checkers;

import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

/**
 * Вызывается, когда игрок выиграл, проиграл боту или сыграл вничью в шашки
 */
@Getter
public class PlayerGameOverCheckersEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    private final boolean win;
    private final boolean draw;
    private final int capturedPieces;
    private final int lostPieces;

    public PlayerGameOverCheckersEvent(Player who, boolean win, boolean draw, int capturedPieces, int lostPieces) {
        super(who);
        this.win = win;
        this.draw = draw;
        this.capturedPieces = capturedPieces;
        this.lostPieces = lostPieces;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

}
