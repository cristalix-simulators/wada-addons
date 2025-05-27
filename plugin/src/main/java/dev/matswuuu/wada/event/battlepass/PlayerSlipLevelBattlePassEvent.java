package dev.matswuuu.wada.event.battlepass;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerSlipLevelBattlePassEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    int levels;

    public PlayerSlipLevelBattlePassEvent(Player who, int levels) {
        super(who);
        this.levels = levels;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

}
