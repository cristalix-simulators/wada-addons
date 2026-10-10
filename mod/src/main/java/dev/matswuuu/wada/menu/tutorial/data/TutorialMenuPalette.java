package dev.matswuuu.wada.menu.tutorial.data;

import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.C7xColor;
import gg.cristalix.enginex.color.palette.Palette;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TutorialMenuPalette {

    private Color backgroundColor = Palette.GRAY_DARK_62;

    private Color topicsScrollHandleColor = Palette.GRAY_MIDDLE_62;
    private Color topicsScrollBarColor = Palette.GREY_DARK_62;

    private Color topicButtonBackgroundColor = C7xColor.GRAY_DARK_62;
    private Color topicButtonDisabledColor = C7xColor.GRAY_28;
    private Color topicButtonOutlineColor = Palette.BLUE;
    private Color topicButtonHoverOutlineColor = Palette.BLUE_LIGHT;

    private Color imageOutlineColor = Palette.GRAY_28;

    private Color pageButtonDefaultColor = Palette.BLUE;
    private Color pageButtonHoverColor = Palette.BLUE_LIGHT;
    private Color pageButtonActiveColor = Palette.BLUE_MIDDLE;
    private Color pageButtonDisabledColor = Palette.BLUE_DARK;

    private Color pageIndicatorColor = Palette.GREY_DARK_62;
    private Color pageIndicatorSelectedColor = Palette.BLUE;

    public ButtonColor getTopicButtonColor() {
        return new ButtonColor(
                topicButtonBackgroundColor,
                topicButtonBackgroundColor,
                topicButtonBackgroundColor,
                topicButtonDisabledColor
        )
                .withNonActiveColor(topicButtonBackgroundColor)
                .withActiveOutlineColor(topicButtonOutlineColor)
                .withHoverOutlineColor(topicButtonHoverOutlineColor)
                .withNonActiveOutlineColor(topicButtonOutlineColor);
    }

    public ButtonColor getPageButtonColor() {
        return new ButtonColor(
                pageButtonDefaultColor,
                pageButtonHoverColor,
                pageButtonActiveColor,
                pageButtonDisabledColor
        );
    }

}
