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
    // Обёртки, чтобы старый плагин без этих полей давал null, а не 0/false
    Double backgroundAlpha;
    Boolean backgroundImageEnabled;
    Float backgroundBlur;

    public double getBackgroundAlpha() {
        return backgroundAlpha == null ? 1.0 : Math.max(0.0, Math.min(1.0, backgroundAlpha));
    }

    public boolean isBackgroundImageEnabled() {
        return backgroundImageEnabled == null || backgroundImageEnabled;
    }

    public float getBackgroundBlur() {
        return backgroundBlur == null ? 0f : Math.max(0f, backgroundBlur);
    }

    /**
     * Фон отличается от стандартного: картинка выключена или фон полупрозрачный
     */
    public boolean isCustomBackground() {
        return !isBackgroundImageEnabled() || getBackgroundAlpha() < 1.0;
    }

    public Currency getCurrency(String currencyKey) {
        if (currencyKey.equals("donate")) return Currency.DONATE;

        return currencies.stream()
                .filter(v -> v.getKey().equals(currencyKey))
                .findFirst()
                .orElse(null);
    }

}
