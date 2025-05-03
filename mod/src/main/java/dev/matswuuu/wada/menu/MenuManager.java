package dev.matswuuu.wada.menu;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;
import lombok.Generated;
import dev.matswuuu.wada.AbstractModule;
import dev.matswuuu.wada.menu.data.AbstractMenu;

public class MenuManager extends AbstractModule {
   private Deque<AbstractMenu> menuStack;
   private long lastMenuOpenTimestamp;

   @Override
   public void init() {
      this.setForceLoad(true);
      this.wada.setMenuManager(this);
   }

   @Override
   public void load() {
      this.lastMenuOpenTimestamp = System.currentTimeMillis();
      this.menuStack = new ArrayDeque<>();
   }

   @Override
   public void unload() {
      if (this.menuStack != null) {
         this.menuStack.clear();
      }

      this.menuStack = null;
   }

   public void open(AbstractMenu menu) {
      if (!this.isClickCooldownActive()) {
         this.lastMenuOpenTimestamp = System.currentTimeMillis();
         Objects.requireNonNull(this.menuStack, "menuStack must not be null");
         this.menuStack.push(menu);
         menu.openMenu();
      }
   }

   public boolean isClickCooldownActive() {
      return this.lastMenuOpenTimestamp + 400L > System.currentTimeMillis();
   }

   public void clearMenuStack() {
      if (this.menuStack != null) {
         this.menuStack.clear();
      }
   }

   @Generated
   public Deque<AbstractMenu> getMenuStack() {
      return this.menuStack;
   }
}
