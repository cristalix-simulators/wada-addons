package dev.matswuuu.wada.menu.donate.data;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AllArgsConstructor;
import lombok.Data;
import gg.cristalix.enginex.color.Color;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Accessors(chain = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ContentItem {

    private Color rarityColor;

    // Если ItemStack != null, то он будет использован
    private ItemStack itemStack;

    private String image;
    private String title;
    private String description;
    private int amount;

    public ContentItem(ItemStack itemStack, Color rarityColor) {
        this.itemStack = itemStack;
        this.rarityColor = rarityColor;
    }

}
