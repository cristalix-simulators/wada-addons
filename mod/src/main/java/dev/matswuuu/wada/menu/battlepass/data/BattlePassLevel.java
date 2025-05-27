package dev.matswuuu.wada.menu.battlepass.data;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.Map;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
public class BattlePassLevel {

    int requiredExperience;
    Map<String, BattlePassItem> items = new HashMap<>();

    public BattlePassLevel addItem(String grade, BattlePassItem item) {
        items.put(grade, item);
        return this;
    }

}
