package dev.matswuuu.wada.event.battlepass;

import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMission;
import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMissionPeriod;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

@Getter
public class PlayerGetBattlePassMissionXpEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    private final BattlePassMissionPeriod period;
    private final BattlePassMission mission;
    private final int nextLevel;

    public PlayerGetBattlePassMissionXpEvent(Player who,
                                             BattlePassMissionPeriod period,
                                             BattlePassMission mission,
                                             int nextLevel) {
        super(who);
        this.period = period;
        this.mission = mission;
        this.nextLevel = nextLevel;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

}
