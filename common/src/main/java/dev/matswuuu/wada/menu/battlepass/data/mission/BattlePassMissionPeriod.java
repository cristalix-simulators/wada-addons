package dev.matswuuu.wada.menu.battlepass.data.mission;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
public class BattlePassMissionPeriod {

    String text;
    long updateTime;
    List<BattlePassMission> missions;

    public boolean shouldUpdate() {
        return System.currentTimeMillis() >= updateTime && updateTime > 0;
    }

}
