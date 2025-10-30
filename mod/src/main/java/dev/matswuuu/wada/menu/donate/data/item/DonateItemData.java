package dev.matswuuu.wada.menu.donate.data.item;

import dev.matswuuu.wada.menu.donate.data.DonateObject;
import dev.matswuuu.wada.menu.donate.data.TagData;
import dev.matswuuu.wada.menu.donate.data.amount.ItemAmount;
import dev.matswuuu.wada.menu.donate.data.price.ItemPrice;
import dev.xdark.clientapi.item.ItemStack;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import gg.cristalix.enginex.color.Color;
import org.jetbrains.annotations.Nullable;

import java.util.*;

@ToString
@SuperBuilder
@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DonateItemData extends DonateObject {

    @NonNull
    @Builder.Default
    List<TagData> tags = new ArrayList<>();

    /**
     * URL или ResourceLocation
     */
    @Nullable
    String image;
    /**
     * Если image == null, то будет использован ItemStack
     */
    @Nullable
    ItemStack itemStack;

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
