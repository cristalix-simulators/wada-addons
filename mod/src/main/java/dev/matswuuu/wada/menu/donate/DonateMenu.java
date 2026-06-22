package dev.matswuuu.wada.menu.donate;

import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.MenuManager;
import dev.matswuuu.wada.menu.data.AbstractMenu;
import dev.matswuuu.wada.menu.donate.data.DonateMenuPalette;
import dev.matswuuu.wada.menu.donate.data.DonateSettings;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.element.*;
import dev.matswuuu.wada.menu.donate.element.item.BannerElement;
import dev.matswuuu.wada.menu.donate.element.item.DonateElement;
import dev.matswuuu.wada.menu.donate.element.item.SpecialDonateElement;
import dev.matswuuu.wada.menu.donate.event.BalanceDataUpdateEvent;
import dev.matswuuu.wada.menu.donate.modal.BuyItemModal;
import dev.matswuuu.wada.menu.donate.modal.GiftItemModal;
import dev.matswuuu.wada.menu.donate.modal.PromoCodeModal;
import dev.matswuuu.wada.menu.donate.modal.PaymentModal;
import dev.matswuuu.wada.util.ImageUtil;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.element.scrollview.type.HorizontalScrollView;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.sound.Sound;
import gg.cristalix.enginex.sound.SoundPlayer;
import gg.cristalix.enginex.transfer.ModTransfer;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.tick.PostRenderEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

