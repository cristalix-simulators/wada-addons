package dev.matswuuu.wada.util;

import dev.xdark.clientapi.settings.KeyBinding;
import dev.xdark.clientapi.settings.SettingsManager;
import dev.xdark.clientapi.settings.KeyBinding.Builder;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;

import lombok.experimental.UtilityClass;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.color.Color;

@UtilityClass
public class WadaUtil {
   public final Color BACKGROUND_COLOR = new Color(22, 24, 28, 1.0).clone();
   public final Color BACKGROUND_COLOR_OUTLINE = new Color(38, 43, 48, 0.28).clone();
   public final Color BACKGROUND_COLOR_HOVERED = new Color(35, 37, 43, 1.0).clone();
   public final Color BACKGROUND_COLOR_OUTLINE_HOVERED = new Color(51, 56, 61, 0.28).clone();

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
