package dev.matswuuu.wada.menu.tutorial.data;

public enum TutorialSearchMode {
    /**
     * Ищет топики по схожим словам в заголовках
     */
    CLIENT,
    /**
     * Ищет топики по схожим словами в заголовках и текстах топиков
     */
    CLIENT_AGGRESSIVE,
    /**
     * Отправляет пакет на сервере с вводом, чтобы получить топики
     */
    SERVER
}
