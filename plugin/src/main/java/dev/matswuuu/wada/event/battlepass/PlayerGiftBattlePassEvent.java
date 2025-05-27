package dev.matswuuu.wada.event.battlepass;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerGiftBattlePassEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    String target;
    String tier;

    public PlayerGiftBattlePassEvent(Player who, String target, String tier) {
        super(who);
        this.target = target;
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
