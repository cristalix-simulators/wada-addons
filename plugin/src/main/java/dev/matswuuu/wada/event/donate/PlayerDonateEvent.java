package dev.matswuuu.wada.event.donate;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

import java.util.concurrent.CompletableFuture;

@Getter
public class PlayerDonateEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    private final String key;
    private final int amount;
    private final String currencyKey;

    @Setter
    private CompletableFuture<Result> result = CompletableFuture.completedFuture(Result.SUCCESS);

    public PlayerDonateEvent(Player who, String key, int amount, String currencyKey) {
        super(who);
        this.key = key;
        this.amount = amount;
        this.currencyKey = currencyKey;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

    public enum Result {
        SUCCESS,
        FAIL
    }

}
