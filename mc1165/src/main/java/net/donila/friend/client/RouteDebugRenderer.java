/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.debug.RouteReport;
import net.donila.friend.entity.ModEntities;
import net.donila.friend.move.Move;
import net.donila.friend.move.Moves;
import net.donila.friend.move.Terrain;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.debug.DebugRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import net.donila.friend.compat.Текст;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;

@Environment(value=EnvType.CLIENT)
public final class RouteDebugRenderer {
    private static final RenderLayer LINES = RenderLayer.getDebugLineStrip((double)3.0);
    private static final Map<Long, RouteReport> ROUTES = new HashMap<Long, RouteReport>();
    private static int mode;
    private static final float[] HUMAN;
    private static final float[] START;
    private static final float[] WALK_THROUGH;
    private static final float[] DIGGING;

    private static long key(RouteReport report) {
        return (long)report.entityId() << 8 | (long)(report.channel() & 0xFF);
    }

    private RouteDebugRenderer() {
    }

    public static int cycle() {
        mode = (mode + 1) % 3;
        return mode;
    }

    public static void accept(RouteReport report) {
        if (report.steps().isEmpty()) {
            ROUTES.remove(RouteDebugRenderer.key(report));
        } else {
            ROUTES.put(RouteDebugRenderer.key(report), report);
            RouteDebugRenderer.clock(report);
        }
    }

