package dev.matswuuu.wada.menu.donate.element.item;

import dev.matswuuu.wada.menu.donate.data.BannerData;
import dev.matswuuu.wada.menu.donate.DonateMenu;
import dev.matswuuu.wada.menu.donate.element.TagLayout;
import dev.matswuuu.wada.util.ImageUtil;
import gg.cristalix.enginex.element.button.AbstractButton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.element.*;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.event.input.MouseLeftReleaseEvent;
import gg.cristalix.enginex.event.tick.PreRenderEvent;
import gg.cristalix.enginex.render.util.GLUtils;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.color.palette.C7xColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.V3;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.ArrayList;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.selector.Switcher;
import gg.cristalix.enginex.element.Image;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import lombok.var;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BannerElement extends AbstractDonateElement {

    Image image;
    TagLayout tagsLayout;
    HorizontalLayout bannerButtonLayout;
    VerticalLayout textLayout;
    CarvedRectangle textCarved;

    @NonFinal
    BannerData bannerData;

    public BannerElement(DonateMenu donateMenu) {
        super(donateMenu);

        val donateSettings = donateMenu.getDonateSettings();
        val imageSize = donateSettings.getSpecial().isEmpty() ? new V3(1_184, 300) : new V3(820, 370);

        textLayout = new VerticalLayout()
                .setSpacing(14)
                .setPos(new V3(14, 14));
        textCarved = new CarvedRectangle()
                .setCarveCorners(false, false, true, true)
                .setColor(Palette.BLACK_62)
                .setSize(new V3(imageSize.getX(), 0))
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .addChild(textLayout);
        tagsLayout = new TagLayout(new ArrayList<>(), 270);
        tagsLayout.setPos(new V3(14, 14));

        val banners = donateSettings.getBanners();
        bannerButtonLayout = new HorizontalLayout()
                .setSpacing(8)
                .setPos(new V3(14, -14))
                .setOriginAndAlign(Relative.BOTTOM_LEFT)
                .setEnabled(!banners.isEmpty());
        image = new Image()
                .setCarveSize(4)
                .setOutline(2)
                .setOutlineColor(Palette.GRAY_28)
                .setSize(imageSize);

        val bannerButtonColor = new ButtonColor(C7xColor.BLACK_62, C7xColor.BLUE_LIGHT, C7xColor.BLUE_MIDDLE, C7xColor.BLUE);
        var index = 0;
        for (val bannerData : banners) {
            val bannerButton = new Button(bannerButtonColor)
                    .setId(String.format("%s-button", index))
                    .setText(String.valueOf(index + 1))
                    .setSize(new V3(40, 40));
            bannerButton.registerEvent(ButtonLeftActionEvent.class, event -> {
                selectBanner(bannerData);
                bannerButtonLayout.getChildren().forEach(child -> ((Button) child).setActive(true));
                bannerButton.setActive(false);
            });
            bannerButtonLayout.addChild(bannerButton);

            if (index++ == 0) {
                bannerButton.fireEvent(new ButtonLeftActionEvent(bannerButton));
            }
        }

        val changePeriod = donateSettings.getBannerChangePeriod();
        if (!changePeriod.isNegative()) {
            Enginex.getTimerManager().every(changePeriod.getSeconds(), self -> {
                var currentIndex = banners.indexOf(bannerData);
                currentIndex = currentIndex + 1 == banners.size() ? 0 : currentIndex + 1;
                val bannerButton = getElementById(String.format("%s-button", currentIndex), Button.class);
                bannerButton.fireEvent(new ButtonLeftActionEvent(bannerButton));
            });
        }

        textCarved.setPos(new V3(0, textCarved.getSize().getY()));
        setSize(imageSize);
        setOriginAndAlign(Relative.CENTER);
        addChild(image, textCarved, bannerButtonLayout);
    }

    @Override
    protected void registerEvents() {
        super.registerEvents();
        registerEvent(MouseLeftReleaseEvent.class, event -> {
            val clickValue = bannerData.getClickValue();
            if (clickValue == null) return;

            switch (bannerData.getClickAction()) {
                case OPEN_URL:
                    try {
                        Enginex.getMinecraft().openUrl(new URL((String) clickValue));
                    } catch (MalformedURLException e) {
                        throw new RuntimeException(e);
                    }
                    break;
                case OPEN_CATEGORY:
                    val index = ((Double) clickValue).intValue();
                    if (donateMenu.getCategorySwitcher().getSelected() != index) {
                        donateMenu.openCategory(index);
                    }
                    break;
                case OPEN_ITEM:
                    donateMenu.openItem((String) clickValue);
                    break;
            }
        });
        registerEvent(PreRenderEvent.class, event -> {
            if (donateMenu.getTopOpenedModal() != null) return;

            val mouseV3 = GLUtils.getMousePos();
            val hover = getHover2d(mouseV3.getX(), mouseV3.getY());
            if (Animation.hasAnimation(textCarved, "simple_position")) return;

            if (hover && !textCarved.getPos().equals(new V3(0, 0))) {
                SimpleAnimation.playPosition(
                        textCarved,
                        new V3(0, 0),
                        Animation.DEFAULT_ANIMATION_SPEED,
                        Animation.DEFAULT_OUT_ANIMATION
                );
                bannerButtonLayout.setPos(new V3(-14, -14))
                        .setOriginAndAlign(Relative.BOTTOM_RIGHT);
            } else if (!hover && textCarved.getPos().equals(new V3(0, 0))) {
                SimpleAnimation.playPosition(
                        textCarved,
                        new V3(0, textCarved.getSize().getY()),
                        Animation.DEFAULT_ANIMATION_SPEED,
                        Animation.DEFAULT_IN_ANIMATION
                );
                bannerButtonLayout.setPos(new V3(14, -14))
                        .setOriginAndAlign(Relative.BOTTOM_LEFT);
            }
        });
    }

    private static boolean isEmpty(String string) {
        return string == null || string.isEmpty();
    }

    public void selectBanner(BannerData bannerData) {
        this.bannerData = bannerData;

        Animation.play(image, "alpha", Animation.DEFAULT_ANIMATION_SPEED, Animation.DEFAULT_IN_ANIMATION, (e, progress) -> e.setAlpha(1 - progress))
                .playAfter(0, (e, p) -> ImageUtil.setTexture(image, bannerData.getImage()))
                .playAfter(Animation.DEFAULT_ANIMATION_SPEED, AbstractElement::setAlpha);
        tagsLayout.setTags(bannerData.getTags());

        textLayout.clearChildren();
        val type = bannerData.getType();
        if (!isEmpty(type)) {
            val text = new Text(type);
            textLayout.addChild(text);
        }

        val title = bannerData.getTitle();
        if (!isEmpty(title)) {
            val text = new Text(title)
                    .setScale(1.24);
            textLayout.addChild(text);
        }

        val description = bannerData.getDescription();
        if (!isEmpty(description)) {
            val text = new Text(description)
                    .setAutoSkip(700);
            textLayout.addChild(text);
        }

        textCarved.setSizeY(textLayout.getSize().getY() + 28);
    }

}
