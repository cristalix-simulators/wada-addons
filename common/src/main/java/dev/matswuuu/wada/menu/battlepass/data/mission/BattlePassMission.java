package dev.matswuuu.wada.menu.battlepass.data.mission;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
public class BattlePassMission {

    String text;
    long progress;
    long required;
    int experienceReward;
    boolean canGetReward = true;

}
