package dev.matswuuu.wada.menu.battlepass.data;

import lombok.*;
import lombok.experimental.Accessors;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BattlePassLevel {

    private int requiredExperience;
    private Map<String, BattlePassItem> items = new LinkedHashMap<>();

    public BattlePassLevel addItem(String tier, BattlePassItem item) {
        items.put(tier, item);
        return this;
    }

}
