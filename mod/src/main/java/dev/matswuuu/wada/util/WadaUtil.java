package dev.matswuuu.wada.util;

import gg.cristalix.enginex.color.Color;
import lombok.experimental.UtilityClass;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

@UtilityClass
public class WadaUtil {

    public final DecimalFormat FORMAT;

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        FORMAT = new DecimalFormat("#,###", symbols);
    }

    public String toHex(byte[] buffer) {
        StringBuilder builder = new StringBuilder(buffer.length * 2);

        for (byte b : buffer) {
            builder.append(Integer.toHexString(b & 255 | 256).substring(1));
        }

        return builder.toString();
    }

    public String format(double number) {
        return FORMAT.format(number);
    }

}
