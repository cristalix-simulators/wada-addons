package dev.matswuuu.wada.menu.battlepass.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.ApiStatus;

import java.util.List;

@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiStatus.ScheduledForRemoval
@Deprecated
public class BattlePassSettings {

    private long endDate;
    private List<BattlePassLevel> levels;
    private boolean enableLevelSkip = true;
    private boolean enableGift = true;

}
