package dev.matswuuu.wada.menu.donate.data;

import dev.matswuuu.wada.menu.donate.annotation.UniqueDonateItemKeys;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.data.item.SpecialItemData;
import dev.matswuuu.wada.visual.display.texture.TextureDisplay;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@AllArgsConstructor
@Data
@Accessors(chain = true)
@UniqueDonateItemKeys
public class DonateSettings {

    @NotBlank
    private String title = "\uE49F\uE4A0 Донат-магазин";
    @NotEmpty
    private List<@Valid Currency> currencies = new ArrayList<>();
    @NotEmpty
    private List<@Valid DonateCategoryData> categories = new ArrayList<>();
    @NotNull
    private List<@Valid BannerData> banners = new ArrayList<>();
    @NotNull
    private List<@Valid SpecialItemData> special = new ArrayList<>();
    @NotNull
    private Duration specialChangePeriod = Duration.ofSeconds(-1);
    private boolean promoCode;
    private boolean allItemsCategory;
    private TextureDisplay backgroundImage;
    /**
     * Прозрачность фона меню от 0 до 1, 1 - непрозрачный (по умолчанию)
     */
    @Max(1)
    @Min(0)
    private double backgroundAlpha = 1;
    /**
     * false - вместо картинки фона чёрный фон
     */
    private boolean backgroundImageEnabled = true;
    /**
     * Блюр мира за меню, 0 - выключен. Виден только при {@link #backgroundAlpha} меньше 1
     */
    @Min(0)
    private float backgroundBlur;
    /**
     * Скидка от 0 до 1. Работает на предмете, если у
     * него не установлена ({@link DonateItemData#getDiscount()} == 0) своя скидка
     */
    @Max(1)
    @Min(0)
    private double discount;
    @NotNull
    private Duration bannerChangePeriod = Duration.ofSeconds(-1);
    @NotNull
    @Valid
    private DonateMenuPalette palette = new DonateMenuPalette();

    public DonateSettings() {

    }

    private void applyGlobalDiscount() {
        categories.stream()
                .flatMap(category -> category.getItems().stream())
                .filter(item -> item.getDiscount() == 0)
                .forEach(item -> item.setDiscount(discount));
    }

    public DonateSettings setCurrencies(List<Currency> currencies) {
        this.currencies = currencies;
        return this;
    }

    public DonateSettings setCurrencies(Currency... currencies) {
        return setCurrencies(Arrays.asList(currencies));
    }

    public DonateSettings setBanners(List<BannerData> banners) {
        this.banners = banners;
        return this;
    }

    public DonateSettings setBanners(BannerData... banners) {
        return setBanners(Arrays.asList(banners));
    }

    public DonateSettings setCategories(List<DonateCategoryData> categories) {
        this.categories = categories;
        applyGlobalDiscount();
        return this;
    }

    public DonateSettings setCategories(DonateCategoryData... categories) {
        return setCategories(Arrays.asList(categories));
    }

    public DonateSettings setSpecial(List<SpecialItemData> special) {
        this.special = special;
        return this;
    }

    public DonateSettings setSpecial(SpecialItemData... special) {
        return setSpecial(Arrays.asList(special));
    }

    public DonateSettings setDiscount(double discount) {
        this.discount = discount;
        applyGlobalDiscount();
        return this;
    }

}
