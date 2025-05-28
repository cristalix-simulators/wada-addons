package dev.matswuuu.wada.menu.battlepass.element.reward;

import dev.matswuuu.wada.menu.battlepass.data.BattlePassItem;
import dev.matswuuu.wada.menu.battlepass.element.tooltip.P13nTooltip;
import dev.matswuuu.wada.util.ImageUtil;
import dev.matswuuu.wada.util.WadaUtil;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.item.TooltipFlag;
import dev.xdark.clientapi.nbt.NBTTagCompound;
import dev.xdark.clientapi.nbt.NBTTagString;
import dev.xdark.clientapi.resource.ResourceLocation;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.player.PlayerModel;
import gg.cristalix.enginex.event.HoverEvent;
import gg.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import gg.cristalix.enginex.event.tick.PostRenderEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.event.tick.PreTransformEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.tooltip.custom.data.TooltipData;
import gg.cristalix.enginex.render.util.GLUtils;
import gg.cristalix.enginex.sound.Sound;
import gg.cristalix.enginex.sound.SoundPlayer;
import gg.cristalix.enginex.util.EntityUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BattlePassItemElement extends CarvedRectangle {

    boolean canCollect;

    public BattlePassItemElement(BattlePassItem item,
                                 boolean canCollect,
                                 boolean collected) {
        this.canCollect = canCollect && item.getItem() != null;

        val itemRender = new ItemRender()
                .setSize(new V3(100, 100))
                .setPos(new V3(14, 14));

        setColor(Palette.GREY_DARK_62);
        setSize(new V3(128, 128));
        setOriginAndAlign(Relative.CENTER);
        addChild(itemRender);

        if (item.getItem() == null) {
            val emptyItem = ItemStack.of(Item.of(337), 1, 0);
            emptyItem.setTagInfo("other", NBTTagString.of("tochka"));
            itemRender.setItem(emptyItem);
        } else {
            val itemStack = item.getItem();
            itemRender.setItem(itemStack);

            val nbt = itemStack.getTagCompound();
            if (nbt != null && nbt.hasKey("p13nModelId")) {
                val tooltip = new P13nTooltip(itemStack);
                addChild(tooltip);
                registerEvent(HoverEvent.class, event -> tooltip.setEnabled(event.isHover()));
            } else {
                registerEvent(PostRenderEvent.class, event -> {
                    if (!isHover) return;
                    val tooltipData = TooltipData.builder()
                            .lines(itemStack.getTooltip(Enginex.getPlayer(), TooltipFlag.NORMAL))
                            .build();
                    Enginex.getCustomTooltip().render(tooltipData);
                });
            }

            val color = item.getColor();
            if (color != null) {
                setColor(color);
            }
        }

        if (this.canCollect) {
            setColor(Palette.BLUE_62);
        } else if (!canCollect) {
            val emojiText = new Text(collected ? "\uE0EB" : "\uE0F4")
                    .setScale(1.2)
                    .setPos(new V3(8, -8))
                    .setOriginAndAlign(Relative.TOP_RIGHT);
            addChild(emojiText);
        }

        registerEvents();
    }

    private void registerEvents() {
        val color = getColor();
        registerEvent(HoverEvent.class, event -> {
            if (!canCollect) return;
            val target = event.isHover() ? Palette.getHoverColor(color) : color;
            smoothChangeColor(target, Animation.DEFAULT_ANIMATION_SPEED);
        });
    }

}
