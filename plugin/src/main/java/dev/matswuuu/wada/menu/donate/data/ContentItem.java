package dev.matswuuu.wada.menu.donate.data;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import org.bukkit.inventory.ItemStack;
import ru.cristalix.wada.util.Color;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class ContentItem {

    @NonNull
    ItemStack itemStack;
    @NonNull
    Color rarityColor = Color.DARK_GREY;
}