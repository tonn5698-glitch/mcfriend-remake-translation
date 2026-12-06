/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.donila.friend.debug.BoxReport;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.debug.DebugRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

@Environment(value=EnvType.CLIENT)
public final class BoxRenderer {
    private static final float[] EDGE = new float[]{1.0f, 0.82f, 0.15f};
    private static final float[] FIRST = new float[]{0.35f, 0.85f, 1.0f};
    private static final float[] SECOND = new float[]{1.0f, 0.45f, 0.35f};
    private static final double FAR = 192.0;
    private static BoxReport shown = BoxReport.none();

    private BoxRenderer() {
    }

    public static void accept(BoxReport report) {
        shown = report;
    }

    public static void forget() {
        shown = BoxReport.none();
    }

    public static void render(WorldRenderContext context) {
        Box whole;
        BoxReport box = shown;
        if (!box.hasA() && !box.hasB()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        MatrixStack stack = context.matrixStack();
        if (client.world == null || stack == null) {
            return;
        }
        Vec3d camera = context.camera().getPos();
        VertexConsumerProvider consumers = context.consumers();
        stack.push();
        stack.translate(-camera.x, -camera.y, -camera.z);
        if (box.hasA() && box.hasB() && (whole = BoxRenderer.whole(box.a(), box.b())).getCenter().distanceTo(camera) < 192.0) {
            DebugRenderer.drawBox((MatrixStack)stack, (VertexConsumerProvider)consumers, (Box)whole.contract(0.01), (float)EDGE[0], (float)EDGE[1], (float)EDGE[2], (float)0.06f);
        }
        if (box.hasA()) {
            DebugRenderer.drawBox((MatrixStack)stack, (VertexConsumerProvider)consumers, (Box)new Box(box.a()).expand(0.01), (float)FIRST[0], (float)FIRST[1], (float)FIRST[2], (float)0.55f);
        }
        if (box.hasB()) {
            DebugRenderer.drawBox((MatrixStack)stack, (VertexConsumerProvider)consumers, (Box)new Box(box.b()).expand(0.01), (float)SECOND[0], (float)SECOND[1], (float)SECOND[2], (float)0.55f);
        }
        BoxRenderer.lines(stack, box);
        stack.pop();
    }

    private static void lines(MatrixStack stack, BoxReport box) {
        if (!box.hasA() || !box.hasB()) {
            return;
        }
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate((GlStateManager.SrcFactor)GlStateManager.SrcFactor.SRC_ALPHA, (GlStateManager.DstFactor)GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA, (GlStateManager.SrcFactor)GlStateManager.SrcFactor.ONE, (GlStateManager.DstFactor)GlStateManager.DstFactor.ZERO);
        RenderSystem.lineWidth((float)3.0f);
        RenderSystem.depthMask((boolean)false);
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(GameRenderer::getRenderTypeLinesProgram);
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.LINES, VertexFormats.LINES);
        BoxRenderer.edges(buffer, stack, BoxRenderer.whole(box.a(), box.b()));
        BufferRenderer.drawWithGlobalProgram((BuiltBuffer)buffer.end());
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.depthMask((boolean)true);
        RenderSystem.disableBlend();
    }

    private static Box whole(BlockPos a, BlockPos b) {
        return new Box((double)Math.min(a.getX(), b.getX()), (double)Math.min(a.getY(), b.getY()), (double)Math.min(a.getZ(), b.getZ()), (double)Math.max(a.getX(), b.getX()) + 1.0, (double)Math.max(a.getY(), b.getY()) + 1.0, (double)Math.max(a.getZ(), b.getZ()) + 1.0);
    }

    private static void edges(BufferBuilder buffer, MatrixStack stack, Box b) {
        double[][] corners = new double[][]{{b.minX, b.minZ}, {b.maxX, b.minZ}, {b.maxX, b.maxZ}, {b.minX, b.maxZ}};
        for (int i = 0; i < 4; ++i) {
            double[] a = corners[i];
            double[] c = corners[(i + 1) % 4];
            BoxRenderer.edge(buffer, stack, a[0], b.minY, a[1], c[0], b.minY, c[1]);
            BoxRenderer.edge(buffer, stack, a[0], b.maxY, a[1], c[0], b.maxY, c[1]);
            BoxRenderer.edge(buffer, stack, a[0], b.minY, a[1], a[0], b.maxY, a[1]);
        }
    }

    private static void edge(BufferBuilder buffer, MatrixStack stack, double x1, double y1, double z1, double x2, double y2, double z2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double dz = z2 - z1;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-9) {
            return;
        }
        float nx = (float)(dx / len);
        float ny = (float)(dy / len);
        float nz = (float)(dz / len);
        MatrixStack.Entry pose = stack.peek();
        buffer.vertex(pose, (float)x1, (float)y1, (float)z1).color(EDGE[0], EDGE[1], EDGE[2], 1.0f).normal(pose, nx, ny, nz);
        buffer.vertex(pose, (float)x2, (float)y2, (float)z2).color(EDGE[0], EDGE[1], EDGE[2], 1.0f).normal(pose, nx, ny, nz);
    }
}

