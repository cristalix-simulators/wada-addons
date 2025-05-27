package dev.matswuuu.wada.event.battlepass;

import dev.matswuuu.wada.menu.battlepass.data.BattlePassItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerBuyBattlePassItemEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    String tier;

    public PlayerBuyBattlePassItemEvent(Player who, String tier) {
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
