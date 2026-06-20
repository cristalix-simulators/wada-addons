package dev.matswuuu.wada.menu.donate.data;

import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.C7xColor;
import gg.cristalix.enginex.color.palette.Palette;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DonateMenuPalette {

    Color menuScrollHandleColor = Palette.GREY_62;
    Color menuScrollBarColor = Palette.GREY_DARK_62;
    Color categoryScrollColor = Palette.BLUE_28;
    Color categoryScrollOutlineColor = Palette.getOutlineColor(Palette.BLUE_28);

    Color categoryButtonDefaultColor = Palette.BLUE.alpha(0);
    Color categoryButtonHoverColor = C7xColor.BLUE_62;
    Color categoryButtonActiveColor = Palette.BLUE.alpha(0);
    Color categoryButtonDisabledColor = Palette.BLUE;

    Color bannerTextBackgroundColor = Palette.BLACK_62;
    Color bannerOutlineColor = Palette.GRAY_28;
    Color bannerButtonDefaultColor = C7xColor.BLACK_62;
    Color bannerButtonHoverColor = C7xColor.BLUE_LIGHT;
    Color bannerButtonActiveColor = C7xColor.BLUE_MIDDLE;
    Color bannerButtonDisabledColor = C7xColor.BLUE;

    Color itemBackgroundColor = new Color(22, 24, 28, 1.0);
    Color itemOutlineColor = new Color(38, 43, 48, 0.28);
    Color itemHoverBackgroundColor = new Color(35, 37, 43, 1.0);
    Color itemHoverOutlineColor = new Color(51, 56, 61, 0.28);

    Color modalBackgroundColor = Palette.BACKGROUND_COLOR.alpha(0.86);
    Color modalDividerColor = Palette.GREY_DARK;
    Color modalScrollHandleColor = Palette.GREY_62;
    Color modalScrollBarColor = Palette.GREY_DARK_62;
    Color dropdownColor = Palette.GREY_DARK;
    Color contentItemBackgroundColor = Palette.BACKGROUND_COLOR.alpha(0.86);

    Color amountButtonDefaultColor = ButtonColor.GRAY.getDefaultColor();
    Color amountButtonHoverColor = ButtonColor.GRAY.getHoverColor();
    Color amountFailBaseColor = ButtonColor.GREY.getDefaultColor();
    Color amountFailColor = Palette.RED;

    Color buyButtonDefaultColor = Palette.BLUE;
    Color buyButtonHoverColor = Palette.BLUE_LIGHT;
    Color buyButtonActiveColor = Palette.BLUE_MIDDLE;
    Color buyButtonDisabledColor = Palette.BLUE_DARK;

    Color topUpButtonDefaultColor = Palette.PURPLE;
    Color topUpButtonHoverColor = Palette.PURPLE_LIGHT;
    Color topUpButtonActiveColor = Palette.PURPLE_MIDDLE;
    Color topUpButtonDisabledColor = Palette.PURPLE_DARK;

    Color unavailableButtonDefaultColor = Palette.RED;
    Color unavailableButtonHoverColor = Palette.RED_LIGHT;
    Color unavailableButtonActiveColor = Palette.RED_MIDDLE;
    Color unavailableButtonDisabledColor = Palette.RED_DARK;

    Color giftButtonDefaultColor = Palette.GREEN;
    Color giftButtonHoverColor = Palette.GREEN_LIGHT;
    Color giftButtonActiveColor = Palette.GREEN_MIDDLE;
    Color giftButtonDisabledColor = Palette.GREEN_DARK;

    Color confirmButtonDefaultColor = Palette.GREEN;
    Color confirmButtonHoverColor = Palette.GREEN_LIGHT;
    Color confirmButtonActiveColor = Palette.GREEN_MIDDLE;
    Color confirmButtonDisabledColor = Palette.GREEN_DARK;

    Color cancelButtonDefaultColor = Palette.RED;
    Color cancelButtonHoverColor = Palette.RED_LIGHT;
    Color cancelButtonActiveColor = Palette.RED_MIDDLE;
    Color cancelButtonDisabledColor = Palette.RED_DARK;

    Color tagBackgroundColor = Palette.RED;
    Color tagTextColor = Palette.WHITE;

    public ButtonColor getCategoryButtonColor() {
        return createButtonColor(
                categoryButtonDefaultColor,
                categoryButtonHoverColor,
                categoryButtonActiveColor,
                categoryButtonDisabledColor
        );
    }

    public ButtonColor getBannerButtonColor() {
        return createButtonColor(
                bannerButtonDefaultColor,
                bannerButtonHoverColor,
                bannerButtonActiveColor,
                bannerButtonDisabledColor
        );
    }

    public ButtonColor getBuyButtonColor() {
        return createButtonColor(
                buyButtonDefaultColor,
                buyButtonHoverColor,
                buyButtonActiveColor,
                buyButtonDisabledColor
        );
    }

    public ButtonColor getTopUpButtonColor() {
        return createButtonColor(
                topUpButtonDefaultColor,
                topUpButtonHoverColor,
                topUpButtonActiveColor,
                topUpButtonDisabledColor
        );
    }

    public ButtonColor getUnavailableButtonColor() {
        return createButtonColor(
                unavailableButtonDefaultColor,
                unavailableButtonHoverColor,
                unavailableButtonActiveColor,
                unavailableButtonDisabledColor
        );
    }

    public ButtonColor getGiftButtonColor() {
        return createButtonColor(
                giftButtonDefaultColor,
                giftButtonHoverColor,
                giftButtonActiveColor,
                giftButtonDisabledColor
        );
    }

    public ButtonColor getConfirmButtonColor() {
        return createButtonColor(
                confirmButtonDefaultColor,
                confirmButtonHoverColor,
                confirmButtonActiveColor,
                confirmButtonDisabledColor
        );
    }

    public ButtonColor getCancelButtonColor() {
        return createButtonColor(
                cancelButtonDefaultColor,
                cancelButtonHoverColor,
                cancelButtonActiveColor,
                cancelButtonDisabledColor
        );
    }

    private ButtonColor createButtonColor(Color defaultColor, Color hoverColor, Color activeColor, Color disabledColor) {
        return new ButtonColor(defaultColor, hoverColor, activeColor, disabledColor);
    }
}
