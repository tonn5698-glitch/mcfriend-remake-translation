package net.donila.friend.client.compat;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.screen.ingame.PlayerScreenHandler;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Замена DrawContext из 1.20+ для 1.16.5.
 *
 * <p>В 1.16.5 рисование идёт через {@link MatrixStack} и статические методы
 * {@link DrawableHelper}. Шим держит привычные имена методов, чтобы экраны
 * мода (11 файлов, ~250 вызовов) не переписывать построчно.
 */
public class DrawContext {
    private final MinecraftClient client;
    private final MatrixStack matrices;
    private final ItemRenderer itemRenderer;

    public DrawContext(MinecraftClient client, MatrixStack matrices) {
        this.client = client;
        this.matrices = matrices;
        this.itemRenderer = client.getItemRenderer();
    }

    public MatrixStack getMatrices() {
        return this.matrices;
    }

    public MinecraftClient getClient() {
        return this.client;
    }

    // --- заливка и рамки -------------------------------------------------

    public void fill(int x1, int y1, int x2, int y2, int color) {
        DrawableHelper.fill(this.matrices, x1, y1, x2, y2, color);
    }

    public void drawBorder(int x, int y, int width, int height, int color) {
        this.fill(x, y, x + width, y + 1, color);
        this.fill(x, y + height - 1, x + width, y + height, color);
        this.fill(x, y + 1, x + 1, y + height - 1, color);
        this.fill(x + width - 1, y + 1, x + width, y + height - 1, color);
    }

    // --- текстуры --------------------------------------------------------

    public void drawTexture(Identifier texture, int x, int y, int u, int v, int width, int height) {
        this.client.getTextureManager().bindTexture(texture);
        DrawableHelper.drawTexture(this.matrices, x, y, u, v, width, height, 256, 256);
    }

    public void drawTexture(Identifier texture, int x, int y, int u, int v, int width, int height, int textureWidth, int textureHeight) {
        this.client.getTextureManager().bindTexture(texture);
        DrawableHelper.drawTexture(this.matrices, x, y, u, v, width, height, textureWidth, textureHeight);
    }

    public void drawGuiTexture(Identifier texture, int x, int y, int width, int height) {
        this.drawTexture(texture, x, y, 0, 0, width, height, width, height);
    }

    public void drawGuiTexture(Identifier texture, int x, int y, int u, int v, int width, int height) {
        this.drawTexture(texture, x, y, u, v, width, height);
    }

    public void drawGuiTexture(Identifier texture, int x, int y, int u, int v, int width, int height, int textureWidth, int textureHeight) {
        this.drawTexture(texture, x, y, u, v, width, height, textureWidth, textureHeight);
    }

    /** Спрайт из атласа блоков (в моде используется только он). */
    public void drawSprite(int x, int y, int u, int v, int width, int height, Sprite sprite) {
        this.client.getTextureManager().bindTexture(PlayerScreenHandler.BLOCK_ATLAS_TEXTURE);
        DrawableHelper.drawTexture(this.matrices, x, y, u, v, width, height, 256, 256);
    }

    // --- текст -----------------------------------------------------------

    public void drawText(TextRenderer renderer, Text text, int x, int y, int color, boolean shadow) {
        if (shadow) {
            renderer.drawWithShadow(this.matrices, text, x, y, color);
        } else {
            renderer.draw(this.matrices, text, x, y, color);
        }
    }

    public void drawTextWithShadow(TextRenderer renderer, Text text, int x, int y, int color) {
        renderer.drawWithShadow(this.matrices, text, x, y, color);
    }

    public void drawCenteredTextWithShadow(TextRenderer renderer, Text text, int centerX, int y, int color) {
        renderer.drawWithShadow(this.matrices, text, centerX - renderer.getWidth(text) / 2, y, color);
    }

    // --- предметы и подсказки --------------------------------------------

    public void drawItem(ItemStack stack, int x, int y) {
        this.itemRenderer.renderInGui(stack, x, y);
    }

    public void drawTooltip(TextRenderer renderer, List<Text> lines, int x, int y) {
        if (this.client.currentScreen != null) {
            this.client.currentScreen.renderTooltip(this.matrices, lines, x, y);
        }
    }

    // --- прочее ----------------------------------------------------------

    public void setShaderColor(float red, float green, float blue, float alpha) {
        RenderSystem.setShaderColor(red, green, blue, alpha);
    }

    public void enableScissor(int x1, int y1, int x2, int y2) {
        double scale = this.client.getWindow().getScaleFactor();
        int height = this.client.getWindow().getHeight();
        RenderSystem.enableScissor((int) (x1 * scale), (int) (height - y2 * scale),
                (int) ((x2 - x1) * scale), (int) ((y2 - y1) * scale));
    }

    public void disableScissor() {
        RenderSystem.disableScissor();
    }
}
