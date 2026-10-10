package dev.matswuuu.wada.menu.donate;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.donate.data.*;
import dev.matswuuu.wada.menu.donate.data.Currency;
import dev.matswuuu.wada.menu.donate.data.amount.DropDownItemAmount;
import dev.matswuuu.wada.menu.donate.data.amount.InputItemAmount;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.data.item.SpecialItemData;
import dev.matswuuu.wada.menu.donate.data.price.DynamicItemPrice;
import dev.matswuuu.wada.menu.donate.data.price.StaticItemPrice;
import dev.matswuuu.wada.visual.display.item.BukkitItemDisplay;
import dev.matswuuu.wada.visual.display.texture.TextureDisplay;
import gg.cristalix.wada.color.palette.Palette;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.invoice.IInvoiceService;
import ru.cristalix.core.invoice.InvoiceService;
import ru.cristalix.core.network.ISocketClient;

import java.time.Duration;
import java.util.*;

@Slf4j
public class DonateMenuTest {

    private static final String IMAGE = "https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/item/treat/blueberry.png";
    private static final String BANNER_IMAGE = "https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/world/gate_20-world-preview.png";

    @Getter
    private static final Map<String, DonateSettings> settingsMap = new LinkedHashMap<>();

    public void init() {
        CoreApi.get().registerService(IInvoiceService.class, new InvoiceService(ISocketClient.get()));

        settingsMap.put("default", defaultSettings());
        settingsMap.put("minimal", minimalSettings());
        settingsMap.put("multi-currency", multiCurrencySettings());
        settingsMap.put("dynamic-pricing", dynamicPricingSettings());
        settingsMap.put("discounted", discountedSettings());
        settingsMap.put("no-banners", noBannersSettings());
        settingsMap.put("six-categories", sixCategoriesSettings());

        IDonateMenuModule donateMenu = WadaAddons.get().getMenuManager().getDonateMenu();
        donateMenu.setDonateSettings(settingsMap.get("default"));
        donateMenu.setBalanceProvider(playerId ->
                IInvoiceService.get().getBalanceData(playerId).thenApply(balance -> {
                    HashMap<String, Integer> balanceMap = new HashMap<>();
                    balanceMap.put(Currency.CRYSTALS.getKey(), balance.getCrystals() + 123123);
                    balanceMap.put(Currency.COINS.getKey(), balance.getCoins());
                    balanceMap.put("gold", 13231);

                    return BalanceData.builder()
                            .balanceMap(balanceMap)
                            .purchasedItems(Collections.emptySet())
                            .itemsMetadataMap(Collections.emptyMap())
                            .build();
                }).exceptionally(e -> {
                    e.printStackTrace();
                    return null;
                })
        );
        donateMenu.setDonateCustomizer((player, donateObject) -> {
            if (donateObject instanceof DonateItemData data) {
                TagData testTag = new TagData("--", "Тестовое");
                ArrayList<TagData> tags = new ArrayList<>(data.getTags());
                tags.add(testTag);
                data.setTags(tags);
            }
            return true;
        });
    }

    // ── default: full config ──────────────────────────────────────────

