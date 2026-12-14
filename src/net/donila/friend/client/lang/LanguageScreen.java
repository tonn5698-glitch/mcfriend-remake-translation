package net.donila.friend.client.lang;

import java.util.List;
import com.mojang.blaze3d.systems.RenderSystem;
import net.donila.friend.McFriend;
import net.donila.friend.client.skills.SkillsScreen;
import net.donila.friend.talk.LangPick;
import net.donila.friend.talk.Язык;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.screen.ScreenTexts;

/**
 * Chọn ngôn ngữ cho Borya. Nền là màn hình K (SkillsScreen) bị làm mờ, Borya giữ nguyên
 * (cùng ánh sáng, cùng ánh nhìn). Khi chọn, vòng tròn mở ra để lộ màn hình K đã dịch.
 */
@Environment(EnvType.CLIENT)
public final class LanguageScreen extends Screen {
    private record Language(String code, String name, String greeting, Identifier flag) {}

    /** Thứ tự = ô: ô 0 (trên) Nga, ô 1 (trên-trái) Anh, ô 2 (trái) Việt. */
    private static final List<Language> LANGUAGES = List.of(
        new Language("ru", "Русский", "Привет", McFriend.id("textures/gui/language/ru.png")),
        new Language("en", "English (US)", "Hello", McFriend.id("textures/gui/language/en.png")),
        new Language("vi", "Tiếng Việt", "Xin chào", McFriend.id("textures/gui/language/viet.png"))
    );

    /** Vị trí 7 ô, lệch so với tâm (800,360) của mockup, đơn vị px mockup (chia 2 ra px GUI). */
    private static final int[][] SLOT_OFFSET = {
        {0, -265}, {-196, -177}, {-243, 38}, {195, -175}, {245, 40}, {-108, 208}, {111, 207}
    };
    private static final int SLOTS = SLOT_OFFSET.length;
    private static final int TILE = 48;
    private static final long OPEN_MS = 320L;
    private static final long STAGGER_MS = 85L;
    private static final long POP_MS = 420L;
    private static final long SPEAK_MS = 1800L;
    private static final long REVEAL_MS = 760L;
    private static final int GOLD = 0xFFE3B341;
    private static final int INNER = 0xFF161616;

    private final SkillsScreen parent;
    private final float[] hoverAmt = new float[SLOTS];
    private final float[] liftCache = new float[1];
    private long openedAt;
    private long transitionAt = Long.MIN_VALUE;
    private int hovered = -1;
    private long hoverStartedAt = -1L;
    private int chosen = -1;
    private float happy;
    private float lift;
    private long lastFrame;

    public LanguageScreen(SkillsScreen parent) {
        super(Text.literal("Borya language"));
        this.parent = parent;
        parent.встроен = true;
    }

    /** Hệ số phóng theo cửa sổ: 1.0 khi GUI là 800x360 (mockup). */
    private double k() {
        return Math.max(0.6, Math.min(this.width / 800.0, this.height / 360.0));
    }

    private int slotX(int slot) {
        return this.width / 2 + (int)Math.round(SLOT_OFFSET[slot][0] / 2.0 * k());
    }

    private int slotY(int slot, long now) {
        int base = this.height / 2 + (int)Math.round(SLOT_OFFSET[slot][1] / 2.0 * k());
        // bồng bềnh: mỗi ô dao động lệch pha
        return base + (int)Math.round(Math.sin(now / 620.0 + slot * 1.3) * 2.4 * k());
    }

    private int ringRadius() {
        return Math.max(9, (int)Math.round(16 * k()));
    }

    private int slotAt(double mouseX, double mouseY, long now) {
        int r = ringRadius() + 3;
        for (int i = 0; i < LANGUAGES.size(); i++) {
            double dx = mouseX - slotX(i);
            double dy = mouseY - slotY(i, now);
            if (dx * dx + dy * dy <= (double)r * r) return i;
        }
        return -1;
    }

