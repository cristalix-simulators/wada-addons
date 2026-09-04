package dev.matswuuu.wada.menu.donate.data;

import gg.cristalix.enginex.color.Color;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Accessors(chain = true)
@Data
@NoArgsConstructor
public class TagData {

    @NotNull
    private String emoji;
    @NotNull
    private String text;
    @Nullable
    private String tooltip;
    private Color color;
    private Color textColor;

    public TagData(@NotNull String emoji,
                   @NotNull String text,
                   @Nullable String tooltip) {
        this.emoji = emoji;
        this.text = text;
        this.tooltip = tooltip;
    }

    public TagData(String emoji, String text) {
        this(emoji, text, "");
    }

}