    private DonateSettings defaultSettings() {
        Currency customCurrency = new Currency()
                .setEmoji("\uE040")
                .setKey("gold")
                .setHidden(true)
                .setTooltip("Золото");

        TagData discountTag = new TagData("\uE38C", "Скидки");
        TagData limitTag = new TagData("\uE3F8", "Лимитированное");
        TagData temporalTag = new TagData("\uE0C7", "Временное");

        BannerData firstBanner = new BannerData()
                .setImage(BANNER_IMAGE)
                .setType("\u00a7ffca42Новая коллекция")
                .setTitle("\u00a7ff4a8cecПробуждение пасхального яйца")
                .setDescription("Великолепный набор для настоящего героя!")
                .setTags(Arrays.asList(discountTag, limitTag, temporalTag))
                .setClickAction(BannerData.ClickAction.OPEN_CATEGORY)
                .setClickValue(1);
        firstBanner.setKey("first-banner");

        BannerData secondBanner = new BannerData()
                .setImage(BANNER_IMAGE)
                .setType("\u00a7ffca42Вторая коллекция")
                .setTitle("\u00a7ff4a8cecВторое пробуждение")
                .setDescription("Дважды великолепный набор!")
                .setTags(Arrays.asList(limitTag, temporalTag))
                .setClickAction(BannerData.ClickAction.OPEN_ITEM)
                .setClickValue("king-subscription");
        secondBanner.setKey("second-banner");

        SpecialItemData kingSpecial = new SpecialItemData();
        kingSpecial.setBannerImage(BANNER_IMAGE)
                .setDisplay(new TextureDisplay(IMAGE))
                .setStaticPrice(Currency.DONATE.getKey(), 999)
                .setStaticPrice("gold", 1_399)
                .setName("Подписка \"Король\"")
                .setDescription("Полный доступ ко всем функциям")
                .setTags(temporalTag, limitTag)
                .setAmount(1)
                .setGift(Currency.DONATE.getKey());
        kingSpecial.setKey("king-subscription-2");

        SpecialItemData queenSpecial = new SpecialItemData();
        queenSpecial.setBannerImage(BANNER_IMAGE)
                .setDisplay(new TextureDisplay(IMAGE))
                .setStaticPrice(Currency.DONATE.getKey(), 111)
                .setStaticPrice("gold", 222)
                .setName("Подписка \"Королева\"")
                .setDescription("Элегантный набор для ценителей")
                .setTags(discountTag, limitTag)
                .setAmount(1)
                .setGift(Currency.DONATE.getKey());
        queenSpecial.setKey("queen-subscription-2");

        ContentItem contentItem = new ContentItem()
                .setDisplay(new BukkitItemDisplay(new ItemStack(Material.SPONGE, 44)))
                .setTitle("Тестовый контент")
                .setDescription("Описание контента")
                .setAmount(10)
                .setRarityColor(Palette.ORANGE_LIGHT);

        List<String> categoryNames = List.of("Бустеры", "Краски", "Ключи", "Категория 4", "Категория 5", "Категория 6", "Категория 7", "Категория 8", "Категория 9", "Категория 10", "Категория 11", "Категория 12", "Категория 13", "Категория 14", "Категория 15");
        ArrayList<DonateCategoryData> categories = new ArrayList<>();
        for (String name : categoryNames) {
            ArrayList<DonateItemData> items = new ArrayList<>();
            for (int j = 1; j <= 4; j++) {
                DonateItemData item = new DonateItemData()
                        .setStaticPrice(Currency.DONATE.getKey(), 10 * j)
                        .setStaticPrice("gold", 20 * j)
                        // The first item of each category uses a vanilla ItemStack display
                        // to cover the BukkitItemDisplay -> ClientItemDisplay path.
                        .setDisplay(j == 1
                                ? new BukkitItemDisplay(new ItemStack(Material.DIAMOND_SWORD))
                                : new TextureDisplay(IMAGE))
                        .setName(name + " #" + j)
                        .setDescription("Описание предмета " + name + " #" + j)
                        .setTags(j % 2 == 0 ? temporalTag : limitTag)
                        .setDiscount(j / 100D)
                        .setRarityColor(Palette.RED)
                        .setAmount(new InputItemAmount(5, 10))
                        .setContent(contentItem)
                        .setGift(Currency.DONATE.getKey(), "gold");
                item.setKey("item-" + j + "-" + name);
                items.add(item);
            }
            categories.add(new DonateCategoryData()
                    .setName(name)
                    .setItems(items));
        }

        return new DonateSettings()
                .setCurrencies(Currency.DONATE, customCurrency)
                .setBanners(firstBanner, secondBanner)
                .setSpecial(kingSpecial, queenSpecial)
                .setCategories(categories)
                .setPromoCode(true)
                .setBannerChangePeriod(Duration.ofSeconds(3))
                .setSpecialChangePeriod(Duration.ofSeconds(5));
    }

    // ── minimal: single category, single item ─────────────────────────

    private DonateSettings minimalSettings() {
        DonateItemData item = new DonateItemData()
                .setStaticPrice(Currency.DONATE.getKey(), 100)
                .setDisplay(new TextureDisplay(IMAGE))
                .setName("Кристаллы x1")
                .setDescription("Один кристалл")
                .setAmount(1)
                .setGift(Currency.DONATE.getKey());
        item.setKey("crystals-1");

        return new DonateSettings()
                .setCurrencies(Currency.DONATE)
                .setCategories(new DonateCategoryData()
                        .setName("Основное")
                        .setItems(item))
                .setBanners()
                .setSpecial();
    }

    // ── multi-currency: items priced in 3 currencies ──────────────────

