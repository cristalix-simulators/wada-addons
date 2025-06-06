package dev.matswuuu.wada.menu.donate.data;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import org.bukkit.inventory.ItemStack;
import ru.cristalix.wada.util.Color;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
public class ContentItem {

    @NonNull
    ItemStack itemStack;
    @NonNull
    Color rarityColor = Color.DARK_GREY;

    public ContentItem(ItemStack itemStack, Color rarityColor) {
        this.itemStack = itemStack;
        this.rarityColor = rarityColor;
    }

    public ContentItem() {
    }
}