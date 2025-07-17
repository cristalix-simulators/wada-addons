package dev.matswuuu.wada.menu.battlepass.data;

import gg.cristalix.wada.color.Color;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import org.bukkit.inventory.ItemStack;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
public class BattlePassItem {

    public final static BattlePassItem EMPTY = new BattlePassItem();

    ItemStack item;
    Color color;

}
