/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.AnimalModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Environment(value=EnvType.CLIENT)
@Mixin(value={AnimalModel.class})
public interface ModelHeads {
    @Invoker(value="getHeadParts")
    public Iterable<ModelPart> mcfriend$headParts();
}

