package dev.matswuuu.wada.menu.donate.modal;

import dev.matswuuu.wada.ChannelManager;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.element.CompoundDisplay;
import dev.matswuuu.wada.element.Header;
import dev.matswuuu.wada.menu.donate.DonateMenu;
import dev.matswuuu.wada.menu.donate.data.*;
import dev.matswuuu.wada.menu.donate.data.amount.DropDownItemAmount;
import dev.matswuuu.wada.menu.donate.data.amount.InputItemAmount;
import dev.matswuuu.wada.menu.donate.data.amount.ItemAmount;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.element.AmountInput;
import dev.matswuuu.wada.menu.donate.element.BalanceLayout;
import dev.matswuuu.wada.menu.donate.element.ItemPriceText;
import dev.matswuuu.wada.menu.donate.element.TagLayout;
import dev.matswuuu.wada.menu.donate.event.BalanceDataUpdateEvent;
import dev.matswuuu.wada.util.ImageUtil;
import dev.matswuuu.wada.util.WadaUtil;
import dev.matswuuu.wada.visual.display.Display;
import dev.matswuuu.wada.visual.display.item.ItemDisplay;
import dev.xdark.clientapi.item.ItemStack;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.AbstractLayout;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.element.scrollview.type.VerticalScrollView;
import gg.cristalix.enginex.element.selector.DropDownList;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.element.DropDownListSelectEvent;
import gg.cristalix.enginex.event.element.InputTextUpdateEvent;
import gg.cristalix.enginex.event.element.LayoutRescaleEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import gg.cristalix.enginex.transfer.ModTransfer;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BuyItemModal extends GuiModal {

    private final DonateMenu donateMenu;
    private final DonateMenuPalette palette;
    @Getter
    private final VerticalLayout root;
    private final Text loadingText;

    private CarvedRectangle leftBlock;
    private VerticalLayout rightBlock;
    private Text totalBoughtText;
    private Text itemPriceText;
    private Container itemNameTextContainer;
    private Container imageContainer;
    private Text descriptionText;
    private VerticalScrollView<?> descriptionScroll;

    private DonateItemData itemData;
    private int selectedAmount;
    private String selectedCurrency;

    public BuyItemModal(DonateMenu donateMenu) {
        this.donateMenu = donateMenu;
        this.palette = donateMenu.getPalette();
        root = new VerticalLayout()
                .setSpacing(14)
                .setOriginAndAlign(Relative.CENTER);
        addChild(root);

        loadingText = new Text("Загрузка товара", "")
                .setScale(1.36)
                .setOriginAndAlign(Relative.CENTER);
        addChild(loadingText);

        setCloseOnEsc(true);
        setOpenAnimation(0.26, (element, progress) -> {
            donateMenu.setModalBlur((float) (progress * 4));
        });
        setCloseAnimation(0.26, (element, progress) -> {
            root.setScale(donateMenu.getScaleModal() * (1 - 0.5 * progress));
            donateMenu.setModalBlur((float) ((1 - progress) * 4));
        });

        registerEvents();
    }

    private void registerEvents() {
        registerEvent(BalanceDataUpdateEvent.class, event -> {
            if (itemData == null) return;

            BalanceData balanceData = event.getBalanceData();
            if (balanceData.getPurchasedItems().contains(itemData.getKey())) {
                itemData = null;
                close();
            } else {
                setSelectedAmount(selectedAmount);
            }
        });
    }

    private int getPrice() {
        Map<String, Integer> priceMap = itemData.getPrice().getPrice(selectedAmount);
        Integer originalPrice = priceMap.get(selectedCurrency);
        double discount = itemData.getDiscount();
        return (int) (originalPrice * (1 - discount));
    }

    private void setSelectedAmount(int selectedAmount) {
        this.selectedAmount = selectedAmount;
        DonateSettings donateSettings = donateMenu.getDonateSettings();
        BalanceData balanceData = donateMenu.getDonateMenuManager().getBalanceData();

        List<String> texts = new ArrayList<>();
        texts.add(itemData.getName());
        for (String currencyKey : itemData.getPrice().getCurrencies()) {
            String priceText = ItemPriceText.format(itemData, donateSettings, balanceData, currencyKey, selectedAmount);
            texts.add(priceText);
        }

        itemPriceText.setValue(texts);
        itemNameTextContainer.setSize(new V3(234, itemPriceText.getSize().getY()));

        updateButtons();
        updateSize();
    }

    private void setMetadata(Map<DonateItemMetadataKey, String> metadata) {
        String totalBought = metadata.get(DonateItemMetadataKey.TOTAL_BOUGHT);
        String maxLimit = metadata.get(DonateItemMetadataKey.MAX_LIMIT);

        if (totalBought != null && maxLimit != null) {
            totalBoughtText.setValue(String.format("Куплено §a%s§r из §a%s§r", totalBought, maxLimit));
        } else if (totalBought != null) {
            totalBoughtText.setValue(String.format("Куплено §a%s§r", totalBought));
        }
    }

    private Container getHeader(BalanceData balanceData) {
        Text titleText = new Text("Приобретение товара");
        BalanceLayout currencyLayout = new BalanceLayout(donateMenu);
        currencyLayout.setOriginAndAlign(Relative.TOP_RIGHT);
        currencyLayout.update(balanceData);
        return new Container()
                .setSizeY(16)
                .addChild(titleText, currencyLayout);
    }

    private AbstractElement<?> getAmountElement() {
        ItemAmount amount = itemData.getAmount();
        if (amount.isSingle()) return null;

        if (amount instanceof DropDownItemAmount) {
            List<Integer> amounts = ((DropDownItemAmount) amount).getAmounts();
            if (amounts.size() == 1) return new Container();

            List<String> names = amounts.stream().map(WadaUtil::format).collect(Collectors.toList());
            DropDownList dropDownList = new DropDownList(names)
                    .setColor(palette.getDropdownColor())
                    .setSize(new V3(234, 38));
            dropDownList.registerEvent(DropDownListSelectEvent.class, event -> {
                int index = event.getIndex();
                setSelectedAmount(amounts.get(index));
            });
            return dropDownList;
        } else if (amount instanceof InputItemAmount) {
            InputItemAmount input = (InputItemAmount) amount;
            AmountInput element = new AmountInput(palette, input.getMin(), input.getMax());
            element.registerEvent(InputTextUpdateEvent.class, event ->
                    setSelectedAmount(element.getAmount())
            );
            return element;
        }

        throw new IllegalArgumentException("Unknown amount class: " + amount.getClass());
    }

    private CarvedRectangle getLeftBlock() {
        TagLayout tagLayout = new TagLayout(itemData.getTags(), 234, palette);

        CompoundDisplay display = new CompoundDisplay()
                .setSize(new V3(128, 128))
                .setOriginAndAlign(Relative.CENTER)
                .apply(itemData.getDisplay());

        imageContainer = new Container()
                .setSize(new V3(234, 128))
                .addChild(display);

        totalBoughtText = new Text()
                .setAutoSkip(234)
                .setOriginAndAlign(Relative.TOP_LEFT);
        itemPriceText = new Text()
                .setAutoSkip(234)
                .setOriginAndAlign(Relative.TOP_LEFT);
        VerticalLayout totalBoughtTextContainer = new VerticalLayout()
                .addChild(totalBoughtText);
        itemNameTextContainer = new Container()
                .addChild(itemPriceText);

        VerticalLayout textLayout = new VerticalLayout()
                .setSpacing(14)
                .addChild(totalBoughtTextContainer, itemNameTextContainer);

        VerticalLayout leftBlock = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setOriginAndAlign(Relative.TOP)
                .addChild(tagLayout, imageContainer, textLayout);
        AbstractElement<?> amountElement = getAmountElement();
        if (amountElement != null) {
            leftBlock.addChild(amountElement);
        }

        CarvedRectangle backgroundCarved = new CarvedRectangle()
                .setColor(palette.getModalBackgroundColor())
                .setOutlineGradientColor(itemData.getRarityColor())
                .setOutlineGradientHeight(0.4)
                .addChild(leftBlock);
        leftBlock.registerEvent(LayoutRescaleEvent.class, event -> backgroundCarved.setSize(leftBlock.getSize()));

        return backgroundCarved;
    }

    private VerticalLayout getDescriptionLayout() {
        descriptionText = new Text(itemData.getDescription())
                .setAutoSkip(514);
        descriptionScroll = new VerticalScrollView<>()
                .setDisableBarOnInactive(true)
                .setSize(new V3(510, descriptionText.getSize().getY()))
                .addChild(descriptionText);
        descriptionScroll.getHandle()
                .setColor(palette.getModalScrollHandleColor());
        descriptionScroll.getBar()
                .setColor(palette.getModalScrollBarColor());

        return new VerticalLayout()
                .setInset(14)
                .setSpacing(8)
                .setColor(palette.getModalBackgroundColor())
                .addChild(descriptionScroll);
    }

    private void updateButtons() {
        BalanceData balanceData = donateMenu.getDonateMenuManager().getBalanceData();
        AbstractLayout<?> buttonsLayout = getElementById("buttons-layout", AbstractLayout.class);
        AbstractButton<?> buyButton = getElementById("buy-topUp-button", AbstractButton.class);
        AbstractButton<?> giftButton = getElementById("gift-button", AbstractButton.class);
        int price = getPrice();

        boolean purchased = balanceData.getPurchasedItems().contains(itemData.getKey());
        boolean canGift = itemData.getGift().contains(selectedCurrency);
        giftButton.setEnabled(canGift);
        Currency currency = donateMenu.getDonateSettings().getCurrency(selectedCurrency);

        if (purchased) {
            giftButton.setActiveInstant(false);
            buyButton.setButtonColor(palette.getPurchasedButtonColor())
                    .setText("Уже куплено")
                    .setActiveInstant(false);
        } else if (balanceData.getBalance(selectedCurrency) >= price) {
            giftButton.setActiveInstant(true);
            buyButton.setButtonColor(palette.getBuyButtonColor())
                    .setText("\uE111 Купить")
                    .setActiveInstant(true);
        } else if (currency.isCanTopUp()) {
            giftButton.setActiveInstant(false);
            buyButton.setButtonColor(palette.getTopUpButtonColor())
                    .setText("Пополнить")
                    .setActiveInstant(true);
        } else {
            giftButton.setActiveInstant(false);
            buyButton.setButtonColor(palette.getUnavailableButtonColor())
                    .setText("\uE312 Нет средств")
                    .setActiveInstant(false);
        }

        List<AbstractElement<?>> buttons = buttonsLayout.getChildren().stream()
                .filter(child -> child instanceof AbstractButton<?>)
                .filter(AbstractElement::isEnabled)
                .collect(Collectors.toList());

        Collection<String> currenciesKey = itemData.getPrice().getCurrencies();
        boolean single = currenciesKey.size() == 1 && buttons.size() == 1;
        double maxX;
        if (single) {
            maxX = rightBlock.getSize().getX();
        } else if (currenciesKey.size() == 1) {
            maxX = 514;
        } else {
            maxX = 424;
        }

        buttonsLayout.setInset(single ? 0 : 14);

        int buttonsAmount = buttons.size();
        V3 buttonSize = new V3((maxX - (buttonsAmount - 1) * 14) / buttonsAmount, 38);
        for (AbstractElement<?> button : buttons) {
            button.setSize(buttonSize);
        }
    }

    private HorizontalLayout getButtonLayout() {
        HorizontalLayout layout = new HorizontalLayout()
                .setId("buttons-layout")
                .setSpacing(10)
                .setColor(palette.getModalBackgroundColor());

        Collection<String> currenciesKey = itemData.getPrice().getCurrencies();
        DonateSettings donateSettings = donateMenu.getDonateMenuManager().getDonateSettings();
        List<Currency> currencies = currenciesKey.stream()
                .map(donateSettings::getCurrency)
                .collect(Collectors.toList());
        selectedCurrency = currencies.get(0).getKey();

        if (currenciesKey.size() > 1) {
            List<String> emojis = currencies.stream()
                    .map(Currency::getEmoji)
                    .collect(Collectors.toList());
            DropDownList currencyDropDown = new DropDownList(emojis)
                    .setSize(new V3(76, 38))
                    .setColor(palette.getDropdownColor())
                    .setTooltip(donateMenu.getDonateSettings().getCurrency(selectedCurrency).getTooltip());

            currencyDropDown.registerEvent(DropDownListSelectEvent.class, event -> {
                int index = event.getIndex();
                selectedCurrency = currencies.get(index).getKey();
                updateButtons();

                String tooltip = donateMenu.getDonateSettings().getCurrency(selectedCurrency).getTooltip();
                currencyDropDown.setTooltip(tooltip);
            });

            layout.addChild(currencyDropDown);
        }

        Button buyButton = new Button()
                .setId("buy-topUp-button");
        buyButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            BalanceData balanceData = donateMenu.getDonateMenuManager().getBalanceData();
            Currency currency = donateMenu.getDonateSettings().getCurrency(selectedCurrency);
            int price = getPrice();

            if (balanceData.getBalance(selectedCurrency) >= price) {
                if (Animation.hasAnimation(root, "open_close")) return;
                Animation.play(root, "open_close", 0.26, (element, progress) ->
                        element.setScale(donateMenu.getScaleGui() * (1 - 0.5 * progress)).setAlpha(1 - progress)
                ).onComplete(e -> setEnabled(false));

                donateMenu.getConfirmPurchaseModal()
                        .setItemData(itemData)
                        .setCurrencyKey(selectedCurrency)
                        .setAmount(selectedAmount)
                        .setPrice(price)
                        .open();
            } else if (currency.isCanTopUp()) {
                PaymentModal paymentModal = donateMenu.getPaymentModal();
                paymentModal.setPrice(price);
                paymentModal.setBalance(balanceData.getBalance(Currency.DONATE.getKey()));
                paymentModal.setItemData(itemData);
                paymentModal.setSelectedAmount(selectedAmount);
                paymentModal.setSelectedCurrency(selectedCurrency);
                paymentModal.open();
            }
        });
        Button giftButton = new Button("\uE3EB Подарить")
                .setId("gift-button")
                .setButtonColor(palette.getGiftButtonColor());
        giftButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            if (Animation.hasAnimation(root, "open_close")) return;
            Animation.play(root, "open_close", 0.26, (element, progress) ->
                    element.setScale(donateMenu.getScaleGui() * (1 - 0.5 * progress)).setAlpha(1 - progress)
            ).onComplete(e -> setEnabled(false));

            donateMenu.getGiftItemModal()
                    .setItemData(itemData)
                    .setCurrencyKey(selectedCurrency)
                    .setAmount(selectedAmount)
                    .open();
        });

        return layout.addChild(buyButton, giftButton);
    }

    public void confirmPurchase(DonateItemData itemData, int amount, String currencyKey) {
        if (this.itemData != itemData) return;

        donateMenu.buyItem(itemData, amount, currencyKey);
        getElementById("buy-topUp-button", AbstractButton.class).setActiveInstant(false);
    }

    private VerticalLayout getRightBlock() {
        VerticalLayout descriptionLayout = getDescriptionLayout();
        return new VerticalLayout()
                .setSpacing(8)
                .addChild(descriptionLayout, getButtonLayout());
    }

    private void updateSize() {
        imageContainer.setSizeY(128);
        descriptionScroll.setSizeY(descriptionText.getSize().getY());

        V3 size = rightBlock.getChildCount() == 2 ? new V3(840, 330) : new V3(840, 440);
        double imageY = size.getY() - (leftBlock.getSize().getY() - imageContainer.getSize().getY());
        imageContainer.setSizeY(imageY);

        double descriptionY = size.getY() - (rightBlock.getSize().getY() - descriptionScroll.getSize().getY());
        descriptionScroll.setSizeY(descriptionY);
    }

    public void preLoad(DonateItemData itemData, BalanceData balanceData) {
        this.itemData = itemData;

        leftBlock = getLeftBlock();
        rightBlock = getRightBlock();
        HorizontalLayout layout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(leftBlock, rightBlock);

        BalanceLayout currencyLayout = new BalanceLayout(donateMenu);
        currencyLayout.setPos(new V3(-14, 0));
        currencyLayout.setOriginAndAlign(Relative.RIGHT);
        currencyLayout.update(balanceData);

        Header header = new Header("Приобретение товара", this);
        header.getBackgroundCarved()
                .setColor(palette.getModalBackgroundColor())
                .addChild(currencyLayout);

        root.clearChildren()
                .addChild(header, layout)
                .setEnabled(false);
        loadingText.setEnabled(true);

        layout.registerEvent(LayoutRescaleEvent.class, event -> {
            header.setSizeX(layout.getSize().getX());
        });

        Map<String, Map<DonateItemMetadataKey, String>> allMetadata = balanceData.getItemsMetadataMap();
        Map<DonateItemMetadataKey, String> itemMetadata = allMetadata.get(itemData.getKey());
        if (itemMetadata != null) setMetadata(itemMetadata);
        setSelectedAmount(itemData.getAmount().getMin());
        updateSize();
        updateButtons();
        open();

        ChannelManager channelManager = donateMenu.getMenuManager().getWada().getChannelManager();
        ModTransfer sendData = new ModTransfer()
                .writeString(itemData.getKey());
        channelManager.send(WadaChannel.REQUEST_ITEM_DONATE_MENU, sendData);
    }

    public void setContent(List<ContentItem> content) {
        root.setEnabled(true);
        loadingText.setEnabled(false);

        Animation.play(root, "open_close", 0.26, (e, progress) ->
                e.setScale(donateMenu.getScaleModal() * progress));

        Text descriptionText = new Text("§7Содержание");
        Rectangle line = new Rectangle()
                .setColor(palette.getModalDividerColor())
                .setSize(new V3(514, 2))
                .setPos(new V3(0, -2));
        VerticalScrollView<GridLayout> itemsScroll = new VerticalScrollView<>(GridLayout.class)
                .setDisableBarOnInactive(true);
        itemsScroll.getHandle()
                .setColor(palette.getModalScrollHandleColor());
        itemsScroll.getBar()
                .setColor(palette.getModalScrollBarColor());
        itemsScroll.getLayout()
                .setColumns(6)
                .setRows(-1)
                .setSpacing(14);

        for (ContentItem item : content) {
            VerticalLayout layout = new VerticalLayout()
                    .setInset(12)
                    .setOutlineGradientColor(item.getRarityColor())
                    .setOutlineGradientHeight(0.3)
                    .setColor(palette.getContentItemBackgroundColor())
                    .setSize(new V3(72, 72));
            itemsScroll.addChild(layout);

            Display display = item.getDisplay();
            CompoundDisplay compoundDisplay = new CompoundDisplay()
                    .setSize(new V3(48, 48))
                    .apply(display);

            if (!(display instanceof ItemDisplay)) {
                TooltipData tooltip = TooltipData.builder()
                        .cornerColor(item.getRarityColor())
                        .title(item.getTitle())
                        .linesArray(item.getDescription())
                        .build();

                int amount = item.getAmount();
                Text amountText = new Text(String.valueOf(amount))
                        .setShadow(true)
                        .setScale(1.24)
                        .setOriginAndAlign(Relative.BOTTOM_RIGHT)
                        .setEnabled(amount > 1);

                compoundDisplay.setTooltip(tooltip);
                compoundDisplay.addChild(amountText);
            }
            layout.addChild(compoundDisplay);
        }

        itemsScroll.setSize(new V3(500, content.size() < 6 ? 72 : 72 * 2 + 14));

        VerticalLayout contentLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(8)
                .setColor(palette.getModalBackgroundColor())
                .addChild(descriptionText, line, itemsScroll)
                .setEnabled(!content.isEmpty());
        rightBlock.addChild(1, contentLayout);
        updateSize();
        updateButtons();
    }

}
