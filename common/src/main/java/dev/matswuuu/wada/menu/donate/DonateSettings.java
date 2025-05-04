package dev.matswuuu.wada.menu.donate;

import lombok.Builder;
import lombok.Value;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Builder
@Value
public class DonateSettings {

    String title = "\uE215\uE216 Донат-магазин";

    boolean promoCode;
    @Builder.Default
    List<BannerData> banners = new ArrayList<>();
    @Builder.Default
    List<DonateCategoryData> categories = new ArrayList<>();
    @Builder.Default
    List<SpecialBannerData> special = new ArrayList<>();

    public static class DonateSettingsBuilder {

        public DonateSettingsBuilder banner(BannerData banner) {
            banners(Collections.singletonList(banner));
            return this;
        }

    }

}
