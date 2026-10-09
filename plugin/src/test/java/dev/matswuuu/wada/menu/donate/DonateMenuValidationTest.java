package dev.matswuuu.wada.menu.donate;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.donate.data.*;
import dev.matswuuu.wada.menu.donate.data.amount.InputItemAmount;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.data.item.SpecialItemData;
import dev.matswuuu.wada.menu.donate.data.price.StaticItemPrice;
import dev.matswuuu.wada.visual.display.texture.TextureDisplay;
import gg.cristalix.wada.color.palette.Palette;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;

class DonateMenuValidationTest {

    private MockedStatic<WadaAddons> wadaAddons;
    private DonateMenuModule module;

    @BeforeEach
    void setUp() {
        wadaAddons = mockStatic(WadaAddons.class);
        wadaAddons.when(() -> WadaAddons.registerBukkitEvents(any())).thenAnswer(_ -> null);
        wadaAddons.when(() -> WadaAddons.registerWadaChannel(anyString(), any())).thenAnswer(_ -> null);
        module = new DonateMenuModule();
    }

    @AfterEach
    void tearDown() {
        wadaAddons.close();
    }

    @Test
    void validSettingsPass() {
        DonateSettings settings = fullyPopulatedSettings();

        module.setDonateSettings(settings);

        assertThat(module.getDonateSettings()).isSameAs(settings);
    }

    @Test
    void duplicateKeysAreRejected() {
        DonateItemData heroItem = validItem("hero-pack")
                .setName("Набор героя")
                .setDescription("Полный набор снаряжения")
                .setTags(List.of(new TagData("\uE38C", "Скидка"), new TagData("\uE3F8", "Лимитированное")))
                .setDiscount(0.15)
                .setStaticPrice(Currency.DONATE.getKey(), 500)
                .setGift(Currency.DONATE.getKey())
                .setContent(new ContentItem(new TextureDisplay("https://storage.c7x.dev/item.png"), Palette.GRAY_DARK));

        DonateSettings settings = new DonateSettings();
        settings.setCurrencies(Currency.DONATE);
        settings.setCategories(
                new DonateCategoryData().setName("Кат 1").setItems(heroItem),
                new DonateCategoryData().setName("Кат 2").setItems(heroItem)
        );
        settings.setBanners();
        settings.setSpecial();

        assertThatThrownBy(() -> module.setDonateSettings(settings))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Duplicate item keys");
    }

