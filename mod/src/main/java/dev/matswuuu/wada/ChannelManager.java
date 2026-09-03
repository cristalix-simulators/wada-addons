package dev.matswuuu.wada;

import dev.xdark.clientapi.event.Event;
import dev.xdark.clientapi.event.Listener;
import dev.xdark.clientapi.event.network.PluginMessage;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.transfer.ModTransfer;
import io.netty.buffer.ByteBuf;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class ChannelManager {

    private final Map<String, Consumer<ModTransfer>> listeners = new HashMap<>();
    private final String channel = WadaChannel.PREFIX;

    public ChannelManager(Listener internalListener) {
        Event.bus(PluginMessage.class).register(internalListener, event -> {
            String channel = event.getChannel();
            Consumer<ModTransfer> consumer = this.listeners.get(channel);

            if (consumer != null) {
                ByteBuf buffer = event.getData().retainedSlice();
                ModTransfer data = new ModTransfer(buffer.copy());
                Enginex.getMinecraft().execute(() -> consumer.accept(data));
            }
        }, 1);
    }

    public void register(String subChannel, Consumer<ModTransfer> consumer) {
        listeners.put(channel + subChannel, consumer);
    }

    public void send(String subChannel, ModTransfer data) {
        data.send(channel + subChannel);
    }

}
