package dev.matswuuu.wada.event.gamechess;

import dev.matswuuu.wada.menu.gamechess.data.GameChessOverReason;
import dev.matswuuu.wada.menu.gamechess.data.GameChessResult;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

/**
 * Вызывается, когда игрок выиграл, проиграл или сыграл вничью в шахматы против бота
 */
@Getter
public class PlayerGameOverChessEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    private final GameChessResult result;
    private final GameChessOverReason reason;
    private final int moves;

    public PlayerGameOverChessEvent(Player who, GameChessResult result, GameChessOverReason reason, int moves) {
        super(who);
        this.result = result;
        this.reason = reason;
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
