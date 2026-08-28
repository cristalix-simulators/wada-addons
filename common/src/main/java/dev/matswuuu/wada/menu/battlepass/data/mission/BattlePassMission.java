package dev.matswuuu.wada.menu.battlepass.data.mission;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BattlePassMission {

    private String text;
    private long progress;
    private long required;
    private int experienceReward;
    private boolean canGetReward = true;

}
