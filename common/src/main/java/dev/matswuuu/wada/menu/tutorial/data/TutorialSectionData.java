package dev.matswuuu.wada.menu.tutorial.data;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.ArrayList;
import java.util.List;

@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
public class TutorialSectionData {

    String sectionName;
    /**
     * Тултип при наведении на секцию в Tabs элементе
     */
    String sectionDescription;
    List<TutorialTopicData> topics = new ArrayList<>();

}
