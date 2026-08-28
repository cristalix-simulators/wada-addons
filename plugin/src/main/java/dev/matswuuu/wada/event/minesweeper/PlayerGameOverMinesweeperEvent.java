package dev.matswuuu.wada.event.minesweeper;

import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

/**
 * Вызывается, когда игрок выиграл или проиграл в сапёра
 */
@Getter
public class PlayerGameOverMinesweeperEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    private final boolean win;
    private final int timeSeconds;

    public PlayerGameOverMinesweeperEvent(Player who, boolean win, int timeSeconds) {
        super(who);
        this.win = win;
        this.timeSeconds = timeSeconds;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

}
