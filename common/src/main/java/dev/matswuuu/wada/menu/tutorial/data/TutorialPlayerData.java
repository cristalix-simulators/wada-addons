package dev.matswuuu.wada.menu.tutorial.data;

import lombok.*;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.HashSet;
import java.util.Set;

@Builder
@Accessors(chain = true)
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
public class TutorialPlayerData {

    /**
     * Коллекция с ID топиков, которые игрок может посмотреть.
     */
    Set<String> availableTopics = new HashSet<>();
    /**
     * Коллекция с ID топиков, которые игрок открывал.
     * Используются для отметки непрочитанных топиков
     */
    Set<String> readTopics = new HashSet<>();

}