    private static void fillCircle(DrawContext context, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int half = (int)Math.sqrt(Math.max(0, r * r - dy * dy));
            context.fill(cx - half, cy + dy, cx + half + 1, cy + dy + 1, color);
        }
    }

    private static double ease(double t) {
        return t < 0.0 ? 0.0 : t > 1.0 ? 1.0 : 1.0 - Math.pow(1.0 - t, 3.0);
    }

    @Override
    protected void init() {
        this.openedAt = Util.getMeasuringTimeMs();
        this.lastFrame = this.openedAt;
        this.addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, b -> this.close())
            .dimensions(this.width / 2 - 100, this.height - 28, 200, 20).build());
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return transitionAt == Long.MIN_VALUE;
    }

    /** Không dùng blur nền của vanilla: nền là màn hình K thật, phủ thêm lớp tối. */
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        long now = Util.getMeasuringTimeMs();
        double dt = Math.min(0.1, (now - this.lastFrame) / 1000.0);
        this.lastFrame = now;
        boolean revealing = this.transitionAt != Long.MIN_VALUE;
        double open = ease((now - this.openedAt) / (double)OPEN_MS);

        // --- trạng thái hover (không cập nhật khi đang mở vòng tròn) ---
        if (!revealing) {
            int idx = this.slotAt(mouseX, mouseY, now);
            if (idx != this.hovered) {
                this.hovered = idx;
                this.hoverStartedAt = idx >= 0 ? now : -1L;
            }
        }
        boolean speaking = this.hovered >= 0 && this.hoverStartedAt >= 0 && now - this.hoverStartedAt < SPEAK_MS;
        float happyTarget = speaking && !revealing ? 1.0f : 0.0f;
        this.happy += (happyTarget - this.happy) * (float)Math.min(1.0, dt * 7.0);
        this.parent.задатьРадость(this.happy);
        float liftTarget = this.hovered >= 0 ? 1.0f : 0.0f;
        this.lift += (liftTarget - this.lift) * (float)Math.min(1.0, dt * 8.0);
        for (int i = 0; i < SLOTS; i++) {
            float target = i == this.hovered ? 1.0f : 0.0f;
            this.hoverAmt[i] += (target - this.hoverAmt[i]) * (float)Math.min(1.0, dt * 12.0);
        }

        // --- nền: màn hình K thật (Borya cùng ánh sáng, cùng ánh nhìn) ---
        this.parent.подготовить();
        this.parent.встроен = true;
        this.parent.render(context, mouseX, mouseY, delta);
        context.fill(0, 0, this.width, this.height, ((int)(0xB4 * open) << 24));

        double k = this.k();
        int r = ringRadius();
        // UI màn hình này luôn nằm trên Borya: tắt depth test để model không chặn chữ/ô
        RenderSystem.disableDepthTest();
        context.getMatrices().push();
        context.getMatrices().translate(0, 0, 20);

        // --- tiêu đề ---
        context.drawCenteredTextWithShadow(this.textRenderer, titleFor(this.hovered), this.width / 2, (int)Math.round(14 * k), 0xFFFFFF);

        // --- ô ngôn ngữ ---
        for (int i = 0; i < SLOTS; i++) {
            long elapsed = now - openedAt - 180L - (long)i * STAGGER_MS;
            double pop = ease(elapsed / (double)POP_MS);
            if (pop <= 0) continue;
            int cx = slotX(i);
            int cy = slotY(i, now);
            boolean isLang = i < LANGUAGES.size();
            float hv = this.hoverAmt[i];
            double scale = 1.0 + 0.14 * hv;
            int rr = Math.max(1, (int)Math.round(r * pop * scale));
            if (hv > 0.02f) fillCircle(context, cx, cy, rr + 2, 0x80FFFFFF);
            fillCircle(context, cx, cy, rr, GOLD);
            fillCircle(context, cx, cy, Math.max(1, rr - 2), INNER);
            if (isLang) {
                Language language = LANGUAGES.get(i);
                int size = Math.max(4, (int)Math.round(TILE * 0.5 * k * pop * scale));
                int alpha = this.hovered >= 0 && this.hovered != i ? 0x70 : 0xFF;
                context.setShaderColor(1.0f, 1.0f, 1.0f, alpha / 255.0f);
                context.drawTexture(language.flag(), cx - size / 2, cy - size / 2, 0, 0, size, size, TILE, TILE);
                context.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
                if (hv > 0.3f) {
                    int a = (int)(255 * Math.min(1.0f, (hv - 0.3f) / 0.7f));
                    context.drawCenteredTextWithShadow(this.textRenderer, language.name(), cx, cy + rr + 6, (a << 24) | 0xFFFFFF);
                }
            }
        }

        // --- phụ đề: nằm dưới khi không hover, bay lên phía trên đầu Borya khi hover ---
        if (this.lift > 0.02f && this.hovered >= 0) {
            Language language = LANGUAGES.get(this.hovered);
            double lowY = this.height * 0.715;
            double highY = this.height * 0.2;
            int subtitleY = (int)Math.round(lowY + (highY - lowY) * this.lift);
            int alpha = (int)(255 * Math.min(1.0f, this.lift));
            String line = "Borya: " + language.greeting();
            int textWidth = this.textRenderer.getWidth(line) + 14;
            int left = this.width / 2 - textWidth / 2;
            context.fill(left, subtitleY - 3, left + textWidth, subtitleY + 11, ((int)(0xB0 * this.lift) << 24));
            context.drawCenteredTextWithShadow(this.textRenderer, line, this.width / 2, subtitleY, (alpha << 24) | 0xFFFFFF);
        }
        context.getMatrices().pop();
        RenderSystem.enableDepthTest();

        // --- chuyển cảnh: vòng tròn mở ra để lộ màn hình K đã dịch ---
        if (revealing) {
            double p = Math.min(1.0, (now - this.transitionAt) / (double)REVEAL_MS);
            double e = ease(p);
            int cx = slotX(this.chosen);
            int cy = slotY(this.chosen, now);
            int maxR = (int)Math.ceil(Math.hypot(Math.max(cx, this.width - cx), Math.max(cy, this.height - cy)));
            int radius = (int)Math.round(maxR * e);
            if (radius > 0) {
                int x1 = Math.max(0, cx - radius), y1 = Math.max(0, cy - radius);
                int x2 = Math.min(this.width, cx + radius), y2 = Math.min(this.height, cy + radius);
                context.enableScissor(x1, y1, x2, y2);
                this.parent.render(context, mouseX, mouseY, delta);
                context.disableScissor();
                // các góc ngoài vòng tròn trả lại lớp tối
                for (int dy = -radius; dy <= radius; dy++) {
                    int yy = cy + dy;
                    if (yy < 0 || yy >= this.height) continue;
                    int half = (int)Math.sqrt(Math.max(0, radius * radius - dy * dy));
                    if (cx - radius < cx - half) context.fill(Math.max(0, cx - radius), yy, Math.max(0, cx - half), yy + 1, 0xB4000000);
                    if (cx + half < cx + radius) context.fill(Math.min(this.width, cx + half), yy, Math.min(this.width, cx + radius), yy + 1, 0xB4000000);
                }
                // viền vàng quanh vòng tròn
                for (int dy = -radius; dy <= radius; dy++) {
                    int yy = cy + dy;
                    if (yy < 0 || yy >= this.height) continue;
                    int half = (int)Math.sqrt(Math.max(0, radius * radius - dy * dy));
                    context.fill(cx - half - 2, yy, cx - half, yy + 1, GOLD);
                    context.fill(cx + half, yy, cx + half + 2, yy + 1, GOLD);
                }
            }
            if (p >= 1.0) {
                this.parent.сказать(LANGUAGES.get(this.chosen).greeting(), 2600L);
                this.parent.встроен = false;
                this.client.setScreen(this.parent);
                return;
            }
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
            int index = this.slotAt(mouseX, mouseY, Util.getMeasuringTimeMs());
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
            this.hoverStartedAt = Util.getMeasuringTimeMs();
            return true;
        }
        if (keyCode == 257 || keyCode == 335) {
            this.choose(this.hovered >= 0 ? this.hovered : 0);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        this.parent.встроен = false;
        this.client.setScreen(this.parent);
    }
}
