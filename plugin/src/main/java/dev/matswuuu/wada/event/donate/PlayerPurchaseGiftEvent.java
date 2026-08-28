package dev.matswuuu.wada.event.donate;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

import java.util.concurrent.CompletableFuture;

@Getter
public class PlayerPurchaseGiftEvent extends PlayerEvent {
    public static final HandlerList handlers = new HandlerList();

    private final String key;
    private final int amount;
    private final String currencyKey;
    private final String receiver;

    @Setter
    private CompletableFuture<PlayerDonateEvent.Result> result = CompletableFuture.completedFuture(PlayerDonateEvent.Result.SUCCESS);

    public PlayerPurchaseGiftEvent(Player who, String key, int amount, String currencyKey, String receiver) {
        super(who);
        this.key = key;
        this.amount = amount;
        this.currencyKey = currencyKey;
        this.receiver = receiver;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}
