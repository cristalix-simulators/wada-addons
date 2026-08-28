package dev.matswuuu.wada.event.tutorial;

import dev.matswuuu.wada.menu.tutorial.data.TutorialPlayerData;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

/**
 * Вызывается, когда игрок прочитал топик, которого нет
 * в {@link TutorialPlayerData#getReadTopics()}
 */
@Getter
public class PlayerReadTopicEvent extends PlayerEvent {

    public static final HandlerList handlers = new HandlerList();

    private final String topicId;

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