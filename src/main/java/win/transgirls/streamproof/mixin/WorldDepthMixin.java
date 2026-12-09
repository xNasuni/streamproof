package win.transgirls.streamproof.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.opengl.GlTexture;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.ResourceHandle;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import win.transgirls.streamproof.api.StreamproofAPI;
import win.transgirls.streamproof.systems.gl.GL;
import win.transgirls.streamproof.tools.StreamproofImpl;

@Mixin(LevelRenderer.class)
public class WorldDepthMixin {
    @Shadow
    @Final
    private LevelTargetBundle targets;

    @Inject(method = "addLateDebugPass", at = @At("HEAD"))
    private void addWorldDepthPass(FrameGraphBuilder frame, CameraRenderState camera, GpuBufferSlice fog, Matrix4fc modelViewMatrix, CallbackInfo ci) {
        FramePass pass = frame.addPass("streamproof_world_depth");
        this.targets.main = pass.readsAndWrites(this.targets.main);

        ResourceHandle<RenderTarget> main = this.targets.main;
        pass.executes(() -> {
            if (StreamproofAPI.getImpl() instanceof StreamproofImpl impl && impl.worldFb != null && main.get().getDepthTexture() instanceof GlTexture depth) {
                GL.copyDepth(depth.glId(), impl.worldFb.depthTexture, depth.getWidth(0), depth.getHeight(0));
            }
        });
    }
}
