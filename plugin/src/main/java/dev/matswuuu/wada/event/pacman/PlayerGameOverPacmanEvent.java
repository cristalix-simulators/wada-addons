package dev.matswuuu.wada.event.pacman;

import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

/**
 * Вызывается, когда игрок завершил игру в пакман
 */
@Getter
public class PlayerGameOverPacmanEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    private final int score;
    private final int level;
    private final boolean win;

    public PlayerGameOverPacmanEvent(Player who, int score, int level, boolean win) {
        super(who);
        this.score = score;
        this.level = level;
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
