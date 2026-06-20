package dev.matswuuu.wada.menu.donate.modal;

import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.donate.DonateMenu;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.transfer.ModTransfer;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.input.Input;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PromoCodeModal extends GuiModal {

    @Getter
    Input input;

    @NonFinal
    boolean entered;

    public PromoCodeModal(DonateMenu donateMenu) {
        val palette = donateMenu.getPalette();
        input = new Input()
                .setPlaceholder("Промокод")
                .setSize(new V3(294, 38));
        val applyButton = new Button("Применить")
                .setId("apply-button")
                .setButtonColor(palette.getConfirmButtonColor())
                .setSize(new V3(140, 38));
        applyButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            if (entered) return;

            val text = input.getText();
            if (text.isEmpty()) {
                input.playFailAnimation();;
                return;
            }

            entered = true;

            val channelManager = donateMenu.getMenuManager().getWada().getChannelManager();
            val sendData = new ModTransfer()
                    .writeString(text);
            channelManager.send(WadaChannel.ENTER_PROMO_CODE, sendData);

            applyButton.setActive(false);
        });

        val cancelButton = new Button("Отмена")
                .setButtonColor(palette.getCancelButtonColor())
                .setSize(new V3(140, 38));
        cancelButton.registerEvent(ButtonLeftActionEvent.class, event -> close());

        val buttonLayout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(applyButton, cancelButton);

        val root = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(palette.getModalBackgroundColor())
                .setOriginAndAlign(Relative.CENTER)
                .addChild(input, buttonLayout);
        addChild(root);

        setCloseOnEsc(true);
        setOpenAnimation(0.26, (element, progress) -> {
            root.setScale(donateMenu.getScaleModal() * (0.5 + 0.5 * progress));
            donateMenu.setModalBlur((float) (progress * 4));
        });
        setCloseAnimation(0.26, (element, progress) -> {
            root.setScale(donateMenu.getScaleModal() * (1 - 0.5 * progress));
            donateMenu.setModalBlur((float) ((1 - progress) * 4));
        });
    }

    @Override
    public void open() {
        super.open();
        input.setText("");
        entered = false;
    }

}
