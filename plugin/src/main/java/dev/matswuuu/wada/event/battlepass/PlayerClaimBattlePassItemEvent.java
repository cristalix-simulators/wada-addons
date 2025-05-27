package dev.matswuuu.wada.event.battlepass;

import dev.matswuuu.wada.event.donate.PlayerEnterPromoCodeEvent;
import dev.matswuuu.wada.menu.battlepass.data.BattlePassItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerClaimBattlePassItemEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    BattlePassItem item;

    public PlayerClaimBattlePassItemEvent(Player who, BattlePassItem item) {
        super(who);
        this.item = item;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

}
