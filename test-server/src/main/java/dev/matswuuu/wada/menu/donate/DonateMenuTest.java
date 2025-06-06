package dev.matswuuu.wada.menu.donate;

import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.wada.WadaAddons;
import dev.matswuuu.wada.menu.donate.data.*;
import dev.matswuuu.wada.menu.donate.data.Currency;
import dev.matswuuu.wada.menu.donate.data.DonateSettings;
import dev.matswuuu.wada.menu.donate.data.amount.InputItemAmount;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.data.item.SpecialItemData;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.apache.commons.lang3.RandomUtils;
import org.bukkit.Material;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.ItemStack;
import org.springframework.stereotype.Component;
import ru.cristalix.core.invoice.IInvoiceService;
import ru.cristalix.wada.util.Color;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DonateMenuTest {

    IInvoiceService invoiceService;

    @NonFinal
    DonateSettings donateSettings;

    @PostConstruct
    public void init() {
//        var customCurrency = new Currency()
//                .setEmoji("\uE040")
//                .setKey("gold")
//                .setTooltip("custom");
//        var discountTagData = new TagData("\uE38C", "Скидки");
//        var limitTagData = new TagData("\uE3F8", "Лимитированное");
//        var temporalTagData = new TagData("\uE0C7", "Временное");
//
//        // Большие баннеры
//        var firstBanner = new BannerData()
//                .setImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/world/gate_20-world-preview.png")
//                .setType("¨ffca42Новая коллекция")
//                .setTitle("¨4a8cecПробуждение пасхального яйца")
//                .setDescription("Почувствуйте себя настоящим героем и защитником этого прекрасного праздника с великолепным набором!")
//                .setTags(Arrays.asList(discountTagData, limitTagData, temporalTagData))
//                .setClickAction(BannerData.ClickAction.OPEN_CATEGORY)
//                .setClickValue(1);
//        var secondBanner = new BannerData()
//                .setImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/world/gate_30-world-preview.png")
//                .setType("¨ffca42Вторая новая коллекция")
//                .setTitle("¨4a8cecВторое пробуждение пасхального яйца")
//                .setDescription("Почувствуйте себя дважды настоящим героем и защитником этого прекрасного праздника с великолепным набором!")
//                .setTags(Arrays.asList(limitTagData, temporalTagData))
//                .setClickAction(BannerData.ClickAction.OPEN_ITEM)
//                .setClickValue("king-subscription");
//
//        // Маленькие баннеры
//        var kingSpecialItem = new SpecialItemData();
//        kingSpecialItem.setBannerImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/world/gate_10-world-preview.png")
//                .setImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/item/treat/blueberry.png")
//                .setStaticPrice(Currency.DONATE.getKey(), 999)
//                .setStaticPrice("gold", 1_399)
//                .setKey("king-subscription")
//                .setName("Подписка “Король”")
//                .setDescription("Почувствуйте себя настоящим героем и защитником этого прекрасного праздника с великолепным набором!")
//                .setTags(temporalTagData, limitTagData)
//                .setAmount(1)
//                .setGift(Currency.DONATE.getKey());
//        var queenSpecialItem = new SpecialItemData();
//        queenSpecialItem.setBannerImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/world/gate_5-world-preview.png")
//                .setImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/item/treat/blueberry.png")
//                .setStaticPrice(Currency.DONATE.getKey(), 111)
//                .setStaticPrice("gold", 222)
//                .setKey("queen-subscription")
//                .setName("Подписка “Королева”")
//                .setDescription("Почувствуйте себя настоящей героиней и защитницей этого прекрасного праздника с великолепным набором!")
//                .setTags(discountTagData, limitTagData)
//                .setAmount(1)
//                .setGift(Currency.DONATE.getKey());
//
//        var itemContent = new ContentItem()
//                .setItemStack(new ItemStack(Material.STAINED_CLAY))
//                .setRarityColor(Color.LIGHT_ORANGE);
//
//        var kingItem = new DonateItemData()
//                .setContent(itemContent)
//                .setStaticPrice(Currency.DONATE.getKey(), 555)
//                .setImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/item/treat/strawberry.png")
//                .setKey("king-subscription")
//                .setName("Подписка “Король”")
//                .setDescription("SEO (Search Engine Optimization) — это поисковая оптимизация, то есть набор методов для улучшения позиций сайта в поисковых системах (Google, Яндекс и т. д.).")
//                .setTags(temporalTagData)
//                .setAmount(new InputItemAmount(5, 10));
//        var queenItem = new DonateItemData()
//                .setContent(itemContent)
//                .setStaticPrice(Currency.DONATE.getKey(), 555)
//                .setImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/item/treat/strawberry.png")
//                .setKey("queen-subscription")
//                .setName("Подписка “Королева”")
//                .setDescription("SEO (Search Engine Optimization) — это поисковая оптимизация, то есть набор методов для улучшения позиций сайта в поисковых системах (Google, Яндекс и т. д.).")
//                .setTags(temporalTagData)
//                .setAmount(new InputItemAmount(5, 10));
//
//        var items = new ArrayList<DonateItemData>();
//        for (int i = 1; i < 15; i++) {
//            var item = new DonateItemData()
//                    .setContent(itemContent)
//                    .setStaticPrice(Currency.DONATE.getKey(), 10 * i)
//                    .setStaticPrice("gold", 20 * i)
//                    .setImage("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/item/treat/strawberry.png")
//                    .setKey("item-" + i)
//                    .setName("Подписка “Король”")
//                    .setDescription("SEO (Search Engine Optimization) — это поисковая оптимизация, то есть набор методов для улучшения позиций сайта в поисковых системах (Google, Яндекс и т. д.).")
//                    .setTags(i % 2 == 0 ? temporalTagData : limitTagData)
//                    .setDiscount(i / 100D)
//                    .setAmount(new InputItemAmount(5, 10));
//            items.add(item);
//        }
//
//        var categories = Arrays.asList(
//                new DonateCategoryData()
//                        .setName("Популярное")
//                        .setItems(items),
//                new DonateCategoryData()
//                        .setName("Подписки")
//                        .setItems(kingItem, queenItem)
//        );
//
//        donateSettings = new DonateSettings()
//                .setCurrencies(Currency.CRYSTALS, Currency.CRYSTALS, customCurrency)
//                .setBanners(firstBanner, secondBanner)
//                .setSpecial(kingSpecialItem, queenSpecialItem)
//                .setCategories(categories)
//                .setPromoCode(true);
//        var donateMenu = WadaAddons.get().getMenuManager().getDonateMenu();
//        donateMenu.setDonateSettings(donateSettings);
//        donateMenu.setBalanceProvider(playerId ->
//                invoiceService.getBalanceData(playerId).thenApply(balance -> {
//                        val balanceMap = new HashMap<String, Integer>();
//                        balanceMap.put(Currency.CRYSTALS.getKey(), balance.getCrystals());
//                        balanceMap.put(Currency.COINS.getKey(), balance.getCoins());
//                        balanceMap.put(customCurrency.getKey(), RandomUtils.nextInt(0, 10_000));
//
//                        val purchasedItems = Set.of(kingSpecialItem.getKey());
//                        return new BalanceData(balanceMap, purchasedItems);
//                }).exceptionally(e -> {
//                    e.printStackTrace();
//                    return null;
//                })
//        );
    }

    @GenericEventHandler
    public void onMessage(AsyncPlayerChatEvent event) {
        if (event.getMessage().equals("donate")) {
            event.setCancelled(true);
            WadaAddons.get().getMenuManager().getDonateMenu().open(event.getPlayer());
        }
    }

}
