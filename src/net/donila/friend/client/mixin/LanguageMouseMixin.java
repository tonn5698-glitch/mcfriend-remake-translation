package net.donila.friend.client.mixin;

import net.donila.friend.client.lang.LanguageScreen;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Mouse;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(Mouse.class)
public abstract class LanguageMouseMixin {
    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void mcfriend$languageButton(long window, int button, int action, int modifiers, CallbackInfo ci) {
        if (action == GLFW.GLFW_PRESS) LanguageScreen.handleHudMouse(window, button, action);
    }
}
