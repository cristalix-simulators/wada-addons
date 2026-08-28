package dev.matswuuu.wada.menu.tutorial.data;

import lombok.*;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TutorialSectionData {

    private String sectionName;
    /**
     * Тултип при наведении на секцию в Tabs элементе
     */
    private String sectionDescription;
    private List<TutorialTopicData> topics = new ArrayList<>();

}
