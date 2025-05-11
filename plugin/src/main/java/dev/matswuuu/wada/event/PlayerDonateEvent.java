package dev.matswuuu.wada.event;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.event.player.PlayerJoinEvent;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerDonateEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    String key;
    int amount;
    String currencyKey;

    @Getter
    @NonFinal
    Result result = Result.SUCCESS;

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
