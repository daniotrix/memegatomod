package com.otrix.gato;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Brazos del gato (derecho e izquierdo) para la vista en primera persona. */
public final class CatArms {
    private static final Identifier TEXTURE = Identifier.of(GatoClient.ID, "textures/entity/cat.png");
    private static float[][] verts = new float[2][];   // x y z u v nx ny nz
    private static short[][] idx = new short[2][];

    private static synchronized void load() {
        if (verts[0] != null) return;
        try {
            byte[] all;
            try (var in = CatArms.class.getResourceAsStream("/assets/gato_jugador/mesh/arms.bin")) {
                if (in == null) throw new java.io.FileNotFoundException("/assets/gato_jugador/mesh/arms.bin no esta dentro del .jar");
                all = in.readAllBytes();
            }
            ByteBuffer b = ByteBuffer.wrap(all).order(ByteOrder.LITTLE_ENDIAN);
            for (int a = 0; a < 2; a++) {
                int nv = b.getInt(), ni = b.getInt();
                float[] v = new float[nv * 8]; for (int i = 0; i < v.length; i++) v[i] = b.getFloat();
                short[] ix = new short[ni]; for (int i = 0; i < ni; i++) ix[i] = b.getShort();
                verts[a] = v; idx[a] = ix;
            }
        } catch (Exception e) { throw new RuntimeException("No pude cargar los brazos del gato: " + e, e); }
    }

    public static void draw(boolean right, MatrixStack m, VertexConsumerProvider vcp, int light) {
        load();
        int a = right ? 0 : 1;
        float[] v = verts[a]; short[] ix = idx[a];
        VertexConsumer buf = vcp.getBuffer(RenderLayer.getEntityCutoutNoCull(CatTexture.get()));
        MatrixStack.Entry en = m.peek();
        for (int k = 0; k < ix.length; k += 3) {
            for (int q = 0; q < 4; q++) {
                int o = (ix[k + Math.min(q, 2)] & 0xFFFF) * 8;
                buf.vertex(en, v[o], v[o + 1], v[o + 2]).color(255, 255, 255, 255).texture(v[o + 3], v[o + 4])
                   .overlay(OverlayTexture.DEFAULT_UV).light(light).normal(en, v[o + 5], v[o + 6], v[o + 7]);
            }
        }
    }
}
