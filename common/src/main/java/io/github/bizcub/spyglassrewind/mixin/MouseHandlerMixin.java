package io.github.bizcub.spyglassrewind.mixin;

import io.github.bizcub.spyglassrewind.client.ScopeReplay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
abstract class MouseHandlerMixin {
    @Inject(method = "onScroll", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/ScrollWheelHandler;onMouseScroll(DD)Lorg/joml/Vector2i;"), cancellable = true)
    private void spyglassRewind$scrollScope(long handle, double xoffset, double yoffset, CallbackInfo ci) {
        if (ScopeReplay.INSTANCE.scroll(Minecraft.getInstance(), yoffset)) {
            ci.cancel();
        }
    }
}
