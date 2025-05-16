package dev.matswuuu.wada;

import dev.xdark.clientapi.event.Event;
import dev.xdark.clientapi.event.RegisteredListener;
import io.netty.buffer.ByteBuf;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;
import lombok.Generated;
import gg.cristalix.enginex.transfer.ModTransfer;
import dev.matswuuu.wada.util.WadaUtil;
import dev.matswuuu.wada.util.function.ThrowableConsumer;

public abstract class AbstractModule {
   protected WadaAddonsMod wada;
   protected boolean isLoaded;
   protected boolean forceLoad;
   private Set<RegisteredListener> subscribedEvents = new HashSet<>();
   private boolean tabPressed;

   public abstract void init();

   public abstract void load();

   public abstract void unload();

   public void registerChannel(String channel, ThrowableConsumer<ModTransfer> consumer) {
      Consumer<ModTransfer> loadConsumer = data -> {
         if (!this.isLoaded) {
            this.isLoaded = true;
            this.load();
         }

         ByteBuf buffer = data.getBuffer();
         int readerIndex = buffer.readerIndex();

         try {
            consumer.accept(data);
         } catch (Throwable var9) {
            buffer.readerIndex(readerIndex);
            byte[] bufferInByteArray = new byte[buffer.readableBytes()];
            buffer.readBytes(bufferInByteArray);
            String dataInHex = WadaUtil.toHex(bufferInByteArray);
            WadaAddonsMod.error("Error while processing package in channel " + channel + ", data: " + dataInHex, var9);
         }
      };
      this.wada.getChannelManager().register(channel, loadConsumer);
   }

   public <E extends Event> void registerEvent(Class<E> event, Consumer<E> consumer) {
      this.registerEvent(event, consumer, 1);
   }

   public <E extends Event> void registerEvent(Class<E> event, Consumer<E> consumer, int priority) {
      RegisteredListener listener = Event.bus(event).register(this.wada.getModulesListener(), consumer, priority);
      this.subscribedEvents.add(listener);
   }

   public void unregisterAllEvents() {
      for (RegisteredListener listener : this.subscribedEvents) {
         listener.unregister();
      }

      this.subscribedEvents.clear();
   }

   @Generated
   public void setWada(WadaAddonsMod wada) {
      this.wada = wada;
   }

   @Generated
   public void setLoaded(boolean isLoaded) {
      this.isLoaded = isLoaded;
   }

   @Generated
   public WadaAddonsMod getWada() {
      return this.wada;
   }

   @Generated
   public boolean isLoaded() {
      return this.isLoaded;
   }

   @Generated
   public boolean isForceLoad() {
      return this.forceLoad;
   }

   @Generated
   public void setForceLoad(boolean forceLoad) {
      this.forceLoad = forceLoad;
   }

   @Generated
   public boolean isTabPressed() {
      return this.tabPressed;
   }

   @Generated
   public void setTabPressed(boolean tabPressed) {
      this.tabPressed = tabPressed;
   }
}
