package io.github.bizcub.spyglassrewind.mixin;

import io.github.bizcub.spyglassrewind.client.ScopeReplay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.GameRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
    @Inject(method = "extract", at = @At("HEAD"))
    private void spyglassRewind$beginFrame(CallbackInfo ci) {
        ScopeReplay.INSTANCE.beginFrame(Minecraft.getInstance());
    }

    @Inject(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/render/GuiRenderer;render()V"))
    private void spyglassRewind$beforeGui(CallbackInfo ci) {
        GameRenderer renderer = (GameRenderer) (Object) this;
        GameRenderState state = renderer.gameRenderState();
        ScopeReplay.INSTANCE.render(renderer.mainRenderTarget(), state.windowRenderState.guiScale, state.shouldRenderLevel);
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void spyglassRewind$close(CallbackInfo ci) {
        ScopeReplay.INSTANCE.reset();
    }
}
