package dev.matswuuu.wada.menu.donate.data;

import gg.cristalix.wada.color.Color;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Accessors(chain = true)
@Data
@NoArgsConstructor
public class TagData {

    @NotBlank
    private String emoji;
    @NotBlank
    private String text;
    private String tooltip;
    private Color color;
    private Color textColor;

    public TagData(String emoji,
                   String text,
                   String tooltip) {
        this.emoji = emoji;
        this.text = text;
        this.tooltip = tooltip;
    }

    public TagData(String emoji, String text) {
        this(emoji, text, "");
    }

}
