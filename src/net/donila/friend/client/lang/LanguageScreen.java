package net.donila.friend.client.lang;

import java.util.List;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.talk.LangPick;
import net.donila.friend.talk.Язык;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.LivingEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Chọn ngôn ngữ cho Borya: 7 vòng tròn quanh Borya, không dùng blur nền. Bản vẽ theo mockup 1600x720 (= 800x360 GUI). */
@Environment(EnvType.CLIENT)
public final class LanguageScreen extends Screen {
    private record Language(String code, String name, String greeting, Identifier flag) {}

    /** Thứ tự = ô: ô 0 (trên) Nga, ô 1 (trên-trái) Anh, ô 2 (trái) Việt. Các ô còn lại trống, chờ ngôn ngữ mới. */
    private static final List<Language> LANGUAGES = List.of(
        new Language("ru", "Русский", "Привет", McFriend.id("textures/gui/language/ru.png")),
        new Language("en", "English (US)", "Hello", McFriend.id("textures/gui/language/en.png")),
        new Language("vi", "Tiếng Việt", "Xin chào", McFriend.id("textures/gui/language/viet.png"))
    );

    /** Vị trí 7 ô, lệch so với tâm (800,360) của mockup, đơn vị px mockup (chia 2 để ra px GUI). */
    private static final int[][] SLOT_OFFSET = {
        {0, -265}, {-196, -177}, {-243, 38}, {195, -175}, {245, 40}, {-108, 208}, {111, 207}
    };
    private static final int SLOTS = SLOT_OFFSET.length;
    private static final Identifier CHOOSE = McFriend.id("textures/gui/language/choose.png");
    private static final int TILE = 48;
    private static final long OPEN_FADE_MS = 300L;
    private static final long TILE_STAGGER_MS = 85L;
    private static final long TILE_POP_MS = 420L;
    private static final int GOLD = 0xFFE3B341;
    private static final int INNER = 0xFF161616;

    private long openedAt;
    private long transitionAt = Long.MIN_VALUE;
    private int hovered = -1;
    private int chosen = -1;
    private BoryaEntity borya;

    public LanguageScreen() {
        super(Text.literal("Borya language"));
    }

