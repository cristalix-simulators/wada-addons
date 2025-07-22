package dev.matswuuu.wada.menu.donate.data;

import gg.cristalix.wada.color.Color;
import gg.cristalix.wada.color.palette.Palette;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class ContentItem {

    @NotNull
    Color rarityColor = Palette.GRAY_DARK;

    @Nullable
    ItemStack itemStack;

    @Nullable
    String image;
    @Nullable
    String title;
    @Nullable
    String description;
    int amount;

    public ContentItem(@Nullable ItemStack itemStack, @NotNull Color rarityColor) {
        this.itemStack = itemStack;
        this.rarityColor = rarityColor;
    }

}
