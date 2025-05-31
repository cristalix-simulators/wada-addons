package dev.matswuuu.wada.menu.battlepass.modal;

import dev.matswuuu.wada.WadaChannel;
import dev.matswuuu.wada.menu.battlepass.BattlePassMenu;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.input.Input;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiModal;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.transfer.ModTransfer;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BattlePassBuyModal extends GuiModal {

    Button acceptButton;

    public BattlePassBuyModal(BattlePassMenu menu) {
        val text = new Text("Вы уверены, что хотите купить Боевой пропуск?")
                .setAutoSkip(378)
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

        val root = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setColor(Palette.GRAY_DARK_62)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(text, buttonLayout);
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
        acceptButton.setActiveInstant(true);
    }

}
