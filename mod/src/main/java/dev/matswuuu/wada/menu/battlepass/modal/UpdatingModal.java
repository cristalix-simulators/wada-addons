package dev.matswuuu.wada.menu.battlepass.modal;

import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.battlepass.BattlePassMenu;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.transfer.ModTransfer;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.function.Consumer;

@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class UpdatingModal extends GuiModal {

    BattlePassMenu menu;
    int id;

    VerticalLayout root;
    Text infoText;

    public UpdatingModal(BattlePassMenu menu, int id) {
        this.menu = menu;
        this.id = id;

        root = new VerticalLayout();
        infoText = new Text();

        addChild(root);

        setCloseOnEsc(true);
        setOpenAnimation(0.26, (element, progress) -> {
            root.setScale(menu.getScaleModal() * (0.5 + 0.5 * progress));
            menu.setModalBlur((float) (progress * 4));
        });
        setCloseAnimation(0.26, (element, progress) -> {
            root.setScale(menu.getScaleModal() * (1 - 0.5 * progress));
            menu.setModalBlur((float) ((1 - progress) * 4));
        });
    }

    protected ModTransfer getRequestData() {
        return new ModTransfer()
                .writeInt(id);
    }

    @Override
    public void open() {
        super.open();
        setInfoText("\uF03A");
        requestInfoText();
    }

    public void setInfoText(String text) {
        infoText.setValue(text);
    }

    public void requestInfoText() {
        val channelManager = menu.getMenuManager().getWada().getChannelManager();
        channelManager.send(WadaChannel.BATTLE_PASS_INFO_REQUEST, getRequestData());
    }

}
