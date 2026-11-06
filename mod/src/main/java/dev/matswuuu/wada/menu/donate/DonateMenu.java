package dev.matswuuu.wada.menu.donate;

import dev.matswuuu.wada.ChannelManager;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.MenuManager;
import dev.matswuuu.wada.menu.data.AbstractMenu;
import dev.matswuuu.wada.menu.donate.data.*;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.data.item.SpecialItemData;
import dev.matswuuu.wada.element.AppearAnimation;
import dev.matswuuu.wada.menu.donate.element.BalanceLayout;
import dev.matswuuu.wada.menu.donate.element.item.AbstractDonateElement;
import dev.matswuuu.wada.menu.donate.element.item.BannerElement;
import dev.matswuuu.wada.menu.donate.element.item.DonateElement;
import dev.matswuuu.wada.menu.donate.element.item.SpecialDonateElement;
import dev.matswuuu.wada.menu.donate.event.BalanceDataUpdateEvent;
import dev.matswuuu.wada.menu.donate.modal.BuyItemModal;
import dev.matswuuu.wada.menu.donate.modal.ConfirmPurchaseModal;
import dev.matswuuu.wada.menu.donate.modal.GiftItemModal;
import dev.matswuuu.wada.menu.donate.modal.PaymentModal;
import dev.matswuuu.wada.menu.donate.modal.PromoCodeModal;
import dev.matswuuu.wada.util.ImageUtil;
import dev.matswuuu.wada.visual.display.texture.TextureDisplay;
import dev.xdark.clientapi.network.NetworkPlayerInfo;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.BufferBuilder;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import dev.xdark.clientapi.render.Tessellator;
import dev.xdark.clientapi.resource.ResourceLocation;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.Texture;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.element.player.PlayerHead;
import gg.cristalix.enginex.element.scrollview.type.HorizontalScrollView;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.tick.PostRenderEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.event.tick.PreTickEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.effect.SimpleDrawer;
import gg.cristalix.enginex.sound.Sound;
import gg.cristalix.enginex.sound.SoundPlayer;
import gg.cristalix.enginex.transfer.ModTransfer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
public class DonateMenu extends AbstractMenu<VerticalLayout> {

    public static final String SUCCESS = "https://storage.c7x.dev/matswuuu/wada/sounds/success.ogg";

    private static final double MODAL_ALPHA = 0.62;
    private static final float VANILLA_BACKGROUND_SHADE = 64 / 255f;
    private static final double VANILLA_BACKGROUND_TILE_SIZE = 32;

    private static final double ITEM_COLLAPSE_SECONDS = 0.12;
    private static final double ITEMS_SCISSOR_PADDING = 14;

    private final DonateMenuManager donateMenuManager;
    private final BuyItemModal buyItemModal;
    private final PaymentModal paymentModal;
    private final PromoCodeModal promoCodeModal;
    private final GiftItemModal giftItemModal;
    private final ConfirmPurchaseModal confirmPurchaseModal;
    private final DonateSettings donateSettings;

    private final BalanceLayout balanceLayout = new BalanceLayout(this);

    private HorizontalScrollView<HorizontalLayout> categoryScroll;
    @Getter(AccessLevel.NONE)
    private VerticalScrollView<GridLayout> itemsScroll;
    @Getter(AccessLevel.NONE)
    private List<DonateCategoryData> effectiveCategories;
    @Getter(AccessLevel.NONE)
    private int categorySwitchId;
    @Getter(AccessLevel.NONE)
    private final List<AbstractElement<?>> fadeElements = new ArrayList<>();
    @Getter(AccessLevel.NONE)
    private final List<AbstractElement<?>> bannerElements = new ArrayList<>();
    @Getter(AccessLevel.NONE)
    private double backgroundProgress = 1;
    @Getter(AccessLevel.NONE)
    private boolean customBackground;
    @Getter(AccessLevel.NONE)
    private boolean customBackgroundVanilla;
    @Getter(AccessLevel.NONE)
    private volatile ResourceLocation customBackgroundTexture;

    @Setter
    private float modalBlur;
    @Setter
    private int selectedCategory;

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
        this.confirmPurchaseModal = new ConfirmPurchaseModal(this);

        setupBackground();
        setupHeader();
        setupBannerImage();
        setupItems();

        addModal(buyItemModal);
        addModal(paymentModal);
        addModal(promoCodeModal);
        addModal(giftItemModal);
        addModal(confirmPurchaseModal);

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

