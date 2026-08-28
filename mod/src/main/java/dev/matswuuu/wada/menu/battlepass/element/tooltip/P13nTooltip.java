package dev.matswuuu.wada.menu.battlepass.element.tooltip;

import com.mojang.authlib.GameProfile;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.item.TooltipFlag;
import dev.xdark.clientapi.nbt.NBTTagCompound;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.player.PlayerModel;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.event.tick.PreTransformEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.util.GLUtils;
import gg.cristalix.enginex.util.EntityUtil;

import java.util.UUID;

public class P13nTooltip extends CarvedRectangle {

    public P13nTooltip(ItemStack itemStack) {
        NBTTagCompound nbt = itemStack.getTagCompound();
        UUID p13nModelId = UUID.fromString(nbt.getString("p13nModelId"));
        EntityPlayer playerEntity = EntityUtil.createFakeEntityPlayer();
        Enginex.getClientApi().p13nProvider().enableModel(playerEntity, p13nModelId);
        GameProfile gameProfile = Enginex.getPlayer().getPlayerInfo().getGameProfile();
        EntityUtil.updateProperties(playerEntity, gameProfile);

        PlayerModel playerModel = new PlayerModel()
                .setScaleModel(144)
                .setEntityPlayer(playerEntity)
                .setPosition(new V3(0, -24))
                .setOriginAndAlign(Relative.BOTTOM);

        setShadowSize(35);
        setColor(Palette.GRAY_DARK);
        setOutlineColor(Palette.GRAY_MIDDLE);
        setSize(new V3(340, 380));
        setPos(new V3(-10, 0));
        setOrigin(Relative.BOTTOM_RIGHT);
        setAlign(Relative.BOTTOM_LEFT);
        addChild(playerModel);
        setEnabled(false);

        registerEvent(PreRenderEvent.class, event -> GLUtils.disableScissor());

        Animation.play(playerModel, "rotation", 5, x -> x, (e, progress) -> {
            float yaw = (float) (360 * (progress - 0.5));
            e.setRotationYawHead(yaw);
            e.setRenderYawOffset(yaw);
            e.setPrevRenderYawOffset(yaw);
        }).setRepeat(true);
    }

}
