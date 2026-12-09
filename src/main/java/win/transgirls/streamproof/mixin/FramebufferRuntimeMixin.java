package win.transgirls.streamproof.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import win.transgirls.streamproof.Streamproof;
import win.transgirls.streamproof.api.StreamproofAPI;
import win.transgirls.streamproof.systems.gl.StreamproofFramebuffer;
import win.transgirls.streamproof.tools.StreamproofImpl;

@Mixin(MinecraftClient.class)
public class FramebufferRuntimeMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void headTick(boolean bl, CallbackInfo ci) {
        Streamproof.renderStates.clear();
        Streamproof.renderCommands.clear();
        if (StreamproofAPI.getImpl() instanceof StreamproofImpl impl) {
            if (impl.framebuffers != null) {
                for (StreamproofFramebuffer fb : impl.framebuffers) {
                    if (fb.dirty) {
                        fb.clear();
                    }
                }
            }
        }
    }

    @Inject(method = "onResolutionChanged", at = @At("TAIL"))
    private void tailResized(CallbackInfo ci) {
        if (StreamproofAPI.getImpl() instanceof StreamproofImpl impl) {
            if (impl.framebuffers != null) {
                for (StreamproofFramebuffer fb : impl.framebuffers) {
                    fb.fit();
                }
            }
        }
    }
}