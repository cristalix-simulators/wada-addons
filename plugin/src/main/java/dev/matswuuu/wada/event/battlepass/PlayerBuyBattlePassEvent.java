package dev.matswuuu.wada.event.battlepass;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

import java.util.concurrent.CompletableFuture;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerBuyBattlePassEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    String tier;

    @Setter
    @NonFinal
    CompletableFuture<?> updateFuture = CompletableFuture.completedFuture(null);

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
