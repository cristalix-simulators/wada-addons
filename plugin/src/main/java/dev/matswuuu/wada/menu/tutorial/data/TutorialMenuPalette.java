package dev.matswuuu.wada.menu.tutorial.data;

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
public class TutorialMenuPalette {

    @NotNull
    private Color backgroundColor = Palette.GRAY_DARK_62;

    @NotNull
    private Color topicsScrollHandleColor = Palette.GRAY_MIDDLE_62;
    @NotNull
    private Color topicsScrollBarColor = Palette.GREY_DARK_62;

    @NotNull
    private Color topicButtonBackgroundColor = C7xColor.GRAY_DARK_62;
    @NotNull
    private Color topicButtonDisabledColor = C7xColor.GRAY_28;
    @NotNull
    private Color topicButtonOutlineColor = Palette.BLUE;
    @NotNull
    private Color topicButtonHoverOutlineColor = Palette.BLUE_LIGHT;

    @NotNull
    private Color imageOutlineColor = Palette.GRAY_28;

    @NotNull
    private Color pageButtonDefaultColor = Palette.BLUE;
    @NotNull
    private Color pageButtonHoverColor = Palette.BLUE_LIGHT;
    @NotNull
    private Color pageButtonActiveColor = Palette.BLUE_MIDDLE;
    @NotNull
    private Color pageButtonDisabledColor = Palette.BLUE_DARK;

    @NotNull
    private Color pageIndicatorColor = Palette.GREY_DARK_62;
    @NotNull
    private Color pageIndicatorSelectedColor = Palette.BLUE;

}
