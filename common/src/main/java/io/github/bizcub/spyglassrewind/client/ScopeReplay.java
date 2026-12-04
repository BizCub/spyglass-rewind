package io.github.bizcub.spyglassrewind.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import io.github.bizcub.spyglassrewind.config.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ScrollWheelHandler;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.Locale;

public final class ScopeReplay {
    public static final ScopeReplay INSTANCE = new ScopeReplay();
    private Config.Quality quality = Config.get().quality();
    private int recordingSeconds = Config.get().effectiveRecordingSeconds();
    private ScopeHistory history = new ScopeHistory(recordingSeconds, quality.framesPerSecond());
    private GpuTextureView[] frames = new GpuTextureView[history.capacity()];
    private ScrollWheelHandler wheel = new ScrollWheelHandler();
    private LocalPlayer player;
    private int useTicks;
    private ScopeRect scope;

    private ScopeReplay() {
    }

    public void beginFrame(Minecraft minecraft) {
        scope = null;
        LocalPlayer current = activePlayer(minecraft);
        Config config = Config.get();
        Config.Quality selectedQuality = config.quality();
        int selectedSeconds = config.effectiveRecordingSeconds();
        if (selectedQuality != quality || selectedSeconds != recordingSeconds) {
            reset();
            quality = selectedQuality;
            recordingSeconds = selectedSeconds;
            history = new ScopeHistory(recordingSeconds, quality.framesPerSecond());
            frames = new GpuTextureView[history.capacity()];
        } else if (current != player || (current != null && current.getTicksUsingItem() < useTicks)) {
            reset();
        }
        player = current;
        useTicks = current == null ? 0 : current.getTicksUsingItem();
    }

    public void extractOverlay(GuiGraphicsExtractor graphics, float scale) {
        if (player == null) {
            return;
        }

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        int size = Mth.floor(Math.min(width, height) * scale);
        if (size <= 0) {
            return;
        }

        int left = (width - size) / 2;
        int top = (height - size) / 2;
        scope = new ScopeRect(left, top, left + size, top + size);
        if (Config.get().showReplayTime() && history.isReplaying()) {
            String seconds = String.format(Locale.ROOT, "%.2f", history.replayAge() / 1_000_000_000.0);
            Component label = Component.translatable("hud.spyglass_rewind.replay", seconds);
            graphics.centeredText(Minecraft.getInstance().font, label, width / 2, Math.max(6, top + 8), 0xFFFFFFFF);
        }
    }

    public boolean scroll(Minecraft minecraft, double delta) {
        LocalPlayer current = activePlayer(minecraft);
        if (!Double.isFinite(delta) || delta == 0 || scope == null || current == null
                || current != player || current.getTicksUsingItem() < useTicks
                || (Config.get().rewindControl() == Config.RewindControl.SHIFT_WHEEL && !minecraft.hasShiftDown())) {
            return false;
        }

        double vertical = minecraft.options.discreteMouseScroll().get() ? Math.signum(delta) : delta;
        int steps = wheel.onMouseScroll(0, vertical * minecraft.options.mouseWheelSensitivity().get()).y;
        if (steps != 0) {
            history.scroll(steps, System.nanoTime());
        }
        return true;
    }

    public void render(RenderTarget target, int guiScale, boolean renderedLevel) {
        if (scope == null || !renderedLevel || target.width <= 0 || target.height <= 0) {
            reset();
            return;
        }

        ScopeBlit.Bounds bounds = scope.toBounds(target.width, target.height, guiScale);
        GpuTextureView world = target.getColorTextureView();
        if (history.isReplaying()) {
            if (!ScopeBlit.draw(frames[history.replaySlot()], world, bounds, false)) {
                reset();
            }
            return;
        }

        long now = System.nanoTime();
        if (history.shouldCapture(now)) {
            int slot = history.capture(now);
            if (frames[slot] == null) {
                GpuDevice device = RenderSystem.getDevice();
                int frameSize = quality.frameSize();
                GpuTexture texture = device.createTexture("Spyglass Rewind frame",
                        GpuTexture.USAGE_TEXTURE_BINDING | GpuTexture.USAGE_RENDER_ATTACHMENT,
                        GpuFormat.RGBA8_UNORM, frameSize, frameSize, 1, 1);
                frames[slot] = device.createTextureView(texture);
            }
            if (!ScopeBlit.draw(world, frames[slot], bounds, true)) {
                reset();
            }
        }
    }

    public void reset() {
        history.clear();
        for (int i = 0; i < frames.length; i++) {
            GpuTextureView frame = frames[i];
            if (frame != null) {
                GpuTexture texture = frame.texture();
                frame.close();
                texture.close();
                frames[i] = null;
            }
        }
        if (player != null) {
            wheel = new ScrollWheelHandler();
        }
        scope = null;
        player = null;
    }

    private static LocalPlayer activePlayer(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.getCameraEntity() != player || !player.isScoping()
                || !minecraft.options.getCameraType().isFirstPerson()
                || minecraft.gui.screen() != null || minecraft.gui.overlay() != null) {
            return null;
        }
        return player;
    }

    private record ScopeRect(int left, int top, int right, int bottom) {
        ScopeBlit.Bounds toBounds(int width, int height, int guiScale) {
            return new ScopeBlit.Bounds(
                    Math.clamp(left * (float) guiScale / width, 0, 1),
                    1 - Math.clamp(bottom * (float) guiScale / height, 0, 1),
                    Math.clamp(right * (float) guiScale / width, 0, 1),
                    1 - Math.clamp(top * (float) guiScale / height, 0, 1));
        }
    }
}
