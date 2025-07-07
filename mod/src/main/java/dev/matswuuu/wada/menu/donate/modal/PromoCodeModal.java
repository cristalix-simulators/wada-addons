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
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.transfer.ModTransfer;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.Palette;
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
        input = new Input()
                .setPlaceholder("Промокод")
                .setSize(new V3(294, 38));
        val proceedButton = new Button("Применить")
                .setId("apply-button")
                .setButtonColor(ButtonColor.GREEN)
                .setSize(new V3(140, 38));
        proceedButton.registerEvent(ButtonLeftActionEvent.class, event -> {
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

            proceedButton.setActive(false);
        });

        val cancelButton = new Button("Отмена")
                .setButtonColor(ButtonColor.RED)
                .setSize(new V3(140, 38));
        cancelButton.registerEvent(ButtonLeftActionEvent.class, event -> close());

        val buttonLayout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(proceedButton, cancelButton);

        val root = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.BACKGROUND_COLOR.alpha(0.86))
                .setOriginAndAlign(Relative.CENTER)
                .addChild(input, buttonLayout);
        addChild(root);

        setCloseOnEsc(true);
        setOpenAnimation(0.26, (element, progress) -> {
            root.setScale(donateMenu.getScaleGui() * (0.5 + 0.5 * progress));
            donateMenu.setModalBlur((float) (progress * 4));
        });
        setCloseAnimation(0.26, (element, progress) -> {
            root.setScale(donateMenu.getScaleGui() * (1 - 0.5 * progress));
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
