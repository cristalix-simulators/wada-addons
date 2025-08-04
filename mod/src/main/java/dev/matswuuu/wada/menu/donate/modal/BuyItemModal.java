package dev.matswuuu.wada.menu.donate.modal;

import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.element.CompoundDisplay;
import dev.matswuuu.wada.menu.donate.DonateMenu;
import dev.matswuuu.wada.menu.donate.data.BalanceData;
import dev.matswuuu.wada.menu.donate.data.ContentItem;
import dev.matswuuu.wada.menu.donate.data.Currency;
import dev.matswuuu.wada.menu.donate.data.DonateItemMetadataKey;
import dev.matswuuu.wada.menu.donate.data.amount.DropDownItemAmount;
import dev.matswuuu.wada.menu.donate.data.amount.InputItemAmount;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.element.AmountInput;
import dev.matswuuu.wada.menu.donate.element.BalanceLayout;
import dev.matswuuu.wada.menu.donate.element.ItemPriceText;
import dev.matswuuu.wada.menu.donate.element.TagLayout;
import dev.matswuuu.wada.menu.donate.event.BalanceDataUpdateEvent;
import dev.matswuuu.wada.util.ImageUtil;
import dev.matswuuu.wada.util.WadaUtil;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.element.button.AbstractButton;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.item.ItemRender;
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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class BuyItemModal extends GuiModal {

    final DonateMenu donateMenu;
    @Getter
    final VerticalLayout root;
    final Text loadingText;

    VerticalLayout leftBlock;
    VerticalLayout rightBlock;
    Text totalBoughtText;
    Text itemPriceText;
    Container itemNameTextContainer;
    Container imageContainer;
    Text descriptionText;
    VerticalScrollView<?> descriptionScroll;

    DonateItemData itemData;
    int selectedAmount;
    String selectedCurrency;

    public BuyItemModal(DonateMenu donateMenu) {
        this.donateMenu = donateMenu;
        root = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setOriginAndAlign(Relative.CENTER)
                .setColor(Palette.BACKGROUND_COLOR.alpha(0.86));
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

            val balanceData = event.getBalanceData();
            if (balanceData.getPurchasedItems().contains(itemData.getKey())) {
                itemData = null;
                close();
            } else {
                setSelectedAmount(selectedAmount);
            }
        });
    }

    private int getPrice() {
        val priceMap = itemData.getPrice().getPrice(selectedAmount);
        val originalPrice = priceMap.get(selectedCurrency);
        val discount = itemData.getDiscount();
        return (int) (originalPrice * (1 - discount));
    }

    private void setSelectedAmount(int selectedAmount) {
        this.selectedAmount = selectedAmount;
        val donateSettings = donateMenu.getDonateSettings();
        val balanceData = donateMenu.getDonateMenuManager().getBalanceData();

        val texts = new ArrayList<String>();
        texts.add(itemData.getName());
        for (val currencyKey : itemData.getPrice().getCurrencies()) {
            val priceText = ItemPriceText.format(itemData, donateSettings, balanceData, currencyKey, selectedAmount);
            texts.add(priceText);
        }

        itemPriceText.setValue(texts);
        itemNameTextContainer.setSize(new V3(234, itemPriceText.getSize().getY()));

        updateButtons();
        updateSize();
    }

    private void setMetadata(Map<DonateItemMetadataKey, String> metadata) {
        val totalBought = metadata.get(DonateItemMetadataKey.TOTAL_BOUGHT);
        val maxLimit = metadata.get(DonateItemMetadataKey.MAX_LIMIT);

        if (totalBought != null && maxLimit != null) {
            totalBoughtText.setValue(String.format("Куплено §a%s§r из §a%s§r", totalBought, maxLimit));
        } else if (totalBought != null) {
            totalBoughtText.setValue(String.format("Куплено §a%s§r", totalBought));
        }
    }

    private Container getHeader(BalanceData balanceData) {
        val titleText = new Text("Приобретение товара");
        val currencyLayout = new BalanceLayout(donateMenu);
        currencyLayout.setOriginAndAlign(Relative.TOP_RIGHT);
        currencyLayout.update(balanceData);
        return new Container()
                .setSizeY(16)
                .addChild(titleText, currencyLayout);
    }

    private AbstractElement<?> getAmountElement() {
        val amount = itemData.getAmount();
        if (amount.isSingle()) return null;

        if (amount instanceof DropDownItemAmount) {
            val amounts = ((DropDownItemAmount) amount).getAmounts();
            if (amounts.size() == 1) return new Container();

            val names = amounts.stream().map(WadaUtil::format).collect(Collectors.toList());
            val dropDownList = new DropDownList(names)
                    .setColor(Palette.GREY_DARK)
                    .setSize(new V3(234, 38));
            dropDownList.registerEvent(DropDownListSelectEvent.class, event -> {
                val index = event.getIndex();
                setSelectedAmount(amounts.get(index));
            });
            return dropDownList;
        } else if (amount instanceof InputItemAmount) {
            val input = (InputItemAmount) amount;
            val element = new AmountInput(input.getMin(), input.getMax());
            element.registerEvent(InputTextUpdateEvent.class, event ->
                    setSelectedAmount(element.getAmount())
            );
            return element;
        }

        throw new IllegalArgumentException("Unknown amount class: " + amount.getClass());
    }

    private VerticalLayout getLeftBlock() {
        val tagLayout = new TagLayout(itemData.getTags(), 234);

        val display = itemData.getImage() == null ?
                new CompoundDisplay(itemData.getItemStack()) : new CompoundDisplay(itemData.getImage());
        display.getElement()
                .setSize(new V3(128, 128))
                .setOriginAndAlign(Relative.CENTER);

        imageContainer = new Container()
                .setSize(new V3(128, 128))
                .addChild(display.getElement());

        totalBoughtText = new Text()
                .setAutoSkip(234)
                .setOriginAndAlign(Relative.TOP_LEFT);
        itemPriceText = new Text()
                .setAutoSkip(234)
                .setOriginAndAlign(Relative.TOP_LEFT);
        val totalBoughtTextContainer = new VerticalLayout()
                .addChild(totalBoughtText);
        itemNameTextContainer = new Container()
                .addChild(itemPriceText);

        val textLayout = new VerticalLayout()
                .setSpacing(14)
                .addChild(totalBoughtTextContainer, itemNameTextContainer);

        val leftBlock = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.BACKGROUND_COLOR.alpha(0.86))
                .setOutlineGradientColor(itemData.getRarityColor())
                .setOutlineGradientHeight(0.4)
                .setOriginAndAlign(Relative.TOP)
                .addChild(tagLayout, imageContainer, textLayout);
        val amountElement = getAmountElement();
        if (amountElement != null) {
            leftBlock.addChild(amountElement);
        }

        return leftBlock;
    }

    private VerticalLayout getDescriptionLayout() {
        val titleText = new Text("§7Описание");
        val line = new Rectangle()
                .setColor(Palette.GREY_DARK)
                .setSize(new V3(514, 2))
                .setPos(new V3(0, -2));
        descriptionText = new Text(itemData.getDescription())
                .setAutoSkip(514);
        descriptionScroll = new VerticalScrollView<>()
                .setDisableBarOnInactive(true)
                .setSize(new V3(510, descriptionText.getSize().getY()))
                .addChild(descriptionText);
        descriptionScroll.getHandle()
                .setColor(Palette.GREY_62);
        descriptionScroll.getBar()
                .setColor(Palette.GREY_DARK_62);

        return new VerticalLayout()
                .setInset(14)
                .setSpacing(8)
                .setColor(Palette.BACKGROUND_COLOR.alpha(0.86))
                .addChild(titleText, line, descriptionScroll);
    }

    private void updateButtons() {
        val balanceData = donateMenu.getDonateMenuManager().getBalanceData();
        val buttonsLayout = getElementById("buttons-layout");
        val buyButton = getElementById("buy-topUp-button", AbstractButton.class);
        val giftButton = getElementById("gift-button", AbstractButton.class);
        val price = getPrice();

        val purchased = balanceData.getPurchasedItems().contains(itemData.getKey());
        val canGift = itemData.getGift().contains(selectedCurrency);
        giftButton.setEnabled(canGift);
        val currency = donateMenu.getDonateSettings().getCurrency(selectedCurrency);

        if (balanceData.getBalance(selectedCurrency) >= price) {
            giftButton.setActiveInstant(true);
            buyButton.setButtonColor(ButtonColor.BLUE)
                    .setText("\uE111 Купить")
                    .setActiveInstant(!purchased);
        } else if (currency.isCanTopUp()) {
            giftButton.setActiveInstant(false);
            buyButton.setButtonColor(ButtonColor.PURPLE)
                    .setText("\uE0E9 Пополнить")
                    .setActiveInstant(true);
        } else {
            giftButton.setActiveInstant(false);
            buyButton.setButtonColor(ButtonColor.RED)
                    .setText("\uE312 Нет средств")
                    .setActiveInstant(false);
        }

        val currenciesKey = itemData.getPrice().getCurrencies();
        val maxX = currenciesKey.size() == 1 ? 514D : 424D;

        val buttons = buttonsLayout.getChildren().stream()
                .filter(child -> child instanceof AbstractButton<?>)
                .filter(AbstractElement::isEnabled)
                .collect(Collectors.toList());
        val buttonsAmount = buttons.size();
        val buttonSize = new V3((maxX - (buttonsAmount - 1) * 14) / buttonsAmount, 38);
        for (val button : buttons) {
            button.setSize(buttonSize);
        }
    }

    private HorizontalLayout getButtonLayout() {
        val layout = new HorizontalLayout()
                .setId("buttons-layout")
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.BACKGROUND_COLOR.alpha(0.86));

        val currenciesKey = itemData.getPrice().getCurrencies();
        val donateSettings = donateMenu.getDonateMenuManager().getDonateSettings();
        val currencies = currenciesKey.stream()
                .map(donateSettings::getCurrency)
                .collect(Collectors.toList());
        selectedCurrency = currencies.get(0).getKey();

        if (currenciesKey.size() > 1) {
            val emojis = currencies.stream()
                    .map(Currency::getEmoji)
                    .collect(Collectors.toList());
            val currencyDropDown = new DropDownList(emojis)
                    .setSize(new V3(76, 38))
                    .setColor(Palette.GREY_DARK)
                    .setTooltip(donateMenu.getDonateSettings().getCurrency(selectedCurrency).getTooltip());

            currencyDropDown.registerEvent(DropDownListSelectEvent.class, event -> {
                val index = event.getIndex();
                selectedCurrency = currencies.get(index).getKey();
                updateButtons();

                val tooltip = donateMenu.getDonateSettings().getCurrency(selectedCurrency).getTooltip();
                currencyDropDown.setTooltip(tooltip);
            });

            layout.addChild(currencyDropDown);
        }

        val buyButton = new Button()
                .setId("buy-topUp-button");
        buyButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            val color = buyButton.getButtonColor();
            if (color.equals(ButtonColor.BLUE)) {
                val sendData = new ModTransfer()
                        .writeString(itemData.getKey())
                        .writeInt(selectedAmount)
                        .writeString(selectedCurrency);
                val channelManager = donateMenu.getMenuManager().getWada().getChannelManager();
                channelManager.send(WadaChannel.BUY_DONATE_MENU, sendData);

                buyButton.setActive(false);
            } else if (color.equals(ButtonColor.PURPLE)) {
                Enginex.getClientApi().cristalixApi().openPayment(getPrice());
            }
        });
        val giftButton = new Button("\uE3EB Подарить")
                .setId("gift-button")
                .setButtonColor(ButtonColor.GREEN);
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

    private VerticalLayout getRightBlock() {
        val descriptionLayout = getDescriptionLayout();
        return new VerticalLayout()
                .setSpacing(8)
                .addChild(descriptionLayout, getButtonLayout());
    }

    private void updateSize() {
        imageContainer.setSizeY(128);
        descriptionScroll.setSizeY(descriptionText.getSize().getY());

        var size = rightBlock.getChildCount() == 2 ? new V3(840, 330) : new V3(840, 440);
        val imageY = size.getY() - (leftBlock.getSize().getY() - imageContainer.getSize().getY());
        imageContainer.setSizeY(imageY);

        val descriptionY = size.getY() - (rightBlock.getSize().getY() - descriptionScroll.getSize().getY());
        descriptionScroll.setSizeY(descriptionY);

//        val leftSize = leftBlock.getSize();
//        val rightSize = rightBlock.getSize();
//
//        if (leftSize.getY() > rightSize.getY()) {
//            val descriptionY = leftSize.getY() -
//                    (rightSize.getY() - descriptionContainer.getSize().getY());
//            descriptionContainer.setSizeY(descriptionY);
//        } else {
//            val imageY = rightSize.getY() - (leftSize.getY() - 128);
//            imageContainer.setSizeY(imageY);
//        }
    }

    public void preLoad(DonateItemData itemData, BalanceData balanceData) {
        this.itemData = itemData;

        leftBlock = getLeftBlock();
        rightBlock = getRightBlock();
        val layout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(leftBlock, rightBlock);

        val header = getHeader(balanceData);
        root.clearChildren()
                .addChild(header, layout)
                .setEnabled(false);
        loadingText.setEnabled(true);

        layout.registerEvent(LayoutRescaleEvent.class, event -> {
            header.setSizeX(layout.getSize().getX());
        });

        val allMetadata = balanceData.getItemsMetadataMap();
        val itemMetadata = allMetadata.get(itemData.getKey());
        if (itemMetadata != null) setMetadata(itemMetadata);
        setSelectedAmount(itemData.getAmount().getMin());
        updateSize();
        updateButtons();
        open();

        val channelManager = donateMenu.getMenuManager().getWada().getChannelManager();
        val sendData = new ModTransfer()
                .writeString(itemData.getKey());
        channelManager.send(WadaChannel.REQUEST_ITEM_DONATE_MENU, sendData);
    }

    public void setContent(List<ContentItem> content) {
        root.setEnabled(true);
        loadingText.setEnabled(false);

        Animation.play(root, "open_close", 0.26, (e, progress) ->
                e.setScale(donateMenu.getScaleModal() * progress));

        val descriptionText = new Text("§7Содержание");
        val line = new Rectangle()
                .setColor(Palette.GREY_DARK)
                .setSize(new V3(514, 2))
                .setPos(new V3(0, -2));
        val itemsScroll = new VerticalScrollView<>(GridLayout.class)
                .setDisableBarOnInactive(true);
        itemsScroll.getHandle()
                .setColor(Palette.GREY_62);
        itemsScroll.getBar()
                .setColor(Palette.GREY_DARK_62);
        itemsScroll.getLayout()
                .setColumns(6)
                .setRows(-1)
                .setSpacing(14);

        for (val item : content) {
            val layout = new VerticalLayout()
                    .setInset(12)
                    .setOutlineGradientColor(item.getRarityColor())
                    .setOutlineGradientHeight(0.3)
                    .setColor(Palette.BACKGROUND_COLOR.alpha(0.86))
                    .setSize(new V3(72, 72));
            itemsScroll.addChild(layout);

            val itemStack = item.getItemStack();
            if (itemStack != null) {
                val itemRender = new ItemRender(itemStack, true, true)
                        .setSize(new V3(48, 48));
                layout.addChild(itemRender);
            } else {
                val tooltip = TooltipData.builder()
                        .cornerColor(item.getRarityColor())
                        .title(item.getTitle())
                        .linesArray(item.getDescription())
                        .build();

                val amount = item.getAmount();
                val amountText = new Text(String.valueOf(amount))
                        .setShadow(true)
                        .setScale(1.24)
                        .setOriginAndAlign(Relative.BOTTOM_RIGHT)
                        .setEnabled(amount > 1);
                val image = new Image()
                        .setSize(new V3(48, 48))
                        .setTooltip(tooltip)
                        .addChild(amountText);
                ImageUtil.setTexture(image, item.getImage());
                layout.addChild(image);
            }
        }

        itemsScroll.setSize(new V3(500, content.size() < 6 ? 72 : 72 * 2 + 14));

        val contentLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(8)
                .setColor(Palette.BACKGROUND_COLOR.alpha(0.86))
                .addChild(descriptionText, line, itemsScroll)
                .setEnabled(!content.isEmpty());
        rightBlock.addChild(1, contentLayout);
        updateSize();
    }

}
