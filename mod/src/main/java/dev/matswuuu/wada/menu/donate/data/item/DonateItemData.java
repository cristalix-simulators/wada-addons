package dev.matswuuu.wada.menu.donate.data.item;

import dev.matswuuu.wada.menu.donate.data.DonateObject;
import dev.matswuuu.wada.menu.donate.data.TagData;
import dev.matswuuu.wada.menu.donate.data.amount.ItemAmount;
import dev.matswuuu.wada.menu.donate.data.price.ItemPrice;
import dev.xdark.clientapi.item.ItemStack;
import lombok.*;
import lombok.experimental.SuperBuilder;
import gg.cristalix.enginex.color.Color;
import org.jetbrains.annotations.Nullable;

import java.util.*;

@ToString
@SuperBuilder
@Getter
@RequiredArgsConstructor
public class DonateItemData extends DonateObject {

    @NonNull
    @Builder.Default
    private final List<TagData> tags = new ArrayList<>();

    /**
     * URL или ResourceLocation
     */
    @Nullable
    private final String image;
    /**
     * Если image == null, то будет использован ItemStack
     */
    @Nullable
    private final ItemStack itemStack;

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
     * Список валют, за которые можно подарить предмет.
     * Если список пустой, то кнопки "Подарить" не будет.
     */
    @NonNull
    private final Set<String> gift = new HashSet<>();
    private final Color rarityColor;

}
