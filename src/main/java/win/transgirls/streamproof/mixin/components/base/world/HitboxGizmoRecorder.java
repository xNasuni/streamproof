package win.transgirls.streamproof.mixin.components.base.world;

import net.minecraft.gizmos.Gizmo;
import net.minecraft.gizmos.GizmoProperties;
import net.minecraft.gizmos.Gizmos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import win.transgirls.streamproof.Streamproof;

@Mixin(Gizmos.class)
public class HitboxGizmoRecorder {
    @Inject(method = "addGizmo", at = @At("HEAD"))
    private static void recordHitboxGizmo(Gizmo gizmo, CallbackInfoReturnable<GizmoProperties> cir) {
        if (Streamproof.emittingHitboxes) {
            Streamproof.hitboxGizmos.add(gizmo);
        }
    }
}
