/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.entity.FriendEntity;
import net.donila.friend.perception.Eyes;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.debug.DebugRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

@Environment(value=EnvType.CLIENT)
public final class EyesDebugRenderer {
    private static final double MAX_DISTANCE = 48.0;
    private static final long RECOUNT_EVERY_MS = 100L;
    private static final double FIELD_OF_VIEW = 0.5;
    private static final double CONE_LENGTH = 3.0;
    private static final double AXIS_LENGTH = 4.5;
    private static final int CONE_SEGMENTS = 16;
    private static final RenderLayer LINES = RenderLayer.getDebugLineStrip((double)2.0);
    private static boolean enabled = false;
    private static final Map<Integer, List<Eyes.Sighting>> CACHE = new HashMap<Integer, List<Eyes.Sighting>>();
    private static long lastRecount = 0L;

    private EyesDebugRenderer() {
    }

    public static void toggle() {
        enabled = !enabled;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void render(WorldRenderContext context) {
        if (!enabled) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        MatrixStack stack = context.matrixStack();
        if (client.world == null || stack == null) {
            return;
        }
        Vec3d camera = context.camera().getPos();
        VertexConsumerProvider consumers = context.consumers();
        if (System.currentTimeMillis() - lastRecount >= 100L) {
            lastRecount = System.currentTimeMillis();
            CACHE.clear();
        }
        stack.push();
        stack.translate(-camera.x, -camera.y, -camera.z);
        for (Entity entity : client.world.getEntities()) {
            FriendEntity friend;
            if (!(entity instanceof FriendEntity) || (friend = (FriendEntity)entity).squaredDistanceTo(camera) > 2304.0) continue;
            List<Eyes.Sighting> sightings = CACHE.computeIfAbsent(friend.getId(), id -> Eyes.inspect(friend));
            for (Eyes.Sighting sighting : sightings) {
                float[] rgb = EyesDebugRenderer.colorOf(sighting.verdict());
                Box box = new Box(sighting.pos()).expand(0.002);
                DebugRenderer.drawBox((MatrixStack)stack, (VertexConsumerProvider)consumers, (Box)box, (float)rgb[0], (float)rgb[1], (float)rgb[2], (float)0.35f);
            }
            EyesDebugRenderer.drawViewCone(stack, consumers, friend.getEyePos(), Eyes.gaze(friend));
        }
        stack.pop();
    }

    private static void drawViewCone(MatrixStack stack, VertexConsumerProvider consumers, Vec3d eye, Vec3d look) {
        Vec3d axis = look.normalize();
        Vec3d helper = Math.abs(axis.y) > 0.99 ? new Vec3d(1.0, 0.0, 0.0) : new Vec3d(0.0, 1.0, 0.0);
        Vec3d right = axis.crossProduct(helper).normalize();
        Vec3d up = axis.crossProduct(right).normalize();
        double cos = 0.5;
        double sin = Math.sqrt(1.0 - cos * cos);
        ArrayList<Vec3d> rim = new ArrayList<Vec3d>(16);
        for (int i = 0; i < 16; ++i) {
            double angle = Math.PI * 2 * (double)i / 16.0;
            Vec3d direction = axis.multiply(cos).add(right.multiply(sin * Math.cos(angle))).add(up.multiply(sin * Math.sin(angle)));
            rim.add(eye.add(direction.multiply(3.0)));
        }
        ArrayList<Vec3d> path = new ArrayList<Vec3d>();
        for (Vec3d point : rim) {
            path.add(eye);
            path.add(point);
        }
        path.add(eye);
        path.add(eye.add(axis.multiply(4.5)));
        path.add(eye);
        path.addAll(rim);
        path.add((Vec3d)rim.get(0));
        VertexConsumer lines = consumers.getBuffer(LINES);
        MatrixStack.Entry pose = stack.peek();
        for (int i = 0; i < path.size(); ++i) {
            Vec3d point = (Vec3d)path.get(i);
            Vec3d next = (Vec3d)path.get(Math.min(i + 1, path.size() - 1));
            Vec3d normal = next.subtract(point);
            normal = normal.lengthSquared() < 1.0E-6 ? axis : normal.normalize();
            lines.vertex(pose, (float)point.x, (float)point.y, (float)point.z).color(1.0f, 0.95f, 0.35f, 0.85f).normal(pose, (float)normal.x, (float)normal.y, (float)normal.z);
        }
        if (consumers instanceof VertexConsumerProvider.Immediate) {
            VertexConsumerProvider.Immediate source = (VertexConsumerProvider.Immediate)consumers;
            source.draw(LINES);
        }
    }

    private static float[] colorOf(Eyes.Verdict verdict) {
        float[] fArray;
        switch (verdict) {
            default: {
                throw new MatchException(null, null);
            }
            case SEEN: {
                float[] fArray2 = new float[3];
                fArray2[0] = 0.2f;
                fArray2[1] = 1.0f;
                fArray = fArray2;
                fArray2[2] = 0.3f;
                break;
            }
            case BURIED: {
                float[] fArray3 = new float[3];
                fArray3[0] = 0.5f;
                fArray3[1] = 0.5f;
                fArray = fArray3;
                fArray3[2] = 0.5f;
                break;
            }
            case OUT_OF_VIEW: {
                float[] fArray4 = new float[3];
                fArray4[0] = 0.25f;
                fArray4[1] = 0.6f;
                fArray = fArray4;
                fArray4[2] = 1.0f;
                break;
            }
            case BLOCKED: {
                float[] fArray5 = new float[3];
                fArray5[0] = 1.0f;
                fArray5[1] = 0.55f;
                fArray = fArray5;
                fArray5[2] = 0.1f;
                break;
            }
            case TOO_DARK: {
                float[] fArray6 = new float[3];
                fArray6[0] = 0.7f;
                fArray6[1] = 0.25f;
                fArray = fArray6;
                fArray6[2] = 0.95f;
            }
        }
        return fArray;
    }
}

