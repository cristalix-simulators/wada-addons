package dev.matswuuu.wada.menu.battlepass.data;

import gg.cristalix.wada.color.Color;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.bukkit.inventory.ItemStack;

@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BattlePassItem {

    public final static BattlePassItem EMPTY = new BattlePassItem();

    private ItemStack item;
    private Color color;

}
