package com.otrix.gato.mixin;

import com.otrix.gato.CatControl;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Primera persona: al picar/golpear se ven las dos patas del gato animadas (en vez de la mano de Steve). */
@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Inject(method = "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V",
            at = @At("HEAD"), cancellable = true)
    private void gato$hands(float td, MatrixStack m, VertexConsumerProvider.Immediate v, ClientPlayerEntity p, int light, CallbackInfo ci) {
        if (CatControl.drawFirstPerson(m, v, light, p, td)) ci.cancel();
    }
}
