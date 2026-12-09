package win.transgirls.streamproof.mixin.components.base.world;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.util.debug.DebugValueAccess;
import org.spongepowered.asm.mixin.Mixin;
import win.transgirls.streamproof.Streamproof;

@Mixin(EntityHitboxDebugRenderer.class)
public class DebugHitboxes {
    @WrapMethod(method = "emitGizmos")
    private void wrapEmitGizmos(double camX, double camY, double camZ, DebugValueAccess debugValues, Frustum frustum, float partialTicks, Operation<Void> original) {
        Streamproof.emittingHitboxes = true;
        try {
            original.call(camX, camY, camZ, debugValues, frustum, partialTicks);
        } finally {
            Streamproof.emittingHitboxes = false;
        }
    }
}
