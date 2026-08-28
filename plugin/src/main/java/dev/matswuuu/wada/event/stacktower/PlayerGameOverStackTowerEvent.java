package dev.matswuuu.wada.event.stacktower;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

/**
 * Вызывается, когда игрок построил башню до верха или промахнулся мимо ряда
 */
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerGameOverStackTowerEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    int score;
    boolean win;

    public PlayerGameOverStackTowerEvent(Player who, int score, boolean win) {
        super(who);
        this.score = score;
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
