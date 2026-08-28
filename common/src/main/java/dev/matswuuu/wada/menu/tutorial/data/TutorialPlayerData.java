package dev.matswuuu.wada.menu.tutorial.data;

import lombok.*;
import lombok.experimental.Accessors;

import java.util.HashSet;
import java.util.Set;

@Builder
@Accessors(chain = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TutorialPlayerData {

    /**
     * Коллекция с ID топиков, которые игрок может посмотреть.
     */
    private Set<String> availableTopics = new HashSet<>();
    /**
     * Коллекция с ID топиков, которые игрок открывал.
     * Используются для отметки непрочитанных топиков
     */
    private Set<String> readTopics = new HashSet<>();

}
