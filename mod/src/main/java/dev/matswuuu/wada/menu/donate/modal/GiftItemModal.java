package dev.matswuuu.wada.menu.donate.modal;

import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.element.CompoundDisplay;
import dev.matswuuu.wada.menu.donate.DonateMenu;
import dev.matswuuu.wada.menu.donate.data.DonateMenuPalette;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.element.ItemPriceText;
import dev.matswuuu.wada.util.ImageUtil;
import gg.cristalix.enginex.element.input.AbstractTextInput;
import gg.cristalix.enginex.transfer.ModTransfer;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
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
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GiftItemModal extends GuiModal {

    DonateMenu donateMenu;
    DonateMenuPalette palette;
    Text itemInfoText;
    HorizontalLayout itemInfoLayout;

    @NonFinal
    CompoundDisplay display;

    @NonFinal
    DonateItemData itemData;
    @NonFinal
    String currencyKey;
    @NonFinal
    int amount;

    public GiftItemModal(DonateMenu donateMenu) {
        this.donateMenu = donateMenu;
        this.palette = donateMenu.getPalette();

        val titleText = new Text("Оформление подарка");
        val titleContainer = new Container()
                .setSize(new V3(378, 16))
                .addChild(titleText);

        val line = new Rectangle()
                .setColor(palette.getModalDividerColor())
                .setSize(new V3(350, 2))
                .setPos(new V3(0, -2));

        val infoText = new Text("§7О подарке");

        itemInfoText = new Text();
        itemInfoLayout = new HorizontalLayout()
                .setSpacing(24);
        val infoLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(palette.getModalBackgroundColor())
                .addChild(infoText, line.clone(), itemInfoLayout);

        val receiverText = new Text("§7Получатель");
        val receiverInput = new Input()
                .setPlaceholder("\uE0CD Поиск игрока")
                .setTabCompletionId("donate-menu")
                .setFilter(AbstractTextInput.EXTENDED_FILTER)
                .setId("player-search-input")
                .setSize(new V3(350, 38))
                .setMaxLength(16);
        val receiverLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(palette.getModalBackgroundColor())
                .addChild(receiverText, line.clone(), receiverInput);

        val sendButton = new Button("Отправить")
                .setId("gift-topUp-button")
                .setButtonColor(palette.getConfirmButtonColor())
                .setSize(new V3(182, 38));
        val cancelButton = new Button("Отмена")
                .setButtonColor(palette.getCancelButtonColor())
                .setSize(new V3(182, 38));
        val buttonLayout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(sendButton, cancelButton);

        val root = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(palette.getModalBackgroundColor())
                .setOriginAndAlign(Relative.CENTER)
                .addChild(titleContainer, infoLayout, receiverLayout, buttonLayout);
        addChild(root);

        cancelButton.registerEvent(ButtonLeftActionEvent.class, event -> animateClosing());

        sendButton.registerEvent(ButtonLeftActionEvent.class, e -> {
            animateClosing();

            val sendData = new ModTransfer()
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
        val buyModal = donateMenu.getBuyItemModal();
        val root = buyModal.getRoot();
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

        val donateSettings = donateMenu.getDonateSettings();
        val balanceData = donateMenu.getDonateMenuManager().getBalanceData();
        itemInfoText.setValue(
                itemData.getName(),
                "Количество: §a" + amount,
                ItemPriceText.format(itemData, donateSettings, balanceData, currencyKey, amount)
        );
    }

}
