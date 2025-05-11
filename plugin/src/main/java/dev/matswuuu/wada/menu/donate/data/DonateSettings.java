package dev.matswuuu.wada.menu.donate.data;

import dev.matswuuu.wada.menu.donate.data.item.SpecialItemData;
import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.jackson.Jacksonized;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
public class DonateSettings {

    String title = "\uE215\uE216 Донат-магазин";
    List<Currency> currencies = new ArrayList<>();
    @NonNull
    List<BannerData> banners = new ArrayList<>();
    @NonNull
    List<DonateCategoryData> categories = new ArrayList<>();
    @NonNull
    List<SpecialItemData> special = new ArrayList<>();
    boolean promoCode;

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

}
