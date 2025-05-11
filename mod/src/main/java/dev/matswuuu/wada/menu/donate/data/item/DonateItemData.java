package dev.matswuuu.wada.menu.donate.data.item;

import dev.matswuuu.wada.menu.donate.data.TagData;
import dev.matswuuu.wada.menu.donate.data.amount.DropDownItemAmount;
import dev.matswuuu.wada.menu.donate.data.amount.InputItemAmount;
import dev.matswuuu.wada.menu.donate.data.amount.ItemAmount;
import dev.matswuuu.wada.menu.donate.data.price.DynamicItemPrice;
import dev.matswuuu.wada.menu.donate.data.price.ItemPrice;
import dev.matswuuu.wada.menu.donate.data.price.StaticItemPrice;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import ru.cristalix.enginex.util.color.Color;

import java.util.*;

@ToString
@SuperBuilder
@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DonateItemData {

    @NonNull
    @Builder.Default
    List<TagData> tags = new ArrayList<>();
    /**
     * URL или ResourceLocation
     */
    @NonNull
    String image;
    /**
     * ID предмета
     */
    @NonNull
    String key;
    @NonNull
    String name;
    @NonNull
    String description;
    /**
     * Скидка в диапазоне от 0 до 1
     */
    double discount;
    @NonNull
    ItemPrice price;
    @NonNull
    ItemAmount amount;
    /**
     * Список валют, за которые можно подарить предмет.
     * Если список пустой, то кнопки "Подарить" не будет.
     */
    @NonNull
    Set<String> gift = new HashSet<>();
    Color rarityColor;

}