    private DonateSettings multiCurrencySettings() {
        Currency coins = new Currency()
                .setKey("coins")
                .setEmoji("\uE10F")
                .setTooltip("Бонусы");

        DonateItemData cheapItem = new DonateItemData()
                .setStaticPrice(Currency.DONATE.getKey(), 50)
                .setStaticPrice("gold", 75)
                .setStaticPrice("coins", 1_000)
                .setDisplay(new TextureDisplay(IMAGE))
                .setName("Дешёвый предмет")
                .setDescription("Доступен за три валюты")
                .setAmount(1)
                .setGift(Currency.DONATE.getKey(), "gold", "coins");
        cheapItem.setKey("cheap-item");

        DonateItemData midItem = new DonateItemData()
                .setStaticPrice(Currency.DONATE.getKey(), 500)
                .setStaticPrice("gold", 750)
                .setStaticPrice("coins", 10_000)
                .setDisplay(new TextureDisplay(IMAGE))
                .setName("Средний предмет")
                .setDescription("Сбалансированная цена")
                .setAmount(new InputItemAmount(1, 5))
                .setGift(Currency.DONATE.getKey(), "gold", "coins");
        midItem.setKey("mid-item");

        DonateItemData expensiveItem = new DonateItemData()
                .setStaticPrice(Currency.DONATE.getKey(), 5_000)
                .setStaticPrice("gold", 7_500)
                .setStaticPrice("coins", 100_000)
                .setDisplay(new TextureDisplay(IMAGE))
                .setName("Дорогой предмет")
                .setDescription("Только для настоящих коллекционеров")
                .setAmount(1)
                .setGift(Currency.DONATE.getKey(), "gold", "coins");
        expensiveItem.setKey("expensive-item");

        BannerData banner = new BannerData()
                .setImage(BANNER_IMAGE)
                .setType("Три валюты")
                .setTitle("Мультивалютный магазин")
                .setDescription("Покупайте за любую валюту")
                .setClickAction(BannerData.ClickAction.OPEN_CATEGORY)
                .setClickValue(0);
        banner.setKey("multi-currency-banner");

        return new DonateSettings()
                .setCurrencies(Currency.DONATE, new Currency().setKey("gold").setEmoji("\uE040"), coins)
                .setBanners(banner)
                .setCategories(
                        new DonateCategoryData().setName("Три валюты").setItems(cheapItem, midItem),
                        new DonateCategoryData().setName("Премиум").setItems(expensiveItem)
                )
                .setSpecial();
    }

    // ── dynamic-pricing: quantity tiers ────────────────────────────────

    private DonateSettings dynamicPricingSettings() {
        DonateItemData stackItem = new DonateItemData()
                .setDynamicPrice(Currency.DONATE.getKey(), 1, 100)
                .setDynamicPrice(Currency.DONATE.getKey(), 5, 400)
                .setDynamicPrice(Currency.DONATE.getKey(), 10, 700)
                .setDisplay(new TextureDisplay(IMAGE))
                .setName("Набор ресурсов")
                .setDescription("Цена зависит от количества")
                .setAmount(new DropDownItemAmount(List.of(1, 5, 10)))
                .setGift(Currency.DONATE.getKey());
        stackItem.setKey("resource-pack");

        DonateItemData bulkItem = new DonateItemData()
                .setDynamicPrice(Currency.DONATE.getKey(), 10, 500)
                .setDynamicPrice(Currency.DONATE.getKey(), 50, 2_000)
                .setDynamicPrice(Currency.DONATE.getKey(), 100, 3_500)
                .setDynamicPrice("gold", 10, 750)
                .setDynamicPrice("gold", 50, 3_000)
                .setDynamicPrice("gold", 100, 5_000)
                .setDisplay(new TextureDisplay(IMAGE))
                .setName("Оптовый набор")
                .setDescription("Чем больше берёшь — тем дешевле")
                .setAmount(new DropDownItemAmount(List.of(10, 50, 100)))
                .setGift(Currency.DONATE.getKey(), "gold");
        bulkItem.setKey("bulk-pack");

        BannerData banner = new BannerData()
                .setImage(BANNER_IMAGE)
                .setType("Динамические цены")
                .setTitle("Скидки за объём")
                .setDescription("Выберите количество и получите скидку")
                .setClickAction(BannerData.ClickAction.OPEN_CATEGORY)
                .setClickValue(0);
        banner.setKey("dynamic-banner");

        return new DonateSettings()
                .setCurrencies(Currency.DONATE, new Currency().setKey("gold").setEmoji("\uE040"))
                .setBanners(banner)
                .setCategories(new DonateCategoryData()
                        .setName("Динамические цены")
                        .setItems(stackItem, bulkItem))
                .setSpecial();
    }

