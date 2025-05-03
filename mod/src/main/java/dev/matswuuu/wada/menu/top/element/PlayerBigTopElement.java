package dev.matswuuu.wada.menu.top.element;

import com.mojang.authlib.GameProfile;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.opengl.RenderHelper;
import java.util.Map;
import java.util.UUID;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.AbstractCarvedRectangle;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.Mask;
import ru.cristalix.enginex.element.PlayerRankComponent;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.input.MouseLeftClickEvent;
import ru.cristalix.enginex.event.tick.PostRenderEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.entity.EntityUtil;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.enginex.util.sound.Sound;
import ru.cristalix.enginex.util.sound.SoundPlayer;
import dev.matswuuu.wada.menu.top.TopMenu;
import dev.matswuuu.wada.menu.top.data.player.PlayerDataTop;

public class PlayerBigTopElement extends AbstractCarvedRectangle<PlayerBigTopElement> {
   Color backgroundColor = Palette.BACKGROUND_COLOR;

   public PlayerBigTopElement(TopMenu topMenu, PlayerDataTop data) {
      int position = data.getPosition();
      this.setupBackground(position);
      this.addChildren(topMenu, data);
      this.setupEvents(topMenu, data.getPlayerId());
   }

   private void setupBackground(int position) {
      this.setCarveSize(4.0).setOutline(2.0).setSize(new V3(692.0, 194.0)).setColor(this.backgroundColor).setOutlineGradientHeight(0.75);
      switch (position) {
         case 1:
            this.setOutlineGradientColor(Palette.YELLOW_LIGHT_62);
            break;
         case 2:
            this.setOutlineGradientColor(Palette.GREY_LIGHT_62);
            break;
         case 3:
            this.setOutlineGradientColor(Palette.ORANGE_LIGHT_62);
      }
   }

   private void addChildren(TopMenu topMenu, PlayerDataTop data) {
      UUID playerId = data.getPlayerId();
      GameProfile fakeGameProfile = this.getOrCreateGameProfile(topMenu, playerId, data.getTextures());
      EntityPlayer fakeEntityPlayer = this.getOrCreateFakeEntity(topMenu, playerId);
      EntityUtil.updateProperties(fakeEntityPlayer, fakeGameProfile);
      fakeEntityPlayer.setPrevRotationYawHead(35.0F);
      fakeEntityPlayer.setRotationYawHead(35.0F);
      Mask renderPlayer = this.createRenderPlayer(fakeEntityPlayer);
      Text nickname = this.createNicknameText(data.getNick());
      PlayerRankComponent groupCarved = this.createRankComponent(data.getPrefix());
      Text count = this.createValueText(data.getStatValue());
      Text countName = this.createValueLabel(topMenu);
      Text positionText = this.createPositionText(data.getPosition());
      this.addChild(new AbstractElement[]{positionText, renderPlayer, nickname, groupCarved, countName, count});
   }

   private Mask createRenderPlayer(EntityPlayer fakeEntityPlayer) {
      Mask renderPlayer = new Mask().setSize(new V3(196.0, 192.0)).setPos(new V3(-2.0, 0.0)).setRenderLayer(1L).setOriginAndAlign(Relative.TOP_RIGHT);
      renderPlayer.registerEvent(PostRenderEvent.class, event -> {
         GlStateManager.pushMatrix();
         GlStateManager.enableDepth();
         GlStateManager.translate(96.0, 350.0, 0.0);
         GlStateManager.scale(-180.0F, 180.0F, 180.0F);
         GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
         GlStateManager.rotate(24.0F, 0.0F, 1.0F, 0.0F);
         RenderHelper.enableStandardItemLighting();
         Enginex.getMinecraft().getEntityRenderManager().renderEntity(fakeEntityPlayer, 0.0, 0.0, 0.0, 0.0F, 0.0F, false);
         RenderHelper.disableStandardItemLighting();
         GlStateManager.disableDepth();
         GlStateManager.popMatrix();
      });
      return renderPlayer;
   }

   private Text createNicknameText(String nick) {
      return new Text().setValue(nick).setPos(new V3(20.0, 20.0)).setOriginAndAlign(Relative.TOP_LEFT).setScale(new V3(2.0, 2.0)).setColor(Palette.WHITE);
   }

   private PlayerRankComponent createRankComponent(String prefix) {
      return new PlayerRankComponent(prefix).setPos(new V3(20.0, 58.0)).setOriginAndAlign(Relative.TOP_LEFT);
   }

   private Text createValueText(String value) {
      return new Text()
         .setValue(value)
         .setPos(new V3(20.0, -20.0))
         .setOriginAndAlign(Relative.BOTTOM_LEFT)
         .setScale(new V3(2.0, 2.0))
         .setColor(Palette.GREY_LIGHT);
   }

   private Text createValueLabel(TopMenu topMenu) {
      return new Text().setValue(topMenu.getStringValue()).setPos(new V3(20.0, -58.0)).setOriginAndAlign(Relative.BOTTOM_LEFT).setColor(Palette.WHITE);
   }

   private Text createPositionText(int position) {
      Text text = new Text().setValue("#" + position).setPos(new V3(-146.0, 10.0)).setOriginAndAlign(Relative.TOP_RIGHT).setScale(new V3(7.0, 7.0));
      switch (position) {
         case 1:
            text.setColor(Palette.YELLOW_28);
            break;
         case 2:
            text.setColor(Palette.GREY_28);
            break;
         case 3:
            text.setColor(Palette.ORANGE_DARK_28);
      }

      return text;
   }

   private void setupEvents(TopMenu topMenu, UUID playerId) {
      this.registerEvent(
         HoverEvent.class, event -> this.smoothChangeColor(event.isHover() ? Palette.getHoverColor(this.backgroundColor) : this.backgroundColor, 0.13, true)
      );
      this.registerEvent(MouseLeftClickEvent.class, event -> {
         SoundPlayer.play(Sound.RANDOM_CLICK, 0.6F, 1.0F);
         topMenu.getPlayerStatisticMenu().openMenu(playerId);
      });
   }

   private GameProfile getOrCreateGameProfile(TopMenu topMenu, UUID playerId, Map<String, String> textures) {
      if (!topMenu.containsCacheFakeGameProfile(playerId)) {
         topMenu.addCacheFakeGameProfile(playerId, EntityUtil.createFakeGameProfile(textures));
      }

      return topMenu.getCacheFakeGameProfile(playerId);
   }

   private EntityPlayer getOrCreateFakeEntity(TopMenu topMenu, UUID playerId) {
      if (!topMenu.containsCacheFakeEntityPlayer(playerId)) {
         topMenu.addCacheFakeEntityPlayer(playerId, EntityUtil.createFakeEntityPlayer());
      }

      return topMenu.getCacheFakeEntityPlayer(playerId);
   }
}
