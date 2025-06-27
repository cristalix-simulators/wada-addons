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
public class TutorialSettings {

    List<TutorialSectionData> sections = new ArrayList<>();
    TutorialSearchMode searchMode = TutorialSearchMode.CLIENT;

}