    private static void clock(RouteReport report) {
        if (mode == 0 || report.cells() <= 0) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return;
        }
        double perCell = (double)report.millis() * 1000.0 / (double)report.cells();
        client.player.sendMessage((Text)Текст.literal((String)String.format(net.donila.friend.talk.Язык.т("%s  %.1f мс · %d клеток · %.0f мкс/клетка"), report.channel() == 1 ? net.donila.friend.talk.Язык.т("Указка:") : net.donila.friend.talk.Язык.т("Ходок:"), Float.valueOf(report.millis()), report.cells(), perCell)), true);
    }

    public static void forget() {
        ROUTES.clear();
    }

    public static void render(WorldRenderContext context) {
        if (mode == 0 || ROUTES.isEmpty()) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        MatrixStack stack = context.matrixStack();
        if (client.world == null || stack == null) {
            return;
        }
        Vec3d camera = context.camera().getPos();
        VertexConsumerProvider consumers = context.consumers();
        for (Map.Entry<Long, RouteReport> entry : ROUTES.entrySet()) {
            Entity author = client.world.getEntityById((int)(entry.getKey() >> 8));
            if (author == null) continue;
            RouteReport report = entry.getValue();
            boolean owned = report.step() >= 0;
            boolean human = report.channel() == 2;
            stack.push();
            if (report.goal() != null) {
                DebugRenderer.drawString((MatrixStack)stack, (VertexConsumerProvider)consumers, (String)net.donila.friend.talk.Язык.т("ЦЕЛЬ"), (double)((double)report.goal().getX() + 0.5), (double)((double)report.goal().getY() + 1.2), (double)((double)report.goal().getZ() + 0.5), (int)-1);
            }
            if (mode == 2) {
                List<BlockPos> steps = report.steps();
                for (int i = 0; i < steps.size(); ++i) {
                    BlockPos pos = steps.get(i);
                    DebugRenderer.drawString((MatrixStack)stack, (VertexConsumerProvider)consumers, (String)String.valueOf(i), (double)((double)pos.getX() + 0.5), (double)(RouteDebugRenderer.floor(pos) + 0.35), (double)((double)pos.getZ() + 0.5), (int)-1);
                }
            }
            stack.pop();
            stack.push();
            stack.translate(-camera.x, -camera.y, -camera.z);
            BlockPos first = report.steps().isEmpty() ? null : report.steps().get(0);
            Vec3d from = owned || first == null ? author.getPos().add(0.0, 0.5, 0.0) : new Vec3d((double)first.getX() + 0.5, (double)first.getY() + 0.2, (double)first.getZ() + 0.5);
            RouteDebugRenderer.draw(stack, consumers, report, from, human, owned);
            stack.pop();
        }
    }

    private static void draw(MatrixStack stack, VertexConsumerProvider consumers, RouteReport report, Vec3d from, boolean human, boolean owned) {
        List<BlockPos> steps = report.steps();
        ArrayList<Ghost> ghosts = new ArrayList<Ghost>();
        ArrayList<Vec3d[]> threads = new ArrayList<Vec3d[]>();
        ArrayList<BlockPos> cells = new ArrayList<BlockPos>(3);
        ArrayList<Vec3d> line = new ArrayList<Vec3d>(steps.size() + 1);
        line.add(from);
        for (BlockPos pos : steps) {
            line.add(new Vec3d((double)pos.getX() + 0.5, RouteDebugRenderer.floor(pos) + 0.2, (double)pos.getZ() + 0.5));
        }
        RouteDebugRenderer.strip(stack, consumers, line);
        for (int i = 0; i < steps.size(); ++i) {
            boolean passed;
            boolean bl = passed = i <= report.step();
            float[] rgb = human ? HUMAN : (i == 0 ? START : RouteDebugRenderer.colorOf(RouteDebugRenderer.kindAt(report, i - 1)));
            BlockPos pos = steps.get(i);
            Box shape = human ? new Box(pos).contract(0.25) : (owned ? RouteDebugRenderer.tile(pos) : RouteDebugRenderer.footing(pos));
            DebugRenderer.drawBox((MatrixStack)stack, (VertexConsumerProvider)consumers, (Box)shape, (float)rgb[0], (float)rgb[1], (float)rgb[2], (float)(human ? 0.55f : (passed ? 0.15f : 0.55f)));
            if (human || i <= 0) continue;
            BlockPos was = steps.get(i - 1);
            cells.clear();
            Moves.broken((BlockView)MinecraftClient.getInstance().world, was, pos, RouteDebugRenderer.height(), RouteDebugRenderer.width(), Move.Kind.values()[RouteDebugRenderer.kindAt(report, i - 1)], cells);
            if (cells.isEmpty()) continue;
            for (BlockPos cell : cells) {
                ghosts.add(new Ghost(new Box(cell).expand(0.006), DIGGING));
            }
            ghosts.add(new Ghost(new Box((double)pos.getX() + 0.18, (double)pos.getY() + 0.03, (double)pos.getZ() + 0.18, (double)pos.getX() + 0.82, (double)pos.getY() + 0.09, (double)pos.getZ() + 0.82), WALK_THROUGH));
            threads.add(new Vec3d[]{new Vec3d((double)was.getX() + 0.5, RouteDebugRenderer.floor(was) + 0.06, (double)was.getZ() + 0.5), new Vec3d((double)pos.getX() + 0.5, (double)pos.getY() + 0.06, (double)pos.getZ() + 0.5)});
        }
        if (report.goal() != null) {
            DebugRenderer.drawBox((MatrixStack)stack, (VertexConsumerProvider)consumers, (Box)new Box(report.goal()).contract(0.2), (float)1.0f, (float)1.0f, (float)1.0f, (float)0.35f);
        }
        if (consumers instanceof VertexConsumerProvider.Immediate) {
            VertexConsumerProvider.Immediate source = (VertexConsumerProvider.Immediate)consumers;
            source.draw();
        }
        RouteDebugRenderer.outline(stack, ghosts, threads);
    }

    private static int kindAt(RouteReport report, int index) {
        return index < 0 || index >= report.kinds().size() ? 0 : report.kinds().get(index);
    }

    private static double floor(BlockPos pos) {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.world == null ? (double)pos.getY() : Terrain.footHeight((BlockView)client.world, pos);
    }

    private static Box tile(BlockPos pos) {
        double y = RouteDebugRenderer.floor(pos);
        return new Box((double)pos.getX() + 0.2, y + 0.02, (double)pos.getZ() + 0.2, (double)pos.getX() + 0.8, y + 0.12, (double)pos.getZ() + 0.8);
    }

    private static Box footing(BlockPos pos) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) {
            return RouteDebugRenderer.tile(pos);
        }
        double y = RouteDebugRenderer.floor(pos);
        double east = Terrain.footingReach((BlockView)client.world, pos, 1.0, 0.0);
        double west = Terrain.footingReach((BlockView)client.world, pos, -1.0, 0.0);
        double south = Terrain.footingReach((BlockView)client.world, pos, 0.0, 1.0);
        double north = Terrain.footingReach((BlockView)client.world, pos, 0.0, -1.0);
        return new Box((double)pos.getX() + 0.5 - west, y + 0.02, (double)pos.getZ() + 0.5 - north, (double)pos.getX() + 0.5 + east, y + 0.14, (double)pos.getZ() + 0.5 + south);
    }

    private static float[] colorOf(int kind) {
        float[] fArray;
        switch (kind) {
            case 0: {
                float[] fArray2 = new float[3];
                fArray2[0] = 0.25f;
                fArray2[1] = 1.0f;
                fArray = fArray2;
                fArray2[2] = 0.35f;
                break;
            }
            case 1: {
                float[] fArray3 = new float[3];
                fArray3[0] = 0.3f;
                fArray3[1] = 0.8f;
                fArray = fArray3;
                fArray3[2] = 1.0f;
                break;
            }
            case 2: {
                float[] fArray4 = new float[3];
                fArray4[0] = 1.0f;
                fArray4[1] = 0.9f;
                fArray = fArray4;
                fArray4[2] = 0.2f;
                break;
            }
            case 3: {
                float[] fArray5 = new float[3];
                fArray5[0] = 1.0f;
                fArray5[1] = 0.55f;
                fArray = fArray5;
                fArray5[2] = 0.15f;
                break;
            }
            case 4: {
                float[] fArray6 = new float[3];
                fArray6[0] = 1.0f;
                fArray6[1] = 0.2f;
                fArray = fArray6;
                fArray6[2] = 0.5f;
                break;
            }
            default: {
                float[] fArray7 = new float[3];
                fArray7[0] = 0.62f;
                fArray7[1] = 0.42f;
                fArray = fArray7;
                fArray7[2] = 0.22f;
            }
        }
        return fArray;
    }

    private static double height() {
        return ModEntities.WALKER.getDimensions().height();
    }

    private static double width() {
        return ModEntities.WALKER.getDimensions().width();
    }

    private static void outline(MatrixStack stack, List<Ghost> ghosts, List<Vec3d[]> threads) {
        if (ghosts.isEmpty() && threads.isEmpty()) {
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
        for (Ghost ghost : ghosts) {
            RouteDebugRenderer.edges(buffer, stack, ghost.box(), ghost.rgb());
        }
        for (Vec3d[] thread : threads) {
            RouteDebugRenderer.edge(buffer, stack, thread[0].x, thread[0].y, thread[0].z, thread[1].x, thread[1].y, thread[1].z, WALK_THROUGH);
        }
        BufferRenderer.drawWithGlobalProgram((BuiltBuffer)buffer.end());
        RenderSystem.enableDepthTest();
        RenderSystem.enableCull();
        RenderSystem.depthMask((boolean)true);
        RenderSystem.disableBlend();
    }

    private static void edges(BufferBuilder buffer, MatrixStack stack, Box b, float[] rgb) {
        double[][] corners = new double[][]{{b.minX, b.minZ}, {b.maxX, b.minZ}, {b.maxX, b.maxZ}, {b.minX, b.maxZ}};
        for (int i = 0; i < 4; ++i) {
            double[] a = corners[i];
            double[] c = corners[(i + 1) % 4];
            RouteDebugRenderer.edge(buffer, stack, a[0], b.minY, a[1], c[0], b.minY, c[1], rgb);
            RouteDebugRenderer.edge(buffer, stack, a[0], b.maxY, a[1], c[0], b.maxY, c[1], rgb);
            RouteDebugRenderer.edge(buffer, stack, a[0], b.minY, a[1], a[0], b.maxY, a[1], rgb);
        }
    }

    private static void edge(BufferBuilder buffer, MatrixStack stack, double x1, double y1, double z1, double x2, double y2, double z2, float[] rgb) {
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
        buffer.vertex(pose, (float)x1, (float)y1, (float)z1).color(rgb[0], rgb[1], rgb[2], 1.0f).normal(pose, nx, ny, nz);
        buffer.vertex(pose, (float)x2, (float)y2, (float)z2).color(rgb[0], rgb[1], rgb[2], 1.0f).normal(pose, nx, ny, nz);
    }

    private static void strip(MatrixStack stack, VertexConsumerProvider consumers, List<Vec3d> points) {
        RouteDebugRenderer.strip(stack, consumers, points, null);
    }

    private static void strip(MatrixStack stack, VertexConsumerProvider consumers, List<Vec3d> points, float[] rgb) {
        if (points.size() < 2) {
            return;
        }
        VertexConsumer lines = consumers.getBuffer(LINES);
        MatrixStack.Entry pose = stack.peek();
        for (int i = 0; i < points.size(); ++i) {
            Vec3d point = points.get(i);
            Vec3d next = points.get(Math.min(i + 1, points.size() - 1));
            Vec3d normal = next.subtract(point);
            normal = normal.lengthSquared() < 1.0E-6 ? new Vec3d(0.0, 1.0, 0.0) : normal.normalize();
            lines.vertex(pose, (float)point.x, (float)point.y, (float)point.z).color(rgb == null ? 1.0f : rgb[0], rgb == null ? 1.0f : rgb[1], rgb == null ? 1.0f : rgb[2], 0.9f).normal(pose, (float)normal.x, (float)normal.y, (float)normal.z);
        }
        if (consumers instanceof VertexConsumerProvider.Immediate) {
            VertexConsumerProvider.Immediate source = (VertexConsumerProvider.Immediate)consumers;
            source.draw(LINES);
        }
    }

    static {
        HUMAN = new float[]{0.75f, 0.45f, 1.0f};
        START = new float[]{1.0f, 1.0f, 1.0f};
        WALK_THROUGH = new float[]{1.0f, 1.0f, 1.0f};
        DIGGING = new float[]{0.62f, 0.42f, 0.22f};
    }

    @Environment(value=EnvType.CLIENT)
    private record Ghost(Box box, float[] rgb) {
    }
}

