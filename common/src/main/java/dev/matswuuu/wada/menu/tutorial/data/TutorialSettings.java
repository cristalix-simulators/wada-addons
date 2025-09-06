package dev.matswuuu.wada.menu.tutorial.data;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
public class TutorialSettings {

    List<TutorialSectionData> sections = new ArrayList<>();
    TutorialSearchMode searchMode = TutorialSearchMode.CLIENT;

    @Nullable
    public TutorialTopicData getTopic(String id) {
        for (val section : sections) {
            for (val topic : section.getTopics()) {
                if (topic.getId().equals(id)) {
                    return topic;
                }
            }
        }

        return null;
    }

}
