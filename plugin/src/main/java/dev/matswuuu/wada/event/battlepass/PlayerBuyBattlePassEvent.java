package dev.matswuuu.wada.event.battlepass;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

import java.util.concurrent.CompletableFuture;

@Getter
public class PlayerBuyBattlePassEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    private final String tier;

    @Setter
    private CompletableFuture<?> updateFuture = CompletableFuture.completedFuture(null);

    public PlayerBuyBattlePassEvent(Player who, String tier) {
        super(who);
        this.tier = tier;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

}
