package win.transgirls.streamproof.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.DefaultFramebufferSet;
import net.minecraft.client.render.FrameGraphBuilder;
import net.minecraft.client.render.FramePass;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.util.Handle;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import win.transgirls.streamproof.api.StreamproofAPI;
import win.transgirls.streamproof.systems.gl.GL;
import win.transgirls.streamproof.tools.StreamproofImpl;

@Mixin(WorldRenderer.class)
public class WorldDepthMixin {
    @Shadow
    @Final
    private DefaultFramebufferSet framebufferSet;

    @Inject(method = "renderLateDebug", at = @At("HEAD"))
    private void addWorldDepthPass(FrameGraphBuilder frameGraphBuilder, CameraRenderState cameraRenderState, GpuBufferSlice fogBuffer, Matrix4f matrix4f, CallbackInfo ci) {
        FramePass pass = frameGraphBuilder.createPass("streamproof_world_depth");
        this.framebufferSet.mainFramebuffer = pass.transfer(this.framebufferSet.mainFramebuffer);

        Handle<Framebuffer> main = this.framebufferSet.mainFramebuffer;
        pass.setRenderer(() -> {
            if (StreamproofAPI.getImpl() instanceof StreamproofImpl impl && impl.worldFb != null && main.get().getDepthAttachment() instanceof GlTexture depth) {
                GL.copyDepth(depth.getGlId(), impl.worldFb.depthTexture, depth.getWidth(0), depth.getHeight(0));
            }
        });
    }
}
