package dev.matswuuu.wada.menu.top.element;

import com.mojang.authlib.GameProfile;
import java.util.Map;
import java.util.UUID;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.AbstractCarvedRectangle;
import ru.cristalix.enginex.element.AbstractElement;
import ru.cristalix.enginex.element.CarvedRectangle;
import ru.cristalix.enginex.element.HorizontalLayout;
import ru.cristalix.enginex.element.Mask;
import ru.cristalix.enginex.element.PlayerHead;
import ru.cristalix.enginex.element.PlayerRankComponent;
import ru.cristalix.enginex.element.Text;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.event.HoverEvent;
import ru.cristalix.enginex.event.input.MouseLeftClickEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Color;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.entity.EntityUtil;
import ru.cristalix.enginex.util.math.V3;
import ru.cristalix.enginex.util.sound.Sound;
import ru.cristalix.enginex.util.sound.SoundPlayer;
import dev.matswuuu.wada.menu.top.TopMenu;
import dev.matswuuu.wada.menu.top.data.player.PlayerDataTop;

public class PlayerSimpleTopElement extends AbstractCarvedRectangle<PlayerSimpleTopElement> {
   Color backgroundColor = Palette.BACKGROUND_COLOR;

   public PlayerSimpleTopElement(TopMenu topMenu, PlayerDataTop playerDataTop) {
      this.setSize(new V3(526.0, 64.0)).setColor(this.backgroundColor);
      int position = playerDataTop.getPosition();
      UUID playerId = playerDataTop.getPlayerId();
      String prefix = playerDataTop.getPrefix();
      Map<String, String> textures = playerDataTop.getTextures();
      String nick = playerDataTop.getNick();
      String value = playerDataTop.getStatValue();
      boolean isCurrentPlayer = playerId.toString().equals(Enginex.getPlayer().getUniqueID().toString());
      Color positionColor = isCurrentPlayer ? Palette.BLUE : Palette.GREY_DARK;
      Text positionText = new Text().setValue("#" + position).setOriginAndAlign(Relative.CENTER).setPosX(1.0);
      CarvedRectangle positionCarved = new CarvedRectangle()
         .setCarveSize(2.0)
         .setSize(new V3(positionText.getSize().getX() + 10.0, 26.0))
         .setOriginAndAlign(Relative.LEFT)
         .setPos(new V3(10.0, 0.0))
         .setColor(positionColor)
         .addChild(new AbstractElement[]{positionText});
      if (!topMenu.containsCacheFakeGameProfile(playerId)) {
         topMenu.addCacheFakeGameProfile(playerId, EntityUtil.createFakeGameProfile(textures));
      }

      GameProfile profile = topMenu.getCacheFakeGameProfile(playerId);
      PlayerHead head = new PlayerHead(profile).setSize(new V3(44.0, 44.0));
      Mask headMask = new Mask().setCarveSize(2.0).setSize(new V3(44.0, 44.0)).addChild(new AbstractElement[]{head});
      PlayerRankComponent groupCarved = new PlayerRankComponent(prefix);
      Text nickText = new Text().setValue(nick);
      VerticalLayout playerNameInfo = new VerticalLayout().setSpacing(6.0).addChild(new AbstractElement[]{groupCarved, nickText});
      HorizontalLayout playerInfo = new HorizontalLayout()
         .setSpacing(12.0)
         .setOriginAndAlign(Relative.LEFT)
         .setPos(new V3(80.0, 0.0))
         .addChild(new AbstractElement[]{headMask, playerNameInfo});
      Text countText = new Text().setValue(value).setOriginAndAlign(Relative.RIGHT).setPos(new V3(-10.0, 0.0));
      this.addChild(new AbstractElement[]{positionCarved, playerInfo, countText});
      this.registerEvent(
         HoverEvent.class, event -> this.smoothChangeColor(event.isHover() ? Palette.getHoverColor(this.backgroundColor) : this.backgroundColor, 0.13, true)
      );
      this.registerEvent(MouseLeftClickEvent.class, event -> {
         SoundPlayer.play(Sound.RANDOM_CLICK, 0.6F, 1.0F);
         topMenu.getPlayerStatisticMenu().openMenu(playerId);
      });
   }
}
