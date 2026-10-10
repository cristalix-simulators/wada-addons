package dev.matswuuu.wada.menu.tutorial.data;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.Accessors;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TutorialSettings {

    private List<TutorialSectionData> sections = new ArrayList<>();
    private TutorialSearchMode searchMode = TutorialSearchMode.CLIENT;
    @NotNull
    @Valid
    private TutorialMenuPalette palette = new TutorialMenuPalette();

    @Nullable
    public TutorialTopicData getTopic(String id) {
        for (TutorialSectionData section : sections) {
            for (TutorialTopicData topic : section.getTopics()) {
                if (topic.getId().equals(id)) {
                    return topic;
                }
            }
        }

        return null;
    }

}
