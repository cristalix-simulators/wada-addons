package dev.matswuuu.wada.menu.donate.data;

import gg.cristalix.wada.color.Color;
import gg.cristalix.wada.color.palette.C7xColor;
import gg.cristalix.wada.color.palette.Palette;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DonateMenuPalette {

    private Color menuScrollHandleColor = Palette.GREY_62;
    private Color menuScrollBarColor = Palette.GREY_DARK_62;
    private Color categoryScrollColor = Palette.BLUE_28;
    private Color categoryScrollOutlineColor = Palette.getOutlineColor(Palette.BLUE_28);

    private Color categoryButtonDefaultColor = Palette.BLUE.alpha(0);
    private Color categoryButtonHoverColor = C7xColor.BLUE_62;
    private Color categoryButtonActiveColor = Palette.BLUE.alpha(0);
    private Color categoryButtonDisabledColor = Palette.BLUE;

    private Color bannerTextBackgroundColor = Palette.BLACK_62;
    private Color bannerOutlineColor = Palette.GRAY_28;
    private Color bannerButtonDefaultColor = C7xColor.BLACK_62;
    private Color bannerButtonHoverColor = C7xColor.BLUE_LIGHT;
    private Color bannerButtonActiveColor = C7xColor.BLUE_MIDDLE;
    private Color bannerButtonDisabledColor = C7xColor.BLUE;

    private Color itemBackgroundColor = new Color(22, 24, 28, 1.0);
    private Color itemOutlineColor = new Color(38, 43, 48, 0.28);
    private Color itemHoverBackgroundColor = new Color(35, 37, 43, 1.0);
    private Color itemHoverOutlineColor = new Color(51, 56, 61, 0.28);

    private Color modalBackgroundColor = Palette.BACKGROUND_COLOR.alpha(0.86);
    private Color modalDividerColor = Palette.GREY_DARK;
    private Color modalScrollHandleColor = Palette.GREY_62;
    private Color modalScrollBarColor = Palette.GREY_DARK_62;
    private Color dropdownColor = Palette.GREY_DARK;
    private Color contentItemBackgroundColor = Palette.BACKGROUND_COLOR.alpha(0.86);

    private Color amountButtonDefaultColor = C7xColor.GRAY_DARK;
    private Color amountButtonHoverColor = C7xColor.GRAY_MIDDLE;
    private Color amountFailBaseColor = C7xColor.GRAY_DARK;
    private Color amountFailColor = Palette.RED;

    private Color buyButtonDefaultColor = Palette.BLUE;
    private Color buyButtonHoverColor = Palette.BLUE_LIGHT;
    private Color buyButtonActiveColor = Palette.BLUE_MIDDLE;
    private Color buyButtonDisabledColor = Palette.BLUE_DARK;

    private Color topUpButtonDefaultColor = Palette.PURPLE;
    private Color topUpButtonHoverColor = Palette.PURPLE_LIGHT;
    private Color topUpButtonActiveColor = Palette.PURPLE_MIDDLE;
    private Color topUpButtonDisabledColor = Palette.PURPLE_DARK;

    private Color unavailableButtonDefaultColor = Palette.RED;
    private Color unavailableButtonHoverColor = Palette.RED_LIGHT;
    private Color unavailableButtonActiveColor = Palette.RED_MIDDLE;
    private Color unavailableButtonDisabledColor = Palette.RED_DARK;

    private Color giftButtonDefaultColor = Palette.GREEN;
    private Color giftButtonHoverColor = Palette.GREEN_LIGHT;
    private Color giftButtonActiveColor = Palette.GREEN_MIDDLE;
    private Color giftButtonDisabledColor = Palette.GREEN_DARK;

    private Color confirmButtonDefaultColor = Palette.GREEN;
    private Color confirmButtonHoverColor = Palette.GREEN_LIGHT;
    private Color confirmButtonActiveColor = Palette.GREEN_MIDDLE;
    private Color confirmButtonDisabledColor = Palette.GREEN_DARK;

    private Color cancelButtonDefaultColor = Palette.RED;
    private Color cancelButtonHoverColor = Palette.RED_LIGHT;
    private Color cancelButtonActiveColor = Palette.RED_MIDDLE;
    private Color cancelButtonDisabledColor = Palette.RED_DARK;

    private Color tagBackgroundColor = Palette.RED;
    private Color tagTextColor = Palette.WHITE;
}
