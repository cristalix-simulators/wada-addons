package dev.matswuuu.wada;

import dev.xdark.clientapi.opengl.GlStateManager;
import dev.xdark.clientapi.render.BufferBuilder;
import dev.xdark.clientapi.render.DefaultVertexFormats;
import dev.xdark.clientapi.render.Tessellator;
import dev.xdark.clientapi.resource.ResourceLocation;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.color.util.ColorUtil;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.manager.InteractionManager;
import gg.cristalix.enginex.math.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.HashMap;
import java.util.Map;


@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class DungeonText extends Container {
    
    private static final Map<Character, SymbolData> symbolMap = new HashMap<>();

    String content;
    double lineHeight;
    Color colorContent;
    V3 scaleContent;

    static {
        symbolMap.put(' ', new SymbolData(32, 32, 6D));
        symbolMap.put('А', new SymbolData(0, 0, 13D));
        symbolMap.put('Б', new SymbolData(1, 0, 13D));
        symbolMap.put('В', new SymbolData(2, 0, 13D));
        symbolMap.put('Г', new SymbolData(3, 0, 13D));
        symbolMap.put('Д', new SymbolData(4, 0, 18D));
        symbolMap.put('Е', new SymbolData(5, 0, 13D));
        symbolMap.put('Ё', new SymbolData(6, 0, 13D));
        symbolMap.put('Ж', new SymbolData(7, 0, 20D));
        symbolMap.put('З', new SymbolData(8, 0, 13D));
        symbolMap.put('И', new SymbolData(9, 0, 14D));
        symbolMap.put('Й', new SymbolData(10, 0, 14D));
        symbolMap.put('К', new SymbolData(11, 0, 13D));
        symbolMap.put('Л', new SymbolData(12, 0, 14D));
        symbolMap.put('М', new SymbolData(13, 0, 18D));
        symbolMap.put('Н', new SymbolData(14, 0, 13D));
        symbolMap.put('О', new SymbolData(15, 0, 13D));
        symbolMap.put('П', new SymbolData(16, 0, 13D));
        symbolMap.put('Р', new SymbolData(17, 0, 13D));
        symbolMap.put('С', new SymbolData(18, 0, 11D));
        symbolMap.put('Т', new SymbolData(19, 0, 13D));
        symbolMap.put('У', new SymbolData(20, 0, 13D));
        symbolMap.put('Ф', new SymbolData(21, 0, 20D));
        symbolMap.put('Х', new SymbolData(22, 0, 13D));
        symbolMap.put('Ц', new SymbolData(23, 0, 14D));
        symbolMap.put('Ч', new SymbolData(24, 0, 13D));
        symbolMap.put('Ш', new SymbolData(25, 0, 20D));
        symbolMap.put('Щ', new SymbolData(26, 0, 21D));
        symbolMap.put('Ъ', new SymbolData(27, 0, 16D));
        symbolMap.put('Ы', new SymbolData(28, 0, 20D));
        symbolMap.put('Ь', new SymbolData(29, 0, 13D));
        symbolMap.put('Э', new SymbolData(30, 0, 13D));
        symbolMap.put('Ю', new SymbolData(31, 0, 20D));
        symbolMap.put('Я', new SymbolData(32, 0, 13D));
        symbolMap.put('A', new SymbolData(0, 1, 13D));
        symbolMap.put('B', new SymbolData(1, 1, 13D));
        symbolMap.put('C', new SymbolData(2, 1, 11D));
        symbolMap.put('D', new SymbolData(3, 1, 13D));
        symbolMap.put('E', new SymbolData(4, 1, 13D));
        symbolMap.put('F', new SymbolData(5, 1, 13D));
        symbolMap.put('G', new SymbolData(6, 1, 13D));
        symbolMap.put('H', new SymbolData(7, 1, 13D));
        symbolMap.put('I', new SymbolData(8, 1, 6D));
        symbolMap.put('J', new SymbolData(9, 1, 13D));
        symbolMap.put('K', new SymbolData(10, 1, 13D));
        symbolMap.put('L', new SymbolData(11, 1, 11D));
        symbolMap.put('M', new SymbolData(12, 1, 18D));
        symbolMap.put('N', new SymbolData(13, 1, 14D));
        symbolMap.put('O', new SymbolData(14, 1, 13D));
        symbolMap.put('P', new SymbolData(15, 1, 13D));
        symbolMap.put('Q', new SymbolData(16, 1, 13D));
        symbolMap.put('R', new SymbolData(17, 1, 13D));
        symbolMap.put('S', new SymbolData(18, 1, 13D));
        symbolMap.put('T', new SymbolData(19, 1, 13D));
        symbolMap.put('U', new SymbolData(20, 1, 13D));
        symbolMap.put('V', new SymbolData(21, 1, 13D));
        symbolMap.put('W', new SymbolData(22, 1, 18D));
        symbolMap.put('X', new SymbolData(23, 1, 13D));
        symbolMap.put('Y', new SymbolData(24, 1, 13D));
        symbolMap.put('Z', new SymbolData(25, 1, 13D));
        symbolMap.put('1', new SymbolData(0, 2, 9D));
        symbolMap.put('2', new SymbolData(1, 2, 13D));
        symbolMap.put('3', new SymbolData(2, 2, 13D));
        symbolMap.put('4', new SymbolData(3, 2, 13D));
        symbolMap.put('5', new SymbolData(4, 2, 13D));
        symbolMap.put('6', new SymbolData(5, 2, 13D));
        symbolMap.put('7', new SymbolData(6, 2, 13D));
        symbolMap.put('8', new SymbolData(7, 2, 13D));
        symbolMap.put('9', new SymbolData(8, 2, 13D));
        symbolMap.put('0', new SymbolData(9, 2, 13D));
        symbolMap.put('>', new SymbolData(0, 3, 13D));
        symbolMap.put('<', new SymbolData(1, 3, 13D));
        symbolMap.put('[', new SymbolData(2, 3, 9D));
        symbolMap.put(']', new SymbolData(3, 3, 9D));
        symbolMap.put('{', new SymbolData(4, 3, 11D));
        symbolMap.put('}', new SymbolData(5, 3, 11D));
        symbolMap.put('|', new SymbolData(6, 3, 6D));
        symbolMap.put('~', new SymbolData(7, 3, 11D));
        symbolMap.put('.', new SymbolData(8, 3, 6D));
        symbolMap.put(',', new SymbolData(9, 3, 6D));
        symbolMap.put('/', new SymbolData(10, 3, 16D));
        symbolMap.put('?', new SymbolData(11, 3, 14D));
        symbolMap.put('\\', new SymbolData(12, 3, 16D));
        symbolMap.put('"', new SymbolData(13, 3, 14D));
        symbolMap.put('’', new SymbolData(14, 3, 6D));
        symbolMap.put(';', new SymbolData(15, 3, 6D));
        symbolMap.put(':', new SymbolData(16, 3, 6D));
        symbolMap.put('!', new SymbolData(17, 3, 6D));
        symbolMap.put('@', new SymbolData(18, 3, 21D));
        symbolMap.put('#', new SymbolData(19, 3, 16D));
        symbolMap.put('$', new SymbolData(20, 3, 13D));
        symbolMap.put('%', new SymbolData(21, 3, 16D));
        symbolMap.put('^', new SymbolData(22, 3, 9D));
        symbolMap.put('&', new SymbolData(23, 3, 16D));
        symbolMap.put('*', new SymbolData(24, 3, 13D));
        symbolMap.put('(', new SymbolData(25, 3, 13D));
        symbolMap.put(')', new SymbolData(26, 3, 13D));
        symbolMap.put('-', new SymbolData(27, 3, 9D));
        symbolMap.put('+', new SymbolData(28, 3, 11D));
        symbolMap.put('_', new SymbolData(29, 3, 18D));
        symbolMap.put('=', new SymbolData(30, 3, 11D));
        symbolMap.put('\ue1a3', new SymbolData(0, 4, 16D));
        symbolMap.put('\ue0f7', new SymbolData(1, 4, 16D));
    }

    public DungeonText(String text) {
        this.content = text.toUpperCase();
        this.lineHeight = 5D;
        this.colorContent = Palette.WHITE;
        this.scaleContent = new V3(3, 3);
    }

    private void drawTextures(BufferBuilder vertexBuffer, double x, double y, double xw, double yh,
                              double u, double v, double uw, double vh,
                              int r, int g, int b, double a, boolean shadow) {
        float precision = 9.313226E-10F;
        int alpha = (int) Math.round(255 * a);

        if (shadow) {
            int tonality = 12;
            int red = r - r / 16 * tonality;
            int green = g - g / 16 * tonality;
            int blue = b - b / 16 * tonality;
            double sp = scaleContent.getX() / 2D;

            vertexBuffer.pos(x + sp, y + yh + sp, 0D).tex(u * precision, (v + vh) * precision).color(red, green, blue, alpha).endVertex();
            vertexBuffer.pos(x + xw + sp, y + yh + sp, 0D).tex((u + uw) * precision, (v + vh) * precision).color(red, green, blue, alpha).endVertex();
            vertexBuffer.pos(x + xw + sp, y + sp, 0D).tex((u + uw) * precision, v * precision).color(red, green, blue, alpha).endVertex();
            vertexBuffer.pos(x + sp, y + sp, 0D).tex(u * precision, v * precision).color(red, green, blue, alpha).endVertex();
        }

        vertexBuffer.pos(x, y + yh, 0D).tex(u * precision, (v + vh) * precision).color(r, g, b, alpha).endVertex();
        vertexBuffer.pos(x + xw, y + yh, 0D).tex((u + uw) * precision, (v + vh) * precision).color(r, g, b, alpha).endVertex();
        vertexBuffer.pos(x + xw, y, 0D).tex((u + uw) * precision, v * precision).color(r, g, b, alpha).endVertex();
        vertexBuffer.pos(x, y, 0D).tex(u * precision, v * precision).color(r, g, b, alpha).endVertex();
    }

    @Override
    public void postRender(double partialTicks, double mouseX, double mouseY, boolean isInteractive, InteractionManager interactionManager) {
        if (content.isEmpty()) return;

        double imgX = 858D;
        double imgY = 858D;

        GlStateManager.enableBlend();
        val resourceLocation = ResourceLocation.of("wada", "dungeon-font");
        Enginex.getClientApi().renderEngine().bindTexture(resourceLocation);
        Tessellator tessellate = Enginex.getClientApi().tessellator();
        BufferBuilder vertexBuffer = tessellate.getBufferBuilder();

        V3 realScale = new V3(scaleContent.getX() / 2D, scaleContent.getY() / 2D, 0D);
        int precision = 1073741824;
        double spacing = 2D * realScale.getX();
        double lineScale = lineHeight * realScale.getY();
        double sizeBox = 26D;
        double scaleSizeY = sizeBox * realScale.getY();

        double maxSymbolX = 0D;
        double nextSymbolX = 0D;
        double nextSymbolY = 0D;

        GlStateManager.depthMask(false);
        vertexBuffer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);

        StringBuilder lastColor = new StringBuilder();
        int nextGetColor = 0;
        char[] chars = content.toCharArray();

        for (char c : chars) {
            if (nextGetColor == -1) {
                lastColor = new StringBuilder((c == 'R') ? "" : "§" + c);
                nextGetColor = 0;
            } else if (nextGetColor > 0) {
                if (nextGetColor == 6) {
                    lastColor = new StringBuilder("¨");
                }
                lastColor.append(c);
                nextGetColor--;
            } else if (c == '§') {
                nextGetColor = -1;
            } else if (c == '¨') {
                nextGetColor = 6;
            } else if (c == '\n') {
                nextSymbolY += lineScale + scaleSizeY;
                maxSymbolX = Math.max(maxSymbolX, nextSymbolX);
                nextSymbolX = 0D;
            } else {
                SymbolData data = symbolMap.getOrDefault(c, new SymbolData(32, 32, 6D));
                double charX = data.getIndex() * sizeBox;
                double charY = data.getLine() * sizeBox;
                double sizeX = data.getSymbolSize();
                double scaleSizeX = sizeX * realScale.getX();
                double fromX = Math.max(0D, charX / imgX);
                double fromY = Math.max(0D, charY / imgY);

                V3 fromV2 = new V3(fromX, fromY);
                V3 sizeV2 = new V3(sizeX / imgX, sizeBox / imgY);

                if (nextSymbolX != 0D) nextSymbolX += spacing;

                int r = colorContent.getIntR();
                int g = colorContent.getIntG();
                int b = colorContent.getIntB();
                double alpha = colorContent.getAlpha();

                if (lastColor.length() > 0) {
                    String last = lastColor.toString().toLowerCase();
                    Color colorLast = colorContent;
                    if (lastColor.toString().startsWith("§")) {
                        colorLast = ColorUtil.getMinecraftColor(last);
                    } else if (lastColor.toString().startsWith("¨")) {
                        colorLast = ColorUtil.fromHexString(last.replace("¨", ""), 0D);
                    }

                    r = colorLast.getIntR();
                    g = colorLast.getIntG();
                    b = colorLast.getIntB();
                }

                drawTextures(vertexBuffer, nextSymbolX, nextSymbolY, scaleSizeX, scaleSizeY,
                        fromV2.getX() * precision, fromV2.getY() * precision,
                        sizeV2.getX() * precision, sizeV2.getY() * precision,
                        r, g, b, alpha, false);

                nextSymbolX += scaleSizeX;
            }
        }

        tessellate.draw();
        GlStateManager.depthMask(true);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();

        double xShadow = false ? realScale.getX() : 0D;
        if (getSize().getX() != nextSymbolX + xShadow) {
            setSizeX(nextSymbolX + xShadow);
        }

        if (getSize().getY() != nextSymbolY + scaleSizeY) {
            setSizeY(nextSymbolY + scaleSizeY);
        }
    }
}