package dev.matswuuu.wada.menu.battlepass.data;

import dev.matswuuu.wada.menu.battlepass.data.mission.BattlePassMissionPeriod;
import lombok.*;
import lombok.experimental.Accessors;

import java.util.*;

@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BattlePassData {

    private int level = 1;
    private int experience;
    private Set<String> tiers = new HashSet<>();
    private Map<Integer, Set<String>> claimedRewards = new HashMap<>();
    private List<? extends BattlePassMissionPeriod> missionPeriods = new ArrayList<>();

    public BattlePassData addClaimedItem(int level, Set<String> collectedItems) {
        this.claimedRewards.put(level, collectedItems);
        return this;
    }

    public BattlePassData addClaimedItem(int level, String tier) {
        Set<String> set = new HashSet<>();
        set.add(tier);
        return addClaimedItem(level, set);
    }

}
