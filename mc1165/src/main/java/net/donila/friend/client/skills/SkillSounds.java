/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.client.skills;

import net.donila.friend.McFriend;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;

@Environment(value=EnvType.CLIENT)
final class SkillSounds {
    static final Random СЛУЧАЙ = Random.create();
    static final SoundEvent МУРЧАНИЕ = SoundEvent.of((Identifier)McFriend.id("skills.purr"));
    static final SoundEvent АМЕТИСТ = SoundEvent.of((Identifier)McFriend.id("skills.amethyst"));
    static final SoundEvent РАЙЗЕР = SoundEvent.of((Identifier)McFriend.id("skills.riser"));
    static final SoundEvent СТУК = SoundEvent.of((Identifier)McFriend.id("skills.stone_hit"));
    static Слух слух;

    private SkillSounds() {
    }

    static float случ(double a, double b) {
        return (float)(a + СЛУЧАЙ.nextDouble() * (b - a));
    }

    static float разброс() {
        return СЛУЧАЙ.nextFloat() - СЛУЧАЙ.nextFloat();
    }

    static void звук(SoundEvent з, double громкость, double высота) {
        if (слух != null) {
            слух.звук(з.getId().toString(), громкость, высота);
            return;
        }
        MinecraftClient.getInstance().getSoundManager().play((SoundInstance)PositionedSoundInstance.master((SoundEvent)з, (float)((float)высота), (float)((float)громкость)));
    }

    @Environment(value=EnvType.CLIENT)
    static interface Слух {
        public void звук(String var1, double var2, double var4);
    }
}

