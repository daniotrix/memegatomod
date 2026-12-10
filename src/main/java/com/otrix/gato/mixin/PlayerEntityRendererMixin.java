package com.otrix.gato.mixin;

import com.otrix.gato.CatArms;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Primera persona: la mano de Steve se cambia por el brazo del gato. */
@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin {
    @Inject(method = "renderRightArm", at = @At("HEAD"), cancellable = true)
    private void gato$right(MatrixStack m, VertexConsumerProvider v, int light, Identifier skin, boolean sleeve, CallbackInfo ci) {
        if (com.otrix.gato.CatControl.armsOk(true, m, v, light)) ci.cancel();
    }

    @Inject(method = "renderLeftArm", at = @At("HEAD"), cancellable = true)
    private void gato$left(MatrixStack m, VertexConsumerProvider v, int light, Identifier skin, boolean sleeve, CallbackInfo ci) {
        if (com.otrix.gato.CatControl.armsOk(false, m, v, light)) ci.cancel();
    }
}
