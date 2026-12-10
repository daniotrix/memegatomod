package com.otrix.gato;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/** Elige la animacion segun lo que hace el jugador y dibuja al gato. */
public final class CatControl {
    private static final Identifier TEXTURE = Identifier.of(GatoClient.ID, "textures/entity/cat.png");
    private static final float SCALE = 0.01f * 1.6f;      // cm -> bloques, gato de ~1.75 bloques

    static final class Info { int id; float speed; boolean onGround, sprinting, swimming, sneaking, breaking, climbing; float dy; float swing; float bodyYaw; }
    static final class Ctl {
        String state = "", cur = "comboboxstandby", prev = "comboboxstandby"; float curT, prevT, fade = 1; float punchT = -1; long last = System.nanoTime();
    }
    private static final Map<LivingEntityRenderState, Info> INFO = new WeakHashMap<>();
    private static final Map<Integer, Ctl> CTL = new HashMap<>();

    static Info infoOf(PlayerEntity p, float td) {
        Info i = new Info();
        i.id = p.getId();
        i.speed = (float) Math.hypot(p.getX() - p.prevX, p.getZ() - p.prevZ) * 20.0f;
        i.onGround = p.isOnGround(); i.sprinting = p.isSprinting(); i.swimming = p.isTouchingWater(); i.sneaking = p.isSneaking();
        i.swing = p.getHandSwingProgress(td);
        i.climbing = p.isClimbing(); i.dy = (float) (p.getY() - p.prevY) * 20.0f;
        i.swimming = p.isSwimming() || (p.isTouchingWater() && !p.isOnGround());
        var mc = net.minecraft.client.MinecraftClient.getInstance();
        i.breaking = p == mc.player && mc.interactionManager != null && mc.interactionManager.isBreakingBlock();
        i.bodyYaw = MathHelper.lerpAngleDegrees(td, p.prevBodyYaw, p.bodyYaw);
        return i;
    }

    public static void capture(PlayerEntity p, LivingEntityRenderState s, float td) {
        Info i = infoOf(p, td);
        synchronized (INFO) { INFO.put(s, i); }
    }

    // Estados y sus animaciones (si hay varias, se elige una al azar cada vez que se entra al estado):
    //  break: combobox | punch: Punch_Combo_1 | climb: climbing_up_wall | swim: Swim_Forward
    //  run: RunFast o Running | walk: Walking o Skip_Forward | idle: comboboxstandby o Phone_Conversation
    private static String choose(Info i, Ctl c) {
        if (i.breaking) return "break";
        if (i.swing > 0 || (c.punchT >= 0 && c.punchT < 0.55f)) return "punch";
        if (i.climbing && !i.onGround) return "climb";
        if (i.swimming) return "swim";
        if (!i.onGround) return "walk";
        if (i.speed > 5.0f || (i.sprinting && i.speed > 1.0f)) return "run";
        if (i.speed > 0.6f) return "walk";
        return "idle";
    }

    private static String pickClip(String state) {
        String[] l = switch (state) {
            case "break" -> new String[]{"combobox"};
            case "punch" -> new String[]{"Punch_Combo_1"};
            case "climb" -> new String[]{"climbing_up_wall"};
            case "swim" -> new String[]{"Swim_Forward"};
            case "run" -> new String[]{"RunFast", "Running"};
            case "walk" -> new String[]{"Walking", "Skip_Forward"};
            default -> new String[]{"comboboxstandby", "Phone_Conversation"};
        };
        return l[java.util.concurrent.ThreadLocalRandom.current().nextInt(l.length)];
    }

    private static CatPose sampleNamed(CatData d, String name, float t) {
        return CatPose.sample(d, d.clip(name), t);
    }

    /** avanza el controlador de animacion y devuelve la pose actual; el nombre del clip queda en c.cur */
    private static CatPose update(CatData d, Info i, Ctl c) {
        long now = System.nanoTime(); float dt = Math.min(0.1f, (now - c.last) / 1e9f); c.last = now;
        if (i.swing > 0 && c.punchT < 0) c.punchT = 0;
        if (c.punchT >= 0) { c.punchT += dt; if (i.swing <= 0 && c.punchT > 0.55f) c.punchT = -1; }
        String st = choose(i, c);
        if (!st.equals(c.state)) {
            c.state = st;
            String want = pickClip(st);
            c.prev = c.cur; c.prevT = c.curT; c.cur = want; c.curT = st.equals("punch") ? 0 : c.curT; c.fade = 0;
        }
        float rate = switch (c.cur) {
            case "Walking" -> MathHelper.clamp(i.speed / 4.0f, 0.6f, 1.6f);
            case "Skip_Forward" -> i.onGround ? MathHelper.clamp(i.speed / 2.5f, 0.7f, 2.0f) : 1.0f;
            case "RunFast" -> MathHelper.clamp(i.speed / 7.0f, 0.8f, 1.4f);
            case "Running" -> MathHelper.clamp(i.speed / 6.0f, 0.8f, 1.4f);
            case "Punch_Combo_1" -> 1.6f;
            case "climbing_up_wall" -> Math.abs(i.dy) > 0.2f ? MathHelper.clamp(Math.abs(i.dy) / 2.0f, 0.5f, 1.5f) : 0.0f;
            default -> 1.0f;
        };
        c.curT += dt * rate; c.prevT += dt; c.fade = Math.min(1, c.fade + dt / 0.18f);
        CatPose pose = sampleNamed(d, c.cur, c.curT);
        if (c.fade < 1) pose = CatPose.blend(sampleNamed(d, c.prev, c.prevT), pose, c.fade);
        return pose;
    }

