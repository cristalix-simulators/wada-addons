package dev.matswuuu.wada.event.battlepass;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

import java.util.concurrent.CompletableFuture;

@Getter
public class PlayerSkipLevelBattlePassEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    private final int levels;

    @Setter
    private CompletableFuture<?> updateFuture = CompletableFuture.completedFuture(null);

    public PlayerSkipLevelBattlePassEvent(Player who, int levels) {
        super(who);
        this.levels = levels;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

}
