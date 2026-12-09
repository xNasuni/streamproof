package win.transgirls.streamproof.mixin.components.base.world;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.gizmos.Gizmo;
import net.minecraft.gizmos.GizmoPrimitives;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import win.transgirls.streamproof.Streamproof;
import win.transgirls.streamproof.api.StreamproofAPI;
import win.transgirls.streamproof.api.types.RenderTarget;

@Mixin(LevelRenderer.class)
public class DebugGizmos {
    @Unique
    private DrawableGizmoPrimitives streamproof$hitboxes = new DrawableGizmoPrimitives();

    @Inject(method = "finalizeGizmoCollection", at = @At("HEAD"))
    private void resetHitboxPrimitives(CallbackInfo ci) {
        this.streamproof$hitboxes = new DrawableGizmoPrimitives();
    }

    @WrapOperation(method = "finalizeGizmoCollection", at = @At(value = "INVOKE", target = "Lnet/minecraft/gizmos/Gizmo;emit(Lnet/minecraft/gizmos/GizmoPrimitives;F)V"))
    private void routeHitboxGizmo(Gizmo gizmo, GizmoPrimitives primitives, float alphaMultiplier, Operation<Void> original) {
        original.call(gizmo, Streamproof.hitboxGizmos.remove(gizmo) ? this.streamproof$hitboxes : primitives, alphaMultiplier);
    }

    @WrapOperation(method = "submitFeatures", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/gizmos/DrawableGizmoPrimitives;submit(Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;Z)V"))
    private void tagGizmoSubmit(DrawableGizmoPrimitives primitives, SubmitNodeCollector submitNodeCollector, CameraRenderState cameraRenderState, boolean onTop, Operation<Void> original) {
        StreamproofAPI.begin("DEBUG_OTHER", onTop ? RenderTarget.WorldOnTop : RenderTarget.World);
        try {
            original.call(primitives, submitNodeCollector, cameraRenderState, onTop);
        } finally {
            StreamproofAPI.end("DEBUG_OTHER");
        }

        if (onTop) {
            return;
        }

        StreamproofAPI.begin("DEBUG_HITBOXES");
        try {
            original.call(this.streamproof$hitboxes, submitNodeCollector, cameraRenderState, false);
        } finally {
            StreamproofAPI.end("DEBUG_HITBOXES");
        }
    }
}
