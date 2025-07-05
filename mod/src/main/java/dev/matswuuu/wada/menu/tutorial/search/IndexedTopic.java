package dev.matswuuu.wada.menu.tutorial.search;

import lombok.Value;

import java.util.Set;

@Value
public class IndexedTopic {

    int sectionIndex;
    int topicIndex;
    Set<String> tokens;

}
