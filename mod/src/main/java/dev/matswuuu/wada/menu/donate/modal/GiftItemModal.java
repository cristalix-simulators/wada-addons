package dev.matswuuu.wada.menu.donate.modal;

import dev.matswuuu.wada.menu.donate.DonateMenu;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.element.ItemPriceText;
import dev.matswuuu.wada.util.ImageUtil;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.animation.Animation;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.ButtonLeftActionEvent;
import ru.cristalix.enginex.util.ButtonColor;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

@Accessors(chain = true)
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GiftItemModal extends GuiModal {

    DonateMenu donateMenu;
    Text itemInfoText;
    Image itemImage;

    @NonFinal
    DonateItemData itemData;
    @NonFinal
    String currencyKey;
    @NonFinal
    int amount;

    public GiftItemModal(DonateMenu donateMenu) {
        this.donateMenu = donateMenu;

        val titleText = new Text("Оформление подарка");
        val titleContainer = new Container()
                .setSize(new V3(378, 16))
                .addChild(titleText);

        val line = new Rectangle()
                .setColor(Palette.GREY_DARK)
                .setSize(new V3(350, 2))
                .setPos(new V3(0, -2));

        val infoText = new Text("§7О подарке");
        itemImage = new Image()
                .setSize(new V3(68, 68));
        itemInfoText = new Text();
        val itemInfoLayout = new HorizontalLayout()
                .setSpacing(24)
                .addChild(itemImage, itemInfoText);
        val infoLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.BACKGROUND_COLOR.alpha(0.86))
                .addChild(infoText, line, itemInfoLayout);

        val receiverText = new Text("§7Получатель");
        val receiverInput = new Input()
                .setPlaceHolder("\uE0CD Поиск игрока")
                .setActiveTabId("donate-menu")
                .setSize(new V3(350, 38));
        val receiverLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.BACKGROUND_COLOR.alpha(0.86))
                .addChild(receiverText, line, receiverInput);

        val sendButton = new Button("Отправить")
                .setButtonColor(ButtonColor.GREEN)
                .setSize(new V3(182, 38));
        val cancelButton = new Button("Отмена")
                .setButtonColor(ButtonColor.RED)
                .setSize(new V3(182, 38));
        val buttonLayout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(sendButton, cancelButton);

        val root = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.BACKGROUND_COLOR.alpha(0.86))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(titleContainer, infoLayout, receiverLayout, buttonLayout);
        addChild(root);

        cancelButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            if (Animation.hasAnimation(root, "open_close")) return;
            close();

            val buyModal = donateMenu.getBuyItemModal();
            buyModal.setEnabled(true);
            Animation.play(buyModal.getRoot(), "open_close", 0.26, (element, progress) -> {
                element.setScale(donateMenu.getScaleGui() * (0.5 + 0.5 * progress)).setAlpha(progress);
            });
        });

        setOpenAnimation(0.26, (element, progress) ->
                root.setScale(donateMenu.getScaleGui() * (0.5 + 0.5 * progress))
        );
        setCloseAnimation(0.26, (element, progress) ->
                root.setScale(donateMenu.getScaleGui() * (1 - 0.5 * progress))
        );
    }

    @Override
    public void open() {
        super.open();

        ImageUtil.setTexture(itemImage, itemData.getImage());

        val donateSettings = donateMenu.getDonateSettings();
        val balanceData = donateMenu.getDonateMenuManager().getBalanceData();
        itemInfoText.setValue(
                itemData.getName(),
                "Количество: §a" + amount,
                ItemPriceText.format(itemData, donateSettings, balanceData, currencyKey, amount)
        );
    }

}
