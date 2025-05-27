package dev.matswuuu.wada.menu.battlepass.data;

import dev.xdark.clientapi.item.ItemStack;
import gg.cristalix.enginex.color.Color;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
public class BattlePassItem {

    ItemStack item;
    Color color;

}
