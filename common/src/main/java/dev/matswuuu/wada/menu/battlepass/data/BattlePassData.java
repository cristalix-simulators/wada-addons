package dev.matswuuu.wada.menu.battlepass.data;

import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMissionPeriod;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.*;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
public class BattlePassData {

    int level = 1;
    int experience;
    String tier;
    Map<Integer, Map<String, Boolean>> collectedItems = new HashMap<>();
    List<BattlePassMissionPeriod> missionPeriods = new ArrayList<>();

    public BattlePassData addCollectedItem(int level, Map<String, Boolean> collectedItems) {
        this.collectedItems.put(level, collectedItems);
        return this;
    }

    public BattlePassData addCollectedItem(int level, String tier, boolean collected) {
        val map = new HashMap<String, Boolean>();
        map.put(tier, collected);
        return addCollectedItem(level, map);
    }

}
