package dev.matswuuu.wada.menu.donate.event;

import dev.matswuuu.wada.menu.donate.data.BalanceData;
import lombok.Getter;
import gg.cristalix.enginex.event.ComponentEvent;

@Getter
public class BalanceDataUpdateEvent extends ComponentEvent {

    private final BalanceData balanceData;

    public BalanceDataUpdateEvent(BalanceData balanceData) {
        super(null);
        this.balanceData = balanceData;
    }

}
