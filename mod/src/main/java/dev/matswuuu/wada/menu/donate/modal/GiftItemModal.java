package dev.matswuuu.wada.menu.donate.modal;

import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.element.CompoundDisplay;
import dev.matswuuu.wada.menu.donate.DonateMenu;
import dev.matswuuu.wada.menu.donate.data.BalanceData;
import dev.matswuuu.wada.menu.donate.data.DonateMenuPalette;
import dev.matswuuu.wada.menu.donate.data.DonateSettings;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.element.ItemPriceText;
import dev.matswuuu.wada.util.ImageUtil;
import gg.cristalix.enginex.element.input.AbstractTextInput;
import gg.cristalix.enginex.transfer.ModTransfer;
import lombok.Setter;
import lombok.experimental.Accessors;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.input.Input;

@Accessors(chain = true)
@Setter
public class GiftItemModal extends GuiModal {

    private final DonateMenu donateMenu;
    private final DonateMenuPalette palette;
    private final Text itemInfoText;
    private final HorizontalLayout itemInfoLayout;

    private CompoundDisplay display;

    private DonateItemData itemData;
    private String currencyKey;
    private int amount;

    public GiftItemModal(DonateMenu donateMenu) {
        this.donateMenu = donateMenu;
        this.palette = donateMenu.getPalette();

        Text titleText = new Text("Оформление подарка");
        Container titleContainer = new Container()
                .setSize(new V3(378, 16))
                .addChild(titleText);

        Rectangle line = new Rectangle()
                .setColor(palette.getModalDividerColor())
                .setSize(new V3(350, 2))
                .setPos(new V3(0, -2));

        Text infoText = new Text("§7О подарке");

        itemInfoText = new Text();
        itemInfoLayout = new HorizontalLayout()
                .setSpacing(24);
        VerticalLayout infoLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(palette.getModalBackgroundColor())
                .addChild(infoText, line.clone(), itemInfoLayout);

        Text receiverText = new Text("§7Получатель");
        Input receiverInput = new Input()
                .setPlaceholder("\uE0CD Поиск игрока")
                .setTabCompletionId("donate-menu")
                .setFilter(AbstractTextInput.EXTENDED_FILTER)
                .setId("player-search-input")
                .setSize(new V3(350, 38))
                .setMaxLength(16);
        VerticalLayout receiverLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(palette.getModalBackgroundColor())
                .addChild(receiverText, line.clone(), receiverInput);

        Button sendButton = new Button("Отправить")
                .setId("gift-topUp-button")
                .setButtonColor(palette.getConfirmButtonColor())
                .setSize(new V3(182, 38));
        Button cancelButton = new Button("Отмена")
                .setButtonColor(palette.getCancelButtonColor())
                .setSize(new V3(182, 38));
        HorizontalLayout buttonLayout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(sendButton, cancelButton);

        VerticalLayout root = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(palette.getModalBackgroundColor())
                .setOriginAndAlign(Relative.CENTER)
                .addChild(titleContainer, infoLayout, receiverLayout, buttonLayout);
        addChild(root);

        cancelButton.registerEvent(ButtonLeftActionEvent.class, event -> animateClosing());

        sendButton.registerEvent(ButtonLeftActionEvent.class, e -> {
            animateClosing();

            ModTransfer sendData = new ModTransfer()
                    .writeString(itemData.getKey())
                    .writeInt(amount)
                    .writeString(currencyKey)
                    .writeString(receiverInput.getText());
            donateMenu.getMenuManager().getWada().getChannelManager()
                    .send(WadaChannel.GIFT_DONATE_MENU, sendData);

            receiverInput.setText("");
        });

        setOpenAnimation(0.26, (element, progress) ->
                root.setScale(donateMenu.getScaleModal() * (0.5 + 0.5 * progress)));
        setCloseAnimation(0.26, (element, progress) ->
                root.setScale(donateMenu.getScaleModal() * (1 - 0.5 * progress)));
    }

    private void animateClosing() {
        BuyItemModal buyModal = donateMenu.getBuyItemModal();
        VerticalLayout root = buyModal.getRoot();
        if (Animation.hasAnimation(root, "open_close")) return;

        close();
        buyModal.setEnabled(true);
        Animation.play(root, "open_close", 0.26, (element, progress) -> {
            element.setScale(donateMenu.getScaleModal() * (0.5 + 0.5 * progress)).setAlpha(progress);
        });
    }

    @Override
    public void open() {
        super.open();

        display = itemData.getImage() == null ?
                new CompoundDisplay(itemData.getItemStack()) : new CompoundDisplay(itemData.getImage());
        display.getElement()
                .setSize(new V3(68, 68));
        itemInfoLayout.clearChildren()
                        .addChild(display.getElement(), itemInfoText);

        DonateSettings donateSettings = donateMenu.getDonateSettings();
        BalanceData balanceData = donateMenu.getDonateMenuManager().getBalanceData();
        itemInfoText.setValue(
                itemData.getName(),
                "Количество: §a" + amount,
                ItemPriceText.format(itemData, donateSettings, balanceData, currencyKey, amount)
        );
    }

}
