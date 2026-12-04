package io.github.bizcub.spyglassrewind.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import io.github.bizcub.spyglassrewind.SpyglassRewind;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.resources.Identifier;
import org.lwjgl.system.MemoryStack;

import java.nio.ByteBuffer;
import java.util.Optional;

final class ScopeBlit {
    private static final Identifier SHADER = Identifier.fromNamespaceAndPath(SpyglassRewind.MOD_ID, "core/scope_blit");
    private static final RenderPipeline PIPELINE = RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath(SpyglassRewind.MOD_ID, "pipeline/scope_blit"))
            .withVertexShader(SHADER)
            .withFragmentShader("core/blit_screen")
            .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
            .withColorTargetState(ColorTargetState.DEFAULT)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .withCull(false)
            .build();

    static boolean draw(GpuTextureView source, GpuTextureView target, Bounds scope, boolean capture) {
        CompiledRenderPipeline pipeline = RenderSystem.getCompiledPipelineNullable(PIPELINE, RenderPassLayouts.COLOR_ONLY.subpass(0));
        if (pipeline == null) {
            return false;
        }

        Bounds quad = capture ? Bounds.FULL : scope;
        Bounds uv = capture ? scope : Bounds.FULL;
        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            ByteBuffer vertices = stack.malloc(Float.BYTES, 6 * 5 * Float.BYTES);
            vertex(vertices, quad.left, quad.bottom, uv.left, uv.bottom);
            vertex(vertices, quad.right, quad.bottom, uv.right, uv.bottom);
            vertex(vertices, quad.right, quad.top, uv.right, uv.top);
            vertex(vertices, quad.left, quad.bottom, uv.left, uv.bottom);
            vertex(vertices, quad.right, quad.top, uv.right, uv.top);
            vertex(vertices, quad.left, quad.top, uv.left, uv.top);
            GpuBufferSlice vertexBuffer = encoder.transientMemory()
                    .uploadGpu(vertices.flip(), Float.BYTES, GpuBuffer.USAGE_VERTEX);

            try (RenderPass pass = encoder.createRenderPass(() -> "Spyglass Rewind", RenderPassLayouts.COLOR_ONLY, target, Optional.empty())) {
                pass.setPipeline(pipeline);
                pass.setVertexBuffer(0, vertexBuffer);
                pass.setUniform("InSampler", source, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
                pass.draw(6, 1, 0, 0);
            }
        }
        return true;
    }

    private static void vertex(ByteBuffer vertices, float x, float y, float u, float v) {
        vertices.putFloat(2 * x - 1).putFloat(2 * y - 1).putFloat(0).putFloat(u).putFloat(v);
    }

    record Bounds(float left, float bottom, float right, float top) {
        private static final Bounds FULL = new Bounds(0, 0, 1, 1);
    }
}
