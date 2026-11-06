package dev.matswuuu.wada.menu.donate.modal;

import dev.matswuuu.wada.element.CompoundDisplay;
import dev.matswuuu.wada.menu.donate.DonateMenu;
import dev.matswuuu.wada.menu.donate.data.BalanceData;
import dev.matswuuu.wada.menu.donate.data.Currency;
import dev.matswuuu.wada.menu.donate.data.DonateMenuPalette;
import dev.matswuuu.wada.menu.donate.data.DonateSettings;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.element.ItemPriceText;
import dev.matswuuu.wada.util.WadaUtil;
import dev.xdark.clientapi.render.font.Font;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Rectangle;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.Setter;
import lombok.experimental.Accessors;

@Accessors(chain = true)
@Setter
public class ConfirmPurchaseModal extends GuiModal {

    private final DonateMenu donateMenu;
    private final Rectangle line;
    private final Text infoText;
    private final Text itemNameText;
    private final Text itemInfoText;
    private final HorizontalLayout itemInfoLayout;
    private final Button confirmButton;
    private final Button cancelButton;
    private final VerticalLayout root;

    private DonateItemData itemData;
    private String currencyKey;
    private int amount;
    private int price;

    public ConfirmPurchaseModal(DonateMenu donateMenu) {
        this.donateMenu = donateMenu;
        DonateMenuPalette palette = donateMenu.getPalette();

        this.infoText = new Text("§7Вы действительно хотите купить этот товар?");
        this.line = new Rectangle()
                .setColor(palette.getModalDividerColor())
                .setSize(new V3(350, 2))
                .setPos(new V3(0, -2));

        this.itemNameText = new Text()
                .setScale(1.24)
                .setFont(Font.MINECRAFT_FIVE);
        this.itemInfoText = new Text();
        itemInfoLayout = new HorizontalLayout()
                .setSpacing(28);

        VerticalLayout infoLayout = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(palette.getModalBackgroundColor())
                .addChild(infoText, line, itemInfoLayout);

        this.confirmButton = new Button("Купить")
                .setButtonColor(palette.getConfirmButtonColor());
        this.cancelButton = new Button("Отмена")
                .setButtonColor(palette.getCancelButtonColor());
        HorizontalLayout buttonLayout = new HorizontalLayout()
                .setSpacing(10)
                .addChild(confirmButton, cancelButton);

        this.root = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(palette.getModalBackgroundColor())
                .setOriginAndAlign(Relative.CENTER)
                .addChild(infoLayout, buttonLayout);
        addChild(root);

        cancelButton.registerEvent(ButtonLeftActionEvent.class, event -> animateClosing());
        confirmButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            if (!animateClosing()) return;
            donateMenu.getBuyItemModal().confirmPurchase(itemData, amount, currencyKey);
        });

        setOpenAnimation(0.26, (element, progress) ->
                root.setScale(donateMenu.getScaleModal() * (0.5 + 0.5 * progress)));
        setCloseAnimation(0.26, (element, progress) ->
                root.setScale(donateMenu.getScaleModal() * (1 - 0.5 * progress)));
    }

    private boolean animateClosing() {
        BuyItemModal buyModal = donateMenu.getBuyItemModal();
        VerticalLayout root = buyModal.getRoot();
        if (Animation.hasAnimation(root, "open_close")) return false;

        close();
        buyModal.setEnabled(true);
        Animation.play(root, "open_close", 0.26, (element, progress) ->
                element.setScale(donateMenu.getScaleModal() * (0.5 + 0.5 * progress)).setAlpha(progress)
        );
        return true;
    }

    @Override
    public void open() {
        super.open();

        VerticalLayout textLayout = new VerticalLayout()
                .setSpacing(10)
                .addChild(itemNameText, itemInfoText);
        CompoundDisplay display = new CompoundDisplay()
                .apply(itemData.getDisplay())
                .setSize(new V3(96, 96));
        itemInfoLayout.clearChildren()
                .addChild(display, textLayout);

        DonateSettings donateSettings = donateMenu.getDonateSettings();
        BalanceData balanceData = donateMenu.getDonateMenuManager().getBalanceData();
        Currency currency = donateSettings.getCurrency(currencyKey);
        int balanceBefore = balanceData.getBalance(currencyKey);
        int balanceAfter = balanceBefore - price;

        itemNameText.setValue(itemData.getName());
        itemInfoText.setValue(
                String.format("Количество §a%s", WadaUtil.format(amount)),
                "Цена " + ItemPriceText.format(itemData, donateSettings, balanceData, currencyKey, amount),
                String.format("Баланс после покупки %s §a%s §r\uE430 §a%s",
                        currency.getEmoji(), WadaUtil.format(balanceBefore), WadaUtil.format(balanceAfter))
        );

        line.setSizeX(0);
        infoText.setClientAutoSkip(-1);
        confirmButton.setSize(new V3());
        cancelButton.setSize(new V3());

        double contentWidth = root.getSizeX() - root.getInset().getX() * 2;
        line.setSizeX(contentWidth);
        infoText.setClientAutoSkip(contentWidth / 2);

        V3 buttonSize = new V3((contentWidth - 10) / 2, 38);
        confirmButton.setSize(buttonSize);
        cancelButton.setSize(buttonSize);
    }

}
