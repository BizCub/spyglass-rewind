package io.github.bizcub.spyglassrewind.mixin;

import io.github.bizcub.spyglassrewind.client.ScopeReplay;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
abstract class HudMixin {
    @Inject(method = "extractSpyglassOverlay", at = @At("TAIL"))
    private void spyglassRewind$extractScope(GuiGraphicsExtractor graphics, float scale, CallbackInfo ci) {
        ScopeReplay.INSTANCE.extractOverlay(graphics, scale);
    }
}
