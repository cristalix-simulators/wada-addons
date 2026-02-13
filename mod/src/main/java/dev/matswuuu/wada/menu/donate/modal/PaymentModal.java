package dev.matswuuu.wada.menu.donate.modal;

import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.donate.DonateMenu;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import gg.cristalix.enginex.color.palette.Palette;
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
        this.root = new Payment()
                .setColor(Palette.BACKGROUND_COLOR.alpha(0.86));
        root.getContentBackground()
                .setColor(Palette.BACKGROUND_COLOR.alpha(0.86));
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
