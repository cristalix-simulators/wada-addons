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
import gg.cristalix.enginex.color.palette.MinecraftColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.AbstractCarvedRectangle;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.item.ItemRender;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.mask.Mask;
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
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BattlePassItemElement extends CarvedRectangle {

    ItemRender itemRender;
    boolean canCollect;

    public BattlePassItemElement(BattlePassItem item,
                                 boolean canCollect,
                                 boolean collected) {
        this.canCollect = canCollect && item.getItem() != null && !collected;

        val tierText = new Text()
                .setColor(MinecraftColor.MINECRAFT_7)
                .setPos(new V3(8, 8));
        val stateText = new Text()
                .setPos(new V3(-8, 8))
                .setOriginAndAlign(Relative.TOP_RIGHT);

        itemRender = new ItemRender()
                .setSize(new V3(84, 84))
                .setOriginAndAlign(Relative.CENTER);
        val itemRenderLayout = new VerticalLayout()
                .setInset(4)
                .setOutlineGradientHeight(0.32)
                .setOutlineGradientColor(item.getColor())
                .setPos(new V3(0, 10 + 84 / 2D))
                .setOrigin(Relative.CENTER)
                .setAlign(Relative.TOP)
                .addChild(itemRender);

        val amountText = new Text()
                .setColor(MinecraftColor.MINECRAFT_7)
                .setPos(new V3(0, -14))
                .setOriginAndAlign(Relative.BOTTOM);

        setCarveSize(0);
        setColor(Palette.WHITE_0);
        setOutlineColor(Palette.getOutlineColor(Palette.GREY_DARK_62));
        setSize(new V3(140, 130));
        setOriginAndAlign(Relative.CENTER);
        addChild(tierText, stateText, itemRenderLayout, amountText);

        if (collected) {
            stateText.setValue("\uE0EB");
        } else if (!canCollect) {
            stateText.setValue("\uE0F4");
        }

        if (item.getItem() == null) {
            val emptyItem = ItemStack.of(Item.of(337), 1, 0);
            emptyItem.setTagInfo("other", NBTTagString.of("tochka"));
            itemRender.setItem(emptyItem);

            amountText.setValue("\uE0EC");
        } else {
            val itemStack = item.getItem();
            itemRender.setItem(itemStack);

            val nbt = itemStack.getTagCompound();

            val amount = nbt == null ? 1 : Math.max(1, nbt.getInteger("amount"));
            amountText.setValue(amount + " шт.");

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
        }

        registerEvents();
    }

    private void registerEvents() {
        val color = getColor();
        registerEvent(HoverEvent.class, event -> {
            val hover = event.isHover();
            if (!canCollect && hover) return;
            val target = hover ? Palette.getHoverColor(color) : color;
            smoothChangeColor(target, Animation.DEFAULT_ANIMATION_SPEED);
        });
    }

}
