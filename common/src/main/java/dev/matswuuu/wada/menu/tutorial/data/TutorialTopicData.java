package dev.matswuuu.wada.menu.tutorial.data;

import lombok.*;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TutorialTopicData {

    /**
     * Уникальный ID туториала.
     * Используется для открытия
     */
    @NotNull
    private String id;
    @NotNull
    private String title;
    private List<Page> pages = new ArrayList<>();

    @Accessors(chain = true)
    @Data
    @RequiredArgsConstructor
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Page {

        /**
         * URL или ResourceLocation
         */
        @Nullable
        private String image;
        @Nullable
        private String subtitle;
        @NotNull
        private String text;

    }

}
