package dev.matswuuu.wada.menu.donate.event;

import dev.matswuuu.wada.menu.donate.data.BalanceData;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import gg.cristalix.enginex.event.ComponentEvent;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BalanceDataUpdateEvent extends ComponentEvent {

    BalanceData balanceData;

    public BalanceDataUpdateEvent(BalanceData balanceData) {
        super(null);
        this.balanceData = balanceData;
    }

}
