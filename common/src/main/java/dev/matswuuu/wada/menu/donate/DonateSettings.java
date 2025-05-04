package dev.matswuuu.wada.menu.donate;

import dev.matswuuu.wada.menu.donate.banner.BannerData;
import dev.matswuuu.wada.menu.donate.banner.SpecialBannerData;
import lombok.Builder;
import lombok.Value;

import java.util.ArrayList;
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
            return banners(Collections.singletonList(banner));
        }

    }

}
