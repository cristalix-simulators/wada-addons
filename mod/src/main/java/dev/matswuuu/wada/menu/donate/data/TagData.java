package dev.matswuuu.wada.menu.donate.data;

import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class TagData {

    @NotNull
    String emoji;
    @NotNull
    String text;
    @Nullable
    String tooltip;
    @NotNull
    Color backgroundColor = Palette.RED;
    @NotNull
    Color textColor = Palette.WHITE;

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
