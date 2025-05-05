package dev.matswuuu.wada.menu.donate;

import dev.matswuuu.wada.AbstractModule;
import dev.matswuuu.wada.AddonsProtocolVersion;
import dev.matswuuu.wada.ProtocolVersion;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.donate.banner.BannerData;
import dev.matswuuu.wada.menu.donate.banner.SpecialBannerData;
import dev.xdark.clientapi.event.chat.ChatSend;
import dev.xdark.feder.GlobalSerializers;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import java.util.Arrays;
import java.util.Collections;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class DonateMenuManager extends AbstractModule {

    DonateMenu donateMenu;
    @Getter
    DonateSettings donateSettings;
    @Getter
    BalanceData balanceData;

    @Override
    public void init() {
        registerChannel(WadaChannel.SETTINGS_DONATE_MENU, data -> {
            val protocolVersion = data.readByte();
            if (protocolVersion == AddonsProtocolVersion.SETTINGS_DONATE_MENU) {
            }
        });


        Enginex.registerEvent(ChatSend.class, event -> {
            donateMenu.openMenu();
        });

        val tags = Arrays.asList(
                new TagData("Скидки"),
                new TagData("Временное"),
                new TagData("Лимитированное")
        );
        val bannerData = BannerData.builder()
                .image("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/world/gate_20-world-preview.png")
                .type("¨ffca42Новая коллекция")
                .title("¨4a8cecПробуждение пасхального яйца")
                .description("Почувствуйте себя настоящим героем и защитником этого прекрасного праздника с великолепным набором!")
                .tags(tags)
                .build();

        val specialBannerData = SpecialBannerData.builder()
                .image("https://storage.c7x.dev/matswuuu/beeswarm/v2.0.2/resources/textures/world/gate_20-world-preview.png")
                .description("¨4a8cecПодписка “Король” \n\uE0FB 1450")
                .tags(Arrays.asList(new TagData("Временное")))
                .build();
        val items = Collections.nCopies(50,
                DonateItemData.builder()
                        .price(123)
                        .image("")
                        .name("Подписка “Король”")
                        .tags(Arrays.asList(new TagData("\uE3F8")))
                        .amount(new ItemAmount.DropDown(Arrays.asList(123, 123, 456)))
                        .build()
        );
        val categories = Arrays.asList(
                DonateCategoryData.builder()
                        .name("Популярное")
                        .items(items)
                        .build(),
                DonateCategoryData.builder()
                        .name("Подписки")
                        .items(items)
                        .build(),
                DonateCategoryData.builder()
                        .name("Наборы")
                        .items(items)
                        .build()
        );

        donateSettings = DonateSettings.builder()
                .banners(Arrays.asList(bannerData, bannerData))
                .special(Arrays.asList(specialBannerData, specialBannerData))
                .categories(categories)
                .build();
        balanceData = BalanceData.builder()
                .total(123)
                .currencies(Arrays.asList(
                        BalanceData.Currency.builder()
                                .emoji("\uE0FB")
                                .amount(1233)
                                .build(),
                        BalanceData.Currency.builder()
                                .emoji("\uE0FD")
                                .amount(111)
                                .build()
                ))
                .build();
    }

    @Override
    public void load() {
        donateMenu = new DonateMenu(wada.getMenuManager(), this);
    }

    @Override
    public void unload() {
        donateMenu = null;
    }

}
