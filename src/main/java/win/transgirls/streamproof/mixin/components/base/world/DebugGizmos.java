package win.transgirls.streamproof.mixin.components.base.world;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.gizmos.Gizmo;
import net.minecraft.gizmos.GizmoPrimitives;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import win.transgirls.streamproof.Streamproof;
import win.transgirls.streamproof.api.StreamproofAPI;
import win.transgirls.streamproof.api.types.RenderTarget;
import win.transgirls.streamproof.tools.StreamproofImpl;

@Mixin(LevelRenderer.class)
public class DebugGizmos {
    @Unique
    private DrawableGizmoPrimitives streamproof$hitboxes = new DrawableGizmoPrimitives();

    @Unique
    private static void streamproof$render(String id, RenderTarget target, DrawableGizmoPrimitives primitives, PoseStack poseStack, MultiBufferSource bufferSource, CameraRenderState camera, Matrix4fc modelViewMatrix, Operation<Void> original) {
        if (primitives.isEmpty() || !(StreamproofAPI.getImpl() instanceof StreamproofImpl impl) || !impl.isReady() || !impl.isStreamproof(id)) {
            original.call(primitives, poseStack, bufferSource, camera, modelViewMatrix);
            return;
        }

        impl.forceDraw(bufferSource);
        StreamproofAPI.start(target);
        try {
            original.call(primitives, poseStack, bufferSource, camera, modelViewMatrix);
        } finally {
            impl.forceDraw(bufferSource);
            StreamproofAPI.stop(target);
        }
    }

    @Inject(method = "finalizeGizmoCollection", at = @At("HEAD"))
    private void resetHitboxPrimitives(CallbackInfo ci) {
        this.streamproof$hitboxes = new DrawableGizmoPrimitives();
    }

    @WrapOperation(method = "finalizeGizmoCollection", at = @At(value = "INVOKE", target = "Lnet/minecraft/gizmos/Gizmo;emit(Lnet/minecraft/gizmos/GizmoPrimitives;F)V"))
    private void routeHitboxGizmo(Gizmo gizmo, GizmoPrimitives primitives, float alphaMultiplier, Operation<Void> original) {
        original.call(gizmo, Streamproof.hitboxGizmos.remove(gizmo) ? this.streamproof$hitboxes : primitives, alphaMultiplier);
    }

    @WrapOperation(method = "lambda$addMainPass$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/gizmos/DrawableGizmoPrimitives;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lorg/joml/Matrix4fc;)V"))
    private void renderStandardGizmos(DrawableGizmoPrimitives primitives, PoseStack poseStack, MultiBufferSource bufferSource, CameraRenderState camera, Matrix4fc modelViewMatrix, Operation<Void> original) {
        streamproof$render("DEBUG_OTHER", RenderTarget.World, primitives, poseStack, bufferSource, camera, modelViewMatrix, original);
        streamproof$render("DEBUG_HITBOXES", RenderTarget.World, this.streamproof$hitboxes, poseStack, bufferSource, camera, modelViewMatrix, original);
    }

    @WrapOperation(method = "lambda$addLateDebugPass$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/gizmos/DrawableGizmoPrimitives;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/renderer/state/level/CameraRenderState;Lorg/joml/Matrix4fc;)V"))
    private void renderAlwaysOnTopGizmos(DrawableGizmoPrimitives primitives, PoseStack poseStack, MultiBufferSource bufferSource, CameraRenderState camera, Matrix4fc modelViewMatrix, Operation<Void> original) {
        streamproof$render("DEBUG_OTHER", RenderTarget.WorldOnTop, primitives, poseStack, bufferSource, camera, modelViewMatrix, original);
    }
}
