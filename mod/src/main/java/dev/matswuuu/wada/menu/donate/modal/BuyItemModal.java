package dev.matswuuu.wada.menu.donate.modal;

import dev.matswuuu.wada.menu.donate.BalanceData;
import dev.matswuuu.wada.menu.donate.DonateItemData;
import dev.matswuuu.wada.menu.donate.DonateMenu;
import dev.matswuuu.wada.menu.donate.ItemAmount;
import dev.matswuuu.wada.menu.donate.element.CurrencyLayout;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import ru.cristalix.enginex.element.*;
import ru.cristalix.enginex.event.element.DropDownListSelectEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BuyItemModal extends GuiModal {

    CurrencyLayout currencyLayout = new CurrencyLayout();

    @NonFinal
    DonateItemData itemData;

    @NonFinal
    int selectedAmount;

    public BuyItemModal(DonateMenu donateMenu) {
        val text = new Text("Приобретение товара");
        currencyLayout.setOriginAndAlign(Relative.TOP_RIGHT);
        val header = new Container()
                .setSize(new V3(812, 16))
                .addChild(text, currencyLayout);

        val root = new VerticalLayout()
                .setInset(14)
                .setSpacing(14)
                .setOriginAndAlign(Relative.CENTER)
                .addChild(header);

        setOpenAnimation(0.26, (element, progress) ->
                root.setScale(donateMenu.getScaleGui() * (0.5 + 0.5 * progress))
                        .setAlpha(progress)
        );
        setCloseAnimation(0.26, (element, progress) ->
                root.setScale(donateMenu.getScaleGui() * (1 - 0.5 * progress))
                        .setAlpha(1 - progress)
        );
    }

//    private AbstractElement<?> getAmountElement() {
//        val amount = itemData.getAmount();
//        val amountType = amount.getClass();
//
//        if (amountType == ItemAmount.DropDown.class) {
//            val amounts = ((ItemAmount.DropDown) amount).getAmounts();
//            if (amounts.size() == 1) return new Container();
//
//            val names = amounts.stream().map(String::valueOf).collect(Collectors.toList());
//            val dropDownList = new DropDownList(names);
//            dropDownList.registerEvent(DropDownListSelectEvent.class, event -> {
//                val index = event.getIndex();
//                selectedAmount = amounts.get(index);
//            });
//            return dropDownList;
//        } else if (amountType == ItemAmount.Input.class) {
//
//            return new Input();
//        }
//
//        throw new IllegalArgumentException("Unknown amount class: " + amountType);
//    }

    public void open(DonateItemData itemData, BalanceData balanceData) {
        currencyLayout.update(balanceData);
    }

}
