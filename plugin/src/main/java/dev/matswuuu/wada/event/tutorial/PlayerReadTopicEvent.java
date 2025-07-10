package dev.matswuuu.wada.event.tutorial;

import dev.matswuuu.wada.menu.tutorial.data.TutorialPlayerData;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

import java.util.concurrent.CompletableFuture;

/**
 * Вызывается, когда игрок прочитал топик, которого нет
 * в {@link TutorialPlayerData#getReadTopics()}
 */
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerReadTopicEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    String topicId;

    public PlayerReadTopicEvent(Player who, String topicId) {
        super(who);
        this.topicId = topicId;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }

}