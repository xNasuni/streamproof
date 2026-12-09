package win.transgirls.streamproof.mixin.components.base.world;

import net.minecraft.world.debug.gizmo.Gizmo;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.world.debug.gizmo.VisibilityConfigurable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import win.transgirls.streamproof.Streamproof;

@Mixin(GizmoDrawing.class)
public class HitboxGizmoRecorder {
    @Inject(method = "collect", at = @At("HEAD"))
    private static void recordHitboxGizmo(Gizmo gizmo, CallbackInfoReturnable<VisibilityConfigurable> cir) {
        if (Streamproof.emittingHitboxes) {
            Streamproof.hitboxGizmos.add(gizmo);
        }
    }
}
