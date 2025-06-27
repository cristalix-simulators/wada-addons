package dev.matswuuu.wada.menu.tutorial.search;

import dev.matswuuu.wada.menu.tutorial.data.TutorialSearchMode;
import dev.matswuuu.wada.menu.tutorial.data.TutorialSectionData;
import dev.matswuuu.wada.menu.tutorial.data.TutorialTopicData;
import gg.cristalix.enginex.util.TextUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.util.*;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ClientSearchEngine {

    List<IndexedTopic> indexedTopics;
    TutorialSearchMode searchMode;

    public ClientSearchEngine(List<TutorialSectionData> sections,
                              TutorialSearchMode searchMode) {
        this.searchMode = searchMode;
        this.indexedTopics = indexTopics(sections);
    }

    public static Set<String> tokenizeAndNormalize(String text) {
        if (text == null || text.isEmpty()) return Collections.emptySet();

        text = TextUtil.getLocalizedText(text)
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\s]", ""); // Remove punctuation
        return Arrays.stream(text.split("\\s+"))
                .filter(token -> !token.isEmpty())
                .collect(Collectors.toSet());
    }

    private static boolean matches(Set<String> tokens, Set<String> input) {
        return input.parallelStream()
                .allMatch(in -> tokens.parallelStream().anyMatch(token -> token.contains(in)));
    }

    private Set<String> tokenize(TutorialTopicData topic, TutorialSearchMode searchMode) {
        val tokens = tokenizeAndNormalize(topic.getTitle());

        if (searchMode == TutorialSearchMode.CLIENT_AGGRESSIVE) {
            for (val page : topic.getPages()) {
                tokens.addAll(tokenizeAndNormalize(page.getText()));
            }
        }

        return tokens;
    }

    private List<IndexedTopic> indexTopics(List<TutorialSectionData> sections) {
        val indexedTopics = new ArrayList<IndexedTopic>();
        for (var i = 0; i < sections.size(); i++) {
            val section = sections.get(i);
            val topics = section.getTopics();
            for (var j = 0; j < topics.size(); j++) {
                val topic = topics.get(j);
                val tokens = tokenize(topic, searchMode);
                val indexedTopic = new IndexedTopic(i, j, tokens);
                indexedTopics.add(indexedTopic);
            }
        }
        return indexedTopics;
    }

    public List<IndexedTopic> search(String input) {
        val normalizedInput = tokenizeAndNormalize(input);
        return indexedTopics.stream()
                .filter(indexed -> matches(indexed.getTokens(), normalizedInput))
                .collect(Collectors.toList());
    }

}
