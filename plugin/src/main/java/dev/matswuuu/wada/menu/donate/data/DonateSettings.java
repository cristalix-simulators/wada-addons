package dev.matswuuu.wada.menu.donate.data;

import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.data.item.SpecialItemData;
import lombok.*;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@SuppressWarnings("unchecked")
public class DonateSettings {

    @NotNull
    private String title = "\uE49F\uE4A0 Донат-магазин";
    @NotNull
    private List<Currency> currencies = new ArrayList<>();
    @NotNull
    private List<BannerData> banners = new ArrayList<>();
    @NotNull
    private List<DonateCategoryData> categories = new ArrayList<>();
    @NotNull
    private List<SpecialItemData> special = new ArrayList<>();
    private Duration specialChangePeriod = Duration.ofSeconds(-1);
    private boolean promoCode;
    private String backgroundImage;
    /**
     * Скидка от 0 до 1. Работает на предмете, если у
     * него не установлена ({@link DonateItemData#getDiscount()} == 0) своя скидка
     */
    private double discount;
    @NotNull
    private Duration bannerChangePeriod = Duration.ofSeconds(-1);
    @NotNull
    private DonateMenuPalette palette = new DonateMenuPalette();

    private void applyGlobalDiscount() {
        categories.stream()
                .flatMap(category -> category.getItems().stream())
                .filter(item -> item.getDiscount() == 0)
                .forEach(item -> item.setDiscount(discount));
    }

    public <C extends Currency> DonateSettings setCurrencies(List<C> currencies) {
        this.currencies = (List<Currency>) currencies;
        return this;
    }

    public <C extends Currency> DonateSettings setCurrencies(C... currencies) {
        return setCurrencies(Arrays.asList(currencies));
    }

    public <B extends BannerData> DonateSettings setBanners(List<B> banners) {
        this.banners = (List<BannerData>) banners;
        return this;
    }

    public <B extends BannerData> DonateSettings setBanners(B... banners) {
        return setBanners(Arrays.asList(banners));
    }

    public <C extends DonateCategoryData> DonateSettings setCategories(List<C> categories) {
        this.categories = (List<DonateCategoryData>) categories;
        applyGlobalDiscount();
        return this;
    }

    public <C extends DonateCategoryData> DonateSettings setCategories(C... categories) {
        return setCategories(Arrays.asList(categories));
    }

    public <S extends SpecialItemData> DonateSettings setSpecial(List<S> special) {
        this.special = (List<SpecialItemData>) special;
        return this;
    }

    public <S extends SpecialItemData> DonateSettings setSpecial(S... special) {
        return setSpecial(Arrays.asList(special));
    }

    public DonateSettings setDiscount(double discount) {
        this.discount = discount;
        applyGlobalDiscount();
        return this;
    }

}
