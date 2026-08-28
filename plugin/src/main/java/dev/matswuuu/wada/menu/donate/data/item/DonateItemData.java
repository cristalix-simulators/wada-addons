package dev.matswuuu.wada.menu.donate.data.item;

import com.google.gson.annotations.Expose;
import dev.matswuuu.wada.menu.donate.data.ContentItem;
import dev.matswuuu.wada.menu.donate.data.DonateObject;
import dev.matswuuu.wada.menu.donate.data.TagData;
import dev.matswuuu.wada.menu.donate.data.amount.DropDownItemAmount;
import dev.matswuuu.wada.menu.donate.data.amount.InputItemAmount;
import dev.matswuuu.wada.menu.donate.data.amount.ItemAmount;
import dev.matswuuu.wada.menu.donate.data.price.DynamicItemPrice;
import dev.matswuuu.wada.menu.donate.data.price.ItemPrice;
import dev.matswuuu.wada.menu.donate.data.price.StaticItemPrice;
import gg.cristalix.wada.color.Color;
import gg.cristalix.wada.color.palette.Palette;
import lombok.*;
import lombok.experimental.Accessors;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@Data
@AllArgsConstructor
public class DonateItemData extends DonateObject {

    @NotNull
    private List<TagData> tags = new ArrayList<>();

    /**
     * URL или ResourceLocation
     */
    @Nullable
    private String image;
    /**
     * Если image == null, то будет использован ItemStack
     */
    @Nullable
    private ItemStack itemStack;

    @NotNull
    private String name;
    @NotNull
    private String description;

    /**
     * Скидка в диапазоне от 0 до 1
     */
    private double discount;
    @NotNull
    private ItemPrice price;
    @NotNull
    private ItemAmount amount;
    /**
     * Список валют, за которые можно подарить предмет.
     * Если список пустой, то кнопки "Подарить" не будет.
     */
    private Set<String> gift = new HashSet<>();
    private Color rarityColor = Palette.GRAY_DARK_62;

    @Expose
    @NotNull
    private List<ContentItem> content = new ArrayList<>();

    public DonateItemData() {
        this.clazz = "item";
    }

    @Override
    public DonateObject copy() {
        return new DonateItemData(this);
    }

    public DonateItemData(DonateItemData donateItemData) {
        super(donateItemData);
        this.tags = new ArrayList<>(donateItemData.tags);
        this.image = donateItemData.image;
        this.itemStack = donateItemData.itemStack;
        this.name = donateItemData.name;
        this.description = donateItemData.description;
        this.discount = donateItemData.discount;
        this.price = donateItemData.price;
        this.amount = donateItemData.amount;
        this.gift = donateItemData.gift;
        this.rarityColor = donateItemData.rarityColor;
        this.content = new ArrayList<>(donateItemData.content);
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

        StaticItemPrice staticPrice = (StaticItemPrice) this.price;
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

        DynamicItemPrice dynamicPrice = (DynamicItemPrice) this.price;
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
