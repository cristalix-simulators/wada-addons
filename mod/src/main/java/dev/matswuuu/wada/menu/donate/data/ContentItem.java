package dev.matswuuu.wada.menu.donate.data;

import dev.matswuuu.wada.visual.display.Display;
import dev.xdark.clientapi.item.ItemStack;
import gg.cristalix.enginex.color.Color;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Accessors(chain = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ContentItem {

    private Color rarityColor;
    private Display display;
    private String title;
    private String description;
    private int amount;

    public ContentItem(Display display, Color rarityColor) {
        this.display = display;
        this.rarityColor = rarityColor;
    }

}
