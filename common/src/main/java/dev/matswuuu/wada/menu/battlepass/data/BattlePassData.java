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
    Set<String> tiers = new HashSet<>();
    Map<Integer, Set<String>> claimedRewards = new HashMap<>();
    List<? extends BattlePassMissionPeriod> missionPeriods = new ArrayList<>();

    public BattlePassData addClaimedItem(int level, Set<String> collectedItems) {
        this.claimedRewards.put(level, collectedItems);
        return this;
    }

    public BattlePassData addClaimedItem(int level, String tier) {
        val set = new HashSet<String>();
        set.add(tier);
        return addClaimedItem(level, set);
    }

}
