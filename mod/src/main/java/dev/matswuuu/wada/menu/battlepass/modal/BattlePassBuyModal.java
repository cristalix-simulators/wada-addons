package dev.matswuuu.wada.menu.battlepass.modal;

import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.battlepass.BattlePassMenu;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.transfer.ModTransfer;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BattlePassBuyModal extends UpdatingModal {

    Button acceptButton;

    public BattlePassBuyModal(BattlePassMenu menu) {
        super(menu, 0);
        infoText.setAutoSkip(378)
                .setOriginAndAlign(Relative.CENTER);

        acceptButton = new Button("Да")
                .setButtonColor(ButtonColor.GREEN)
                .setSize(new V3(160, 38));
        acceptButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            acceptButton.setActive(false);

            val channelManager = menu.getMenuManager().getWada().getChannelManager();
            channelManager.send(WadaChannel.BUY_BATTLE_PASS, new ModTransfer());
        });
        val cancelButton = new Button("Нет")
                .setButtonColor(ButtonColor.RED)
                .setSize(new V3(160, 38));
        cancelButton.registerEvent(ButtonLeftActionEvent.class, event -> close());
        val buttonLayout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(acceptButton, cancelButton);

        root.setInset(14)
                .setSpacing(14)
                .setColor(Palette.GRAY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(infoText, buttonLayout);
    }

    @Override
    public void open() {
        super.open();
        acceptButton.setActiveInstant(true);
    }

}
