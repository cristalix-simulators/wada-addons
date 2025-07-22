package dev.matswuuu.wada.menu.donate.data;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import gg.cristalix.enginex.color.Color;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class ContentItem {

    Color rarityColor;

    // Если ItemStack != null, то он будет использован
    ItemStack itemStack;

    String image;
    String title;
    String description;
    int amount;

    public ContentItem(ItemStack itemStack, Color rarityColor) {
        this.itemStack = itemStack;
        this.rarityColor = rarityColor;
    }

}
