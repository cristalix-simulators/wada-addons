package dev.matswuuu.wada.menu.battlepass.modal;

import dev.matswuuu.wada.ChannelManager;
import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.battlepass.BattlePassMenu;
import dev.matswuuu.wada.menu.donate.DonateMenu;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.element.ItemPriceText;
import dev.matswuuu.wada.util.ImageUtil;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.input.Input;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.transfer.ModTransfer;
import lombok.Setter;
import lombok.experimental.Accessors;

public class BattlePassGiftModal extends UpdatingModal {

    private final CarvedRectangle infoTextCarved;

    private final Input receiverInput;
    private final Button sendButton;
    private final Button cancelButton;

    public BattlePassGiftModal(BattlePassMenu menu) {
        super(menu, 1);

        Text titleText = new Text("Подарить Боевой пропуск");
        Container titleContainer = new Container()
                .setSize(new V3(378, 16))
                .addChild(titleText);

        infoText.setPos(new V3(14, 14))
                .setAutoSkip(350);
        infoTextCarved = new CarvedRectangle()
                .setColor(Palette.GRAY_DARK_62)
                .setSize(new V3(378, 0))
                .addChild(infoText);

        receiverInput = new Input()
                .setPlaceholder("\uE0CD Поиск игрока")
                .setTabCompletionId("battle-pass-menu")
                .setSize(new V3(378, 38));

        sendButton = new Button("Подарить")
                .setButtonColor(ButtonColor.GREEN)
                .setSize(new V3(182, 38));
        cancelButton = new Button("Отмена")
                .setButtonColor(ButtonColor.RED)
                .setSize(new V3(182, 38));
        sendButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            String nick = receiverInput.getText();
            if (nick.isEmpty()) {
                receiverInput.playFailAnimation();
                return;
            }

            sendButton.setActive(false);
            cancelButton.setActive(false);
            close();

            ChannelManager channelManager = menu.getMenuManager().getWada().getChannelManager();
            ModTransfer sendData = new ModTransfer()
                    .writeString(nick);
            channelManager.send(WadaChannel.GIFT_BATTLE_PASS, sendData);
        });
        cancelButton.registerEvent(ButtonLeftActionEvent.class, event -> close());
        HorizontalLayout buttonLayout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(sendButton, cancelButton);

        root.setInset(14)
                .setSpacing(14)
                .setColor(Palette.GRAY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(titleContainer, infoTextCarved, receiverInput, buttonLayout);
    }

    @Override
    public void setInfoText(String text) {
        super.setInfoText(text);
        infoTextCarved.setSizeY(infoText.getSize().getY() + 28);
    }

    @Override
    public void open() {
        super.open();
        receiverInput.setText("");
        sendButton.setActiveInstant(true);
        cancelButton.setActiveInstant(true);
    }

}
