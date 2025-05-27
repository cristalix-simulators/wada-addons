package dev.matswuuu.wada.menu.battlepass.data;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.LinkedHashMap;
import java.util.Map;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
public class BattlePassLevel {

    int requiredExperience;
    Map<String, BattlePassItem> items = new LinkedHashMap<>();

    public BattlePassLevel addItem(String tier, BattlePassItem item) {
        items.put(tier, item);
        return this;
    }

}
