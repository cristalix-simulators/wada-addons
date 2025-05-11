package dev.matswuuu.wada.event;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerEnterPromoCodeEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    String promoCode;

    @Setter
    @NonFinal
    Result result = Result.SUCCESS;

    public PlayerEnterPromoCodeEvent(Player who, String promoCode) {
        super(who);
        this.promoCode = promoCode;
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
