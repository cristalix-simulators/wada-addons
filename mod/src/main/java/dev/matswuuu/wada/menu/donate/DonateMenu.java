package dev.matswuuu.wada.menu.donate;

import dev.matswuuu.wada.menu.MenuManager;
import dev.matswuuu.wada.menu.data.AbstractMenu;
import dev.matswuuu.wada.menu.donate.banner.BannerData;
import dev.matswuuu.wada.menu.donate.banner.SpecialBannerData;
import dev.matswuuu.wada.menu.donate.element.CurrencyLayout;
import dev.matswuuu.wada.menu.donate.element.DonateElement;
import dev.matswuuu.wada.menu.donate.element.SizedVerticalLayout;
import dev.matswuuu.wada.menu.donate.element.TagLayout;
import dev.matswuuu.wada.menu.donate.modal.BuyItemModal;
import dev.matswuuu.wada.util.ImageUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.ButtonLeftActionEvent;
import ru.cristalix.enginex.event.element.SwitcherUpdateEvent;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.C7xColor;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class DonateMenu extends AbstractMenu<VerticalLayout> {

    @Getter
    final DonateMenuManager donateMenuManager;
    @Getter
    final BuyItemModal buyItemModal = new BuyItemModal(this);

    CurrencyLayout currencyLayout = new CurrencyLayout();
    Image bannerImage;

    public DonateMenu(MenuManager menuManager, DonateMenuManager donateMenuManager) {
        super(new VerticalLayout(14), menuManager);
        this.donateMenuManager = donateMenuManager;

        addModal(buyItemModal);
        setModalAlpha(0.62);
        setUseVanillaBackgroundFormat(true);
        setHasImageBackground(true);
    }

    private void setupHeader(DonateSettings donateSettings) {
        val titleText = new Text(donateSettings.getTitle())
                .setScale(1.32)
                .setOriginAndAlign(Relative.LEFT);

        val playerId = Enginex.getPlayer().getUniqueID();
        val playerInfo = Enginex.getClientConnection().getPlayerInfo(playerId);

        val playerNameText = new Text(playerInfo.getDisplayName().getFormattedText());
        val layout = new VerticalLayout()
                .setSpacing(8)
                .addChild(playerNameText, currencyLayout);

        val playerHead = new PlayerHead(playerInfo.getGameProfile())
                .setSize(new V3(38, 38));

        val playerLayout = new HorizontalLayout()
                .setSpacing(8)
                .setOriginAndAlign(Relative.RIGHT)
                .addChild(layout, playerHead);

        val header = new Container()
                .setSize(new V3(1_184, 38))
                .addChild(titleText, playerLayout);
        rootAddChild(header);
    }

    private void selectBanner(BannerData bannerData) {
        ImageUtil.setTexture(bannerImage, bannerData.getImage());

        val tagsLayout = new TagLayout(bannerData.getTags())
                .setId("tags-layout")
                .setPos(new V3(14, 14));
        val old = bannerImage.getElementById("tags-layout");
        bannerImage.removeChild(old).addChild(tagsLayout);

        val type = bannerData.getType();
        val title = bannerData.getTitle();
        val description = bannerData.getDescription();
        val textLayout = bannerImage.getElementById("banner-text-layout");
        textLayout.clearChildren();

        if (type != null && !type.isEmpty()) {
            val text = new Text(type);
            textLayout.addChild(text);
        }

        if (title != null && !title.isEmpty()) {
            val text = new Text(title)
                    .setScale(1.24);
            textLayout.addChild(text);
        }

        if (description != null && !description.isEmpty()) {
            val text = new Text(description)
                    .setAutoSkip(700);
            textLayout.addChild(text);
        }

        textLayout.setSizeX(bannerImage.getSize().getY());
    }

    private VerticalLayout getSpecialBanner(SpecialBannerData bannerData) {
        val tagsLayout = new TagLayout(bannerData.getTags())
                .setPos(new V3(14, -14))
                .setOriginAndAlign(Relative.BOTTOM_LEFT);

        val bannerImage = new Image()
                .setCarveSize(4)
                .setCarveCorners(true, true, false, false)
                .setOutline(2)
                .setOutlineColor(Palette.GRAY_28)
                .setSize(new V3(350, 118))
                .addChild(tagsLayout);
        ImageUtil.setTexture(bannerImage, bannerData.getImage());

        val text = new Text(bannerData.getDescription())
                .setPos(new V3(14, 14));
        val tileCarved = new CarvedRectangle()
                .setCarveCorners(false, false, true, true)
                .setOutlineGradientColor(Palette.RED)
                .setOutlineGradientHeight(0.6)
                .setColor(Palette.BLACK_62)
                .setSize(new V3(350, 60))
                .addChild(text);
        return new VerticalLayout()
                .addChild(bannerImage, tileCarved);
    }

    private void setupBannerImage(DonateSettings settings) {
        val banners = settings.getBanners();
        if (banners.isEmpty()) return;

        val imageSize = settings.getSpecial().isEmpty() ? new V3(1_184, 300) : new V3(820, 370);
        val textLayout = new SizedVerticalLayout()
                .setMinSize(new V3(imageSize.getX(), 0))
                .setInset(14)
                .setSpacing(14)
                .setCarveCorners(false, false, true, true)
                .setId("banner-text-layout")
                .setColor(Palette.BLACK_62)
                .setOriginAndAlign(Relative.BOTTOM_LEFT);
        bannerImage = new Image()
                .setCarveSize(4)
                .setOutline(2)
                .setOutlineColor(Palette.GRAY_28)
                .setSize(imageSize)
                .addChild(textLayout);

        val bannersAmount = banners.size();
        if (bannersAmount > 1) {
            val bannerButtonLayout = new HorizontalLayout()
                    .setSpacing(8)
                    .setPos(new V3(-14, -14))
                    .setOriginAndAlign(Relative.BOTTOM_RIGHT);
            val bannerButtonColor = new ButtonColor(C7xColor.BLACK_62, C7xColor.BLUE_LIGHT, C7xColor.BLUE_MIDDLE, C7xColor.BLUE);

            var index = 1;
            for (val bannerData : banners) {
                val bannerButton = new Button(String.valueOf(index++), bannerButtonColor);
                bannerButton.registerEvent(ButtonLeftActionEvent.class, event -> {
                    selectBanner(bannerData);
                    bannerButtonLayout.getChildren().forEach(child -> ((Button) child).setActive(true));
                    bannerButton.setActive(false);
                });
                bannerButtonLayout.addChild(bannerButton);
            }
            bannerImage.addChild(bannerButtonLayout);
        }

        selectBanner(banners.get(0));

        val specialBannerLayout = new VerticalLayout()
                .setSpacing(14);
        for (val specialBannerData : settings.getSpecial()) {
            val element = getSpecialBanner(specialBannerData);
            specialBannerLayout.addChild(element);
        }

        val bannersLayout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(bannerImage, specialBannerLayout);
        rootAddChild(bannersLayout);
    }

    private void setupItems(DonateSettings donateSettings) {
        val categories = donateSettings.getCategories();

        val itemsScroll = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(1_184 - 14, 498));
        itemsScroll.getHandle()
                .setColor(Palette.GREY_62);
        itemsScroll.getBar()
                .setColor(Palette.GREY_DARK_62);
        itemsScroll.getLayout()
                .setColumns(5)
                .setRows(-1)
                .setSpacing(14);

        val names = categories.stream()
                .map(DonateCategoryData::getName)
                .collect(Collectors.toList());
        val categorySwitcher = new Switcher(names)
                .setColor(Palette.BLUE_28);
        categorySwitcher.registerEvent(SwitcherUpdateEvent.class, event -> {
            val categoryData = categories.get(event.getIndex());
            val items = categoryData.getItems();

            itemsScroll.clearChildren();
            for (val itemData : items) {
                itemsScroll.addChild(new DonateElement(this, itemData));
            }
        });

        val controlContainer = new Container()
                .setSize(new V3(1_184, 38))
                .addChild(categorySwitcher);

        if (donateSettings.isPromoCode()) {
            val promoCodeButton = new Button("Промокод")
                    .setSize(new V3(240, 38))
                    .setOriginAndAlign(Relative.TOP_RIGHT);
            controlContainer.addChild(promoCodeButton);
        }

        rootAddChild(controlContainer, itemsScroll);
    }

    @Override
    public void openMenu() {
        super.openMenu();
        rootClearChildren();

        val settings = donateMenuManager.getDonateSettings();
        if (settings != null) {
            setupHeader(settings);
            setupBannerImage(settings);
            setupItems(settings);

            currencyLayout.update(donateMenuManager.getBalanceData());
        }
    }

}
