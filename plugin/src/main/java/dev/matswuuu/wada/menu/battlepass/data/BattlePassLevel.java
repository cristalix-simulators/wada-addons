package dev.matswuuu.wada.menu.battlepass.data;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.ApiStatus;

import java.util.LinkedHashMap;
import java.util.Map;

@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiStatus.ScheduledForRemoval
@Deprecated
public class BattlePassLevel {

    private int requiredExperience;
    private Map<String, BattlePassItem> items = new LinkedHashMap<>();

    public BattlePassLevel addItem(String tier, BattlePassItem item) {
        items.put(tier, item);
        return this;
    }

}
