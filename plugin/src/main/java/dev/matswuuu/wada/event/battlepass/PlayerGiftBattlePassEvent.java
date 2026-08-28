package dev.matswuuu.wada.event.battlepass;

import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@Getter
public class PlayerGiftBattlePassEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    private final String target;
    private final String tier;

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
