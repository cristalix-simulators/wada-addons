package dev.matswuuu.wada.menu.donate;

import lombok.Builder;
import lombok.Value;

@Builder
@Value
public class TagData {

    String value;
    String tooltip;

    public TagData(String value, String tooltip) {
        this.value = value;
        this.tooltip = tooltip;
    }

    public TagData(String value) {
        this(value, "");
    }

}
