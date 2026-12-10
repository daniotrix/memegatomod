package com.otrix.gato;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/** Malla con esqueleto (24 huesos Mixamo) y animaciones leidas de assets/gato_jugador/mesh/cat.bin. */
public final class CatData {
    public static class Chan { int joint, path; float[] t, v; }
    public static class Clip { String name; float dur; Chan[] chans; float[] meanRootXZ = new float[2]; }

    public int nv, ni, nj;
    public float[] pos, uv, nor, wt;
    public byte[] jt;
    public short[] idx;
    public int[] parent, order;
    public float[] bindT, bindR, bindS, ibm;
    public Clip[] clips;
    public short[] armIdx;   // triangulos cuyos vertices pesan sobre hombros/brazos/manos (antebrazos y manos (huesos 10, 11, 14, 15))

    private static CatData INSTANCE;

    public static synchronized CatData get() {
        if (INSTANCE == null) INSTANCE = load();
        return INSTANCE;
    }

    public Clip clip(String name) {
        for (Clip c : clips) if (c.name.equals(name)) return c;
        return clips[0];
    }

    private static CatData load() {
        try {
            byte[] all;
            try (var in = CatData.class.getResourceAsStream("/assets/gato_jugador/mesh/cat.bin")) {
                if (in == null) throw new java.io.FileNotFoundException("/assets/gato_jugador/mesh/cat.bin no esta dentro del .jar");
                all = in.readAllBytes();
            }
            ByteBuffer b = ByteBuffer.wrap(all).order(ByteOrder.LITTLE_ENDIAN);
            CatData d = new CatData();
            d.nv = b.getInt(); d.ni = b.getInt(); d.nj = b.getInt(); int na = b.getInt();
            d.pos = new float[d.nv * 3]; d.uv = new float[d.nv * 2]; d.nor = new float[d.nv * 3]; d.wt = new float[d.nv * 4];
            for (int i = 0; i < d.nv; i++) {
                for (int k = 0; k < 3; k++) d.pos[i * 3 + k] = b.getFloat();
                for (int k = 0; k < 2; k++) d.uv[i * 2 + k] = b.getFloat();
                for (int k = 0; k < 3; k++) d.nor[i * 3 + k] = b.getFloat();
                for (int k = 0; k < 4; k++) d.wt[i * 4 + k] = b.getFloat();
            }
            d.jt = new byte[d.nv * 4]; b.get(d.jt);
            d.idx = new short[d.ni]; for (int i = 0; i < d.ni; i++) d.idx[i] = b.getShort();
            d.parent = new int[d.nj]; d.bindT = new float[d.nj * 3]; d.bindR = new float[d.nj * 4]; d.bindS = new float[d.nj * 3]; d.ibm = new float[d.nj * 16];
            for (int i = 0; i < d.nj; i++) {
                d.parent[i] = b.getInt();
                for (int k = 0; k < 3; k++) d.bindT[i * 3 + k] = b.getFloat();
                for (int k = 0; k < 4; k++) d.bindR[i * 4 + k] = b.getFloat();
                for (int k = 0; k < 3; k++) d.bindS[i * 3 + k] = b.getFloat();
                for (int k = 0; k < 16; k++) d.ibm[i * 16 + k] = b.getFloat();
            }
            // orden padres-primero
            d.order = new int[d.nj]; boolean[] done = new boolean[d.nj]; int n = 0;
            while (n < d.nj) for (int i = 0; i < d.nj; i++)
                if (!done[i] && (d.parent[i] < 0 || done[d.parent[i]])) { done[i] = true; d.order[n++] = i; }
            d.clips = new Clip[na];
            for (int a = 0; a < na; a++) {
                Clip c = new Clip();
                int len = b.getInt(); byte[] nb = new byte[len]; b.get(nb); c.name = new String(nb, StandardCharsets.UTF_8);
                c.dur = b.getFloat(); int nc = b.getInt(); c.chans = new Chan[nc];
                for (int k = 0; k < nc; k++) {
                    Chan ch = new Chan(); ch.joint = b.getInt(); ch.path = b.getInt(); int cnt = b.getInt();
                    ch.t = new float[cnt]; for (int q = 0; q < cnt; q++) ch.t[q] = b.getFloat();
                    int comp = ch.path == 1 ? 4 : 3; ch.v = new float[cnt * comp]; for (int q = 0; q < ch.v.length; q++) ch.v[q] = b.getFloat();
                    c.chans[k] = ch;
                    if (ch.path == 0 && d.parent[ch.joint] < 0) {
                        // Sin "root motion": quita el desplazamiento neto de la cadera (p. ej. subir 39 cm al escalar)
                        // para que la animacion se quede en su lugar y el bucle no se corte. Minecraft mueve al jugador.
                        float T0 = ch.t[0], T1 = ch.t[cnt - 1];
                        if (T1 > T0) {
                            float[] net = new float[3];
                            for (int a3 = 0; a3 < 3; a3++) net[a3] = ch.v[(cnt - 1) * 3 + a3] - ch.v[a3];
                            for (int q = 0; q < cnt; q++) {
                                float u = (ch.t[q] - T0) / (T1 - T0);
                                for (int a3 = 0; a3 < 3; a3++) ch.v[q * 3 + a3] -= net[a3] * u;
                            }
                            if (Math.abs(net[1]) > 10f) {      // subida grande: deja la cadera a su altura normal
                                float sy = 0; for (int q = 0; q < cnt; q++) sy += ch.v[q * 3 + 1];
                                float shift = d.bindT[ch.joint * 3 + 1] - sy / cnt;
                                for (int q = 0; q < cnt; q++) ch.v[q * 3 + 1] += shift;
                            }
                        }
                        float sx = 0, sz = 0; for (int q = 0; q < cnt; q++) { sx += ch.v[q * 3]; sz += ch.v[q * 3 + 2]; }
                        c.meanRootXZ[0] = sx / cnt; c.meanRootXZ[1] = sz / cnt;
                    }
                }
                d.clips[a] = c;
            }
            boolean[] arm = new boolean[d.nv];
            for (int v = 0; v < d.nv; v++) { float s = 0; for (int k = 0; k < 4; k++) { int jj = d.jt[v * 4 + k] & 0xFF; if (jj == 10 || jj == 11 || jj == 14 || jj == 15) s += d.wt[v * 4 + k]; } arm[v] = s > 0.55f; }
            short[] tmp = new short[d.ni]; int na2 = 0;
            for (int k = 0; k < d.ni; k += 3) if (arm[d.idx[k] & 0xFFFF] && arm[d.idx[k + 1] & 0xFFFF] && arm[d.idx[k + 2] & 0xFFFF]) { tmp[na2++] = d.idx[k]; tmp[na2++] = d.idx[k + 1]; tmp[na2++] = d.idx[k + 2]; }
            d.armIdx = java.util.Arrays.copyOf(tmp, na2);
            return d;
        } catch (Exception e) {
            throw new RuntimeException("No pude cargar el modelo del gato", e);
        }
    }
}
