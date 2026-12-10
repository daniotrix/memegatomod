package com.otrix.gato;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

/** Carga la textura directo del .jar (sin pasar por el sistema de recursos, que en Fabric depende de Fabric API). */
public final class CatTexture {
    private static Identifier id;

    public static synchronized Identifier get() {
        if (id == null) {
            try (var in = CatTexture.class.getResourceAsStream("/assets/gato_jugador/textures/entity/cat.png")) {
                if (in == null) throw new java.io.FileNotFoundException("cat.png no esta dentro del .jar");
                NativeImage img = NativeImage.read(in);
                Identifier tid = Identifier.of(GatoClient.ID, "dynamic/cat");
                NativeImageBackedTexture tex = new NativeImageBackedTexture(img);
                tex.setFilter(true, false);
                MinecraftClient.getInstance().getTextureManager().registerTexture(tid, tex);
                id = tid;
            } catch (Exception e) {
                throw new RuntimeException("No pude cargar la textura del gato: " + e, e);
            }
        }
        return id;
    }
}
