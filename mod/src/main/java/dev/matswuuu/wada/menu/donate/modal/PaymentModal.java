package dev.matswuuu.wada.menu.donate.modal;

import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.donate.DonateMenu;
import dev.matswuuu.wada.menu.donate.data.DonateMenuPalette;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import gg.cristalix.enginex.element.carved.Payment;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.event.input.MouseLeftClickEvent;
import gg.cristalix.enginex.transfer.ModTransfer;
import lombok.Setter;

@Setter
public class PaymentModal extends GuiModal {

    private final Payment root;

    private DonateItemData itemData;
    private int selectedAmount;
    private String selectedCurrency;

    public PaymentModal(DonateMenu donateMenu) {
        DonateMenuPalette palette = donateMenu.getPalette();
        this.root = new Payment()
                .setColor(palette.getModalBackgroundColor());
        root.getContentBackground()
                .setColor(palette.getModalBackgroundColor());
        root.getCloseIcon()
                .registerEvent(MouseLeftClickEvent.class, event -> close());
        root.getCloseButton()
                .registerEvent(MouseLeftClickEvent.class, event -> close());
        root.setSuccess(() -> {
            donateMenu.buyItem(itemData, selectedAmount, selectedCurrency);

            new ModTransfer()
                    .writeInt(root.getCost() - root.getPlayerBalance())
                    .send(WadaChannel.TOP_UP);
        });

        addChild(root);
        setCloseOnEsc(true);
        setOpenAnimation(0.26, (element, progress) ->
                root.setScale(donateMenu.getScaleModal() * (0.5 + 0.5 * progress)));
        setCloseAnimation(0.26, (element, progress) ->
                root.setScale(donateMenu.getScaleModal() * (1 - 0.5 * progress)));
    }

    public void setPrice(int price) {
        root.setCost(price);
    }

    public void setBalance(int balance) {
        root.setBalance(balance);
    }

}
