package dev.matswuuu.wada.menu.battlepass.modal;

import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.battlepass.BattlePassMenu;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.input.AbstractTextInput;
import gg.cristalix.enginex.element.input.Input;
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
public class BattlePassSkipLevelModal extends GuiModal {

    Button sendButton;

    public BattlePassSkipLevelModal(BattlePassMenu menu) {
        val titleText = new Text("Пропуск уровней");
        val titleContainer = new Container()
                .setSize(new V3(378, 16))
                .addChild(titleText);

        val receiverInput = new Input()
                .setFilter(AbstractTextInput.NUMBERS_FILTER)
                .setPlaceholder("Количество уровней")
                .setSize(new V3(378, 38));

        sendButton = new Button("Купить")
                .setButtonColor(ButtonColor.GREEN)
                .setSize(new V3(182, 38));
        sendButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            try {
                val levels = Integer.parseInt(receiverInput.getText());
                if (levels <= 0) return;

                val max = menu.getBattlePassSettings().getLevels().size() -
                        menu.getBattlePassMenuManager().getBattlePassData().getLevel();
                if (levels > max) {
                    receiverInput.playFailAnimation();
                    return;
                }

                sendButton.setActive(false);

                val channelManager = menu.getMenuManager().getWada().getChannelManager();
                val sendData = new ModTransfer()
                        .writeInt(levels);
                channelManager.send(WadaChannel.SKIP_LEVELS_BATTLE_PASS, sendData);
            } catch (NumberFormatException ignored) {
                receiverInput.playFailAnimation();
            }
        });
        val cancelButton = new Button("Отмена")
                .setButtonColor(ButtonColor.RED)
                .setSize(new V3(182, 38));
        cancelButton.registerEvent(ButtonLeftActionEvent.class, event -> close());
        val buttonLayout = new HorizontalLayout()
                .setSpacing(14)
                .addChild(sendButton, cancelButton);

        val root = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GRAY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(titleContainer, receiverInput, buttonLayout);
        addChild(root);

        setCloseOnEsc(true);
        setOpenAnimation(0.26, (element, progress) -> {
            root.setScale(menu.getScaleGui() * (0.5 + 0.5 * progress));
            menu.setModalBlur((float) (progress * 4));
        });
        setCloseAnimation(0.26, (element, progress) -> {
            root.setScale(menu.getScaleGui() * (1 - 0.5 * progress));
            menu.setModalBlur((float) ((1 - progress) * 4));
        });
    }

    @Override
    public void open() {
        super.open();
        sendButton.setActiveInstant(true);
    }

}