    public static void renderChooseButton(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null || client.currentScreen != null || client.options.hudHidden) return;
        int size = 32;
        int x = context.getScaledWindowWidth() - size - 8;
        int y = context.getScaledWindowHeight() - size - 8;
        double mx = client.mouse.getX() * context.getScaledWindowWidth() / Math.max(1.0, client.getWindow().getWidth());
        double my = client.mouse.getY() * context.getScaledWindowHeight() / Math.max(1.0, client.getWindow().getHeight());
        boolean over = mx >= x && mx < x + size && my >= y && my < y + size;
        context.fill(x - 2, y - 2, x + size + 2, y + size + 2, over ? 0xCCFFFFFF : 0x88000000);
        context.drawTexture(CHOOSE, x, y, 0, 0, size, size, TILE, TILE);
    }

    public static void handleHudMouse(long window, int button, int action) {
        if (button != 0 || action != 1) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getWindow().getHandle() != window || client.player == null || client.world == null || client.currentScreen != null || client.options.hudHidden) return;
        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();
        double mx = client.mouse.getX() * width / Math.max(1.0, client.getWindow().getWidth());
        double my = client.mouse.getY() * height / Math.max(1.0, client.getWindow().getHeight());
        int x = width - 40;
        int y = height - 40;
        if (mx >= x && mx < x + 32 && my >= y && my < y + 32) {
            client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0f));
            client.setScreen(new LanguageScreen());
        }
    }

    /** Hệ số phóng theo cửa sổ: 1.0 khi GUI là 800x360 (mockup). */
    private double k() {
        return Math.max(0.6, Math.min(this.width / 800.0, this.height / 360.0));
    }

    private int slotX(int slot) {
        return this.width / 2 + (int)Math.round(SLOT_OFFSET[slot][0] / 2.0 * k());
    }

    private int slotY(int slot) {
        return this.height / 2 + (int)Math.round(SLOT_OFFSET[slot][1] / 2.0 * k());
    }

    private int ringRadius() {
        return Math.max(9, (int)Math.round(16 * k()));
    }

    private int slotAt(double mouseX, double mouseY) {
        int r = ringRadius() + 3;
        for (int i = 0; i < SLOTS; i++) {
            double dx = mouseX - slotX(i);
            double dy = mouseY - slotY(i);
            if (dx * dx + dy * dy <= (double)r * r) return i < LANGUAGES.size() ? i : -2;
        }
        return -1;
    }

    private static void fillCircle(DrawContext context, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int half = (int)Math.sqrt(Math.max(0, r * r - dy * dy));
            context.fill(cx - half, cy + dy, cx + half + 1, cy + dy + 1, color);
        }
    }

    @Override
    protected void init() {
        this.openedAt = Util.getMeasuringTimeMs();
        this.addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, b -> this.close())
            .dimensions(this.width / 2 - 100, this.height - 28, 200, 20).build());
        if (this.client != null && this.client.world != null) {
            this.borya = ModEntities.BORYA.create(this.client.world);
            if (this.borya != null) {
                this.borya.age = (int)(this.openedAt / 50L);
                this.borya.bodyYaw = this.borya.prevBodyYaw = 180.0f;
                this.borya.setYaw(180.0f);
                this.borya.prevYaw = 180.0f;
                this.borya.headYaw = this.borya.prevHeadYaw = 180.0f;
            }
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return transitionAt == Long.MIN_VALUE;
    }

    /** Không gọi renderBackground của vanilla (nó làm blur nền). Chỉ phủ màu tối trong suốt. */
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        long now = Util.getMeasuringTimeMs();
        double open = Math.min(1.0, Math.max(0.0, (now - openedAt) / (double)OPEN_FADE_MS));
        double fade = open * open * (3.0 - 2.0 * open);
        context.fill(0, 0, this.width, this.height, ((int)(0xB0 * fade) << 24));
        this.hovered = this.transitionAt == Long.MIN_VALUE ? this.slotAt(mouseX, mouseY) : chosen;
        if (this.hovered < 0 && this.transitionAt == Long.MIN_VALUE) this.hovered = -1;
        double k = this.k();

        context.getMatrices().push();
        context.getMatrices().translate(0, 0, 20);
        context.drawCenteredTextWithShadow(this.textRenderer, titleFor(this.hovered), this.width / 2, (int)Math.round(14 * k), 0xFFFFFF);

        if (this.borya != null) {
            double targetPx = 200.0 * k * open;
            float modelSize = (float)(targetPx / Math.max(0.1, this.borya.getHeight()));
            int feetY = (int)Math.round(this.height * 0.755);
            InventoryScreen.drawEntity(context, this.width / 2, feetY, modelSize,
                new Vector3f(), new Quaternionf().rotateZ((float)Math.PI), new Quaternionf(), (LivingEntity)this.borya);
        }

        int r = ringRadius();
        for (int i = 0; i < SLOTS; i++) {
            long elapsed = now - openedAt - 180L - (long)i * TILE_STAGGER_MS;
            double pop = Math.max(0.0, Math.min(1.0, elapsed / (double)TILE_POP_MS));
            pop = pop < 1.0 ? 1.0 - Math.pow(1.0 - pop, 3.0) : 1.0;
            if (pop <= 0) continue;
            int cx = slotX(i);
            int cy = slotY(i);
            boolean isLang = i < LANGUAGES.size();
            boolean over = isLang && this.hovered == i;
            int rr = Math.max(1, (int)Math.round(r * pop * (over ? 1.12 : 1.0)));
            if (over) fillCircle(context, cx, cy, rr + 2, 0xFFFFFFFF);
            fillCircle(context, cx, cy, rr, GOLD);
            fillCircle(context, cx, cy, Math.max(1, rr - 2), INNER);
            if (isLang) {
                Language language = LANGUAGES.get(i);
                int size = Math.max(4, (int)Math.round(TILE * 0.5 * k * pop * (over ? 1.12 : 1.0)));
                int alpha = this.hovered >= 0 && !over ? 0x70 : 0xFF;
                context.setShaderColor(1.0f, 1.0f, 1.0f, alpha / 255.0f);
                context.drawTexture(language.flag(), cx - size / 2, cy - size / 2, 0, 0, size, size, TILE, TILE);
                context.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
                if (over) {
                    context.drawCenteredTextWithShadow(this.textRenderer, language.name(), cx, cy + r + 6, 0xFFFFFF);
                }
            }
        }

        if (this.hovered >= 0) {
            Language language = LANGUAGES.get(this.hovered);
            int subtitleY = (int)Math.round(this.height * 0.715);
            int textWidth = this.textRenderer.getWidth("Borya: " + language.greeting()) + 14;
            int left = this.width / 2 - textWidth / 2;
            context.fill(left, subtitleY - 3, left + textWidth, subtitleY + 11, 0xB0000000);
            context.drawCenteredTextWithShadow(this.textRenderer, "Borya: " + language.greeting(), this.width / 2, subtitleY, 0xFFFFFF);
        }
        context.getMatrices().pop();

        if (this.transitionAt != Long.MIN_VALUE) {
            double p = Math.min(1.0, (now - this.transitionAt) / 520.0);
            int cx = slotX(chosen);
            int cy = slotY(chosen);
            int max = (int)Math.ceil(Math.hypot(this.width, this.height));
            int radius = (int)(max * p);
            for (int dy = -radius; dy <= radius; dy++) {
                int half = (int)Math.sqrt(Math.max(0, radius * radius - dy * dy));
                int yy = cy + dy;
                if (yy >= 0 && yy < this.height) context.fill(Math.max(0, cx - half), yy, Math.min(this.width, cx + half), yy + 1, 0xD0000000);
            }
            if (p >= 1.0) this.client.setScreen(null);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    private static String titleFor(int index) {
        if (index < 0) return Язык.т("Язык Бори");
        return switch (LANGUAGES.get(index).code()) {
            case "vi" -> "Ngôn ngữ của Borya";
            case "en" -> "Borya's language";
            default -> "Язык Бори";
        };
    }

    private void choose(int index) {
        this.chosen = index;
        Language language = LANGUAGES.get(index);
        Язык.установить(language.code());
        if (this.client != null && this.client.getNetworkHandler() != null) {
            ClientPlayNetworking.send(new LangPick(language.code()));
        }
        this.client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0f));
        this.transitionAt = Util.getMeasuringTimeMs();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.transitionAt != Long.MIN_VALUE) return true;
        if (button == 0) {
            int index = this.slotAt(mouseX, mouseY);
            if (index >= 0) {
                this.choose(index);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.transitionAt != Long.MIN_VALUE) return true;
        if (keyCode == 256) {
            this.close();
            return true;
        }
        if (keyCode == 263 || keyCode == 262) {
            this.hovered = Math.floorMod(this.hovered + (keyCode == 262 ? 1 : -1), LANGUAGES.size());
            return true;
        }
        if (keyCode == 257 || keyCode == 335) {
            this.choose(this.hovered >= 0 ? this.hovered : 0);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
