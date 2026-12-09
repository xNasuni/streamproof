package win.transgirls.streamproof.mixin.components.base.world;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.gizmo.GizmoDrawerImpl;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.world.debug.gizmo.Gizmo;
import net.minecraft.world.debug.gizmo.GizmoDrawer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import win.transgirls.streamproof.Streamproof;
import win.transgirls.streamproof.api.StreamproofAPI;
import win.transgirls.streamproof.api.types.RenderTarget;
import win.transgirls.streamproof.tools.StreamproofImpl;

@Mixin(WorldRenderer.class)
public class DebugGizmos {
    @Unique
    private GizmoDrawerImpl streamproof$hitboxes = new GizmoDrawerImpl();

    @Inject(method = "collectGizmos", at = @At("HEAD"))
    private void resetHitboxDrawer(CallbackInfo ci) {
        this.streamproof$hitboxes = new GizmoDrawerImpl();
    }

    @WrapOperation(method = "collectGizmos", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/debug/gizmo/Gizmo;draw(Lnet/minecraft/world/debug/gizmo/GizmoDrawer;F)V"))
    private void routeHitboxGizmo(Gizmo gizmo, GizmoDrawer drawer, float opacity, Operation<Void> original) {
        original.call(gizmo, Streamproof.hitboxGizmos.remove(gizmo) ? this.streamproof$hitboxes : drawer, opacity);
    }

    @WrapOperation(method = "method_62214", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/gizmo/GizmoDrawerImpl;draw(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/client/render/state/CameraRenderState;Lorg/joml/Matrix4f;)V"))
    private void drawStandardGizmos(GizmoDrawerImpl drawer, MatrixStack matrices, VertexConsumerProvider vertexConsumers, CameraRenderState cameraRenderState, Matrix4f posMatrix, Operation<Void> original) {
        streamproof$draw("DEBUG_OTHER", RenderTarget.World, drawer, matrices, vertexConsumers, cameraRenderState, posMatrix, original);
        streamproof$draw("DEBUG_HITBOXES", RenderTarget.World, this.streamproof$hitboxes, matrices, vertexConsumers, cameraRenderState, posMatrix, original);
    }

    @WrapOperation(method = "method_75413", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/gizmo/GizmoDrawerImpl;draw(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/client/render/state/CameraRenderState;Lorg/joml/Matrix4f;)V"))
    private void drawAlwaysOnTopGizmos(GizmoDrawerImpl drawer, MatrixStack matrices, VertexConsumerProvider vertexConsumers, CameraRenderState cameraRenderState, Matrix4f posMatrix, Operation<Void> original) {
        streamproof$draw("DEBUG_OTHER", RenderTarget.WorldOnTop, drawer, matrices, vertexConsumers, cameraRenderState, posMatrix, original);
    }

    @Unique
    private static void streamproof$draw(String id, RenderTarget target, GizmoDrawerImpl drawer, MatrixStack matrices, VertexConsumerProvider vertexConsumers, CameraRenderState cameraRenderState, Matrix4f posMatrix, Operation<Void> original) {
        if (drawer.isEmpty() || !(StreamproofAPI.getImpl() instanceof StreamproofImpl impl) || !impl.isReady() || !impl.isStreamproof(id)) {
            original.call(drawer, matrices, vertexConsumers, cameraRenderState, posMatrix);
            return;
        }

        impl.forceDraw(vertexConsumers);
        StreamproofAPI.start(target);
        try {
            original.call(drawer, matrices, vertexConsumers, cameraRenderState, posMatrix);
        } finally {
            impl.forceDraw(vertexConsumers);
            StreamproofAPI.stop(target);
        }
    }
}
