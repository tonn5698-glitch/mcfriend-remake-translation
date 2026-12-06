/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client;

import net.donila.friend.move.Breaking;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.debug.DebugRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;

@Environment(value=EnvType.CLIENT)
public final class ChiselRenderer {
    private static boolean showing;

    private ChiselRenderer() {
    }

    public static void showing(boolean on) {
        showing = on;
    }

    public static void render(WorldRenderContext context) {
        BlockHitResult hit;
        MinecraftClient client;
        block6: {
            block5: {
                HitResult hitResult;
                if (!showing) {
                    return;
                }
                client = MinecraftClient.getInstance();
                if (client.world == null || client.player == null || !((hitResult = client.crosshairTarget) instanceof BlockHitResult)) break block5;
                hit = (BlockHitResult)hitResult;
                if (client.crosshairTarget.getType() == HitResult.Type.BLOCK) break block6;
            }
            return;
        }
        BlockPos pos = hit.getBlockPos();
        BlockState state = client.world.getBlockState(pos);
        if (state.isAir()) {
            return;
        }
        double ticks = Breaking.ticks((BlockView)client.world, pos, state, (LivingEntity)client.player);
        String line = ticks >= 1000000.0 ? net.donila.friend.talk.Язык.т("не сломать") : String.format(net.donila.friend.talk.Язык.т("%.1f тика · %.2f сек"), ticks, ticks / 20.0);
        double top = state.getOutlineShape((BlockView)client.world, pos).isEmpty() ? 1.0 : state.getOutlineShape((BlockView)client.world, pos).getMax(Direction.Axis.Y);
        DebugRenderer.drawString((MatrixStack)context.matrixStack(), (VertexConsumerProvider)context.consumers(), (String)line, (double)((double)pos.getX() + 0.5), (double)((double)pos.getY() + top + 0.55), (double)((double)pos.getZ() + 0.5), (int)-1, (float)0.012f);
    }
}

