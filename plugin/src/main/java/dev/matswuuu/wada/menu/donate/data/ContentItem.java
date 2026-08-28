package dev.matswuuu.wada.menu.donate.data;

import gg.cristalix.wada.color.Color;
import gg.cristalix.wada.color.palette.Palette;
import lombok.*;
import lombok.experimental.Accessors;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Accessors(chain = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ContentItem {

    @NotNull
    private Color rarityColor = Palette.GRAY_DARK;

    @Nullable
    private ItemStack itemStack;

    @Nullable
    private String image;
    @Nullable
    private String title;
    @Nullable
    private String description;
    private int amount;

    public ContentItem(@Nullable ItemStack itemStack, @NotNull Color rarityColor) {
        this.itemStack = itemStack;
        this.rarityColor = rarityColor;
    }

}
