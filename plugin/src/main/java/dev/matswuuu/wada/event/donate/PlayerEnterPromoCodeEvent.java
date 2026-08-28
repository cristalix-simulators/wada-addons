package dev.matswuuu.wada.event.donate;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@Getter
public class PlayerEnterPromoCodeEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    private final String promoCode;

    @Setter
    private Result result = Result.SUCCESS;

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
