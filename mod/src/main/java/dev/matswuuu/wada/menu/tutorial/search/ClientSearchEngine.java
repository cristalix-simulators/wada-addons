package dev.matswuuu.wada.menu.tutorial.search;

import dev.matswuuu.wada.menu.tutorial.data.TutorialSearchMode;
import dev.matswuuu.wada.menu.tutorial.data.TutorialSectionData;
import dev.matswuuu.wada.menu.tutorial.data.TutorialTopicData;
import gg.cristalix.enginex.util.TextUtil;

import java.util.*;
import java.util.stream.Collectors;

public class ClientSearchEngine {

    private final List<IndexedTopic> indexedTopics;
    private final TutorialSearchMode searchMode;

    public ClientSearchEngine(List<TutorialSectionData> sections,
                              TutorialSearchMode searchMode) {
        this.searchMode = searchMode;
        this.indexedTopics = indexTopics(sections);
    }

    public static Set<String> tokenizeAndNormalize(String text) {
        if (text == null || text.isEmpty()) return Collections.emptySet();

        text = TextUtil.getLocalizedText(text)
                .toLowerCase(Locale.ROOT);
        return Arrays.stream(text.split("\\s+"))
                .filter(token -> !token.isEmpty())
                .collect(Collectors.toSet());
    }

    private static boolean matches(Set<String> tokens, Set<String> input) {
        return input.parallelStream()
                .allMatch(in -> tokens.parallelStream().anyMatch(token -> token.contains(in)));
    }

    private Set<String> tokenize(TutorialTopicData topic, TutorialSearchMode searchMode) {
        Set<String> tokens = tokenizeAndNormalize(topic.getTitle());

        if (searchMode == TutorialSearchMode.CLIENT_AGGRESSIVE) {
            for (TutorialTopicData.Page page : topic.getPages()) {
                tokens.addAll(tokenizeAndNormalize(page.getText()));
            }
        }

        return tokens;
    }

    private List<IndexedTopic> indexTopics(List<TutorialSectionData> sections) {
        List<IndexedTopic> indexedTopics = new ArrayList<>();
        for (int i = 0; i < sections.size(); i++) {
            TutorialSectionData section = sections.get(i);
            List<TutorialTopicData> topics = section.getTopics();
            for (int j = 0; j < topics.size(); j++) {
                TutorialTopicData topic = topics.get(j);
                Set<String> tokens = tokenize(topic, searchMode);
                IndexedTopic indexedTopic = new IndexedTopic(i, j, tokens);
                indexedTopics.add(indexedTopic);
            }
        }
        return indexedTopics;
    }

    public List<IndexedTopic> search(String input) {
        Set<String> normalizedInput = tokenizeAndNormalize(input);
        return indexedTopics.stream()
                .filter(indexed -> matches(indexed.getTokens(), normalizedInput))
                .collect(Collectors.toList());
    }

}