    private void setupBackground() {
        setModalAlpha(MODAL_ALPHA);

        float blur = donateSettings.getBackgroundBlur();
        if (blur > 0) setBlur(blur);

        TextureDisplay image = donateSettings.getBackgroundImage();
        customBackground = donateSettings.isCustomBackground();
        if (!customBackground) {
            setHasImageBackground(true);
            if (image != null) {
                setUseVanillaBackgroundFormat(false);
                ImageUtil.getResourceLocation(image).thenAccept(this::setBackgroundImageResource);
            } else {
                setUseVanillaBackgroundFormat(true);
            }
            return;
        }

        setHasImageBackground(false);
        setColor(new Color(0, 0, 0, MODAL_ALPHA));
        if (!donateSettings.isBackgroundImageEnabled()) return;

        if (image != null) {
            ImageUtil.getResourceLocation(image).thenAccept(resource -> customBackgroundTexture = resource);
        } else {
            customBackgroundVanilla = true;
            customBackgroundTexture = ResourceLocation.of(Texture.DEFAULT_BACKGROUND.getPath());
        }
    }

    @Override
    public void render(double x, double y, double z) {
        if (!customBackground) {
            super.render(x, y, z);
            return;
        }

        double screenAlpha = alpha;
        alpha = 0;
        super.render(x, y, z);
        alpha = screenAlpha;

        renderCustomBackground();
    }

    private void renderCustomBackground() {
        float backgroundAlpha = (float) (donateSettings.getBackgroundAlpha() * backgroundProgress * getAbsoluteAlpha());
        if (backgroundAlpha <= 0) return;

        V3 size = getSize();
        double x = -10;
        double y = -10;
        double width = size.getX() + 40;
        double height = size.getY() + 40;

        GlStateManager.disableAlpha();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 771);

        ResourceLocation texture = customBackgroundTexture;
        if (texture == null) {
            GlStateManager.color(0, 0, 0, backgroundAlpha);
            SimpleDrawer.drawRect(x, y, width, height);
        } else {
            GlStateManager.enableTexture2D();
            Enginex.getClientApi().renderEngine().bindTexture(texture);

            float shade = customBackgroundVanilla ? VANILLA_BACKGROUND_SHADE : 1f;
            double maxU = customBackgroundVanilla ? width / VANILLA_BACKGROUND_TILE_SIZE : 1;
            double maxV = customBackgroundVanilla ? height / VANILLA_BACKGROUND_TILE_SIZE : 1;
            GlStateManager.color(shade, shade, shade, backgroundAlpha);

            Tessellator tessellator = Enginex.getTessellator();
            BufferBuilder buffer = tessellator.getBufferBuilder();
            buffer.begin(7, DefaultVertexFormats.POSITION_TEX);
            buffer.pos(x, y + height, 0).tex(0, maxV).endVertex();
            buffer.pos(x + width, y + height, 0).tex(maxU, maxV).endVertex();
            buffer.pos(x + width, y, 0).tex(maxU, 0).endVertex();
            buffer.pos(x, y, 0).tex(0, 0).endVertex();
            tessellator.draw();
        }

