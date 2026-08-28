package dev.matswuuu.wada.event.game2048;

import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

/**
 * Вызывается, когда игрок проиграл или выиграл (собрал {@code winValue} плитку) в 2048
 */
@Getter
public class PlayerGameOver2048Event extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    private final int score;
    private final int maxTile;
    private final boolean win;

    public PlayerGameOver2048Event(Player who, int score, int maxTile, boolean win) {
        super(who);
        this.score = score;
        this.maxTile = maxTile;
        this.win = win;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

}
