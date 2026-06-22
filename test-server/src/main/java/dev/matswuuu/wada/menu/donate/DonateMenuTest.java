package dev.matswuuu.wada.menu.donate;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.donate.data.*;
import dev.matswuuu.wada.menu.donate.data.Currency;
import dev.matswuuu.wada.menu.donate.data.DonateSettings;
import dev.matswuuu.wada.menu.donate.data.amount.InputItemAmount;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.data.item.SpecialItemData;
import gg.cristalix.wada.color.Color;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.common.item.ItemBuilder;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.invoice.IInvoiceService;
import ru.cristalix.core.invoice.InvoiceService;
import ru.cristalix.core.network.ISocketClient;

import java.time.Duration;
import java.util.*;

public class DonateMenuTest {

    public void init() {
        CoreApi.get().registerService(IInvoiceService.class, new InvoiceService(ISocketClient.get()));

        var customCurrency = new Currency()
                .setEmoji("\uE040")
                .setKey("gold")
                .setHidden(true)
                .setTooltip("custom");
        var discountTagData = new TagData("\uE38C", "Скидки");
        var limitTagData = new TagData("\uE3F8", "Лимитированное");
        var temporalTagData = new TagData("\uE0C7", "Временное");

        // Большие баннеры
        var firstBanner = new BannerData()
                .setImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/world/gate_20-world-preview.png")
                .setType("¨ffca42Новая коллекция")
                .setTitle("¨4a8cecПробуждение пасхального яйца")
                .setDescription("Почувствуйте себя настоящим героем и защитником этого прекрасного праздника с великолепным набором!")
                .setTags(Arrays.asList(discountTagData, limitTagData, temporalTagData))
                .setClickAction(BannerData.ClickAction.OPEN_CATEGORY)
                .setClickValue(1)
                .setKey("first-banner");
        var secondBanner = new BannerData()
                .setImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/world/gate_30-world-preview.png")
                .setType("¨ffca42Вторая новая коллекция")
                .setTitle("¨4a8cecВторое пробуждение пасхального яйца")
                .setDescription("Почувствуйте себя дважды настоящим героем и защитником этого прекрасного праздника с великолепным набором!")
                .setTags(Arrays.asList(limitTagData, temporalTagData))
                .setClickAction(BannerData.ClickAction.OPEN_ITEM)
                .setClickValue("king-subscription")
                .setKey("second-banner");

        // Маленькие баннеры
        var kingSpecialItem = new SpecialItemData();
        kingSpecialItem.setBannerImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/world/gate_10-world-preview.png")
                .setImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/item/treat/blueberry.png")
                .setStaticPrice(Currency.DONATE.getKey(), 999)
                .setStaticPrice("gold", 1_399)
                .setName("Подписка “Король”")
                .setDescription("Почувствуйте себя настоящим героем и защитником этого прекрасного праздника с великолепным набором!")
                .setTags(temporalTagData, limitTagData)
                .setAmount(1)
                .setGift(Currency.DONATE.getKey())
                .setKey("king-subscription-2");
        var queenSpecialItem = new SpecialItemData();
        queenSpecialItem.setBannerImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/world/gate_5-world-preview.png")
                .setImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/item/treat/blueberry.png")
                .setStaticPrice(Currency.DONATE.getKey(), 111)
                .setStaticPrice("gold", 222)
                .setName("Подписка “Королева”")
                .setDescription("Почувствуйте себя настоящей героиней и защитницей этого прекрасного праздника с великолепным набором!")
                .setTags(discountTagData, limitTagData)
                .setAmount(1)
                .setGift(Currency.DONATE.getKey())
                .setKey("queen-subscription-2");

        var itemStack = ItemBuilder.of(Material.SPONGE)
                .amount(44)
                .build();
        var itemContent = new ContentItem()
                .setItemStack(itemStack)
                .setRarityColor(Palette.ORANGE_LIGHT);
        var itemContent2 = new ContentItem()
                .setImage("https://i.ytimg.com/vi/AxPnq8_6sQ4/sddefault.jpg")
                .setTitle("title")
                .setDescription("description1\ndescription2\ndescription3")
                .setAmount(44)
                .setRarityColor(Palette.ORANGE_LIGHT);

        var kingItem = new DonateItemData()
                .setContent(Collections.nCopies(12, itemContent))
                .setStaticPrice(Currency.DONATE.getKey(), 555)
                .setImage("https://i.ytimg.com/vi/AxPnq8_6sQ4/sddefault.jpg")
                .setName("Тестовый предмет №2”")
                .setDescription("Это второй крутой тестовый предмет")
                .setRarityColor(Palette.ORANGE)
                .setAmount(new InputItemAmount(5, 10))
                .setGift("donate")
                .setKey("king-subscription");
        var queenItem = new DonateItemData()
                .setContent(itemContent2)
                .setStaticPrice(Currency.DONATE.getKey(), 555)
                .setImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/item/treat/strawberry.png")
                .setName("Подписка “Королева”")
                .setDescription("SEO (Search Engine Optimization) — это поисковая оптимизация, то есть набор методов для улучшения позиций сайта в поисковых системах (Google, Яндекс и т. д.).")
                .setTags(temporalTagData)
                .setAmount(new InputItemAmount(5, 10))
                .setKey("queen-subscription");

        var categories = new ArrayList<DonateCategoryData>();

        for (int i = 0; i < 25; i++) {
            var items = new ArrayList<DonateItemData>();
            for (int j = 1; j < 5; j++) {
                var item = new DonateItemData()
                        .setStaticPrice(Currency.DONATE.getKey(), 10 * j)
                        .setStaticPrice("gold", 20 * j)
                        .setItemStack(itemStack)
//                        .setImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/item/treat/strawberry.png")
                        .setName("Подписка “Король”")
                        .setDescription("SEO (Search Engine Optimization) — это поисковая оптимизация, то есть набор методов для улучшения позиций сайта в поисковых системах (Google, Яндекс и т. д.).")
                        .setTags(j % 2 == 0 ? temporalTagData : limitTagData)
                        .setDiscount(j / 100D)
                        .setStaticPrice("donate", 20)
                        .setAmount(new InputItemAmount(5, 10))
                        .setKey("item-" + j + "-" + i);
                items.add((DonateItemData) item);
            }

            var category = new DonateCategoryData()
                    .setName("п".repeat(i))
                    .setItems(items);
            categories.add(category);
        }

//        var categories = Arrays.asList(
//                new DonateCategoryData()
//                        .setName("Популярное")
//                        .setItems(items),
//                new DonateCategoryData()
//                        .setName("Подписки")
//                        .setItems(kingItem, queenItem)
//        );

        DonateMenuPalette palette = new DonateMenuPalette();
        palette.setItemBackgroundColor(Palette.RED);
        palette.setItemOutlineColor(Palette.RED);

        var donateSettings = new DonateSettings()
                .setCurrencies(Currency.CRYSTALS, Currency.CRYSTALS, customCurrency)
                .setBanners((BannerData) firstBanner, (BannerData) secondBanner)
                .setSpecial(kingSpecialItem, queenSpecialItem)
                .setCategories(categories)
                .setPromoCode(false)
                .setBannerChangePeriod(Duration.ofSeconds(3))
                .setPalette(palette);
        var donateMenu = WadaAddons.get().getMenuManager().getDonateMenu();
        donateMenu.setDonateSettings(donateSettings);
        donateMenu.setBalanceProvider(playerId ->
                IInvoiceService.get().getBalanceData(playerId).thenApply(balance -> {
                        val balanceMap = new HashMap<String, Integer>();
                        balanceMap.put(Currency.CRYSTALS.getKey(), balance.getCrystals() + 1);
                        balanceMap.put(Currency.COINS.getKey(), balance.getCoins());
                        balanceMap.put(customCurrency.getKey(), RandomUtils.nextInt(0, 10_000));

                        val purchasedItems = Set.of(queenItem.getKey());

                        val metadata = new HashMap<String, Map<DonateItemMetadataKey, String>>();
                        metadata.put(kingItem.getKey(), Map.of(
                                DonateItemMetadataKey.MAX_LIMIT, "10",
                                DonateItemMetadataKey.TOTAL_BOUGHT, "23"
                        ));
                        return BalanceData.builder()
                                .balanceMap(balanceMap)
                                .purchasedItems(purchasedItems)
                                .itemsMetadataMap(metadata)
                                .build();
                }).exceptionally(e -> {
                    e.printStackTrace();
                    return null;
                })
        );
        donateMenu.setDonateCustomizer((player, donateObject) -> {
            if (donateObject instanceof DonateItemData data) {
                var testTag = new TagData("--", "Тестовое");
                var tags = new ArrayList<>(data.getTags());
                tags.add(testTag);
                data.setTags(tags);
            }
            return true;
        });
    }

}
