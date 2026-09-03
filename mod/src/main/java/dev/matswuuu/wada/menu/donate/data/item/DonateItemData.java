package dev.matswuuu.wada.menu.donate.data.item;

import dev.matswuuu.wada.menu.donate.data.DonateObject;
import dev.matswuuu.wada.menu.donate.data.TagData;
import dev.matswuuu.wada.menu.donate.data.amount.ItemAmount;
import dev.matswuuu.wada.menu.donate.data.price.ItemPrice;
import dev.matswuuu.wada.visual.display.Display;
import dev.xdark.clientapi.item.ItemStack;
import gg.cristalix.enginex.color.Color;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@ToString
@SuperBuilder
@Getter
@RequiredArgsConstructor
public class DonateItemData extends DonateObject {

    @NonNull
    @Builder.Default
    private final List<TagData> tags = new ArrayList<>();

    @Nullable
    private final Display display;

    @NonNull
    private final String name;
    @NonNull
    private final String description;
    /**
     * Скидка в диапазоне от 0 до 1
     */
    private final double discount;
    @NonNull
    private final ItemPrice price;
    @NonNull
    private final ItemAmount amount;
    /**
     * Список валют, за которые можно подарить предмет. Если список пустой, то
     * кнопки "Подарить" не будет.
     */
    @NonNull
    private final Set<String> gift = new HashSet<>();
    private final Color rarityColor;

}
