package win.transgirls.streamproof.mixin.components.base.world;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.debug.EntityHitboxDebugRenderer;
import net.minecraft.world.debug.DebugDataStore;
import org.spongepowered.asm.mixin.Mixin;
import win.transgirls.streamproof.Streamproof;

@Mixin(EntityHitboxDebugRenderer.class)
public class DebugHitboxes {
    @WrapMethod(method = "render")
    private void wrapRender(double cameraX, double cameraY, double cameraZ, DebugDataStore store, Frustum frustum, float tickProgress, Operation<Void> original) {
        Streamproof.emittingHitboxes = true;
        try {
            original.call(cameraX, cameraY, cameraZ, store, frustum, tickProgress);
        } finally {
            Streamproof.emittingHitboxes = false;
        }
    }
}
