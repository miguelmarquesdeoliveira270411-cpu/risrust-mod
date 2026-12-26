package dev.prisrust.mod.mixin;

import dev.prisrust.mod.PrisMod;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class ZoomMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void prisrust$zoom(Camera camera, float partialTick, boolean useSetting, CallbackInfoReturnable<Float> cir) {
        // Só o mundo; a mão na tela continua igual.
        if (useSetting) cir.setReturnValue(cir.getReturnValueF() * PrisMod.zoomFactor());
    }
}