    private DonateSettings fullyPopulatedSettings() {
        TextureDisplay icon = new TextureDisplay("https://storage.c7x.dev/icon.png");

        TagData discountTag = new TagData("\uE38C", "Скидка", "Большая скидка");
        TagData limitTag = new TagData("\uE3F8", "Лимитированное");

        ContentItem content1 = new ContentItem()
                .setDisplay(icon)
                .setTitle("Кристаллы x100")
                .setAmount(100);
        ContentItem content2 = new ContentItem()
                .setDisplay(icon)
                .setTitle("Бустер скорости")
                .setDescription("Действует 1 час");

        Currency customCurrency = new Currency()
                .setKey("gold")
                .setEmoji("\uE040")
                .setHidden(true)
                .setTooltip("Золото");

        DonateItemData heroItem = validItem("hero-pack")
                .setName("Набор героя")
                .setDescription("Полный набор снаряжения")
                .setTags(List.of(discountTag, limitTag))
                .setDiscount(0.15)
                .setStaticPrice(Currency.DONATE.getKey(), 500)
                .setStaticPrice("gold", 300)
                .setContent(content1, content2)
                .setGift(Currency.DONATE.getKey(), "gold");

        DonateItemData boosterItem = validItem("speed-booster")
                .setName("Бустер скорости")
                .setDescription("Увеличивает скорость на 20%")
                .setTags(limitTag)
                .setStaticPrice(Currency.DONATE.getKey(), 200)
                .setContent(content2)
                .setGift(Currency.DONATE.getKey());

        DonateCategoryData boostsCategory = new DonateCategoryData()
                .setName("Бустеры")
                .setItems(heroItem, boosterItem);

        DonateItemData skinItem = validItem("dragon-skin")
                .setName("Кожа дракона")
                .setDescription("Уникальная текстура")
                .setTags(discountTag)
                .setDiscount(0.3)
                .setStaticPrice(Currency.DONATE.getKey(), 1500)
                .setStaticPrice("gold", 900)
                .setContent(content1);

        DonateCategoryData skinsCategory = new DonateCategoryData()
                .setName("Скины")
                .setItems(skinItem);

        BannerData banner = new BannerData()
                .setImage("https://storage.c7x.dev/banner.png")
                .setType("Новая коллекция")
                .setTitle("Весеннее обновление")
                .setDescription("Обновлённый контент и скины")
                .setTags(List.of(discountTag, limitTag))
                .setClickAction(BannerData.ClickAction.OPEN_CATEGORY)
                .setClickValue(0);
        banner.setKey("spring-banner");

        SpecialItemData specialItem = new SpecialItemData()
                .setBannerImage("https://storage.c7x.dev/special.png");
        specialItem.setDisplay(icon);
        specialItem.setName("Подписка Король")
                .setDescription("Полный доступ ко всем функциям")
                .setTags(discountTag)
                .setStaticPrice(Currency.DONATE.getKey(), 999)
                .setStaticPrice("gold", 1399)
                .setAmount(1)
                .setGift(Currency.DONATE.getKey());
        specialItem.setKey("king-subscription");

        DonateMenuPalette palette = new DonateMenuPalette();

        DonateSettings settings = new DonateSettings();
        settings.setTitle("\uE49F\uE4A0 Донат-магазин");
        settings.setCurrencies(Currency.DONATE, customCurrency);
        settings.setCategories(boostsCategory, skinsCategory);
        settings.setBanners(banner);
        settings.setSpecial(specialItem);
        settings.setSpecialChangePeriod(Duration.ofSeconds(5));
        settings.setBannerChangePeriod(Duration.ofSeconds(3));
        settings.setPromoCode(true);
        settings.setBackgroundImage(new TextureDisplay(){{
            setPath("https://storage.c7x.dev/bg.png");
        }});
        settings.setDiscount(0.05);
        settings.setPalette(palette);
        return settings;
    }

    @Test
    void dynamicPriceMissingAnAmountIsRejected() {
        DonateItemData item = validItem("dynamic-missing")
                .setAmount(List.of(1, 5, 10))
                .setDynamicPrice(Currency.DONATE.getKey(), 1, 100)
                .setDynamicPrice(Currency.DONATE.getKey(), 10, 900);

        DonateSettings settings = settingsWith(item);

        assertThatThrownBy(() -> module.setDonateSettings(settings))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Missing amount prices");
    }

    @Test
    void dynamicPriceAllAmountsConfiguredPass() {
        DonateItemData item = validItem("dynamic-ok")
                .setAmount(List.of(1, 5, 10))
                .setDynamicPrice(Currency.DONATE.getKey(), 1, 100)
                .setDynamicPrice(Currency.DONATE.getKey(), 5, 400)
                .setDynamicPrice(Currency.DONATE.getKey(), 10, 900)
                .setDynamicPrice("gold", 1, 60)
                .setDynamicPrice("gold", 5, 280)
                .setDynamicPrice("gold", 10, 550);

        DonateSettings settings = settingsWith(item);

        module.setDonateSettings(settings);

        assertThat(module.getDonateSettings()).isSameAs(settings);
    }

    private DonateSettings settingsWith(DonateItemData item) {
        DonateSettings settings = new DonateSettings();
        settings.setCurrencies(Currency.DONATE);
        settings.setCategories(new DonateCategoryData().setName("Кат").setItems(item));
        settings.setBanners();
        settings.setSpecial();
        return settings;
    }

    private DonateItemData validItem(String key) {        DonateItemData item = new DonateItemData()
                .setName("Предмет")
                .setDescription("Описание")
                .setDisplay(new TextureDisplay("https://storage.c7x.dev/item.png"))
                .setPrice(new StaticItemPrice())
                .setAmount(new InputItemAmount(1, 10))
                .setGift(Currency.DONATE.getKey());
        item.setKey(key);
        return item;
    }
}