    private static void emit(VertexConsumerProvider vcp, MatrixStack.Entry en, CatData d, short[] ix, float[] pp, float[] nn, int light) {
        VertexConsumer buf = vcp.getBuffer(RenderLayer.getEntityCutoutNoCull(CatTexture.get()));
        for (int k = 0; k < ix.length; k += 3) {
            for (int q = 0; q < 4; q++) {      // triangulo como quad con el ultimo vertice repetido
                int v = ix[k + Math.min(q, 2)] & 0xFFFF;
                buf.vertex(en, pp[v * 3], pp[v * 3 + 1], pp[v * 3 + 2]).color(255, 255, 255, 255)
                   .texture(d.uv[v * 2], d.uv[v * 2 + 1]).overlay(OverlayTexture.DEFAULT_UV).light(light)
                   .normal(en, nn[v * 3], nn[v * 3 + 1], nn[v * 3 + 2]);
            }
        }
    }

    private static boolean failed;
    private static void fail(Throwable t) {
        if (!failed) { failed = true; org.slf4j.LoggerFactory.getLogger("gato_jugador").error("El mod del gato fallo; se usa el modelo normal", t); }
    }

    public static boolean draw(LivingEntityRenderState s, MatrixStack m, VertexConsumerProvider vcp, int light) {
        if (failed) return false;
        try { return draw0(s, m, vcp, light); } catch (Throwable t) { fail(t); return false; }
    }

    public static boolean drawFirstPerson(MatrixStack m, VertexConsumerProvider vcp, int light, PlayerEntity p, float td) {
        if (failed) return false;
        try { return drawFirstPerson0(m, vcp, light, p, td); } catch (Throwable t) { fail(t); return false; }
    }

    /** dibuja el brazo del gato en primera persona; si algo falla, devuelve false y se ve la mano normal */
    public static boolean armsOk(boolean right, MatrixStack m, VertexConsumerProvider vcp, int light) {
        if (failed) return false;
        try { CatArms.draw(right, m, vcp, light); return true; } catch (Throwable t) { fail(t); return false; }
    }

    private static boolean draw0(LivingEntityRenderState s, MatrixStack m, VertexConsumerProvider vcp, int light) {
        Info i; synchronized (INFO) { i = INFO.get(s); }
        if (i == null) return false;
        CatData d = CatData.get();
        Ctl c = CTL.computeIfAbsent(i.id, k -> new Ctl());
        CatPose pose = update(d, i, c);
        float[] pp = new float[d.nv * 3], nn = new float[d.nv * 3];
        pose.skin(d, pp, nn);
        m.push();
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-i.bodyYaw));
        m.scale(SCALE, SCALE, SCALE);
        emit(vcp, m.peek(), d, d.idx, pp, nn, light);
        m.pop();
        return true;
    }

    /** Primera persona: si pica o golpea, dibuja las dos patas del gato dando los golpes (animacion real). */
    private static boolean drawFirstPerson0(MatrixStack m, VertexConsumerProvider vcp, int light, PlayerEntity p, float td) {
        Info i = infoOf(p, td);
        if (!(i.breaking || i.swing > 0)) { CTL.computeIfAbsent(i.id, k -> new Ctl()).last = System.nanoTime(); return false; }
        CatData d = CatData.get();
        Ctl c = CTL.computeIfAbsent(i.id, k -> new Ctl());
        CatPose pose = update(d, i, c);
        float[] pp = new float[d.nv * 3], nn = new float[d.nv * 3];
        pose.skin(d, pp, nn);
        // camara: sobre la cabeza (hueso 5) y atras, para ver antebrazos y patas al frente
        float hx = pose.world[5 * 16 + 12], hy = pose.world[5 * 16 + 13] + 10f, hz = pose.world[5 * 16 + 14] - 26f;
        for (int v = 0; v < d.nv; v++) { pp[v * 3] -= hx; pp[v * 3 + 1] -= hy; pp[v * 3 + 2] -= hz; }
        m.push();
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180f));
        float S = SCALE * 1.35f;
        m.scale(S, S, S);
        emit(vcp, m.peek(), d, d.armIdx, pp, nn, light);
        m.pop();
        return true;
    }
}