        GlStateManager.color(1, 1, 1, 1);
        Palette.WHITE.apply();
    }

    private void selectCategory(int index) {
        List<AbstractElement<?>> children = categoryScroll.getChildren();
        ((AbstractButton<?>) children.get(selectedCategory)).setActive(true);
        ((AbstractButton<?>) children.get(index)).setActive(false);
        this.selectedCategory = index;
    }

    private void setupHeader() {
        Text titleText = new Text(donateSettings.getTitle())
                .setScale(1.32)
                .setOriginAndAlign(Relative.LEFT);

        Text playerNameText = new Text();
        VerticalLayout layout = new VerticalLayout()
                .setSpacing(8)
                .setOriginAndAlign(Relative.RIGHT)
                .addChild(playerNameText, balanceLayout);

        PlayerHead playerHead = new PlayerHead("")
                .setSize(new V3(38, 38));

        HorizontalLayout playerLayout = new HorizontalLayout()
                .setSpacing(8)
                .setOriginAndAlign(Relative.RIGHT)
                .addChild(layout, playerHead);

        Container header = new Container()
                .setSize(new V3(1_184, 38))
                .addChild(titleText, playerLayout);
        header.registerEvent(PreTickEvent.class, event -> {
            UUID playerId = Enginex.getPlayer().getUniqueID();
            NetworkPlayerInfo playerInfo = Enginex.getClientConnection().getPlayerInfo(playerId);
            if (playerInfo == null) return;
            if (playerInfo.getDisplayName() == null) return;

            playerNameText.setValue(playerInfo.getDisplayName().getFormattedText());
            playerHead.setGameProfile(playerInfo.getGameProfile());
        });

        fadeElements.add(header);
        rootAddChild(header);
    }

    private void setupBannerImage() {
        List<BannerData> banners = donateSettings.getBanners();
        if (banners.isEmpty()) return;

        List<SpecialItemData> special = donateSettings.getSpecial();
        VerticalLayout specialBannerLayout = new VerticalLayout()
                .setUseScaledSize(false)
                .setSpacing(14)
                .setEnabled(!special.isEmpty());
        List<SpecialDonateElement> specialElements = new ArrayList<>();
        for (SpecialItemData specialItemData : special) {
            SpecialDonateElement element = new SpecialDonateElement(this, specialItemData);
            specialBannerLayout.addChild(element);
            specialElements.add(element);
        }

        Duration specialChangePeriod = donateSettings.getSpecialChangePeriod();
        if (!specialChangePeriod.isNegative() && specialElements.size() > 2) {
            for (int i = 1; i < specialElements.size(); i++) {
                specialElements.get(i).setEnabled(false);
            }
            AtomicInteger currentIndex = new AtomicInteger(0);
            Enginex.getTimerManager().every(specialChangePeriod.getSeconds(), self -> {
                specialElements.get(currentIndex.get()).setEnabled(false);
                int next = (currentIndex.get() + 1) % specialElements.size();
                currentIndex.set(next);
                specialElements.get(next).setEnabled(true);
            });
        }

        BannerElement bannerElement = new BannerElement(this);
        bannerElements.add(bannerElement);
        bannerElements.addAll(specialElements);

        HorizontalLayout bannersLayout = new HorizontalLayout()
                .setUseScaledSize(false)
                .setSpacing(14)
                .addChild(bannerElement, specialBannerLayout);
        rootAddChild(bannersLayout);
    }

    private void setupItems() {
        List<DonateCategoryData> categories = donateSettings.getCategories();
        if (donateSettings.isAllItemsCategory()) {
            List<DonateItemData> allItems = categories.stream()
                    .flatMap(c -> c.getItems().stream())
                    .collect(Collectors.toList());
            effectiveCategories = new ArrayList<>();
            effectiveCategories.add(DonateCategoryData.builder()
                    .name("Все товары")
                    .items(allItems)
                    .build());
            effectiveCategories.addAll(categories);
        } else {
            effectiveCategories = categories;
        }
        DonateMenuPalette palette = getPalette();

        itemsScroll = new VerticalScrollView<>(GridLayout.class)
                .setSize(new V3(1_184 - 4, 242 * 2 + 18))  // 4 - bar size
                .setDisableBarOnInactive(true);
        itemsScroll.registerEvent(PreRenderEvent.class, event ->
                itemsScroll.setScissorPadding(ITEMS_SCISSOR_PADDING * itemsScroll.getAbsoluteScale().getX())
        );
        itemsScroll.getHandle()
                .setColor(palette.getMenuScrollHandleColor());
        itemsScroll.getBar()
                .setPos(new V3())
                .setColor(palette.getMenuScrollBarColor());
        itemsScroll.getLayout()
                .setUseScaledSize(false)
                .setColumns(5)
                .setSpacing(14);

        double categoryBlockX = donateSettings.isPromoCode() ? 820 : 1184;
        categoryScroll = new HorizontalScrollView<>(HorizontalLayout.class);
        categoryScroll.getBar().setEnabled(false);
        categoryScroll.getLayout()
                .setColor(palette.getCategoryScrollColor());

        for (int i = 0; i < effectiveCategories.size(); i++) {
            DonateCategoryData category = effectiveCategories.get(i);
            Button button = new Button(category.getName(), palette.getCategoryButtonColor());
            int index = i;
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

        boolean buttonEnabled = categoriesSizeX > categoryBlockX;
        Button previousButton = new Button("\uE40C")
                .setSize(new V3(38, 38))
                .setEnabled(buttonEnabled);
        previousButton.registerEvent(ButtonLeftActionEvent.class, event -> categoryScroll.scrollWithMouseWheel(120 * 3));
        Button nextButton = new Button("\uE40D")
                .setSize(new V3(38, 38))
                .setEnabled(buttonEnabled);
        nextButton.registerEvent(ButtonLeftActionEvent.class, event -> categoryScroll.scrollWithMouseWheel(-120 * 3));

        HorizontalLayout categoryLayout = new HorizontalLayout()
                .setSpacing(4)
                .addChild(previousButton, categoryScroll, nextButton);
        Mask categoryScrollMask = new Mask()
                .setOutlineColor(palette.getCategoryScrollOutlineColor())
                .setSize(new V3(categoryBlockX, 38))
                .addChild(categoryLayout);

        Container controlContainer = new Container()
                .setSize(new V3(1_184, 38))
                .addChild(categoryScrollMask);

        if (donateSettings.isPromoCode()) {
            Button promoCodeButton = new Button("Промокод")
                    .setSize(new V3(240, 38))
                    .setOriginAndAlign(Relative.TOP_RIGHT);
            promoCodeButton.registerEvent(ButtonLeftActionEvent.class, event -> promoCodeModal.open());
            controlContainer.addChild(promoCodeButton);
        }

        fadeElements.add(controlContainer);
        rootAddChild(controlContainer, itemsScroll);
    }

    @Override
    public void open() {
        super.open();
        BalanceData balanceData = donateMenuManager.getBalanceData();
        Enginex.getComponentManager().fireComponentEvent(new BalanceDataUpdateEvent(balanceData));

        for (AbstractElement<?> element : fadeElements) {
            element.setAlpha(0);
            playFadeIn(element);
        }
        AppearAnimation.playStaggered(bannerElements);
        AppearAnimation.playStaggered(itemsScroll.getChildren());

        if (customBackground && !donateSettings.isBackgroundImageEnabled()) {
            playBackgroundAppear();
        }
    }

    private void playBackgroundAppear() {
        float blur = donateSettings.getBackgroundBlur();
        backgroundProgress = 0;
        setBlur(0);
        Animation.play(this, "donate_background", AppearAnimation.SECONDS, Animation.DEFAULT_OUT_ANIMATION, (element, progress) -> {
            backgroundProgress = progress;
            setBlur((float) (blur * progress));
        });
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private void playFadeIn(AbstractElement<?> element) {
        AbstractElement raw = element;
        SimpleAnimation.playAlpha(raw, 1.0, Animation.DEFAULT_ANIMATION_SPEED, Animation.DEFAULT_OUT_ANIMATION);
    }

    public void openCategory(int index) {
        selectCategory(index);

        int switchId = ++categorySwitchId;

        List<AbstractElement<?>> currentItems = itemsScroll.getChildren();
        if (currentItems.isEmpty()) {
            fillCategory(index);
            return;
        }

        for (AbstractElement<?> child : new ArrayList<>(currentItems)) {
            if (child instanceof AbstractDonateElement)
                ((AbstractDonateElement) child).playDisappear(ITEM_COLLAPSE_SECONDS);
        }

        Enginex.getTimerManager().after(ITEM_COLLAPSE_SECONDS, task -> {
            if (switchId != categorySwitchId) return;

            fillCategory(index);
            AppearAnimation.playStaggered(itemsScroll.getChildren());
        });
    }

    private void fillCategory(int index) {
        List<DonateCategoryData> categories = effectiveCategories;
        DonateCategoryData categoryData = categories.get(index);
        List<DonateItemData> items = categoryData.getItems();

        itemsScroll.clearChildren();
        for (DonateItemData itemData : items) {
            BalanceData balanceData = donateMenuManager.getBalanceData();
            DonateElement element = new DonateElement(this, itemData);
            element.getItemPriceText().updateText(balanceData);
            itemsScroll.addChild(element);
        }

        double spacing = items.size() > 10 ? 14 : 17.5;
        itemsScroll.getLayout()
                .setSpacing(spacing);
    }

    public void openItem(DonateItemData itemData) {
        SoundPlayer.play(Sound.RANDOM_CLICK, 0.6f);
        buyItemModal.preLoad(itemData, donateMenuManager.getBalanceData());
    }

    public void openItem(String itemKey) {
        Stream<DonateItemData> categoryItems = donateSettings.getCategories().stream()
                .flatMap(category -> category.getItems().stream());
        Stream<SpecialItemData> specialItems = donateSettings.getSpecial().stream();
        DonateItemData itemData = Stream.concat(categoryItems, specialItems)
                .filter(item -> item.getKey().equals(itemKey))
                .findFirst()
                .orElseThrow(() -> new IllformedLocaleException("No item found for key " + itemKey));
        openItem(itemData);
    }

    public void buyItem(DonateItemData itemData, int amount, String currency) {
        ModTransfer sendData = new ModTransfer()
                .writeString(itemData.getKey())
                .writeInt(amount)
                .writeString(currency);
        ChannelManager channelManager = getMenuManager().getWada().getChannelManager();
        channelManager.send(WadaChannel.BUY_DONATE_MENU, sendData);
    }

    public DonateMenuPalette getPalette() {
        return donateSettings.getPalette();
    }

}
