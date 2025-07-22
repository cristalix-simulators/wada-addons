package dev.matswuuu.wada.menu;

import dev.matswuuu.wada.AbstractModule;
import dev.xdark.clientapi.event.chat.ChatSend;
import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.ScaledResolution;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.animation.easing.EasingFunc;
import gg.cristalix.enginex.animation.simple.SimpleAnimation;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.mask.Mask;
import gg.cristalix.enginex.element.screen.type.GuiScreen;
import gg.cristalix.enginex.event.tick.PostRenderEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.math.util.MathUtil;
import gg.cristalix.enginex.render.context.type.Overlay;
import gg.cristalix.enginex.render.effect.SimpleDrawer;
import lombok.val;
import org.lwjgl.opengl.GL11;

public class Test extends AbstractModule {

    double alpha;

    private V3 getSize() {
        ScaledResolution resolution = Enginex.getClientApi().resolution();

        double scaledWidth = Enginex.getMinecraft().getDisplayWidth();
        double scaledHeight = Enginex.getMinecraft().getDisplayHeight();
        double scaleFactor = 0;

        while (scaledWidth - (1920 * scaleFactor) >= 480 && scaledHeight - (1080 * scaleFactor) >= 270) {
            scaleFactor += 0.25;
        }

        if (scaleFactor < 1) scaleFactor += 0.25;

        V3 scale = new V3(scaleFactor, scaleFactor, scaleFactor)
                .divide(resolution.getScaleFactor());
        return new V3(resolution.getScaledWidth_double() * (1 / scale.getX()), resolution.getScaledHeight_double() * (1 / scale.getY()), 0);
    }

    private <T extends AbstractElement<T>> void playPulseAnimation(T element) {
        val size = element.getSize();
        SimpleAnimation.playSize(element, size.add(new V3(14, 14)), 0.36, EasingFunc.EASE_OUT_CUBIC)
                .onComplete(e -> SimpleAnimation.playSize(e, size, 0.36, EasingFunc.EASE_IN_CUBIC).onComplete(this::playPulseAnimation));
    }

    public void drawBackground() {
        GlStateManager.disableAlpha();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
        Palette.BLACK.alpha(alpha).apply();

        val size = getSize();
        SimpleDrawer.drawRect(-10, -10, size.getX() + 40, size.getY() + 40);
        GlStateManager.color(1, 1, 1, 1);
        Palette.WHITE.apply();
    }

    @Override
    public void init() {
        val element = new CarvedRectangle()
                .setSize(new V3(200, 200))
                .setColor(Palette.GREY_DARK_62)
                .setOriginAndAlign(Relative.LEFT);
        val scr = new GuiScreen().addChild(element);

        Enginex.registerEvent(ChatSend.class, event -> {
            scr.open();

            val mask = new Mask();
            mask.setSize(new V3(10_000, 10_000))
                    .setOriginAndAlign(Relative.CENTER)
                    .setOutlineColor(Palette.BLUE);

//            mask.registerEvent(PostRenderEvent.class, e -> drawBackground());

            element.addChild(mask);

            val originalSize = mask.getSize();
            Animation.play(mask, "size", 0.5, 0.03, Animation.DEFAULT_OUT_ANIMATION, (e, progress) -> {
                e.setSize(MathUtil.calculateDifference(originalSize, element.getSize(), progress));
                alpha = 0.86 * progress;
            }).onComplete(this::playPulseAnimation);
            });
    }

    @Override
    public void load() {

    }

    @Override
    public void unload() {

    }

}
