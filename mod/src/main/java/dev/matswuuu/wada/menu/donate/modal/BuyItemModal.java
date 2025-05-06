package dev.matswuuu.wada.menu.donate.modal;

import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.donate.BalanceData;
import dev.matswuuu.wada.menu.donate.DonateItemData;
import dev.matswuuu.wada.menu.donate.DonateMenu;
import dev.matswuuu.wada.menu.donate.ItemAmount;
import dev.matswuuu.wada.menu.donate.element.CurrencyLayout;
import dev.matswuuu.wada.menu.donate.element.TagLayout;
import dev.matswuuu.wada.util.ElementUtil;
import dev.matswuuu.wada.util.ImageUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.ButtonLeftActionEvent;
import ru.cristalix.enginex.event.element.DropDownListSelectEvent;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.Arrays;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BuyItemModal extends GuiModal {

    DonateMenu donateMenu;
    VerticalLayout root;

    @NonFinal
    int selectedAmount;

    public BuyItemModal(DonateMenu donateMenu) {
        this.donateMenu = donateMenu;
        root = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setOriginAndAlign(Relative.CENTER)
                .setColor(Palette.BACKGROUND_COLOR);
        addChild(root);

        setCloseOnEsc(true);
        setOpenAnimation(0.26, (element, progress) ->
                root.setScale(donateMenu.getScaleGui() * (0.5 + 0.5 * progress))
                        .setAlpha(progress)
        );
        setCloseAnimation(0.26, (element, progress) ->
                root.setScale(donateMenu.getScaleGui() * (1 - 0.5 * progress))
                        .setAlpha(1 - progress)
        );
    }

    private int getTotalPrice(DonateItemData itemData, BalanceData balanceData) {
    }

    private Container getHeader(BalanceData balanceData) {
        val text = new Text("Приобретение товара");

        val currencyLayout = new CurrencyLayout();
        currencyLayout.setOriginAndAlign(Relative.TOP_RIGHT);
        currencyLayout.update(balanceData);

        return new Container()
                .setSize(new V3(812, 16))
                .addChild(text, currencyLayout);
    }

    private AbstractElement<?> getAmountElement(DonateItemData itemData) {
        val amount = itemData.getAmount();
        val amountType = amount.getClass();

        if (amountType == ItemAmount.DropDown.class) {
            val amounts = ((ItemAmount.DropDown) amount).getAmounts();
            if (amounts.size() == 1) return new Container();

            val names = amounts.stream().map(String::valueOf).collect(Collectors.toList());
            val dropDownList = new DropDownList(names);
            dropDownList.registerEvent(DropDownListSelectEvent.class, event -> {
                val index = event.getIndex();
                selectedAmount = amounts.get(index);
            });
            return dropDownList;
        } else if (amountType == ItemAmount.Input.class) {

            return new Input();
        }

        throw new IllegalArgumentException("Unknown amount class: " + amountType);
    }

    private CarvedRectangle getLeftBlock(DonateItemData itemData) {
        val tagLayout = new TagLayout(itemData.getTags())
                .setPos(new V3(14, 14));

        val imagePosY = tagLayout.getPos().getY() + tagLayout.getSize().getY() + 14;
        val itemImage = new Image()
                .setSize(new V3(128, 128))
                .setPos(new V3(0, imagePosY))
                .setOriginAndAlign(Relative.TOP);
        ImageUtil.setTexture(itemImage, itemData.getImage());

        val textPosY = imagePosY + itemImage.getSize().getY() + 24;
        val text = new Text(itemData.getName(), "\uE0FB " + itemData.getPrice())
                .setPos(new V3(14, textPosY))
                .setOriginAndAlign(Relative.TOP_LEFT);
        val amountElement = getAmountElement(itemData);
        amountElement.setSize(new V3(234, 38))
                .setPos(new V3(14, textPosY + text.getSize().getY() + 14));

        val itemBlock = new CarvedRectangle()
                .setColor(Palette.BACKGROUND_COLOR)
                .setOutlineGradientColor(Palette.RED)
                .setOutlineGradientHeight(0.4)
                .addChild(tagLayout, itemImage, text, amountElement); // todo: apply color
        val size = ElementUtil.calculateSize(itemBlock, new V3(14, 14), 14);
        itemBlock.setSize(size);
        return itemBlock;
    }

    private VerticalLayout getRightBlock(DonateItemData itemData) {
        val topUpButton = new Button("\uE0E9 Пополнить")
                .setButtonColor(ButtonColor.BLUE);
        topUpButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            val playerName = Enginex.getPlayer().getName();
            Enginex.getClientApi().cristalixApi().openPayment(playerName, );
        });
        val buyButton = new Button("\uE111 Купить")
                .setButtonColor(ButtonColor.PURPLE);
        buyButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            val sendData = new ModTransfer()
                    .writeString(itemData.getKey())
                    .writeInt(selectedAmount);
            val channelManager = donateMenu.getMenuManager().getWada().getChannelManager();
            channelManager.send(WadaChannel.BUY_DONATE_MENU, sendData);
        });
        val giftButton = new Button("\uE3EB Подарить")
                .setButtonColor(ButtonColor.BLUE);

        val buttons = Arrays.asList(topUpButton, buyButton);
        if (itemData.isGift()) buttons.add(giftButton);

        val buttonsAmount = buttons.size();
        val buttonSize = new V3((514D - (buttonsAmount - 1) * 14) / buttonsAmount, 38);
        for (val button : buttons) {
            button.setSize(buttonSize);
        }
        val buttonLayout = new HorizontalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.BACKGROUND_COLOR)
                .addChild(buttons.toArray(new AbstractElement[0]));

        return new VerticalLayout()
                .setSpacing(14)
                .addChild(buttonLayout);
    }

    public void open(DonateItemData itemData, BalanceData balanceData) {
        val layout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(getLeftBlock(itemData), getRightBlock(itemData));
        root.clearChildren();
        root.addChild(getHeader(balanceData), layout);
        super.open();
    }

}
