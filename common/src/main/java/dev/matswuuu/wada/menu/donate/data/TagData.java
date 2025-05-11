package dev.matswuuu.wada.menu.donate.data;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
public class TagData {

    @NonNull
    String emoji;
    @NonNull
    String text;
    String tooltip;

    public TagData(@NonNull String emoji, @NonNull String text, String tooltip) {
        this.emoji = emoji;
        this.text = text;
        this.tooltip = tooltip;
    }

    public TagData(String emoji, String text) {
        this(emoji, text, "");
    }

}
