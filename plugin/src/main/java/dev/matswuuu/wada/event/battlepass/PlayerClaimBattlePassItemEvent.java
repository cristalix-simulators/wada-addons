package dev.matswuuu.wada.event.battlepass;

import dev.matswuuu.wada.menu.battlepass.data.BattlePassItem;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@Getter
public class PlayerClaimBattlePassItemEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    private final BattlePassItem item;
    private final int level;
    private final String tier;

    public PlayerClaimBattlePassItemEvent(Player who, BattlePassItem item,
                                          int level, String tier) {
        super(who);
        this.item = item;
        this.level = level;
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
