package dev.matswuuu.wada.menu.donate.data;

import gg.cristalix.wada.color.Color;
import gg.cristalix.wada.color.palette.C7xColor;
import gg.cristalix.wada.color.palette.Palette;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DonateMenuPalette {

    @NotNull
    private Color menuScrollHandleColor = Palette.GREY_62;
    @NotNull
    private Color menuScrollBarColor = Palette.GREY_DARK_62;
    @NotNull
    private Color categoryScrollColor = Palette.BLUE_28;
    @NotNull
    private Color categoryScrollOutlineColor = Palette.getOutlineColor(Palette.BLUE_28);

    @NotNull
    private Color categoryButtonDefaultColor = Palette.BLUE.alpha(0);
    @NotNull
    private Color categoryButtonHoverColor = C7xColor.BLUE_62;
    @NotNull
    private Color categoryButtonActiveColor = Palette.BLUE.alpha(0);
    @NotNull
    private Color categoryButtonDisabledColor = Palette.BLUE;

    @NotNull
    private Color bannerTextBackgroundColor = Palette.BLACK_62;
    @NotNull
    private Color bannerOutlineColor = Palette.GRAY_28;
    @NotNull
    private Color bannerButtonDefaultColor = C7xColor.BLACK_62;
    @NotNull
    private Color bannerButtonHoverColor = C7xColor.BLUE_LIGHT;
    @NotNull
    private Color bannerButtonActiveColor = C7xColor.BLUE_MIDDLE;
    @NotNull
    private Color bannerButtonDisabledColor = C7xColor.BLUE;

    @NotNull
    private Color itemBackgroundColor = new Color(22, 24, 28, 1.0);
    @NotNull
    private Color itemOutlineColor = new Color(38, 43, 48, 0.28);
    @NotNull
    private Color itemHoverBackgroundColor = new Color(35, 37, 43, 1.0);
    @NotNull
    private Color itemHoverOutlineColor = new Color(51, 56, 61, 0.28);

    @NotNull
    private Color modalBackgroundColor = Palette.BACKGROUND_COLOR.alpha(0.86);
    @NotNull
    private Color modalDividerColor = Palette.GREY_DARK;
    @NotNull
    private Color modalScrollHandleColor = Palette.GREY_62;
    @NotNull
    private Color modalScrollBarColor = Palette.GREY_DARK_62;
    @NotNull
    private Color dropdownColor = Palette.GREY_DARK;
    @NotNull
    private Color contentItemBackgroundColor = Palette.BACKGROUND_COLOR.alpha(0.86);

    @NotNull
    private Color amountButtonDefaultColor = C7xColor.GRAY_DARK;
    @NotNull
    private Color amountButtonHoverColor = C7xColor.GRAY_MIDDLE;
    @NotNull
    private Color amountFailBaseColor = C7xColor.GRAY_DARK;
    @NotNull
    private Color amountFailColor = Palette.RED;

    @NotNull
    private Color buyButtonDefaultColor = Palette.BLUE;
    @NotNull
    private Color buyButtonHoverColor = Palette.BLUE_LIGHT;
    @NotNull
    private Color buyButtonActiveColor = Palette.BLUE_MIDDLE;
    @NotNull
    private Color buyButtonDisabledColor = Palette.BLUE_DARK;

    @NotNull
    private Color topUpButtonDefaultColor = Palette.PURPLE;
    @NotNull
    private Color topUpButtonHoverColor = Palette.PURPLE_LIGHT;
    @NotNull
    private Color topUpButtonActiveColor = Palette.PURPLE_MIDDLE;
    @NotNull
    private Color topUpButtonDisabledColor = Palette.PURPLE_DARK;

    @NotNull
    private Color unavailableButtonDefaultColor = Palette.RED;
    @NotNull
    private Color unavailableButtonHoverColor = Palette.RED_LIGHT;
    @NotNull
    private Color unavailableButtonActiveColor = Palette.RED_MIDDLE;
    @NotNull
    private Color unavailableButtonDisabledColor = Palette.RED_DARK;

    @NotNull
    private Color giftButtonDefaultColor = Palette.GREEN;
    @NotNull
    private Color giftButtonHoverColor = Palette.GREEN_LIGHT;
    @NotNull
    private Color giftButtonActiveColor = Palette.GREEN_MIDDLE;
    @NotNull
    private Color giftButtonDisabledColor = Palette.GREEN_DARK;

    @NotNull
    private Color purchasedButtonDefaultColor = Palette.YELLOW;
    @NotNull
    private Color purchasedButtonHoverColor = Palette.YELLOW;
    @NotNull
    private Color purchasedButtonActiveColor = Palette.YELLOW_LIGHT;
    @NotNull
    private Color purchasedButtonDisabledColor = Palette.YELLOW_MIDDLE;

    @NotNull
    private Color confirmButtonDefaultColor = Palette.GREEN;
    @NotNull
    private Color confirmButtonHoverColor = Palette.GREEN_LIGHT;
    @NotNull
    private Color confirmButtonActiveColor = Palette.GREEN_MIDDLE;
    @NotNull
    private Color confirmButtonDisabledColor = Palette.GREEN_DARK;

    @NotNull
    private Color cancelButtonDefaultColor = Palette.RED;
    @NotNull
    private Color cancelButtonHoverColor = Palette.RED_LIGHT;
    @NotNull
    private Color cancelButtonActiveColor = Palette.RED_MIDDLE;
    @NotNull
    private Color cancelButtonDisabledColor = Palette.RED_DARK;

    @NotNull
    private Color tagBackgroundColor = Palette.RED;
    @NotNull
    private Color tagTextColor = Palette.WHITE;

}
