package dev.matswuuu.wada.menu.donate;

import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.donate.IDonateMenuModule;
import dev.matswuuu.wada.menu.donate.data.*;
import dev.matswuuu.wada.menu.donate.data.Currency;
import dev.matswuuu.wada.menu.donate.data.DonateSettings;
import dev.matswuuu.wada.menu.donate.data.amount.InputItemAmount;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.data.item.SpecialItemData;
import gg.cristalix.wada.color.Color;
import gg.cristalix.wada.color.palette.Palette;
import gg.cristalix.wada.common.item.ItemBuilder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomUtils;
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

    public void init() {
        CoreApi.get().registerService(IInvoiceService.class, new InvoiceService(ISocketClient.get()));

        Currency customCurrency = new Currency()
                .setEmoji("\uE040")
                .setKey("gold")
                .setHidden(true)
                .setTooltip("custom");
        TagData discountTagData = new TagData("\uE38C", "Скидки");
        TagData limitTagData = new TagData("\uE3F8", "Лимитированное");
        TagData temporalTagData = new TagData("\uE0C7", "Временное");

        // Большие баннеры
        DonateObject firstBanner = new BannerData()
                .setImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/world/gate_20-world-preview.png")
                .setType("¨ffca42Новая коллекция")
                .setTitle("¨4a8cecПробуждение пасхального яйца")
                .setDescription("Почувствуйте себя настоящим героем и защитником этого прекрасного праздника с великолепным набором!")
                .setTags(Arrays.asList(discountTagData, limitTagData, temporalTagData))
                .setClickAction(BannerData.ClickAction.OPEN_CATEGORY)
                .setClickValue(1)
                .setKey("first-banner");
        DonateObject secondBanner = new BannerData()
                .setImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/world/gate_30-world-preview.png")
                .setType("¨ffca42Вторая новая коллекция")
                .setTitle("¨4a8cecВторое пробуждение пасхального яйца")
                .setDescription("Почувствуйте себя дважды настоящим героем и защитником этого прекрасного праздника с великолепным набором!")
                .setTags(Arrays.asList(limitTagData, temporalTagData))
                .setClickAction(BannerData.ClickAction.OPEN_ITEM)
                .setClickValue("king-subscription")
                .setKey("second-banner");

        // Маленькие баннеры
        SpecialItemData kingSpecialItem = new SpecialItemData();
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
        SpecialItemData queenSpecialItem = new SpecialItemData();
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
        SpecialItemData queenSpecialItem2 = new SpecialItemData();
        queenSpecialItem.setBannerImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/world/gate_5-world-preview.png")
                .setImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/item/treat/blueberry.png")
                .setStaticPrice(Currency.DONATE.getKey(), 123)
                .setStaticPrice("gold", 4678)
                .setName("Подписка “23232323”")
                .setDescription("Почувствуйте себя настоящей героиней и защитницей этого прекрасного праздника с великолепным набором!")
                .setTags(discountTagData, limitTagData)
                .setAmount(1)
                .setGift(Currency.DONATE.getKey())
                .setKey("queen-subscription323-2");

        ItemStack itemStack = ItemBuilder.of(Material.SPONGE)
                .amount(44)
                .build();
        ContentItem itemContent = new ContentItem()
                .setItemStack(itemStack)
                .setRarityColor(Palette.ORANGE_LIGHT);
        ContentItem itemContent2 = new ContentItem()
                .setImage("https://i.ytimg.com/vi/AxPnq8_6sQ4/sddefault.jpg")
                .setTitle("title")
                .setDescription("description1\ndescription2\ndescription3")
                .setAmount(44)
                .setRarityColor(Palette.ORANGE_LIGHT);

        DonateObject kingItem = new DonateItemData()
                .setContent(Collections.nCopies(12, itemContent))
                .setStaticPrice(Currency.DONATE.getKey(), 555)
                .setImage("https://i.ytimg.com/vi/AxPnq8_6sQ4/sddefault.jpg")
                .setName("Тестовый предмет №2”")
                .setDescription("Это второй крутой тестовый предмет")
                .setRarityColor(Palette.ORANGE)
                .setAmount(new InputItemAmount(5, 10))
                .setGift("donate")
                .setKey("king-subscription");
        DonateObject queenItem = new DonateItemData()
                .setContent(itemContent2)
                .setStaticPrice(Currency.DONATE.getKey(), 555)
                .setImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/item/treat/strawberry.png")
                .setName("Подписка “Королева”")
                .setDescription("SEO (Search Engine Optimization) — это поисковая оптимизация, то есть набор методов для улучшения позиций сайта в поисковых системах (Google, Яндекс и т. д.).")
                .setTags(temporalTagData)
                .setAmount(new InputItemAmount(5, 10))
                .setKey("queen-subscription");

        ArrayList<DonateCategoryData> categories = new ArrayList<DonateCategoryData>();

        for (int i = 0; i < 25; i++) {
            ArrayList<DonateItemData> items = new ArrayList<DonateItemData>();
            for (int j = 1; j < 5; j++) {
                DonateObject item = new DonateItemData()
                        .setStaticPrice(Currency.DONATE.getKey(), 10 * j)
                        .setStaticPrice("gold", 20 * j)
                        .setItemStack(itemStack)
//                        .setImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/item/treat/strawberry.png")
                        .setName("Подписка “Король”")
                        .setDescription("SEO (Search Engine Optimization) — это поисковая оптимизация, то есть набор методов для улучшения позиций сайта в поисковых системах (Google, Яндекс и т. д.).")
                        .setTags(j % 2 == 0 ? temporalTagData : limitTagData)
                        .setDiscount(j / 100D)
                        .setRarityColor(Palette.RED)
                        .setStaticPrice("donate", 20)
                        .setAmount(new InputItemAmount(5, 10))
                        .setKey("item-" + j + "-" + i);
                items.add((DonateItemData) item);
            }

            DonateCategoryData category = new DonateCategoryData()
                    .setName("пggggggggg")
                    .setItems(items);
            categories.add(category);
        }

//        List<DonateCategoryData> categories = Arrays.asList(
//                new DonateCategoryData()
//                        .setName("Популярное")
//                        .setItems(items),
//                new DonateCategoryData()
//                        .setName("Подписки")
//                        .setItems(kingItem, queenItem)
//        );

        DonateMenuPalette palette = new DonateMenuPalette();
//        palette.setItemBackgroundColor(Palette.RED);
//        palette.setItemOutlineColor(Palette.RED);

        DonateSettings donateSettings = new DonateSettings()
                .setCurrencies(Currency.DONATE, customCurrency)
                .setBanners((BannerData) firstBanner, (BannerData) secondBanner)
                .setSpecial(kingSpecialItem, queenSpecialItem, queenSpecialItem2)
                .setCategories(categories)
                .setPromoCode(false)
                .setBannerChangePeriod(Duration.ofSeconds(3))
                .setSpecialChangePeriod(Duration.ofSeconds(5))
                .setPalette(palette);
        IDonateMenuModule donateMenu = WadaAddons.get().getMenuManager().getDonateMenu();
        donateMenu.setDonateSettings(donateSettings);
        donateMenu.setBalanceProvider(playerId ->
                IInvoiceService.get().getBalanceData(playerId).thenApply(balance -> {
                        HashMap<String, Integer> balanceMap = new HashMap<String, Integer>();
                        balanceMap.put(Currency.CRYSTALS.getKey(), balance.getCrystals() + 123123);
                        balanceMap.put(Currency.COINS.getKey(), balance.getCoins());
                        balanceMap.put(customCurrency.getKey(), 123231);

                        Set<String> purchasedItems = Set.of(queenItem.getKey());

                        HashMap<String, Map<DonateItemMetadataKey, String>> metadata = new HashMap<String, Map<DonateItemMetadataKey, String>>();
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
//
//        donateMenu.setBalanceProvider(uuid -> IInvoiceService.get().getBalanceData(uuid).handle((balance, ex) -> {
////            if (ex != null) {
////                log.error("[Donate] getBalanceData failed for {}", uuid, ex);
////                return BalanceData.builder().balanceMap (Collections.emptyMap()).build();
////            }
//
//            int crystals = balance.getCrystals();
//            int bonuses = balance.getCoins();
//            log.info("[Donate] balance {} -> crystals={} bonuses={} (raw c={} vc={} coins={} total={})",
//                    uuid, crystals, bonuses, balance.getCrystals(), balance.getVisualCoins(),
//                    balance.getCoins(), balance.getTotalCrystals());
//
//            Map<String, Integer> balances = new HashMap<>();
//            balances.put(Currency.CRYSTALS.getKey(), crystals);
//            balances.put(Currency.COINS.getKey(), bonuses);
//            return BalanceData.builder()
//                    .balanceMap(balances)
//                    .purchasedItems(new HashSet<>())
//                    .itemsMetadataMap(new HashMap<>())
//                    .build();
//        }).exceptionally(e -> {
//            e.printStackTrace();
//            return null;
//        }));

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

}
