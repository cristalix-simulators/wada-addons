package dev.matswuuu.wada;

import lombok.experimental.UtilityClass;
import ru.cristalix.wada.util.ModTransfer;

@UtilityClass
public class AddonsProtocolVersion {

    public final byte SETTINGS_DONATE_MENU = 1;
    public final byte OPEN_DONATE_MENU = 1;

    public final ModTransfer PROTOCOLS_DATA = new ModTransfer()
            .writeByte(1)
            .writeByte(SETTINGS_DONATE_MENU)
            .writeByte(OPEN_DONATE_MENU);



}
