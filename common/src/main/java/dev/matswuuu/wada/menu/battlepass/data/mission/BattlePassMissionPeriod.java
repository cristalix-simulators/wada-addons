package dev.matswuuu.wada.menu.battlepass.data.mission;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.List;

@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BattlePassMissionPeriod {

    private String text;
    private long updateTime;
    private List<BattlePassMission> missions;

    public boolean shouldUpdate() {
        return System.currentTimeMillis() >= updateTime && updateTime > 0;
    }

}