import java.util.IllformedLocaleException;
import java.util.stream.Stream;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.player.PlayerHead;
import gg.cristalix.enginex.element.Container;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DonateMenu extends AbstractMenu<VerticalLayout> {

    public static final String SUCCESS = "https://storage.c7x.dev/matswuuu/wada/sounds/success.ogg";

    DonateMenuManager donateMenuManager;
    BuyItemModal buyItemModal;
    PaymentModal paymentModal;
    PromoCodeModal promoCodeModal;
    GiftItemModal giftItemModal;
    DonateSettings donateSettings;

    BalanceLayout balanceLayout = new BalanceLayout(this);

    @NonFinal
    HorizontalScrollView<HorizontalLayout> categoryScroll;
    @Getter(AccessLevel.NONE)
    @NonFinal
    VerticalScrollView<GridLayout> itemsScroll;

    @Setter
    @NonFinal
    float modalBlur;
    @Setter
    @NonFinal
    int selectedCategory;

    public DonateMenu(MenuManager menuManager,
                      DonateMenuManager donateMenuManager,
                      DonateSettings donateSettings) {
        super(new VerticalLayout(14), menuManager);
        this.donateMenuManager = donateMenuManager;
        this.donateSettings = donateSettings;

        this.buyItemModal = new BuyItemModal(this);
        this.paymentModal = new PaymentModal(this);
        this.promoCodeModal = new PromoCodeModal(this);
        this.giftItemModal = new GiftItemModal(this);

        if (donateSettings.getBackgroundImage() != null) {
            setUseVanillaBackgroundFormat(false);
            ImageUtil.getResourceLocation(donateSettings.getBackgroundImage()).thenAccept(this::setBackgroundImageResource);
        } else {
            setUseVanillaBackgroundFormat(true);
        }

        setupHeader();
        setupBannerImage();
        setupItems();

        addModal(buyItemModal);
        addModal(paymentModal);
        addModal(promoCodeModal);
        addModal(giftItemModal);
        setModalAlpha(0.62);
        setHasImageBackground(true);

        registerEvent(PostRenderEvent.class, event ->
            Enginex.getBlurRender().draw(
                    getSize(),
                    new V3(0, 1), new V3(1, 0),
                    modalBlur,
                    0,
                    false, false, false, false
            )
        );
    }

    private void selectCategory(int index) {
        val children = categoryScroll.getChildren();
        ((AbstractButton<?>) children.get(selectedCategory)).setActive(true);
        ((AbstractButton<?>) children.get(index)).setActive(false);
        this.selectedCategory = index;
    }

    private void setupHeader() {
        val titleText = new Text(donateSettings.getTitle())
                .setScale(1.32)
                .setOriginAndAlign(Relative.LEFT);

        val playerNameText = new Text();
        val layout = new VerticalLayout()
                .setSpacing(8)
                .setOriginAndAlign(Relative.RIGHT)
                .addChild(playerNameText, balanceLayout);

        val playerHead = new PlayerHead("")
                .setSize(new V3(38, 38));

        val playerLayout = new HorizontalLayout()
                .setSpacing(8)
                .setOriginAndAlign(Relative.RIGHT)
                .addChild(layout, playerHead);

        val header = new Container()
                .setSize(new V3(1_184, 38))
                .addChild(titleText, playerLayout);
        header.registerEvent(PreTickEvent.class, event -> {
            val playerId = Enginex.getPlayer().getUniqueID();
            val playerInfo = Enginex.getClientConnection().getPlayerInfo(playerId);
            if (playerInfo == null) return;
            if (playerInfo.getDisplayName() == null) return;

            playerNameText.setValue(playerInfo.getDisplayName().getFormattedText());
            playerHead.setGameProfile(playerInfo.getGameProfile());
        });

        rootAddChild(header);
    }

    private void setupBannerImage() {
        val banners = donateSettings.getBanners();
        if (banners.isEmpty()) return;

        val special = donateSettings.getSpecial();
        val specialBannerLayout = new VerticalLayout()
                .setSpacing(14)
                .setEnabled(!special.isEmpty());
        for (val specialItemData : special) {
            val element = new SpecialDonateElement(this, specialItemData);
            specialBannerLayout.addChild(element);
        }

        val bannersLayout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(new BannerElement(this), specialBannerLayout);
        rootAddChild(bannersLayout);
    }

    private void setupItems() {
        val categories = donateSettings.getCategories();
        val palette = getPalette();

        itemsScroll = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(1_184 - 4, 242 * 2 + 18))  // 4 - bar size
                .setDisableBarOnInactive(true);
        itemsScroll.getHandle()
                .setColor(palette.getMenuScrollHandleColor());
        itemsScroll.getBar()
                .setPos(new V3())
                .setColor(palette.getMenuScrollBarColor());
        itemsScroll.getLayout()
                .setColumns(5)
                .setSpacing(14);

        double categoryBlockX = donateSettings.isPromoCode() ? 820 : 1184;
        categoryScroll = new HorizontalScrollView<>(HorizontalLayout.class);
        categoryScroll.getBar().setEnabled(false);
        categoryScroll.getLayout()
                .setColor(palette.getCategoryScrollColor());

        for (var i = 0; i < categories.size(); i++) {
            val category = categories.get(i);
            val button = new Button(category.getName(), palette.getCategoryButtonColor());
            val index = i;
            button.registerEvent(ButtonLeftActionEvent.class, event -> openCategory(index));
            categoryScroll.addChild(button);
        }
        openCategory(0);

        double categoriesSizeX = categoryScroll.getLayout().getSize().getX();
        if (categoriesSizeX > categoryBlockX) {
            categoryScroll.setSize(new V3(categoryBlockX - 38 * 2 - 4 * 2, 38));
        } else {
            categoryBlockX = categoriesSizeX;
            categoryScroll.setSize(new V3(categoryBlockX, 38));
        }

        val buttonEnabled = categoriesSizeX > 820;
        val previousButton = new Button("\uE40C")
                .setSize(new V3(38, 38))
                .setEnabled(buttonEnabled);
        previousButton.registerEvent(ButtonLeftActionEvent.class, event -> categoryScroll.scrollWithMouseWheel(120 * 3));
        val nextButton = new Button("\uE40D")
                .setSize(new V3(38, 38))
                .setEnabled(buttonEnabled);
        nextButton.registerEvent(ButtonLeftActionEvent.class, event -> categoryScroll.scrollWithMouseWheel(-120 * 3));

        val categoryLayout = new HorizontalLayout()
                .setSpacing(4)
                .addChild(previousButton, categoryScroll, nextButton);
        val categoryScrollMask = new Mask()
                .setOutlineColor(palette.getCategoryScrollOutlineColor())
                .setSize(new V3(categoryBlockX, 38))
                .addChild(categoryLayout);

        val controlContainer = new Container()
                .setSize(new V3(1_184, 38))
                .addChild(categoryScrollMask);

        if (donateSettings.isPromoCode()) {
            val promoCodeButton = new Button("Промокод")
                    .setSize(new V3(240, 38))
                    .setOriginAndAlign(Relative.TOP_RIGHT);
            promoCodeButton.registerEvent(ButtonLeftActionEvent.class, event -> promoCodeModal.open());
            controlContainer.addChild(promoCodeButton);
        }

        rootAddChild(controlContainer, itemsScroll);
    }

    @Override
    public void open() {
        super.open();
        val balanceData = donateMenuManager.getBalanceData();
        Enginex.getComponentManager().fireComponentEvent(new BalanceDataUpdateEvent(balanceData));
    }

    public void openCategory(int index) {
        selectCategory(index);

        val categories = donateSettings.getCategories();
        val categoryData = categories.get(index);
        val items = categoryData.getItems();

        itemsScroll.clearChildren();
        for (val itemData : items) {
            val balanceData = donateMenuManager.getBalanceData();
            val element = new DonateElement(this, itemData);
            element.getItemPriceText().updateText(balanceData);
            itemsScroll.addChild(element);
        }

        double spacing = items.size() > 10 ? 14 : 17.5;
        itemsScroll.getLayout()
                .setSpacing(spacing);
    }

    public void openItem(DonateItemData itemData) {
        val balanceData = donateMenuManager.getBalanceData();
        val gift = itemData.getGift();
        if (!balanceData.getPurchasedItems().contains(itemData.getKey()) || !gift.isEmpty()) {
            SoundPlayer.play(Sound.RANDOM_CLICK, 0.6f);
            buyItemModal.preLoad(itemData, balanceData);
        }
    }

    public void openItem(String itemKey) {
        val categoryItems = donateSettings.getCategories().stream()
                .flatMap(category -> category.getItems().stream());
        val specialItems = donateSettings.getSpecial().stream();
        val itemData = Stream.concat(categoryItems, specialItems)
                .filter(item -> item.getKey().equals(itemKey))
                .findFirst()
                .orElseThrow(() -> new IllformedLocaleException("No item found for key " + itemKey));
        openItem(itemData);
    }

    public void buyItem(DonateItemData itemData, int amount, String currency) {
        val sendData = new ModTransfer()
                .writeString(itemData.getKey())
                .writeInt(amount)
                .writeString(currency);
        val channelManager = getMenuManager().getWada().getChannelManager();
        channelManager.send(WadaChannel.BUY_DONATE_MENU, sendData);
    }

    public DonateMenuPalette getPalette() {
        return donateSettings.getPalette();
    }

}
