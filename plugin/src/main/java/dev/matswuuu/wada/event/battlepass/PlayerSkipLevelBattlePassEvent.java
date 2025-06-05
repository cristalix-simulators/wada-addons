package dev.matswuuu.wada.event.battlepass;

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
public class PlayerSkipLevelBattlePassEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    int levels;

    @Setter
    @NonFinal
    CompletableFuture<?> updateFuture = CompletableFuture.completedFuture(null);

    public PlayerSkipLevelBattlePassEvent(Player who, int levels) {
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
