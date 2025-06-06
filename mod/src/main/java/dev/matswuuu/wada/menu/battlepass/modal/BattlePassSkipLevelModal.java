package dev.matswuuu.wada.menu.battlepass.modal;

import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.battlepass.BattlePassMenu;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.transfer.ModTransfer;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BattlePassSkipLevelModal extends UpdatingModal {

    CarvedRectangle infoTextCarved;

    HorizontalLayout controlLayout;

    Button sendButton;
    Button cancelButton;

    @NonFinal
    int levels;

    public BattlePassSkipLevelModal(BattlePassMenu menu) {
        super(menu, 2);

        val titleText = new Text("Пропуск уровней");
        val titleContainer = new Container()
                .setSize(new V3(378, 16))
                .addChild(titleText);

        infoText.setPos(new V3(14, 14))
                .setAutoSkip(350);
        infoTextCarved = new CarvedRectangle()
                .setColor(Palette.GRAY_DARK_62)
                .addChild(infoText);

        controlLayout = new HorizontalLayout()
                .setSpacing(10)
                .addChild(addControlButton(-10), addControlButton(-1), addControlButton(1), addControlButton(10));

        val x = controlLayout.getSize().getX();
        titleContainer.setSizeX(x);
        infoTextCarved.setSizeX(x);

        val buttonX = (x - 10) / 2;
        sendButton = new Button("Купить")
                .setButtonColor(ButtonColor.GREEN)
                .setSize(new V3(buttonX, 38));
        cancelButton = new Button("Отмена")
                .setButtonColor(ButtonColor.RED)
                .setSize(new V3(buttonX, 38));
        val buttonLayout = new HorizontalLayout()
                .setSpacing(10)
                .addChild(sendButton, cancelButton);

        root.setInset(14)
                .setSpacing(14)
                .setColor(Palette.GRAY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(titleContainer, infoTextCarved, controlLayout, buttonLayout);

        registerEvents();
    }

    private void registerEvents() {
        sendButton.registerEvent(ButtonLeftActionEvent.class, event -> {
            if (levels == 0) return;

            sendButton.setActive(false);
            cancelButton.setActive(false);

            val channelManager = menu.getMenuManager().getWada().getChannelManager();
            val sendData = new ModTransfer()
                    .writeInt(levels);
            channelManager.send(WadaChannel.SKIP_LEVELS_BATTLE_PASS, sendData);
        });
        cancelButton.registerEvent(ButtonLeftActionEvent.class, event -> close());
    }

    private Button addControlButton(int levelsSkip) {
        val text = levelsSkip < 0 ? String.valueOf(levelsSkip) : "+" + levelsSkip;
        val button = new Button(text)
                .setButtonColor(ButtonColor.ORANGE)
                .setId(String.valueOf(levelsSkip));

        button.registerEvent(ButtonLeftActionEvent.class, event -> {
            val max = menu.getBattlePassSettings().getLevels().size() -
                    menu.getBattlePassMenuManager().getBattlePassData().getLevel();
            levels = Math.max(0, Math.min(levels + levelsSkip, max));

            updateControlButtons();
            requestInfoText();
        });

        return button;
    }

    private void updateControlButtons() {
        val max = menu.getBattlePassSettings().getLevels().size() -
                menu.getBattlePassMenuManager().getBattlePassData().getLevel();
        for (val e : controlLayout.getChildren()) {
            val b = ((Button) e);
            val skip = Integer.parseInt(b.getId());
            if (levels + skip < 0) b.setActive(false);
            else if (levels + skip > max) b.setActive(false);
            else b.setActive(true);
        }

        sendButton.setActive(levels > 0);
    }

    @Override
    protected ModTransfer getRequestData() {
        return super.getRequestData()
                .writeInt(levels);
    }

    public void setInfoText(String text) {
        infoText.setValue(text);
        infoTextCarved.setSizeY(infoText.getSize().getY() + 28);
    }

    @Override
    public void open() {
        levels = 0;
        super.open();
        updateControlButtons();
        sendButton.setActiveInstant(true);
        cancelButton.setActiveInstant(true);
    }

}
