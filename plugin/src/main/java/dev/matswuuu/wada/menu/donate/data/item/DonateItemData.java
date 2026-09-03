package dev.matswuuu.wada.menu.donate.data.item;

import com.google.gson.annotations.Expose;
import dev.matswuuu.wada.menu.donate.data.ContentItem;
import dev.matswuuu.wada.menu.donate.data.DonateObject;
import dev.matswuuu.wada.menu.donate.data.TagData;
import dev.matswuuu.wada.menu.donate.annotation.DynamicPriceAmountsValid;
import dev.matswuuu.wada.menu.donate.data.amount.DropDownItemAmount;
import dev.matswuuu.wada.menu.donate.data.amount.InputItemAmount;
import dev.matswuuu.wada.menu.donate.data.amount.ItemAmount;
import dev.matswuuu.wada.menu.donate.data.price.DynamicItemPrice;
import dev.matswuuu.wada.menu.donate.data.price.ItemPrice;
import dev.matswuuu.wada.menu.donate.data.price.StaticItemPrice;
import dev.matswuuu.wada.visual.display.Display;
import dev.matswuuu.wada.visual.display.item.BukkitItemDisplay;
import dev.matswuuu.wada.visual.display.texture.TextureDisplay;
import gg.cristalix.wada.color.Color;
import gg.cristalix.wada.color.palette.Palette;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.Accessors;
import org.bukkit.inventory.ItemStack;
import org.hibernate.validator.constraints.Range;
import org.jetbrains.annotations.ApiStatus;

import java.util.*;

@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@DynamicPriceAmountsValid
@Data
@AllArgsConstructor
public class DonateItemData extends DonateObject {

    @NotNull
    private List<@Valid TagData> tags = new ArrayList<>();
    @NotNull
    @Valid
    private Display display;
    @NotBlank
    private String name;
    @NotBlank
    private String description;

    /**
     * Скидка в диапазоне от 0 до 1
     */
    @Max(1)
    @Min(0)
    private double discount;
    @NotNull
    @Valid
    private ItemPrice price;
    @NotNull
    @Valid
    private ItemAmount amount;
    /**
     * Список валют, за которые можно подарить предмет.
     * Если список пустой, то кнопки "Подарить" не будет.
     */
    @NotNull
    private Set<@NotBlank String> gift = new HashSet<>();
    @NotNull
    @Valid
    private Color rarityColor = Palette.GRAY_DARK_62;

    @Expose
    @NotNull
    private List<@Valid ContentItem> content = new ArrayList<>();

    public DonateItemData() {
        this.clazz = "item";
    }

    public DonateItemData(DonateItemData donateItemData) {
        super(donateItemData);
        this.tags = new ArrayList<>(donateItemData.tags);
        this.display = donateItemData.display;
        this.name = donateItemData.name;
        this.description = donateItemData.description;
        this.discount = donateItemData.discount;
        this.price = donateItemData.price;
        this.amount = donateItemData.amount;
        this.gift = donateItemData.gift;
        this.rarityColor = donateItemData.rarityColor;
        this.content = new ArrayList<>(donateItemData.content);
    }

    @Override
    public DonateObject copy() {
        return new DonateItemData(this);
    }

    public DonateItemData setTags(List<TagData> tags) {
        this.tags = tags;
        return this;
    }

    public DonateItemData setTags(TagData... tags) {
        return setTags(Arrays.asList(tags));
    }

    @ApiStatus.ScheduledForRemoval(inVersion = "0.0.70")
    @Deprecated
    public DonateItemData setImage(String image) {
        this.display = new TextureDisplay(image);
        return this;
    }

    @ApiStatus.ScheduledForRemoval(inVersion = "0.0.70")
    @Deprecated
    public DonateItemData setItemStack(ItemStack itemStack) {
        this.display = new BukkitItemDisplay(itemStack);
        return this;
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
