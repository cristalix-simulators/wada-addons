package dev.matswuuu.wada.event.donate;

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
public class PlayerPurchaseGiftEvent extends PlayerEvent {
    public static final HandlerList handlers = new HandlerList();

    String key;
    int amount;
    String currencyKey;
    String receiver;

    @Setter
    @NonFinal
    CompletableFuture<PlayerDonateEvent.Result> result = CompletableFuture.completedFuture(PlayerDonateEvent.Result.SUCCESS);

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
