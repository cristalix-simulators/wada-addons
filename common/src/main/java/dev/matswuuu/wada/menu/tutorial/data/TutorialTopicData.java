package dev.matswuuu.wada.menu.tutorial.data;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
public class TutorialTopicData {

    /**
     * Уникальный ID туториала.
     * Используется для открытия
     */
    @NotNull
    String id;
    @NotNull
    String title;
    /**
     * @deprecated Use {@link Page#setSubtitle(String)}
     */
    @Deprecated
    @Nullable
    String subtitle;
    List<Page> pages = new ArrayList<>();

    @Accessors(chain = true)
    @Data
    @FieldDefaults(level = AccessLevel.PRIVATE)
    @RequiredArgsConstructor
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Page {

        /**
         * URL или ResourceLocation
         */
        @Nullable
        String image;
        @Nullable
        String subtitle;
        @NotNull
        String text;

    }

}
