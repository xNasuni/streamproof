package win.transgirls.streamproof.mixin.imgui;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderTarget;
import foundry.imgui.impl.ImGuiHandler;
import foundry.imgui.impl.renderer.ImGuiRenderer;
import imgui.ImDrawData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import win.transgirls.streamproof.api.StreamproofAPI;
import win.transgirls.streamproof.tools.StreamproofImpl;

@Mixin(ImGuiHandler.class)
public class ImGuiDrawMixin {
    @WrapOperation(method = "endFrame", at = @At(value = "INVOKE", target = "Lfoundry/imgui/impl/renderer/ImGuiRenderer;renderDrawData(Limgui/ImDrawData;Lcom/mojang/blaze3d/pipeline/RenderTarget;)V"))
    private void wrapRenderDrawData(ImGuiRenderer renderer, ImDrawData drawData, RenderTarget target, Operation<Void> original) {
        if (!(StreamproofAPI.getImpl() instanceof StreamproofImpl impl) || !impl.isReady() || !impl.isStreamproof("STREAMPROOF_IMGUI_WINDOW")) {
            original.call(renderer, drawData, target);
            return;
        }

        impl.imguiFb.bind();
        try {
            original.call(renderer, drawData, target);
        } finally {
            impl.imguiFb.unbind();
        }
    }
}
