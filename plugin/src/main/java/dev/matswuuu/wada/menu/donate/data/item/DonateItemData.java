package dev.matswuuu.wada.menu.donate.data.item;

import com.google.gson.annotations.Expose;
import dev.matswuuu.wada.menu.donate.data.ContentItem;
import dev.matswuuu.wada.menu.donate.data.TagData;
import dev.matswuuu.wada.menu.donate.data.amount.DropDownItemAmount;
import dev.matswuuu.wada.menu.donate.data.amount.InputItemAmount;
import dev.matswuuu.wada.menu.donate.data.amount.ItemAmount;
import dev.matswuuu.wada.menu.donate.data.price.DynamicItemPrice;
import dev.matswuuu.wada.menu.donate.data.price.ItemPrice;
import dev.matswuuu.wada.menu.donate.data.price.StaticItemPrice;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import ru.cristalix.wada.util.Color;

import java.util.*;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
public class DonateItemData {

    @NonNull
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
    Set<String> gift = new HashSet<>();
    Color rarityColor = new Color(38, 43, 48, 0.28);

    @Expose
    @NonNull
    List<ContentItem> content = new ArrayList<>();

    public DonateItemData(List<TagData> tags, String image, String key, String name, String description, double discount, ItemPrice price, ItemAmount amount, Set<String> gift, Color rarityColor, List<ContentItem> content) {
        this.tags = tags;
        this.image = image;
        this.key = key;
        this.name = name;
        this.description = description;
        this.discount = discount;
        this.price = price;
        this.amount = amount;
        this.gift = gift;
        this.rarityColor = rarityColor;
        this.content = content;
    }

    public DonateItemData() {
    }

    public DonateItemData setTags(List<TagData> tags) {
        this.tags = tags;
        return this;
    }

    public DonateItemData setTags(TagData... tags) {
        return setTags(Arrays.asList(tags));
    }

    public DonateItemData setPrice(ItemPrice price) {
        this.price = price;
        return this;
    }

    public DonateItemData setStaticPrice(String currencyKey, int price) {
        if (!(this.price instanceof StaticItemPrice)) {
            setPrice(new StaticItemPrice());
        }

        val staticPrice = (StaticItemPrice) this.price;
        staticPrice.addPrice(currencyKey, price);
        return this;
    }

    public DonateItemData setStaticPrice(Map<String, Integer> price) {
        return setPrice(new StaticItemPrice(price));
    }

    public DonateItemData setDynamicPrice(String currencyKey, int amount, int price) {
        if (!(this.price instanceof DynamicItemPrice)) {
            setPrice(new DynamicItemPrice());
        }

        val dynamicPrice = (DynamicItemPrice) this.price;
        dynamicPrice.addPrice(currencyKey, amount, price);
        return this;
    }

    public DonateItemData setDynamicPrice(Map<String, Map<Integer, Integer>> price) {
        return setPrice(new DynamicItemPrice(price));
    }

    public DonateItemData setAmount(ItemAmount amount) {
        this.amount = amount;
        return this;
    }

    public DonateItemData setAmount(List<Integer> amounts) {
        return setAmount(new DropDownItemAmount(amounts));
    }

    public DonateItemData setAmount(int minAmount, int maxAmount) {
        return setAmount(new InputItemAmount(minAmount, maxAmount));
    }

    public DonateItemData setAmount(int amount) {
        return setAmount(amount, amount);
    }

    public DonateItemData setContent(List<ContentItem> content) {
        this.content = content;
        return this;
    }

    public DonateItemData setContent(ContentItem... content) {
        return setContent(Arrays.asList(content));
    }

    public DonateItemData setGift(Set<String> gift) {
        this.gift = gift;
        return this;
    }

    public DonateItemData setGift(String... gift) {
        return setGift(new HashSet<>(Arrays.asList(gift)));
    }

}
