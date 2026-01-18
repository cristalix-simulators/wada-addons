package dev.matswuuu.wada.menu.battlepass.data;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
public class BattlePassSettings {

    long endDate;
    List<BattlePassLevel> levels;
    boolean enableLevelSkip = true;
    boolean enableGift = true;

}
