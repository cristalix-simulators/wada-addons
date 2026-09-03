package dev.matswuuu.wada.menu.donate.data;

import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.visual.display.Display;
import dev.matswuuu.wada.visual.display.item.BukkitItemDisplay;
import dev.matswuuu.wada.visual.display.texture.TextureDisplay;
import gg.cristalix.wada.color.Color;
import gg.cristalix.wada.color.palette.Palette;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.Accessors;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;

@Accessors(chain = true)
@Data
@AllArgsConstructor
public class ContentItem {

    @NotNull
    @Valid
    private Display display;
    @NotNull
    @Valid
    private Color rarityColor = Palette.GRAY_DARK;
    private String title;
    private String description;
    private int amount;

    public ContentItem() {

    }

    public ContentItem(Display display, Color rarityColor) {
        this.display = display;
        this.rarityColor = rarityColor;
    }

    @ApiStatus.ScheduledForRemoval(inVersion = "0.0.70")
    @Deprecated
    public ContentItem setImage(String image) {
        this.display = new TextureDisplay(image);
        return this;
    }

    @ApiStatus.ScheduledForRemoval(inVersion = "0.0.70")
    @Deprecated
    public ContentItem setItemStack(ItemStack itemStack) {
        this.display = new BukkitItemDisplay(itemStack);
        return this;
    }

}
