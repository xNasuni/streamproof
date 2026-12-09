package win.transgirls.streamproof.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.opengl.GlStateManager;
import org.spongepowered.asm.mixin.Mixin;
import win.transgirls.streamproof.api.StreamproofAPI;
import win.transgirls.streamproof.systems.gl.StreamproofFramebuffer;
import win.transgirls.streamproof.tools.StreamproofImpl;

@Mixin(GlStateManager.class)
public class FramebufferBindMixin {
    @WrapMethod(method = "_glBindFramebuffer")
    private static void wrapBindFramebuffer(int target, int framebuffer, Operation<Void> original) {
        if (StreamproofAPI.getImpl() instanceof StreamproofImpl impl) {
            boolean streamproofFboBound = false;
            if (impl.framebuffers != null) {
                for (StreamproofFramebuffer fb : impl.framebuffers) {
                    if (fb.bound) {
                        fb.lastFbo = framebuffer;
                        streamproofFboBound = true;
                    }
                }
            }

            if (streamproofFboBound) {
                return;
            }
        }

        original.call(target, framebuffer);
    }
}