package com.otrix.gato;

/** Muestreo de animaciones, mezcla de poses y skinning por CPU. */
public final class CatPose {
    public final float[] T, R, S;
    public float[] world;   // matrices de mundo de los huesos tras skin()
    public CatPose(int nj) { T = new float[nj * 3]; R = new float[nj * 4]; S = new float[nj * 3]; }

    public static CatPose sample(CatData d, CatData.Clip c, float time) {
        CatPose p = new CatPose(d.nj);
        System.arraycopy(d.bindT, 0, p.T, 0, p.T.length);
        System.arraycopy(d.bindR, 0, p.R, 0, p.R.length);
        System.arraycopy(d.bindS, 0, p.S, 0, p.S.length);
        float t = c.dur > 0 ? ((time % c.dur) + c.dur) % c.dur : 0;
        for (CatData.Chan ch : c.chans) {
            int n = ch.t.length, i = 0;
            while (i < n - 2 && ch.t[i + 1] <= t) i++;
            int j = Math.min(i + 1, n - 1);
            float span = ch.t[j] - ch.t[i], u = span > 1e-6f ? Math.max(0, Math.min(1, (t - ch.t[i]) / span)) : 0;
            int J = ch.joint;
            if (ch.path == 1) {
                float[] q = new float[4];
                float dot = 0; for (int k = 0; k < 4; k++) dot += ch.v[i * 4 + k] * ch.v[j * 4 + k];
                float sg = dot < 0 ? -1 : 1, len = 0;
                for (int k = 0; k < 4; k++) { q[k] = ch.v[i * 4 + k] * (1 - u) + sg * ch.v[j * 4 + k] * u; len += q[k] * q[k]; }
                len = (float) Math.sqrt(len); for (int k = 0; k < 4; k++) p.R[J * 4 + k] = q[k] / len;
            } else {
                float[] dst = ch.path == 0 ? p.T : p.S;
                for (int k = 0; k < 3; k++) dst[J * 3 + k] = ch.v[i * 3 + k] * (1 - u) + ch.v[j * 3 + k] * u;
                if (ch.path == 0 && d.parent[J] < 0) {
                    dst[J * 3] = dst[J * 3] - c.meanRootXZ[0] + d.bindT[J * 3];
                    dst[J * 3 + 2] = dst[J * 3 + 2] - c.meanRootXZ[1] + d.bindT[J * 3 + 2];
                }
            }
        }
        return p;
    }

    public static CatPose blend(CatPose a, CatPose b, float u) {
        CatPose p = new CatPose(a.T.length / 3);
        for (int i = 0; i < p.T.length; i++) p.T[i] = a.T[i] * (1 - u) + b.T[i] * u;
        for (int i = 0; i < p.S.length; i++) p.S[i] = a.S[i] * (1 - u) + b.S[i] * u;
        for (int j = 0; j < p.R.length / 4; j++) {
            float dot = 0; for (int k = 0; k < 4; k++) dot += a.R[j * 4 + k] * b.R[j * 4 + k];
            float sg = dot < 0 ? -1 : 1, len = 0; float[] q = new float[4];
            for (int k = 0; k < 4; k++) { q[k] = a.R[j * 4 + k] * (1 - u) + sg * b.R[j * 4 + k] * u; len += q[k] * q[k]; }
            len = (float) Math.sqrt(len); for (int k = 0; k < 4; k++) p.R[j * 4 + k] = q[k] / len;
        }
        return p;
    }

    /** matriz columna-mayor 4x4 desde traslacion, cuaternion (x,y,z,w), escala */
    static void trs(float[] m, float tx, float ty, float tz, float x, float y, float z, float w, float sx, float sy, float sz) {
        m[0] = (1 - 2 * (y * y + z * z)) * sx; m[1] = (2 * (x * y + z * w)) * sx; m[2] = (2 * (x * z - y * w)) * sx; m[3] = 0;
        m[4] = (2 * (x * y - z * w)) * sy; m[5] = (1 - 2 * (x * x + z * z)) * sy; m[6] = (2 * (y * z + x * w)) * sy; m[7] = 0;
        m[8] = (2 * (x * z + y * w)) * sz; m[9] = (2 * (y * z - x * w)) * sz; m[10] = (1 - 2 * (x * x + y * y)) * sz; m[11] = 0;
        m[12] = tx; m[13] = ty; m[14] = tz; m[15] = 1;
    }
    static void mul(float[] a, int ao, float[] b, int bo, float[] out, int oo) {
        for (int c = 0; c < 4; c++) for (int r = 0; r < 4; r++) {
            float s = 0; for (int k = 0; k < 4; k++) s += a[ao + k * 4 + r] * b[bo + c * 4 + k];
            out[oo + c * 4 + r] = s;
        }
    }

    /** devuelve posiciones (x,y,z por vertice, en cm) y normales ya con skinning */
    public void skin(CatData d, float[] outPos, float[] outNor) {
        float[] world = new float[d.nj * 16]; this.world = world; float[] local = new float[16], jm = new float[d.nj * 16];
        for (int oi = 0; oi < d.nj; oi++) {
            int i = d.order[oi];
            trs(local, T[i * 3], T[i * 3 + 1], T[i * 3 + 2], R[i * 4], R[i * 4 + 1], R[i * 4 + 2], R[i * 4 + 3], S[i * 3], S[i * 3 + 1], S[i * 3 + 2]);
            if (d.parent[i] >= 0) mul(world, d.parent[i] * 16, local, 0, world, i * 16);
            else System.arraycopy(local, 0, world, i * 16, 16);
            mul(world, i * 16, d.ibm, i * 16, jm, i * 16);
        }
        for (int v = 0; v < d.nv; v++) {
            float px = d.pos[v * 3], py = d.pos[v * 3 + 1], pz = d.pos[v * 3 + 2];
            float nx = d.nor[v * 3], ny = d.nor[v * 3 + 1], nz = d.nor[v * 3 + 2];
            float ox = 0, oy = 0, oz = 0, mx = 0, my = 0, mz = 0;
            for (int k = 0; k < 4; k++) {
                float w = d.wt[v * 4 + k]; if (w <= 0) continue;
                int o = (d.jt[v * 4 + k] & 0xFF) * 16;
                ox += w * (jm[o] * px + jm[o + 4] * py + jm[o + 8] * pz + jm[o + 12]);
                oy += w * (jm[o + 1] * px + jm[o + 5] * py + jm[o + 9] * pz + jm[o + 13]);
                oz += w * (jm[o + 2] * px + jm[o + 6] * py + jm[o + 10] * pz + jm[o + 14]);
                mx += w * (jm[o] * nx + jm[o + 4] * ny + jm[o + 8] * nz);
                my += w * (jm[o + 1] * nx + jm[o + 5] * ny + jm[o + 9] * nz);
                mz += w * (jm[o + 2] * nx + jm[o + 6] * ny + jm[o + 10] * nz);
            }
            float l = (float) Math.sqrt(mx * mx + my * my + mz * mz); if (l < 1e-6f) l = 1;
            outPos[v * 3] = ox; outPos[v * 3 + 1] = oy; outPos[v * 3 + 2] = oz;
            outNor[v * 3] = mx / l; outNor[v * 3 + 1] = my / l; outNor[v * 3 + 2] = mz / l;
        }
    }
}
