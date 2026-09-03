package dev.matswuuu.wada.menu.battlepass.data;

import dev.xdark.clientapi.item.ItemStack;
import gg.cristalix.enginex.color.Color;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BattlePassItem {

    private ItemStack item;
    private Color color;

}
