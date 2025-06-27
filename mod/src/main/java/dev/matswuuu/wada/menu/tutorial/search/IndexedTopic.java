package dev.matswuuu.wada.menu.tutorial.search;

import dev.matswuuu.wada.menu.tutorial.data.TutorialSearchMode;
import dev.matswuuu.wada.menu.tutorial.data.TutorialTopicData;
import gg.cristalix.enginex.util.TextUtil;
import lombok.Value;
import lombok.val;

import java.util.Arrays;
import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Value
public class IndexedTopic {

    int sectionIndex;
    int topicIndex;
    Set<String> tokens;

}
