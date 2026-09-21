package dev.matswuuu.wada.menu.donate.data;

import dev.matswuuu.wada.menu.donate.data.item.SpecialItemData;
import dev.matswuuu.wada.visual.display.texture.TextureDisplay;
import lombok.Builder;
import lombok.NonNull;
import lombok.Value;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Builder
@Value
public class DonateSettings {

    @Builder.Default
    String title = "\uE215\uE216 Донат-магазин";
    @Builder.Default
    List<Currency> currencies = new ArrayList<>();
    @NonNull
    @Builder.Default
    List<BannerData> banners = new ArrayList<>();
    @NonNull
    @Builder.Default
    List<DonateCategoryData> categories = new ArrayList<>();
    @NonNull
    @Builder.Default
    List<SpecialItemData> special = new ArrayList<>();
    @Builder.Default
    Duration bannerChangePeriod = Duration.ofSeconds(-1);
    @Builder.Default
    Duration specialChangePeriod = Duration.ofSeconds(-1);
    @NonNull
    @Builder.Default
    DonateMenuPalette palette = new DonateMenuPalette();
    boolean promoCode;
    boolean allItemsCategory;
    TextureDisplay backgroundImage;

    public Currency getCurrency(String currencyKey) {
        if (currencyKey.equals("donate")) return Currency.DONATE;

        return currencies.stream()
                .filter(v -> v.getKey().equals(currencyKey))
                .findFirst()
                .orElse(null);
    }

}