    // ── discounted: item-level + global discounts ──────────────────────

    private DonateSettings discountedSettings() {
        TagData saleTag = new TagData("\uE38C", "Распродажа");

        DonateItemData item20 = new DonateItemData()
                .setStaticPrice(Currency.DONATE.getKey(), 200)
                .setDisplay(new TextureDisplay(IMAGE))
                .setName("Скидка 20%")
                .setDescription("Персональная скидка 20%")
                .setDiscount(0.2)
                .setAmount(1)
                .setTags(saleTag)
                .setGift(Currency.DONATE.getKey());
        item20.setKey("discount-20");

        DonateItemData item50 = new DonateItemData()
                .setStaticPrice(Currency.DONATE.getKey(), 400)
                .setDisplay(new TextureDisplay(IMAGE))
                .setName("Скидка 50%")
                .setDescription("Персональная скидка 50%")
                .setDiscount(0.5)
                .setAmount(1)
                .setTags(saleTag)
                .setGift(Currency.DONATE.getKey());
        item50.setKey("discount-50");

        DonateItemData itemGlobal = new DonateItemData()
                .setStaticPrice(Currency.DONATE.getKey(), 300)
                .setDisplay(new TextureDisplay(IMAGE))
                .setName("Глобальная скидка")
                .setDescription("Без собственной скидки — будет применена глобальная")
                .setAmount(1)
                .setGift(Currency.DONATE.getKey());
        itemGlobal.setKey("global-discount");

        BannerData banner = new BannerData()
                .setImage(BANNER_IMAGE)
                .setType("Акции")
                .setTitle("Большие скидки")
                .setDescription("Успейте купить по выгодной цене!")
                .setTags(Arrays.asList(saleTag))
                .setClickAction(BannerData.ClickAction.OPEN_CATEGORY)
                .setClickValue(0);
        banner.setKey("sale-banner");

        return new DonateSettings()
                .setCurrencies(Currency.DONATE)
                .setBanners(banner)
                .setCategories(new DonateCategoryData()
                        .setName("Распродажа")
                        .setItems(item20, item50, itemGlobal))
                .setSpecial()
                .setDiscount(0.1);
    }

    // ── no-banners: categories only ────────────────────────────────────

    private DonateSettings noBannersSettings() {
        ArrayList<DonateCategoryData> categories = new ArrayList<>();

        for (String category : List.of("Краски", "Бустеры", "Ключи")) {
            ArrayList<DonateItemData> items = new ArrayList<>();
            for (int i = 1; i <= 3; i++) {
                DonateItemData item = new DonateItemData()
                        .setStaticPrice(Currency.DONATE.getKey(), 50 * i)
                        .setDisplay(new TextureDisplay(IMAGE))
                        .setName(category + " #" + i)
                        .setDescription("Предмет " + category + " #" + i)
                        .setAmount(1)
                        .setGift(Currency.DONATE.getKey());
                item.setKey("nb-" + category + "-" + i);
                items.add(item);
            }
            categories.add(new DonateCategoryData()
                    .setName(category)
                    .setItems(items));
        }

        return new DonateSettings()
                .setCurrencies(Currency.DONATE)
                .setCategories(categories)
                .setBanners()
                .setSpecial();
    }

    // ── six-categories: 6 categories, no banners ──────────────────────

    private DonateSettings sixCategoriesSettings() {
        List<String> categoryNames = List.of("Бустеры", "Краски", "Ключи",
                "Уникальные способности", "Пыль удачи", "Вечные бустеры");
        ArrayList<DonateCategoryData> categories = new ArrayList<>();

        for (String category : categoryNames) {
            ArrayList<DonateItemData> items = new ArrayList<>();
            for (int i = 1; i <= 3; i++) {
                DonateItemData item = new DonateItemData()
                        .setStaticPrice(Currency.DONATE.getKey(), 100 * i)
                        .setDisplay(new TextureDisplay(IMAGE))
                        .setName(category + " #" + i)
                        .setDescription("Предмет из категории " + category)
                        .setAmount(1)
                        .setGift(Currency.DONATE.getKey());
                item.setKey("sc-" + category + "-" + i);
                items.add(item);
            }
            categories.add(new DonateCategoryData()
                    .setName(category)
                    .setItems(items));
        }

        return new DonateSettings()
                .setCurrencies(Currency.DONATE)
                .setCategories(categories)
                .setBanners()
                .setSpecial();
    }
}
