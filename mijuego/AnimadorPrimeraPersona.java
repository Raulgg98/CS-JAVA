package com.mijuego;

import com.jme3.asset.AssetManager;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;

import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Motor procedural + keyframes para viewmodel FPS estilo CS2 / Valorant.
 *
 * Convención de cámara jME3:
 *   +X = Izquierda, +Y = Arriba, +Z = Frente.
 *   En cadera baseX = -0.205 (derecha de pantalla), así que +X acerca el arma
 *   al centro heroico de la pantalla. Rotación intrínseca Y (yaw) -> X (pitch)
 *   -> Z (roll): pitch negativo levanta el cañón, yaw positivo gira la punta
 *   a la izquierda y roll positivo inclina la parte superior a la derecha.
 */
public class AnimadorPrimeraPersona {

    public static final int TIPO_PISTOLA = 0;
    public static final int TIPO_SUBFUSIL_ESCOPETA = 1;
    public static final int TIPO_RIFLE = 2;
    public static final int TIPO_SNIPER = 3;
    public static final int TIPO_CUCHILLO = 4;
    public static final int TIPO_GRANADA = 5;

    private static final float MAX_DT = 0.05f;
    private static final float SUBPASO_RESORTE = 1f / 120f;
    private static final float TWO_PI = FastMath.TWO_PI;

    // Tipos de easing por segmento de keyframe
    private static final int EASE_LINEAR = 0;
    private static final int EASE_SMOOTH = 1;
    private static final int EASE_SMOOTHER = 2;
    private static final int EASE_SNAP_OUT = 3;
    private static final int EASE_SNAP_IN = 4;
    private static final int EASE_OVERSHOOT = 5;
    private static final int EASE_HARD_SNAP = 6;
    private static final int EASE_BOUNCE_SET = 7;

    private enum EstiloAnim {
        PISTOLA_TACTICA,
        DEAGLE,
        DUAL,
        SUBFUSIL,
        HK_SLAP,
        RIFLE_AK,
        RIFLE_TACTICO,
        BULLPUP,
        ESCOPETA_PUMP,
        ESCOPETA_AUTO,
        ESCOPETA_MAG,
        SNIPER,
        CUCHILLO,
        GRANADA
    }

    private static final class PerfilArma {
        final int tipo;
        final EstiloAnim estilo;
        final float peso;
        final float retrocesoPos;
        final float retrocesoRot;
        final float derivaSpray;
        final float rigidezRec;
        final float cadenciaBob;
        final float amplitudBob;
        final float duracionDraw;
        final float duracionInspect;
        final float retardoCiclo;
        final float duracionCiclo;
        final boolean tieneCerrojo;
        final boolean tieneCargador;
        final boolean cicloAutomaticoTrasDisparo;

        PerfilArma(int tipo, EstiloAnim estilo, float peso,
                   float retrocesoPos, float retrocesoRot, float derivaSpray,
                   float rigidezRec, float cadenciaBob, float amplitudBob,
                   float duracionDraw, float duracionInspect,
                   float retardoCiclo, float duracionCiclo,
                   boolean tieneCerrojo, boolean tieneCargador,
                   boolean cicloAutomaticoTrasDisparo) {
            this.tipo = tipo;
            this.estilo = estilo;
            this.peso = peso;
            this.retrocesoPos = retrocesoPos;
            this.retrocesoRot = retrocesoRot;
            this.derivaSpray = derivaSpray;
            this.rigidezRec = rigidezRec;
            this.cadenciaBob = cadenciaBob;
            this.amplitudBob = amplitudBob;
            this.duracionDraw = duracionDraw;
            this.duracionInspect = duracionInspect;
            this.retardoCiclo = retardoCiclo;
            this.duracionCiclo = duracionCiclo;
            this.tieneCerrojo = tieneCerrojo;
            this.tieneCargador = tieneCargador;
            this.cicloAutomaticoTrasDisparo = cicloAutomaticoTrasDisparo;
        }
    }

    private static final class Frame {
        final float t;
        final float x, y, z;
        final float p, yw, r;
        final float hx, hy, hz;
        final float hp, hyw, hr;
        final float mx, my, mz;
        final float mp, mr;
        final float bolt;
        final float boltLift;
        final float grip;
        final float blade;
        final int ease;

        Frame(float t,
              float x, float y, float z, float p, float yw, float r,
              float hx, float hy, float hz, float hp, float hyw, float hr,
              float mx, float my, float mz, float mp, float mr,
              float bolt, float boltLift, float grip, float blade,
              int ease) {
            this.t = t;
            this.x = x; this.y = y; this.z = z;
            this.p = p; this.yw = yw; this.r = r;
            this.hx = hx; this.hy = hy; this.hz = hz;
            this.hp = hp; this.hyw = hyw; this.hr = hr;
            this.mx = mx; this.my = my; this.mz = mz;
            this.mp = mp; this.mr = mr;
            this.bolt = bolt;
            this.boltLift = boltLift;
            this.grip = grip;
            this.blade = blade;
            this.ease = ease;
        }
    }

    private static Frame kf(float t, float x, float y, float z,
                            float p, float yw, float r, int ease) {
        return new Frame(t, x, y, z, p, yw, r,
                0f, 0f, 0f, 0f, 0f, 0f,
                0f, 0f, 0f, 0f, 0f,
                0f, 0f, 0f, 0f, ease);
    }

    private static Frame kfh(float t, float x, float y, float z,
                             float p, float yw, float r,
                             float hx, float hy, float hz,
                             float hp, float hyw, float hr,
                             float bolt, float grip, int ease) {
        return new Frame(t, x, y, z, p, yw, r,
                hx, hy, hz, hp, hyw, hr,
                0f, 0f, 0f, 0f, 0f,
                bolt, 0f, grip, 0f, ease);
    }

    private static Frame kfa(float t, float x, float y, float z,
                             float p, float yw, float r,
                             float hx, float hy, float hz,
                             float hp, float hyw, float hr,
                             float mx, float my, float mz,
                             float mp, float mr,
                             float bolt, float boltLift, float grip, float blade,
                             int ease) {
        return new Frame(t, x, y, z, p, yw, r,
                hx, hy, hz, hp, hyw, hr,
                mx, my, mz, mp, mr,
                bolt, boltLift, grip, blade, ease);
    }

    private static final class EstadoPose {
        float x, y, z, p, yw, r;
        float hx, hy, hz, hp, hyw, hr;
        float mx, my, mz, mp, mr;
        float bolt, boltLift, grip, blade;

        void copiarDesde(EstadoPose o) {
            x = o.x; y = o.y; z = o.z; p = o.p; yw = o.yw; r = o.r;
            hx = o.hx; hy = o.hy; hz = o.hz; hp = o.hp; hyw = o.hyw; hr = o.hr;
            mx = o.mx; my = o.my; mz = o.mz; mp = o.mp; mr = o.mr;
            bolt = o.bolt; boltLift = o.boltLift; grip = o.grip; blade = o.blade;
        }

        void reset() {
            x = y = z = p = yw = r = 0f;
            hx = hy = hz = hp = hyw = hr = 0f;
            mx = my = mz = mp = mr = 0f;
            bolt = boltLift = grip = blade = 0f;
        }

        void copiar(Frame f) {
            x = f.x; y = f.y; z = f.z; p = f.p; yw = f.yw; r = f.r;
            hx = f.hx; hy = f.hy; hz = f.hz; hp = f.hp; hyw = f.hyw; hr = f.hr;
            mx = f.mx; my = f.my; mz = f.mz; mp = f.mp; mr = f.mr;
            bolt = f.bolt; boltLift = f.boltLift; grip = f.grip; blade = f.blade;
        }

        void interpolar(Frame a, Frame b, float e) {
            x = lerp(a.x, b.x, e); y = lerp(a.y, b.y, e); z = lerp(a.z, b.z, e);
            p = lerp(a.p, b.p, e); yw = lerp(a.yw, b.yw, e); r = lerp(a.r, b.r, e);
            hx = lerp(a.hx, b.hx, e); hy = lerp(a.hy, b.hy, e); hz = lerp(a.hz, b.hz, e);
            hp = lerp(a.hp, b.hp, e); hyw = lerp(a.hyw, b.hyw, e); hr = lerp(a.hr, b.hr, e);
            mx = lerp(a.mx, b.mx, e); my = lerp(a.my, b.my, e); mz = lerp(a.mz, b.mz, e);
            mp = lerp(a.mp, b.mp, e); mr = lerp(a.mr, b.mr, e);
            bolt = lerp(a.bolt, b.bolt, e);
            boltLift = lerp(a.boltLift, b.boltLift, e);
            grip = lerp(a.grip, b.grip, e);
            blade = lerp(a.blade, b.blade, e);
        }

        void mezclarHacia(EstadoPose dst, float alpha) {
            x = lerp(x, dst.x, alpha); y = lerp(y, dst.y, alpha); z = lerp(z, dst.z, alpha);
            p = lerp(p, dst.p, alpha); yw = lerp(yw, dst.yw, alpha); r = lerp(r, dst.r, alpha);
            hx = lerp(hx, dst.hx, alpha); hy = lerp(hy, dst.hy, alpha); hz = lerp(hz, dst.hz, alpha);
            hp = lerp(hp, dst.hp, alpha); hyw = lerp(hyw, dst.hyw, alpha); hr = lerp(hr, dst.hr, alpha);
            mx = lerp(mx, dst.mx, alpha); my = lerp(my, dst.my, alpha); mz = lerp(mz, dst.mz, alpha);
            mp = lerp(mp, dst.mp, alpha); mr = lerp(mr, dst.mr, alpha);
            bolt = lerp(bolt, dst.bolt, alpha);
            boltLift = lerp(boltLift, dst.boltLift, alpha);
            grip = lerp(grip, dst.grip, alpha);
            blade = lerp(blade, dst.blade, alpha);
        }
    }

    private static final class Resorte1D {
        float val;
        float vel;

        void reset() { val = 0f; vel = 0f; }
        void impulso(float dv) { vel += dv; }

        void actualizar(float objetivo, float rigidez, float amortiguacion, float dt) {
            float restante = dt;
            while (restante > 0f) {
                float paso = Math.min(restante, SUBPASO_RESORTE);
                float acc = (objetivo - val) * rigidez - vel * amortiguacion;
                vel += acc * paso;
                val += vel * paso;
                restante -= paso;
            }
        }

        void limitar(float min, float max) {
            if (val < min) {
                val = min;
                if (vel < 0f) vel = 0f;
            } else if (val > max) {
                val = max;
                if (vel > 0f) vel = 0f;
            }
        }
    }

    private static final class TransformacionBase {
        final Vector3f posicion;
        final Quaternion rotacion;
        TransformacionBase(Spatial s) {
            posicion = s.getLocalTranslation().clone();
            rotacion = s.getLocalRotation().clone();
        }
    }

    // ===================== LÍNEAS DE TIEMPO: DESENFUNDE =====================

    private static final Frame[] DRAW_PISTOLA = {
        kfh(0.00f, -0.020f, -0.195f, -0.055f,  0.44f,  0.22f, -0.28f,  0.015f, -0.045f, -0.04f,  0.28f, 0f, -0.18f, 0.35f,  0.3f, EASE_LINEAR),
        kfh(0.38f,  0.028f,  0.022f,  0.018f, -0.14f,  0.05f,  0.14f, -0.010f,  0.025f, -0.05f,  0.18f, 0f,  0.12f, 0.85f,  0.8f, EASE_SNAP_OUT),
        kfh(0.62f,  0.008f,  0.012f,  0.008f, -0.06f, -0.02f, -0.05f, -0.004f,  0.006f, -0.01f,  0.04f, 0f, -0.02f, 0.00f, -0.4f, EASE_HARD_SNAP),
        kfh(0.80f,  0.000f, -0.008f, -0.004f,  0.03f,  0.00f,  0.02f,  0.000f,  0.000f,  0.00f,  0.00f, 0f,  0.00f, 0.00f,  0.1f, EASE_SMOOTH),
        kfh(1.00f,  0.000f,  0.000f,  0.000f,  0.00f,  0.00f,  0.00f,  0.000f,  0.000f,  0.00f,  0.00f, 0f,  0.00f, 0.00f,  0.0f, EASE_OVERSHOOT)
    };

    // Giro completo estilo CS2/Valorant al sacar la Desert Eagle
    private static final Frame[] DRAW_DEAGLE = {
        kf(0.00f,  0.035f, -0.215f, -0.055f,  0.46f,           0.30f,  0.42f, EASE_LINEAR),
        kf(0.36f,  0.095f,  0.072f,  0.028f, -2.90f,           0.20f,  0.18f, EASE_SNAP_OUT),
        kf(0.62f,  0.022f,  0.036f,  0.012f, -TWO_PI - 0.24f, -0.06f, -0.10f, EASE_OVERSHOOT),
        kf(0.80f, -0.004f, -0.014f, -0.006f, -TWO_PI + 0.05f,  0.01f,  0.03f, EASE_SMOOTH),
        kf(1.00f,  0.000f,  0.000f,  0.000f, -TWO_PI,          0.00f,  0.00f, EASE_SNAP_OUT)
    };

    private static final Frame[] DRAW_DUAL = {
        kf(0.00f, -0.04f, -0.21f, -0.05f,  0.50f,  0.34f, -0.65f, EASE_LINEAR),
        kf(0.42f,  0.04f,  0.03f,  0.02f, -0.18f, -0.16f,  0.28f, EASE_SNAP_OUT),
        kf(0.68f,  0.01f,  0.01f,  0.01f, -0.05f,  0.07f, -0.12f, EASE_BOUNCE_SET),
        kf(1.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f, EASE_SNAP_OUT)
    };

    private static final Frame[] DRAW_AK = {
        kfh(0.00f, -0.030f, -0.220f, -0.070f,  0.48f,  0.28f,  0.38f,  0.020f, -0.040f, -0.05f,  0.24f, 0f, -0.15f, 0.0f,  0.2f, EASE_LINEAR),
        kfh(0.32f,  0.052f, -0.020f, -0.028f,  0.08f,  0.24f, -0.44f, -0.035f,  0.035f, -0.06f,  0.28f, 0f,  0.28f, 0.0f,  0.8f, EASE_SNAP_OUT),
        kfh(0.54f,  0.042f, -0.034f, -0.058f,  0.16f,  0.20f, -0.50f, -0.045f,  0.028f, -0.13f,  0.32f, 0f,  0.32f, 1.0f,  1.0f, EASE_HARD_SNAP),
        kfh(0.68f,  0.024f, -0.008f, -0.008f, -0.06f,  0.10f, -0.22f, -0.022f,  0.014f, -0.04f,  0.12f, 0f,  0.14f, 0.0f, -0.5f, EASE_HARD_SNAP),
        kfh(0.84f, -0.004f,  0.006f,  0.006f, -0.04f, -0.02f,  0.04f,  0.000f,  0.000f,  0.00f,  0.00f, 0f,  0.00f, 0.0f,  0.0f, EASE_OVERSHOOT),
        kfh(1.00f,  0.000f,  0.000f,  0.000f,  0.00f,  0.00f,  0.00f,  0.000f,  0.000f,  0.00f,  0.00f, 0f,  0.00f, 0.0f,  0.0f, EASE_SMOOTH)
    };

    private static final Frame[] DRAW_TACTICO = {
        kfh(0.00f, -0.022f, -0.195f, -0.060f,  0.40f,  0.22f,  0.30f,  0.018f, -0.030f, -0.04f,  0.20f, 0f, -0.14f, 0.2f,  0.2f, EASE_LINEAR),
        kfh(0.40f,  0.032f,  0.012f,  0.010f, -0.09f,  0.10f,  0.18f,  0.022f, -0.018f, -0.07f,  0.24f, 0f, -0.22f, 0.9f,  0.7f, EASE_SNAP_OUT),
        kfh(0.60f,  0.014f,  0.016f,  0.018f, -0.05f,  0.03f, -0.05f,  0.012f, -0.004f, -0.02f,  0.08f, 0f, -0.06f, 0.0f, -0.6f, EASE_HARD_SNAP),
        kfh(0.80f, -0.003f, -0.006f,  0.000f,  0.02f, -0.01f,  0.02f,  0.000f,  0.000f,  0.00f,  0.00f, 0f,  0.00f, 0.0f,  0.0f, EASE_SMOOTH),
        kfh(1.00f,  0.000f,  0.000f,  0.000f,  0.00f,  0.00f,  0.00f,  0.000f,  0.000f,  0.00f,  0.00f, 0f,  0.00f, 0.0f,  0.0f, EASE_OVERSHOOT)
    };

    private static final Frame[] DRAW_HK_SLAP = {
        kfh(0.00f, -0.020f, -0.200f, -0.060f,  0.38f,  0.26f,  0.32f,  0.010f,  0.010f,  0.00f,  0.10f, 0f, -0.10f, 1.0f, -0.3f, EASE_LINEAR),
        kfh(0.42f,  0.052f,  0.008f, -0.015f, -0.10f,  0.22f,  0.42f,  0.034f,  0.068f,  0.045f,-0.25f, 0f, -0.30f, 1.0f, -1.0f, EASE_SNAP_OUT),
        kfh(0.58f,  0.042f, -0.024f, -0.024f,  0.10f,  0.16f,  0.18f,  0.024f, -0.012f,  0.028f, 0.16f, 0f, -0.12f, 0.0f, -1.0f, EASE_HARD_SNAP),
        kfh(0.78f,  0.008f,  0.006f,  0.008f, -0.04f,  0.02f, -0.04f,  0.004f,  0.000f,  0.000f, 0.02f, 0f,  0.00f, 0.0f,  0.1f, EASE_OVERSHOOT),
        kfh(1.00f,  0.000f,  0.000f,  0.000f,  0.00f,  0.00f,  0.00f,  0.000f,  0.000f,  0.00f, 0.00f, 0f,  0.00f, 0.0f,  0.0f, EASE_SMOOTH)
    };

    private static final Frame[] DRAW_SNIPER = {
        kfa(0.00f, -0.050f, -0.240f, -0.085f,  0.52f,  0.34f,  0.36f,  0.02f, -0.05f, -0.06f, 0.25f, 0f, -0.20f, 0f,0f,0f,0f,0f, 0.0f, 0.0f, 0.2f, 0f, EASE_LINEAR),
        kfa(0.42f,  0.042f, -0.005f, -0.020f, -0.12f,  0.16f,  0.22f, -0.03f,  0.04f, -0.07f, 0.20f, 0f,  0.15f, 0f,0f,0f,0f,0f, 0.25f, 0.7f, 0.7f, 0f, EASE_SNAP_OUT),
        kfa(0.64f,  0.018f,  0.016f,  0.006f, -0.08f,  0.06f,  0.08f, -0.01f,  0.01f, -0.02f, 0.06f, 0f,  0.05f, 0f,0f,0f,0f,0f, 0.0f, 0.0f, 0.1f, 0f, EASE_HARD_SNAP),
        kfa(0.84f, -0.004f, -0.010f, -0.004f,  0.03f, -0.01f, -0.03f,  0.00f,  0.00f,  0.00f, 0.00f, 0f,  0.00f, 0f,0f,0f,0f,0f, 0.0f, 0.0f, 0.0f, 0f, EASE_SMOOTH),
        kfa(1.00f,  0.000f,  0.000f,  0.000f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f, 0.00f, 0f,  0.00f, 0f,0f,0f,0f,0f, 0.0f, 0.0f, 0.0f, 0f, EASE_OVERSHOOT)
    };

    private static final Frame[] DRAW_CUCHILLO = {
        kfa(0.00f,  0.050f, -0.220f, -0.060f,  0.62f,  0.52f, -1.40f, 0f,0f,0f, 0f,0f,0f, 0f,0f,0f,0f,0f, 0f, 0f, -0.5f, -0.90f, EASE_LINEAR),
        kfa(0.38f,  0.085f,  0.042f,  0.032f, -0.26f,  0.24f,  2.20f, 0f,0f,0f, 0f,0f,0f, 0f,0f,0f,0f,0f, 0f, 0f, -0.8f,  0.95f, EASE_SNAP_OUT),
        kfa(0.66f,  0.022f,  0.030f,  0.012f, -0.14f, -0.10f, TWO_PI + 0.32f, 0f,0f,0f, 0f,0f,0f, 0f,0f,0f,0f,0f, 0f, 0f, 0.5f, -0.25f, EASE_BOUNCE_SET),
        kfa(0.84f, -0.004f, -0.006f, -0.002f,  0.03f,  0.02f, TWO_PI - 0.05f, 0f,0f,0f, 0f,0f,0f, 0f,0f,0f,0f,0f, 0f, 0f, 0.1f,  0.05f, EASE_SMOOTH),
        kfa(1.00f,  0.000f,  0.000f,  0.000f,  0.00f,  0.00f, TWO_PI, 0f,0f,0f, 0f,0f,0f, 0f,0f,0f,0f,0f, 0f, 0f, 0.0f,  0.00f, EASE_SNAP_OUT)
    };

    private static final Frame[] DRAW_GRANADA = {
        kf(0.00f,  0.02f, -0.20f, -0.05f,  0.42f,  0.22f, -0.35f, EASE_LINEAR),
        kf(0.45f,  0.04f,  0.03f,  0.02f, -0.14f, -0.06f,  0.20f, EASE_SNAP_OUT),
        kf(0.75f,  0.01f, -0.01f,  0.00f,  0.04f,  0.02f, -0.05f, EASE_BOUNCE_SET),
        kf(1.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f, EASE_SMOOTH)
    };

    // ===================== LÍNEAS DE TIEMPO: RECARGA (ALTURA CS2/VALORANT) =====================

    private static final Frame[] RELOAD_AK = {
        kfa(0.00f,  0.000f,  0.000f,  0.000f,  0.00f, 0.00f,  0.00f,  0.000f,  0.000f,  0.000f,  0.00f, 0.00f,  0.00f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.0f, 0f,  0.0f, 0f, EASE_LINEAR),
        kfa(0.12f,  0.048f,  0.022f, -0.012f, -0.16f, 0.22f,  0.34f,  0.020f, -0.042f, -0.068f,  0.34f, 0.10f, -0.20f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.0f, 0f,  0.8f, 0f, EASE_SNAP_OUT),
        kfa(0.22f,  0.056f,  0.032f, -0.014f, -0.20f, 0.26f,  0.40f,  0.022f, -0.072f, -0.058f,  0.44f, 0.10f, -0.24f,  0.006f, -0.038f,  0.018f, 0.28f, -0.08f, 0.0f, 0f,  1.0f, 0f, EASE_SNAP_IN),
        kfa(0.34f,  0.048f,  0.018f, -0.018f, -0.24f, 0.22f,  0.44f,  0.026f, -0.125f, -0.048f,  0.48f, 0.06f, -0.20f,  0.014f, -0.132f,  0.010f, 0.42f, -0.14f, 0.0f, 0f,  0.25f, 0f, EASE_SMOOTH),
        kfa(0.46f,  0.052f,  0.028f, -0.014f, -0.20f, 0.24f,  0.40f,  0.022f, -0.070f, -0.062f,  0.40f, 0.08f, -0.22f,  0.006f, -0.064f,  0.014f, 0.22f, -0.06f, 0.0f, 0f,  1.0f, 0f, EASE_SNAP_OUT),
        kfa(0.57f,  0.058f,  0.056f, -0.006f, -0.28f, 0.28f,  0.30f,  0.018f, -0.026f, -0.070f,  0.30f, 0.08f, -0.16f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.0f, 0f,  1.0f, 0f, EASE_OVERSHOOT),
        kfa(0.67f,  0.068f,  0.028f, -0.018f, -0.04f, 0.30f, -0.42f, -0.032f,  0.032f, -0.058f,  0.24f,-0.08f,  0.26f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.0f, 0f,  0.9f, 0f, EASE_SNAP_OUT),
        kfa(0.77f,  0.060f,  0.018f, -0.042f,  0.04f, 0.26f, -0.48f, -0.042f,  0.026f, -0.115f,  0.30f,-0.06f,  0.30f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 1.0f, 0f,  1.0f, 0f, EASE_HARD_SNAP),
        kfa(0.85f,  0.044f,  0.022f, -0.004f, -0.02f, 0.16f, -0.24f, -0.022f,  0.018f, -0.036f,  0.12f, 0.00f,  0.14f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.0f, 0f, -0.5f, 0f, EASE_HARD_SNAP),
        kfa(1.00f,  0.000f,  0.000f,  0.000f,  0.00f, 0.00f,  0.00f,  0.000f,  0.000f,  0.000f,  0.00f, 0.00f,  0.00f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.0f, 0f,  0.0f, 0f, EASE_OVERSHOOT)
    };

    private static final Frame[] RELOAD_TACTICO = {
        kfa(0.00f,  0.000f,  0.000f,  0.000f,  0.00f, 0.00f,  0.00f,  0.000f,  0.000f,  0.000f,  0.00f, 0.00f,  0.00f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.0f, 0f,  0.0f, 0f, EASE_LINEAR),
        kfa(0.13f,  0.044f,  0.022f, -0.010f, -0.18f, 0.18f,  0.30f,  0.018f, -0.038f, -0.062f,  0.30f, 0.08f, -0.18f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.0f, 0f,  0.7f, 0f, EASE_SNAP_OUT),
        kfa(0.24f,  0.046f,  0.026f, -0.012f, -0.22f, 0.22f,  0.36f,  0.018f, -0.078f, -0.058f,  0.40f, 0.06f, -0.22f,  0.000f, -0.064f, -0.008f, 0.12f, -0.05f, 0.0f, 0f,  1.0f, 0f, EASE_SNAP_IN),
        kfa(0.36f,  0.040f,  0.016f, -0.016f, -0.24f, 0.18f,  0.40f,  0.020f, -0.118f, -0.048f,  0.44f, 0.04f, -0.18f,  0.000f, -0.128f, -0.018f, 0.22f, -0.08f, 0.0f, 0f,  0.25f, 0f, EASE_SMOOTH),
        kfa(0.49f,  0.044f,  0.026f, -0.012f, -0.20f, 0.20f,  0.34f,  0.018f, -0.062f, -0.062f,  0.36f, 0.06f, -0.16f,  0.000f, -0.058f, -0.008f, 0.08f, -0.04f, 0.0f, 0f,  1.0f, 0f, EASE_SNAP_OUT),
        kfa(0.60f,  0.050f,  0.052f, -0.004f, -0.28f, 0.22f,  0.26f,  0.016f, -0.024f, -0.068f,  0.26f, 0.06f, -0.12f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.0f, 0f,  1.0f, 0f, EASE_OVERSHOOT),
        kfa(0.73f,  0.046f,  0.032f, -0.010f, -0.14f, 0.18f,  0.24f,  0.030f,  0.012f, -0.064f,  0.16f, 0.04f, -0.24f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.8f, 0f, -0.9f, 0f, EASE_SNAP_OUT),
        kfa(0.81f,  0.032f,  0.022f, -0.004f, -0.06f, 0.12f,  0.10f,  0.016f,  0.000f, -0.038f,  0.10f, 0.02f, -0.12f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.0f, 0f, -0.7f, 0f, EASE_HARD_SNAP),
        kfa(1.00f,  0.000f,  0.000f,  0.000f,  0.00f, 0.00f,  0.00f,  0.000f,  0.000f,  0.000f,  0.00f, 0.00f,  0.00f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.0f, 0f,  0.0f, 0f, EASE_OVERSHOOT)
    };

    private static final Frame[] RELOAD_HK_SLAP = {
        kfa(0.00f,  0.000f,  0.000f,  0.000f,  0.00f, 0.00f,  0.00f,  0.000f,  0.000f,  0.000f,  0.00f, 0.00f,  0.00f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.0f, 0f,  0.0f, 0f, EASE_LINEAR),
        kfa(0.11f,  0.052f,  0.034f, -0.010f, -0.16f, 0.24f,  0.34f,  0.028f,  0.044f,  0.028f, -0.12f, 0.05f, -0.20f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 1.0f, 0f,  0.8f, 0f, EASE_SNAP_OUT),
        kfa(0.24f,  0.046f,  0.024f, -0.014f, -0.20f, 0.22f,  0.36f,  0.018f, -0.064f, -0.052f,  0.38f, 0.08f, -0.22f,  0.000f, -0.058f,  0.000f, 0.16f, -0.06f, 1.0f, 0f,  1.0f, 0f, EASE_SNAP_IN),
        kfa(0.36f,  0.040f,  0.018f, -0.016f, -0.24f, 0.20f,  0.40f,  0.022f, -0.112f, -0.044f,  0.46f, 0.06f, -0.18f,  0.000f, -0.132f, -0.012f, 0.28f, -0.10f, 1.0f, 0f,  0.25f, 0f, EASE_SMOOTH),
        kfa(0.48f,  0.044f,  0.028f, -0.012f, -0.20f, 0.22f,  0.36f,  0.020f, -0.066f, -0.056f,  0.38f, 0.08f, -0.18f,  0.000f, -0.062f, -0.006f, 0.14f, -0.04f, 1.0f, 0f,  1.0f, 0f, EASE_SNAP_OUT),
        kfa(0.58f,  0.052f,  0.052f, -0.006f, -0.28f, 0.24f,  0.28f,  0.018f, -0.026f, -0.060f,  0.28f, 0.06f, -0.14f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 1.0f, 0f,  1.0f, 0f, EASE_OVERSHOOT),
        kfa(0.71f,  0.064f,  0.058f, -0.010f, -0.12f, 0.26f,  0.44f,  0.032f,  0.064f,  0.040f, -0.24f, 0.04f, -0.30f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 1.0f, 0f, -1.0f, 0f, EASE_SNAP_OUT),
        kfa(0.79f,  0.052f,  0.022f, -0.016f,  0.08f, 0.18f,  0.16f,  0.022f, -0.010f,  0.022f,  0.14f, 0.02f, -0.14f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.0f, 0f, -1.0f, 0f, EASE_HARD_SNAP),
        kfa(1.00f,  0.000f,  0.000f,  0.000f,  0.00f, 0.00f,  0.00f,  0.000f,  0.000f,  0.000f,  0.00f, 0.00f,  0.00f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.0f, 0f,  0.0f, 0f, EASE_OVERSHOOT)
    };

    private static final Frame[] RELOAD_PISTOLA = {
        kfa(0.00f,  0.000f,  0.000f,  0.000f,  0.00f, 0.00f,  0.00f,  0.000f,  0.000f,  0.000f, 0.00f, 0.00f,  0.00f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.0f, 0f,  0.0f, 0f, EASE_LINEAR),
        kfa(0.14f,  0.042f,  0.028f, -0.006f, -0.26f, 0.16f,  0.26f,  0.014f, -0.024f, -0.038f, 0.24f, 0.05f, -0.14f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.85f, 0f,  0.5f, 0f, EASE_SNAP_OUT),
        kfa(0.26f,  0.048f,  0.036f, -0.010f, -0.32f, 0.20f,  0.32f,  0.014f, -0.068f, -0.040f, 0.34f, 0.04f, -0.16f,  0.000f, -0.072f, -0.012f, 0.18f, -0.04f, 0.85f, 0f,  0.9f, 0f, EASE_SNAP_IN),
        kfa(0.40f,  0.044f,  0.026f, -0.012f, -0.28f, 0.16f,  0.34f,  0.016f, -0.112f, -0.036f, 0.38f, 0.04f, -0.14f,  0.000f, -0.130f, -0.018f, 0.26f, -0.06f, 0.85f, 0f,  0.25f, 0f, EASE_SMOOTH),
        kfa(0.54f,  0.046f,  0.040f, -0.008f, -0.26f, 0.18f,  0.28f,  0.014f, -0.054f, -0.040f, 0.30f, 0.06f, -0.14f,  0.000f, -0.048f, -0.008f, 0.10f, -0.02f, 0.85f, 0f,  1.0f, 0f, EASE_SNAP_OUT),
        kfa(0.66f,  0.050f,  0.066f,  0.006f, -0.34f, 0.20f,  0.20f,  0.012f, -0.018f, -0.036f, 0.22f, 0.06f, -0.10f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.85f, 0f,  1.0f, 0f, EASE_OVERSHOOT),
        kfa(0.78f,  0.036f,  0.044f, -0.010f, -0.16f, 0.14f,  0.14f, -0.010f,  0.026f, -0.048f, 0.18f, 0.00f,  0.12f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 1.0f, 0f,  0.9f, 0f, EASE_HARD_SNAP),
        kfa(0.86f,  0.020f,  0.024f,  0.004f, -0.04f, 0.04f,  0.02f, -0.005f,  0.010f, -0.014f, 0.06f, 0.00f,  0.04f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.0f, 0f, -0.4f, 0f, EASE_HARD_SNAP),
        kfa(1.00f,  0.000f,  0.000f,  0.000f,  0.00f, 0.00f,  0.00f,  0.000f,  0.000f,  0.000f, 0.00f, 0.00f,  0.00f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.0f, 0f,  0.0f, 0f, EASE_OVERSHOOT)
    };

    private static final Frame[] RELOAD_DUAL = {
        kfa(0.00f,  0.00f,  0.000f,  0.00f,  0.00f,  0.00f,  0.00f, 0f,0f,0f, 0f,0f,0f, 0f,  0.000f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, EASE_LINEAR),
        kfa(0.18f,  0.04f, -0.028f, -0.02f,  0.16f,  0.22f,  0.34f, 0f,0f,0f, 0f,0f,0f, 0f, -0.105f, 0f, 0.16f, 0f, 0f, 0f, 0f, 0f, EASE_SNAP_OUT),
        kfa(0.36f,  0.02f,  0.042f,  0.00f, -0.18f,  0.10f,  0.14f, 0f,0f,0f, 0f,0f,0f, 0f,  0.000f, 0f, 0f, 0f, 0.8f, 0f, 0f, 0f, EASE_OVERSHOOT),
        kfa(0.54f, -0.04f, -0.026f, -0.02f,  0.16f, -0.22f, -0.34f, 0f,0f,0f, 0f,0f,0f, 0f, -0.105f, 0f, 0.16f, 0f, 0.8f, 0f, 0f, 0f, EASE_SNAP_OUT),
        kfa(0.76f, -0.01f,  0.044f,  0.01f, -0.18f, -0.08f, -0.10f, 0f,0f,0f, 0f,0f,0f, 0f,  0.000f, 0f, 0f, 0f, 0.0f, 0f, 0f, 0f, EASE_OVERSHOOT),
        kfa(1.00f,  0.00f,  0.000f,  0.00f,  0.00f,  0.00f,  0.00f, 0f,0f,0f, 0f,0f,0f, 0f,  0.000f, 0f, 0f, 0f, 0.0f, 0f, 0f, 0f, EASE_SMOOTH)
    };

    private static final Frame[] RELOAD_SNIPER = {
        kfa(0.00f,  0.000f,  0.000f,  0.000f,  0.00f, 0.00f,  0.00f,  0.000f,  0.000f,  0.000f,  0.00f, 0.00f,  0.00f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.0f, 0.0f, 0.0f, 0f, EASE_LINEAR),
        kfa(0.12f,  0.052f,  0.020f, -0.020f, -0.22f, 0.22f,  0.34f,  0.022f, -0.044f, -0.082f,  0.34f, 0.10f, -0.20f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.0f, 0.0f, 0.8f, 0f, EASE_SNAP_OUT),
        kfa(0.24f,  0.054f,  0.024f, -0.022f, -0.26f, 0.24f,  0.40f,  0.024f, -0.084f, -0.072f,  0.44f, 0.08f, -0.24f,  0.000f, -0.072f, -0.010f, 0.18f, -0.06f, 0.0f, 0.0f, 1.0f, 0f, EASE_SNAP_IN),
        kfa(0.36f,  0.046f,  0.012f, -0.026f, -0.28f, 0.20f,  0.44f,  0.026f, -0.128f, -0.062f,  0.48f, 0.06f, -0.20f,  0.000f, -0.138f, -0.018f, 0.28f, -0.10f, 0.0f, 0.0f, 0.25f, 0f, EASE_SMOOTH),
        kfa(0.49f,  0.050f,  0.024f, -0.020f, -0.22f, 0.22f,  0.38f,  0.022f, -0.072f, -0.078f,  0.38f, 0.08f, -0.18f,  0.000f, -0.064f, -0.008f, 0.12f, -0.04f, 0.0f, 0.0f, 1.0f, 0f, EASE_SNAP_OUT),
        kfa(0.60f,  0.058f,  0.048f, -0.008f, -0.32f, 0.24f,  0.30f,  0.018f, -0.026f, -0.082f,  0.28f, 0.08f, -0.14f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.0f, 0.0f, 1.0f, 0f, EASE_OVERSHOOT),
        kfa(0.71f,  0.056f,  0.026f, -0.018f, -0.12f, 0.20f,  0.26f, -0.028f,  0.040f, -0.082f,  0.20f,-0.08f,  0.22f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.0f, 1.0f, 0.9f, 0f, EASE_SNAP_OUT),
        kfa(0.80f,  0.050f,  0.018f, -0.044f, -0.18f, 0.18f,  0.32f, -0.032f,  0.034f, -0.132f,  0.28f,-0.08f,  0.24f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 1.0f, 1.0f, 1.0f, 0f, EASE_HARD_SNAP),
        kfa(0.89f,  0.038f,  0.020f, -0.004f, -0.06f, 0.10f,  0.14f, -0.018f,  0.022f, -0.058f,  0.14f,-0.04f,  0.14f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.0f, 0.0f, 0.3f, 0f, EASE_HARD_SNAP),
        kfa(1.00f,  0.000f,  0.000f,  0.000f,  0.00f, 0.00f,  0.00f,  0.000f,  0.000f,  0.000f,  0.00f, 0.00f,  0.00f,  0.000f,  0.000f,  0.000f, 0.00f,  0.00f, 0.0f, 0.0f, 0.0f, 0f, EASE_OVERSHOOT)
    };

    // =================== CICLOS MECÁNICOS TRAS DISPARO ===================

    private static final Frame[] CICLO_CERROJO = {
        kfa(0.00f, 0.000f,  0.000f,  0.000f,  0.00f, 0.00f, 0.00f,  0.000f, 0.000f,  0.000f, 0.00f, 0.00f, 0.00f, 0f,0f,0f,0f,0f, 0.0f, 0.0f, 0.0f, 0f, EASE_LINEAR),
        kfa(0.20f, 0.026f, -0.012f, -0.012f, -0.14f, 0.10f, 0.28f, -0.026f, 0.042f, -0.095f, 0.22f,-0.06f, 0.22f, 0f,0f,0f,0f,0f, 0.0f, 1.0f, 0.9f, 0f, EASE_SNAP_OUT),
        kfa(0.44f, 0.030f, -0.022f, -0.040f, -0.20f, 0.12f, 0.34f, -0.032f, 0.036f, -0.155f, 0.30f,-0.06f, 0.26f, 0f,0f,0f,0f,0f, 1.0f, 1.0f, 1.0f, 0f, EASE_HARD_SNAP),
        kfa(0.66f, 0.020f, -0.006f,  0.008f, -0.06f, 0.06f, 0.18f, -0.020f, 0.028f, -0.068f, 0.14f,-0.04f, 0.14f, 0f,0f,0f,0f,0f, 0.0f, 1.0f, 0.8f, 0f, EASE_HARD_SNAP),
        kfa(0.80f, 0.012f, -0.004f,  0.002f, -0.02f, 0.03f, 0.08f, -0.010f, 0.012f, -0.024f, 0.06f, 0.00f, 0.06f, 0f,0f,0f,0f,0f, 0.0f, 0.0f, 0.2f, 0f, EASE_SNAP_OUT),
        kfa(1.00f, 0.000f,  0.000f,  0.000f,  0.00f, 0.00f, 0.00f,  0.000f, 0.000f,  0.000f, 0.00f, 0.00f, 0.00f, 0f,0f,0f,0f,0f, 0.0f, 0.0f, 0.0f, 0f, EASE_OVERSHOOT)
    };

    private static final Frame[] CICLO_PUMP = {
        kfh(0.00f, 0.000f,  0.000f,  0.000f,  0.00f, 0.00f,  0.00f, 0.000f,  0.000f,  0.000f, 0.00f, 0f, 0.00f, 0.0f, 0.0f, EASE_LINEAR),
        kfh(0.28f, 0.018f, -0.018f, -0.034f, -0.18f, 0.06f, -0.14f, 0.000f, -0.012f, -0.095f, 0.14f, 0f, 0.00f, 1.0f, 0.9f, EASE_HARD_SNAP),
        kfh(0.58f, 0.008f,  0.008f,  0.014f,  0.06f, 0.02f,  0.06f, 0.000f,  0.002f,  0.014f,-0.04f, 0f, 0.00f, 0.0f, 0.6f, EASE_HARD_SNAP),
        kfh(1.00f, 0.000f,  0.000f,  0.000f,  0.00f, 0.00f,  0.00f, 0.000f,  0.000f,  0.000f, 0.00f, 0f, 0.00f, 0.0f, 0.0f, EASE_OVERSHOOT)
    };

    // ===================== LÍNEAS DE TIEMPO: INSPECCIÓN =====================

    // Presentación limpia centrada (+X acerca el arma al centro de pantalla)
    private static final Frame[] INSPECT_RIFLE_A = {
        kfh(0.00f, 0.000f, 0.000f, 0.000f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f, 0f,  0.00f, 0f,  0.0f, EASE_LINEAR),
        kfh(0.18f, 0.105f, 0.062f, 0.026f, -0.16f,  0.64f, -0.52f,  0.01f,  0.01f, -0.02f,  0.14f, 0f, -0.18f, 0f,  0.1f, EASE_SNAP_OUT),
        kfh(0.42f, 0.118f, 0.072f, 0.036f, -0.22f,  0.74f, -0.62f,  0.01f,  0.02f, -0.02f,  0.16f, 0f, -0.20f, 0f,  0.1f, EASE_SMOOTH),
        kfh(0.60f, 0.088f, 0.056f, 0.018f,  0.08f,  0.34f,  0.72f, -0.02f, -0.02f,  0.02f, -0.10f, 0f,  0.22f, 0f, -0.3f, EASE_SNAP_OUT),
        kfh(0.80f, 0.076f, 0.048f, 0.010f,  0.12f,  0.26f,  0.64f, -0.02f, -0.02f,  0.02f, -0.08f, 0f,  0.18f, 0f, -0.2f, EASE_SMOOTH),
        kfh(1.00f, 0.000f, 0.000f, 0.000f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f, 0f,  0.00f, 0f,  0.0f, EASE_OVERSHOOT)
    };

    private static final Frame[] INSPECT_RIFLE_B = {
        kfh(0.00f, 0.000f, 0.000f, 0.000f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f, 0f,  0.00f, 0f,  0.0f, EASE_LINEAR),
        kfh(0.18f, 0.095f, 0.052f, 0.022f,  0.10f,  0.40f,  0.76f,  0.02f, -0.02f,  0.01f,  0.12f, 0f,  0.20f, 0f,  0.2f, EASE_SNAP_OUT),
        kfh(0.40f, 0.112f, 0.064f, 0.032f,  0.04f,  0.52f,  0.84f,  0.02f, -0.01f,  0.02f,  0.16f, 0f,  0.24f, 0f,  0.2f, EASE_SMOOTH),
        kfh(0.64f, 0.110f, 0.068f, 0.044f, -0.24f,  0.66f, -0.58f, -0.01f,  0.02f, -0.03f, -0.08f, 0f, -0.18f, 0.35f, -0.2f, EASE_SNAP_OUT),
        kfh(0.82f, 0.088f, 0.052f, 0.028f, -0.18f,  0.50f, -0.44f,  0.00f,  0.01f, -0.02f, -0.04f, 0f, -0.10f, 0.00f,  0.0f, EASE_SMOOTH),
        kfh(1.00f, 0.000f, 0.000f, 0.000f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f, 0f,  0.00f, 0f,  0.0f, EASE_OVERSHOOT)
    };

    private static final Frame[] INSPECT_PISTOLA = {
        kfh(0.00f, 0.000f, 0.000f, 0.000f,  0.00f, 0.00f,  0.00f,  0.00f,  0.00f,  0.00f, 0f,0f, 0f, 0f,  0.0f, EASE_LINEAR),
        kfh(0.18f, 0.115f, 0.064f, 0.068f, -0.18f, 0.68f, -0.48f, -0.02f, -0.02f, -0.04f, 0.2f,0f,-0.2f, 0f, -0.4f, EASE_SNAP_OUT),
        kfh(0.42f, 0.125f, 0.074f, 0.078f, -0.24f, 0.78f, -0.58f, -0.02f, -0.02f, -0.04f, 0.2f,0f,-0.2f, 0f, -0.4f, EASE_SMOOTH),
        kfh(0.64f, 0.102f, 0.062f, 0.064f,  0.06f, 0.36f,  0.86f,  0.01f,  0.01f, -0.01f, 0.0f,0f, 0.2f, 0f,  0.1f, EASE_SNAP_OUT),
        kfh(0.82f, 0.092f, 0.056f, 0.054f,  0.10f, 0.28f,  0.76f,  0.01f,  0.00f,  0.00f, 0.0f,0f, 0.1f, 0f,  0.1f, EASE_SMOOTH),
        kfh(1.00f, 0.000f, 0.000f, 0.000f,  0.00f, 0.00f,  0.00f,  0.00f,  0.00f,  0.00f, 0f,0f, 0f, 0f,  0.0f, EASE_OVERSHOOT)
    };

    // Inspección rara de Desert Eagle: doble flip de 720° en el aire
    private static final Frame[] INSPECT_DEAGLE_RARE = {
        kf(0.00f, 0.000f,  0.000f, 0.000f,  0.00f,                0.00f,  0.00f, EASE_LINEAR),
        kf(0.16f, 0.115f,  0.058f, 0.052f, -0.25f,                0.48f, -0.28f, EASE_SNAP_OUT),
        kf(0.42f, 0.125f,  0.092f, 0.064f, -TWO_PI - 0.15f,       0.54f, -0.18f, EASE_LINEAR),
        kf(0.68f, 0.108f,  0.044f, 0.046f, -TWO_PI * 2f - 0.24f,  0.44f, -0.32f, EASE_BOUNCE_SET),
        kf(0.84f, 0.096f,  0.062f, 0.058f, -TWO_PI * 2f - 0.12f,  0.58f, -0.46f, EASE_SMOOTH),
        kf(1.00f, 0.000f,  0.000f, 0.000f, -TWO_PI * 2f,          0.00f,  0.00f, EASE_OVERSHOOT)
    };

    // Karambit: doble giro continuo fluido en el centro
    private static final Frame[] INSPECT_CUCHILLO_SPIN = {
        kfa(0.00f, 0.000f, 0.000f, 0.000f,  0.00f, 0.00f,  0.00f,              0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f,  0.0f,  0.00f, EASE_LINEAR),
        kfa(0.16f, 0.105f, 0.064f, 0.044f, -0.20f, 0.56f,  0.50f,              0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f, -0.8f,  0.65f, EASE_SNAP_OUT),
        kfa(0.46f, 0.120f, 0.078f, 0.056f, -0.14f, 0.64f,  TWO_PI + 0.5f,      0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f, -1.0f,  1.25f, EASE_SMOOTH),
        kfa(0.76f, 0.108f, 0.066f, 0.048f, -0.24f, 0.58f,  TWO_PI * 2f,        0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f, -0.7f,  0.35f, EASE_BOUNCE_SET),
        kfa(0.88f, 0.095f, 0.056f, 0.036f, -0.14f, 0.42f,  TWO_PI * 2f - 0.18f,0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f,  0.2f,  0.00f, EASE_SMOOTH),
        kfa(1.00f, 0.000f, 0.000f, 0.000f,  0.00f, 0.00f,  TWO_PI * 2f,        0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f,  0.0f,  0.00f, EASE_OVERSHOOT)
    };

    // Butterfly / Valorant: flip vertical con latigazo de hoja y pausa heroica
    private static final Frame[] INSPECT_CUCHILLO_FLIP = {
        kfa(0.00f, 0.000f,  0.000f, 0.000f,  0.00f,         0.00f,  0.00f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f,  0.0f,  0.00f, EASE_LINEAR),
        kfa(0.18f, 0.095f,  0.055f, 0.042f, -0.75f,         0.42f, -0.35f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f, -0.9f,  1.60f, EASE_SNAP_OUT),
        kfa(0.42f, 0.118f,  0.088f, 0.062f,  TWO_PI - 0.35f, 0.56f,  0.42f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f, -1.0f, -1.10f, EASE_SNAP_OUT),
        kfa(0.58f, 0.104f,  0.040f, 0.040f,  TWO_PI - 0.10f, 0.62f, -0.52f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f,  0.6f,  0.25f, EASE_BOUNCE_SET),
        kfa(0.80f, 0.110f,  0.058f, 0.048f,  TWO_PI - 0.18f, 0.68f, -0.60f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f,  0.1f,  0.00f, EASE_SMOOTH),
        kfa(1.00f, 0.000f,  0.000f, 0.000f,  TWO_PI,         0.00f,  0.00f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f,  0.0f,  0.00f, EASE_OVERSHOOT)
    };

    private static final Frame[] INSPECT_SNIPER = {
        kfh(0.00f, 0.000f, 0.000f, 0.000f,  0.00f, 0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f, 0f,  0.00f, 0f, 0.0f, EASE_LINEAR),
        kfh(0.22f, 0.092f, 0.052f, 0.018f, -0.14f, 0.50f, -0.46f,  0.00f,  0.01f, -0.02f,  0.10f, 0f, -0.14f, 0f, 0.1f, EASE_SNAP_OUT),
        kfh(0.50f, 0.104f, 0.062f, 0.028f, -0.18f, 0.58f, -0.54f,  0.00f,  0.01f, -0.02f,  0.12f, 0f, -0.16f, 0f, 0.1f, EASE_SMOOTH),
        kfh(0.72f, 0.072f, 0.044f, 0.012f,  0.08f, 0.28f,  0.54f, -0.02f, -0.01f,  0.01f, -0.06f, 0f,  0.14f, 0f,-0.2f, EASE_SNAP_OUT),
        kfh(1.00f, 0.000f, 0.000f, 0.000f,  0.00f, 0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f, 0f,  0.00f, 0f, 0.0f, EASE_OVERSHOOT)
    };

    private static final Frame[] INSPECT_GRANADA = {
        kf(0.00f, 0.00f, 0.00f, 0.00f,  0.00f, 0.00f,  0.00f, EASE_LINEAR),
        kf(0.24f, 0.10f, 0.07f, 0.05f, -0.22f, 0.45f, -0.60f, EASE_SNAP_OUT),
        kf(0.52f, 0.11f, 0.09f, 0.06f,  0.18f, 0.62f,  0.75f, EASE_BOUNCE_SET),
        kf(0.78f, 0.08f, 0.05f, 0.04f, -0.12f, 0.32f, -0.35f, EASE_SMOOTH),
        kf(1.00f, 0.00f, 0.00f, 0.00f,  0.00f, 0.00f,  0.00f, EASE_OVERSHOOT)
    };

    // ===================== ATAQUES DE CUCHILLO & GRANADA =====================

    private static final Frame[] SLASH_DER = {
        kfa(0.00f,  0.000f,  0.000f, 0.000f,  0.00f,  0.00f,  0.00f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f, 0.0f,  0.00f, EASE_LINEAR),
        kfa(0.22f, -0.058f,  0.042f,-0.028f, -0.26f, -0.42f, -0.46f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f, 0.5f, -0.22f, EASE_SNAP_IN),
        kfa(0.46f,  0.175f, -0.042f, 0.095f,  0.24f,  0.88f,  1.28f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f, 0.9f,  0.55f, EASE_HARD_SNAP),
        kfa(0.64f,  0.145f, -0.068f, 0.052f,  0.34f,  0.72f,  1.05f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f, 0.4f,  0.30f, EASE_SMOOTH),
        kfa(1.00f,  0.000f,  0.000f, 0.000f,  0.00f,  0.00f,  0.00f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f, 0.0f,  0.00f, EASE_OVERSHOOT)
    };

    private static final Frame[] SLASH_IZQ = {
        kfa(0.00f,  0.000f,  0.000f, 0.000f,  0.00f,  0.00f,  0.00f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f, 0.0f,  0.00f, EASE_LINEAR),
        kfa(0.22f,  0.115f,  0.036f,-0.022f, -0.22f,  0.58f,  0.65f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f, 0.5f,  0.30f, EASE_SNAP_IN),
        kfa(0.46f, -0.105f, -0.035f, 0.092f,  0.20f, -0.68f, -1.18f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f, 0.9f, -0.55f, EASE_HARD_SNAP),
        kfa(0.64f, -0.088f, -0.056f, 0.048f,  0.28f, -0.54f, -0.96f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f, 0.4f, -0.28f, EASE_SMOOTH),
        kfa(1.00f,  0.000f,  0.000f, 0.000f,  0.00f,  0.00f,  0.00f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f, 0.0f,  0.00f, EASE_OVERSHOOT)
    };

    private static final Frame[] SLASH_HOOK = {
        kfa(0.00f,  0.000f,  0.000f, 0.000f,  0.00f,  0.00f,  0.00f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f, 0.0f,  0.00f, EASE_LINEAR),
        kfa(0.22f,  0.055f, -0.075f,-0.035f,  0.34f,  0.25f,  0.48f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f, 0.6f, -0.30f, EASE_SNAP_IN),
        kfa(0.46f,  0.115f,  0.085f, 0.088f, -0.46f,  0.44f, -0.68f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f, 0.9f,  0.60f, EASE_HARD_SNAP),
        kfa(1.00f,  0.000f,  0.000f, 0.000f,  0.00f,  0.00f,  0.00f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f, 0.0f,  0.00f, EASE_OVERSHOOT)
    };

    // Puñalada fuerte: preparación tensa -> impacto profundo -> pausa -> extracción con flick
    private static final Frame[] STAB_FUERTE = {
        kfa(0.00f,  0.000f,  0.000f,  0.000f,  0.00f,  0.00f,  0.00f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f,  0.0f,  0.00f, EASE_LINEAR),
        kfa(0.28f, -0.062f,  0.058f, -0.085f, -0.38f, -0.22f, -0.58f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f,  0.9f, -0.40f, EASE_SNAP_IN),
        kfa(0.44f,  0.098f, -0.012f,  0.165f,  0.48f,  0.26f,  0.38f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f,  1.0f,  0.35f, EASE_HARD_SNAP),
        kfa(0.56f,  0.092f, -0.022f,  0.145f,  0.52f,  0.24f,  0.42f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f,  1.0f,  0.25f, EASE_SMOOTH),
        kfa(0.76f,  0.036f,  0.018f, -0.020f, -0.14f,  0.12f, -0.26f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f, -0.4f,  0.85f, EASE_SNAP_OUT),
        kfa(1.00f,  0.000f,  0.000f,  0.000f,  0.00f,  0.00f,  0.00f, 0f,0f,0f,0f,0f,0f, 0f,0f,0f,0f,0f, 0f,0f,  0.0f,  0.00f, EASE_OVERSHOOT)
    };

    private static final Frame[] THROW_GRANADA = {
        kf(0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f, EASE_LINEAR),
        kf(0.32f, -0.05f, -0.05f, -0.06f, -0.28f, -0.18f,  0.26f, EASE_SNAP_IN),
        kf(0.56f,  0.12f,  0.07f,  0.12f,  0.62f,  0.30f, -0.48f, EASE_HARD_SNAP),
        kf(0.78f,  0.04f, -0.06f,  0.00f,  0.22f,  0.10f, -0.16f, EASE_SMOOTH),
        kf(1.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f, EASE_OVERSHOOT)
    };

    // ===================== ESTADO DEL ANIMADOR =====================

    private final Map<Spatial, TransformacionBase> transformacionesBase = new IdentityHashMap<>();

    private PerfilArma perfil = crearPerfil(EstiloAnim.RIFLE_TACTICO, TIPO_RIFLE, 1.0f);
    private int indiceArmaActual = -1;
    private Spatial armaVinculada;

    // Nodos opcionales del viewmodel
    private Spatial nodoCargador;
    private Spatial nodoCorredera;
    private Spatial nodoCerrojo;
    private Spatial nodoPalanca;
    private Spatial nodoHoja;
    private Spatial nodoManoApoyo;
    private Spatial nodoCodoApoyo;
    private Spatial nodoHombroApoyo;
    private Spatial nodoCodoFuerte;
    private Spatial nodoManoFuerte;
    private Spatial nodoDedoGatilloFuerte;
    private Spatial nodoGatillo;
    private Spatial nodoModeloDetalle;
    private Spatial nodoDispositivoC4;
    private final Spatial[] dedosApoyo = new Spatial[4];
    private final Spatial[] falangesDistalesApoyo = new Spatial[4];
    private Spatial pulgarApoyo;

    // Estados de acción
    private float tiempoDraw;
    private float duracionDraw = 0.36f;
    private float prevDrawP;

    private boolean inspeccionando;
    private float tiempoInspeccion;
    private float duracionInspeccion = 2.4f;
    private int varianteInspeccion;
    private float prevInspectP;

    private boolean recargandoAnterior;
    private float prevReloadP;

    private float esperaCiclo;
    private float tiempoCiclo;
    private float duracionCiclo;
    private float prevCicloP;

    private float tiempoAtaqueCuchillo;
    private float duracionAtaqueCuchillo = 0.36f;
    private boolean ataqueFuerteCuchillo;
    private int comboCuchillo;

    private float tiempoLanzamientoGranada;
    private static final float DURACION_LANZAMIENTO_GRANADA = 0.56f;

    // Muelles físicos independientes del framerate
    private final Resorte1D recX = new Resorte1D();
    private final Resorte1D recY = new Resorte1D();
    private final Resorte1D recZ = new Resorte1D();
    private final Resorte1D recPitch = new Resorte1D();
    private final Resorte1D recYaw = new Resorte1D();
    private final Resorte1D recRoll = new Resorte1D();

    private final Resorte1D swayPosX = new Resorte1D();
    private final Resorte1D swayPosY = new Resorte1D();
    private final Resorte1D swayPitch = new Resorte1D();
    private final Resorte1D swayYaw = new Resorte1D();
    private final Resorte1D swayRoll = new Resorte1D();

    private final Resorte1D movePosX = new Resorte1D();
    private final Resorte1D movePosY = new Resorte1D();
    private final Resorte1D moveRoll = new Resorte1D();
    private final Resorte1D movePitch = new Resorte1D();

    private final Resorte1D landY = new Resorte1D();
    private final Resorte1D landPitch = new Resorte1D();
    private final Resorte1D landRoll = new Resorte1D();

    // Muelles secundarios para retardo orgánico en codos y muñeca fuerte
    private final Resorte1D brazoLagPitch = new Resorte1D();
    private final Resorte1D brazoLagYaw = new Resorte1D();
    private final Resorte1D brazoLagRoll = new Resorte1D();
    private final Resorte1D manoFuertePitch = new Resorte1D();
    private final Resorte1D manoFuerteRoll = new Resorte1D();

    // Pulso mecánico rápido
    private float impulsoCorredera;
    private float impulsoGatillo;
    private float tiempoDesdeDisparo = 2f;
    private int rachaDisparos;
    private float patronSprayDir = 1f;

    // Locomoción y cámara
    private final Quaternion rotCamAnterior = new Quaternion();
    private final Vector3f posCamAnterior = new Vector3f();
    private boolean camaraInicializada;
    private float fasePaso;
    private float faseRespiracion;
    private float intensidadMovimiento;
    private float factorCarrera;
    private float factorApuntado;
    private float factorBomba;

    // Poses y scratchpads (cero GC por frame)
    private final EstadoPose poseAccion = new EstadoPose();
    private final EstadoPose poseObjetivo = new EstadoPose();
    private final EstadoPose poseTemp = new EstadoPose();

    private final Vector3f tmpLeft = new Vector3f();
    private final Vector3f tmpUp = new Vector3f();
    private final Vector3f tmpDir = new Vector3f();
    private final Vector3f tmpPrevDir = new Vector3f();
    private final Vector3f tmpDeltaDir = new Vector3f();
    private final Vector3f tmpDeltaPos = new Vector3f();
    private final Vector3f tmpOffset = new Vector3f();
    private final Vector3f tmpPosParte = new Vector3f();
    private final Quaternion tmpYaw = new Quaternion();
    private final Quaternion tmpPitch = new Quaternion();
    private final Quaternion tmpRoll = new Quaternion();
    private final Quaternion tmpGiroFinal = new Quaternion();
    private final Quaternion tmpGiroParte = new Quaternion();
    private final Quaternion tmpRotParte = new Quaternion();

    public AnimadorPrimeraPersona(AssetManager assetManager, Node rootNode) {
        // Firma conservada para compatibilidad directa con Juego3D.
    }

    private static PerfilArma crearPerfil(EstiloAnim estilo, int tipo, float peso) {
        switch (estilo) {
            case DEAGLE:
                return new PerfilArma(tipo, estilo, 0.94f, 1.55f, 1.75f, 0.55f, 200f, 1.04f, 0.88f,
                        0.62f, 2.35f, 0f, 0f, true, true, false);
            case DUAL:
                return new PerfilArma(tipo, estilo, 0.88f, 0.92f, 0.95f, 0.72f, 240f, 1.12f, 1.06f,
                        0.46f, 2.15f, 0f, 0f, true, true, false);
            case PISTOLA_TACTICA:
                return new PerfilArma(tipo, estilo, 0.74f, 0.82f, 0.88f, 0.34f, 270f, 1.14f, 0.82f,
                        0.32f, 2.10f, 0f, 0f, true, true, false);
            case HK_SLAP:
                return new PerfilArma(tipo, estilo, 0.86f, 0.76f, 0.78f, 0.28f, 260f, 1.24f, 0.98f,
                        0.46f, 2.25f, 0f, 0f, true, true, false);
            case SUBFUSIL:
                return new PerfilArma(tipo, estilo, 0.88f, 0.84f, 0.86f, 0.58f, 255f, 1.26f, 1.04f,
                        0.34f, 2.15f, 0f, 0f, true, true, false);
            case RIFLE_AK:
                return new PerfilArma(tipo, estilo, 1.08f, 1.24f, 1.32f, 0.92f, 210f, 0.98f, 0.96f,
                        0.50f, 2.55f, 0f, 0f, true, true, false);
            case BULLPUP:
                return new PerfilArma(tipo, estilo, 1.00f, 0.96f, 0.98f, 0.42f, 235f, 1.04f, 0.90f,
                        0.42f, 2.35f, 0f, 0f, true, true, false);
            case ESCOPETA_PUMP:
                return new PerfilArma(tipo, estilo, 1.22f, 1.62f, 1.68f, 0.48f, 180f, 0.84f, 1.06f,
                        0.48f, 2.45f, 0.12f, 0.36f, true, false, true);
            case ESCOPETA_AUTO:
                return new PerfilArma(tipo, estilo, 1.18f, 1.32f, 1.38f, 0.56f, 200f, 0.88f, 1.02f,
                        0.44f, 2.35f, 0f, 0f, true, false, false);
            case ESCOPETA_MAG:
                return new PerfilArma(tipo, estilo, 1.20f, 1.56f, 1.60f, 0.50f, 190f, 0.86f, 1.04f,
                        0.46f, 2.40f, 0f, 0f, true, true, false);
            case SNIPER:
                return new PerfilArma(tipo, estilo, 1.34f, 1.80f, 1.86f, 0.32f, 165f, 0.78f, 0.78f,
                        0.60f, 2.75f, 0.18f, 0.60f, true, true, true);
            case CUCHILLO:
                return new PerfilArma(TIPO_CUCHILLO, estilo, 0.60f, 0.25f, 0.25f, 0.0f, 290f, 1.34f, 1.08f,
                        0.52f, 2.10f, 0f, 0f, false, false, false);
            case GRANADA:
                return new PerfilArma(TIPO_GRANADA, estilo, 0.68f, 0.18f, 0.18f, 0.0f, 270f, 1.05f, 0.78f,
                        0.32f, 1.95f, 0f, 0f, false, false, false);
            case RIFLE_TACTICO:
            default:
                return new PerfilArma(tipo, estilo, peso, 0.94f, 0.98f, 0.44f, 235f, 1.02f, 0.90f,
                        0.42f, 2.35f, 0f, 0f, true, true, false);
        }
    }

    public void configurarArmaActual(int indiceArma, boolean esCuchillo) {
        indiceArmaActual = indiceArma;
        Arsenal.Arma arma = Arsenal.obtenerArma(indiceArma);
        String nombre = arma != null && arma.nombre != null
                ? arma.nombre.toLowerCase(Locale.ROOT) : "";

        EstiloAnim estilo;
        int tipo = TIPO_RIFLE;

        if (indiceArma == -2) {
            estilo = EstiloAnim.GRANADA;
            tipo = TIPO_GRANADA;
        } else if (esCuchillo || contiene(nombre, "knife", "cuchillo", "karambit", "navaja", "bayonet", "butterfly", "mariposa")) {
            estilo = EstiloAnim.CUCHILLO;
            tipo = TIPO_CUCHILLO;
        } else if (contiene(nombre, "deagle", "desert eagle") || indiceArma == 7) {
            estilo = EstiloAnim.DEAGLE;
            tipo = TIPO_PISTOLA;
        } else if (contiene(nombre, "dual", "beretta") || indiceArma == 3) {
            estilo = EstiloAnim.DUAL;
            tipo = TIPO_PISTOLA;
        } else if (contiene(nombre, "mp5") || indiceArma == 12) {
            estilo = EstiloAnim.HK_SLAP;
            tipo = TIPO_SUBFUSIL_ESCOPETA;
        } else if (contiene(nombre, "mag-7", "mag7") || indiceArma == 15) {
            estilo = EstiloAnim.ESCOPETA_MAG;
            tipo = TIPO_SUBFUSIL_ESCOPETA;
        } else if (contiene(nombre, "xm1014") || indiceArma == 17) {
            estilo = EstiloAnim.ESCOPETA_AUTO;
            tipo = TIPO_SUBFUSIL_ESCOPETA;
        } else if (Arsenal.esEscopeta(indiceArma) || contiene(nombre, "escopeta", "shotgun", "nova", "sawed")) {
            estilo = EstiloAnim.ESCOPETA_PUMP;
            tipo = TIPO_SUBFUSIL_ESCOPETA;
        } else if (Arsenal.esFrancotirador(indiceArma) || contiene(nombre, "awp", "sniper", "scout", "ssg", "scar")) {
            estilo = EstiloAnim.SNIPER;
            tipo = TIPO_SNIPER;
        } else if (contiene(nombre, "ak-47", "ak47", "galil", "negev") || indiceArma == 22 || indiceArma == 20 || indiceArma == 19) {
            estilo = EstiloAnim.RIFLE_AK;
            tipo = TIPO_RIFLE;
        } else if (contiene(nombre, "aug", "sg 553", "sg553", "p90") || indiceArma == 25 || indiceArma == 26 || indiceArma == 18) {
            estilo = EstiloAnim.BULLPUP;
            tipo = (indiceArma == 18 || contiene(nombre, "p90")) ? TIPO_SUBFUSIL_ESCOPETA : TIPO_RIFLE;
        } else if (contiene(nombre, "m4a", "famas") || indiceArma == 21 || indiceArma == 23 || indiceArma == 24) {
            estilo = EstiloAnim.RIFLE_TACTICO;
            tipo = TIPO_RIFLE;
        } else if ((arma != null && arma.categoria == TIPO_PISTOLA)
                || contiene(nombre, "glock", "usp", "p250", "tec-9", "five-seven", "cz75")) {
            estilo = EstiloAnim.PISTOLA_TACTICA;
            tipo = TIPO_PISTOLA;
        } else if ((arma != null && arma.categoria == TIPO_SUBFUSIL_ESCOPETA)
                || contiene(nombre, "mp9", "mp7", "mac", "ump", "bizon")) {
            estilo = EstiloAnim.SUBFUSIL;
            tipo = TIPO_SUBFUSIL_ESCOPETA;
        } else {
            estilo = EstiloAnim.RIFLE_TACTICO;
            tipo = TIPO_RIFLE;
        }

        perfil = crearPerfil(estilo, tipo, 1.0f);

        // Invalidar caché completa (incluyendo dedos y pulgar)
        armaVinculada = null;
        transformacionesBase.clear();
        nodoCargador = nodoCorredera = nodoCerrojo = nodoPalanca = null;
        nodoHoja = nodoManoApoyo = nodoCodoApoyo = nodoHombroApoyo = null;
        nodoCodoFuerte = nodoManoFuerte = nodoDedoGatilloFuerte = nodoGatillo = null;
        nodoModeloDetalle = nodoDispositivoC4 = null;
        Arrays.fill(dedosApoyo, null);
        Arrays.fill(falangesDistalesApoyo, null);
        pulgarApoyo = null;

        resetearEstados();
    }

    public void resetearEstados() {
        tiempoDraw = 0f;
        prevDrawP = 0f;
        inspeccionando = false;
        tiempoInspeccion = 0f;
        prevInspectP = 0f;
        recargandoAnterior = false;
        prevReloadP = 0f;
        esperaCiclo = 0f;
        tiempoCiclo = 0f;
        duracionCiclo = 0f;
        prevCicloP = 0f;
        tiempoAtaqueCuchillo = 0f;
        tiempoLanzamientoGranada = 0f;
        comboCuchillo = 0;

        impulsoCorredera = 0f;
        impulsoGatillo = 0f;
        tiempoDesdeDisparo = 2f;
        rachaDisparos = 0;
        patronSprayDir = 1f;

        recX.reset(); recY.reset(); recZ.reset();
        recPitch.reset(); recYaw.reset(); recRoll.reset();
        swayPosX.reset(); swayPosY.reset();
        swayPitch.reset(); swayYaw.reset(); swayRoll.reset();
        movePosX.reset(); movePosY.reset(); moveRoll.reset(); movePitch.reset();
        landY.reset(); landPitch.reset(); landRoll.reset();
        brazoLagPitch.reset(); brazoLagYaw.reset(); brazoLagRoll.reset();
        manoFuertePitch.reset(); manoFuerteRoll.reset();

        poseAccion.reset();
        poseObjetivo.reset();
        fasePaso = faseRespiracion = 0f;
        intensidadMovimiento = factorCarrera = factorApuntado = factorBomba = 0f;
        camaraInicializada = false;
    }

    public void iniciarEquipar() { iniciarEquipar(perfil.tipo == TIPO_CUCHILLO); }

    public void iniciarEquipar(boolean esCuchillo) {
        if (esCuchillo && perfil.tipo != TIPO_CUCHILLO) {
            perfil = crearPerfil(EstiloAnim.CUCHILLO, TIPO_CUCHILLO, 0.6f);
        }
        duracionDraw = perfil.duracionDraw;
        tiempoDraw = duracionDraw;
        prevDrawP = 0f;
        inspeccionando = false;
        tiempoInspeccion = 0f;
        prevInspectP = 0f;
        recargandoAnterior = false;
        prevReloadP = 0f;
        esperaCiclo = 0f;
        tiempoCiclo = 0f;
        duracionCiclo = 0f;
        prevCicloP = 0f;
        tiempoAtaqueCuchillo = 0f;
        tiempoLanzamientoGranada = 0f;
        impulsoCorredera = 0f;
        poseAccion.reset();
        recPitch.impulso(-0.35f);
    }

    public void iniciarInspeccion() { iniciarInspeccion(perfil.tipo == TIPO_CUCHILLO); }

    public void iniciarInspeccion(boolean esCuchillo) {
        if (esCuchillo && perfil.tipo != TIPO_CUCHILLO) {
            perfil = crearPerfil(EstiloAnim.CUCHILLO, TIPO_CUCHILLO, 0.6f);
        }
        inspeccionando = true;
        tiempoInspeccion = 0f;
        prevInspectP = 0f;
        duracionInspeccion = perfil.duracionInspect;
        varianteInspeccion = (varianteInspeccion + 1) & 1;
        // Micro impulso inicial para arrancar la inspección con vida
        recRoll.impulso(varianteInspeccion == 0 ? -0.45f : 0.45f);
        recY.impulso(0.14f);
    }

    public void cancelarInspeccion() {
        inspeccionando = false;
        tiempoInspeccion = 0f;
        prevInspectP = 0f;
    }

    public void registrarAterrizaje(float intensidad) {
        float k = clamp01(intensidad) * (0.78f + perfil.peso * 0.28f);
        landY.impulso(-0.46f * k);
        landPitch.impulso(2.1f * k);
        landRoll.impulso((FastMath.nextRandomFloat() - 0.5f) * 2.2f * k);
    }

    public void registrarDisparo(float fuerzaRetroceso) {
        inspeccionando = false;
        tiempoInspeccion = 0f;
        prevInspectP = 0f;
        tiempoDraw = Math.min(tiempoDraw, 0.04f);

        if (tiempoDesdeDisparo > 0.24f) {
            rachaDisparos = 0;
            patronSprayDir = 1f;
        }
        rachaDisparos = Math.min(rachaDisparos + 1, 12);
        tiempoDesdeDisparo = 0f;
        impulsoGatillo = 1f;

        float fuerza = FastMath.clamp(fuerzaRetroceso, 0.20f, 2.20f);
        Arsenal.Arma arma = Arsenal.obtenerArma(indiceArmaActual);
        boolean auto = arma != null && arma.automatica;
        float escSpray = auto ? 1f + Math.min(rachaDisparos - 1, 6) * 0.06f : 1f;
        float escAds = 1f - factorApuntado * 0.38f;

        float kPos = perfil.retrocesoPos * fuerza * escSpray * escAds;
        float kRot = perfil.retrocesoRot * fuerza * escSpray * escAds;

        // Patrón horizontal estilo CS2: sube y alterna suave izquierda/derecha
        if (rachaDisparos == 4 || rachaDisparos == 8) patronSprayDir = -patronSprayDir;
        float lat = (patronSprayDir * 0.48f + (FastMath.nextRandomFloat() - 0.5f) * 0.90f)
                * perfil.derivaSpray * fuerza * escAds;

        recZ.impulso(-0.78f * kPos);
        recY.impulso(0.16f * kPos);
        recX.impulso(lat * 0.06f);
        recPitch.impulso(-1.55f * kRot); // negativo levanta el cañón
        recYaw.impulso(lat * 0.48f);
        recRoll.impulso(-lat * 0.85f + (FastMath.nextRandomFloat() - 0.5f) * 0.45f * kRot);

        // La muñeca acompaña el golpe y recupera la posicion con su propio resorte.
        manoFuertePitch.impulso(-0.10f * kRot);
        manoFuerteRoll.impulso(-lat * 0.10f);

        if (perfil.tieneCerrojo && !perfil.cicloAutomaticoTrasDisparo) {
            impulsoCorredera = 1.0f;
        }

        // Ciclo diferido para sniper (AWP/SSG) y escopetas de corredera
        if (perfil.cicloAutomaticoTrasDisparo && perfil.duracionCiclo > 0f) {
            boolean esSSG = contiene(nombreLower(indiceArmaActual), "ssg", "scout");
            esperaCiclo = esSSG ? 0.12f : perfil.retardoCiclo;
            duracionCiclo = esSSG ? 0.40f : perfil.duracionCiclo;
            tiempoCiclo = 0f;
            prevCicloP = 0f;
        }
    }

    public void registrarLanzamientoGranada() {
        inspeccionando = false;
        tiempoInspeccion = 0f;
        prevInspectP = 0f;
        tiempoLanzamientoGranada = DURACION_LANZAMIENTO_GRANADA;
        recPitch.impulso(-0.6f);
    }

    public void registrarAtaqueCuchillo(boolean golpeFuerte) {
        inspeccionando = false;
        tiempoInspeccion = 0f;
        prevInspectP = 0f;
        ataqueFuerteCuchillo = golpeFuerte;
        comboCuchillo = (comboCuchillo + 1) % 3;
        duracionAtaqueCuchillo = golpeFuerte ? 0.62f : 0.34f;
        tiempoAtaqueCuchillo = duracionAtaqueCuchillo;
        recZ.impulso(golpeFuerte ? 0.35f : 0.16f);
    }

    public void actualizar(
            float tpf, Camera cam, Node nodoArma, boolean jugadorVivo,
            boolean mostrarMiraSniper, boolean apuntando,
            boolean recargando, float ratioRecarga,
            boolean interactuandoBomba, float ratioBomba,
            boolean moviendose, boolean corriendo, boolean agachado) {

        if (nodoArma == null || cam == null) return;
        if (!jugadorVivo || mostrarMiraSniper) {
            nodoArma.setCullHint(Spatial.CullHint.Always);
            camaraInicializada = false;
            return;
        }
        nodoArma.setCullHint(Spatial.CullHint.Inherit);
        if (armaVinculada != nodoArma) vincularArma(nodoArma);

        float dt = FastMath.clamp(tpf, 0f, MAX_DT);
        tiempoDesdeDisparo += dt;
        if (tiempoDesdeDisparo > 0.24f) rachaDisparos = 0;
        impulsoCorredera = Math.max(0f, impulsoCorredera - dt * 11.5f);
        impulsoGatillo = Math.max(0f, impulsoGatillo - dt * 16f);

        // Si entra en recarga o bomba, cancelar ciclo diferido e inspección
        if (recargando || interactuandoBomba) {
            inspeccionando = false;
            tiempoInspeccion = 0f;
            prevInspectP = 0f;
            esperaCiclo = 0f;
            tiempoCiclo = 0f;
            duracionCiclo = 0f;
            prevCicloP = 0f;
        }

        // Factor ADS con transición nítida independiente del framerate
        boolean adsReal = apuntando && !recargando && !interactuandoBomba
                && tiempoAtaqueCuchillo <= 0f && perfil.tipo != TIPO_CUCHILLO
                && perfil.tipo != TIPO_GRANADA;
        factorApuntado = amortiguar(factorApuntado, adsReal ? 1f : 0f, 16f, dt);
        factorBomba = amortiguar(factorBomba, interactuandoBomba ? 1f : 0f, 15f, dt);

        // =============== 1. LOCOMOCIÓN & RESPIRACIÓN ===============
        float objMov = moviendose ? (agachado ? 0.36f : (corriendo ? 1.24f : 0.80f)) : 0f;
        intensidadMovimiento = amortiguar(intensidadMovimiento, objMov, 10f, dt);
        factorCarrera = amortiguar(factorCarrera, (corriendo && moviendose && !adsReal) ? 1f : 0f, 10f, dt);

        float ritmo = agachado ? 6.8f : (corriendo ? 13.0f : 9.0f);
        fasePaso += dt * ritmo * (0.20f + intensidadMovimiento) * perfil.cadenciaBob;
        faseRespiracion += dt * (adsReal ? 1.15f : 1.85f);

        // Curva en figura de 8 asimétrica (pisada seca + recuperación suave)
        float escBob = perfil.amplitudBob * (1f - factorApuntado * 0.86f) * (1f - factorBomba * 0.9f);
        float sHalf = FastMath.sin(fasePaso * 0.5f);
        float cHalf = FastMath.cos(fasePaso * 0.5f);
        float pisoAbs = FastMath.abs(FastMath.sin(fasePaso));
        float pisoDoble = pisoAbs * pisoAbs; // caída más marcada en apoyo del pie

        float bobX = (cHalf * 0.0115f + sHalf * 0.0022f) * intensidadMovimiento * escBob;
        float bobY = (-pisoDoble * 0.0155f + 0.003f) * intensidadMovimiento * escBob;
        float bobRoll = sHalf * 0.032f * intensidadMovimiento * escBob;
        float bobPitch = FastMath.sin(fasePaso * 2f + 0.35f) * 0.018f * intensidadMovimiento * escBob;

        float pesoResp = (1f - intensidadMovimiento * 0.72f) * (1f - factorApuntado * 0.65f);
        float respY = (FastMath.sin(faseRespiracion) * 0.0028f
                + FastMath.sin(faseRespiracion * 1.61f) * 0.0010f) * pesoResp;
        float respPitch = FastMath.cos(faseRespiracion) * 0.0042f * pesoResp;

        // Postura low-ready al esprintar
        float sprintX = 0.042f * factorCarrera;
        float sprintY = -0.028f * factorCarrera;
        float sprintZ = -0.034f * factorCarrera;
        float sprintPitch = 0.14f * factorCarrera;
        float sprintYaw = 0.24f * factorCarrera;
        float sprintRoll = -0.18f * factorCarrera;

        // =============== 2. SWAY DE CÁMARA & INERCIA ===============
        Quaternion rotCam = cam.getRotation();
        Vector3f posCam = cam.getLocation();
        rotCam.mult(Vector3f.UNIT_X, tmpLeft);
        rotCam.mult(Vector3f.UNIT_Y, tmpUp);
        rotCam.mult(Vector3f.UNIT_Z, tmpDir);

        if (!camaraInicializada) {
            rotCamAnterior.set(rotCam);
            posCamAnterior.set(posCam);
            camaraInicializada = true;
        }
        tmpDeltaPos.set(posCam).subtractLocal(posCamAnterior);
        if (tmpDeltaPos.lengthSquared() > 4f) {
            // Teletransporte o respawn: evitar latigazo en muelles
            rotCamAnterior.set(rotCam);
            posCamAnterior.set(posCam);
            tmpDeltaPos.zero();
        }

        rotCamAnterior.mult(Vector3f.UNIT_Z, tmpPrevDir);
        tmpDeltaDir.set(tmpDir).subtractLocal(tmpPrevDir);

        float invDt = dt > 0.0001f ? (1f / dt) : 0f;
        float angVelYaw = FastMath.clamp(tmpDeltaDir.dot(tmpLeft) * invDt, -14f, 14f);
        float angVelPitch = FastMath.clamp(tmpDeltaDir.dot(tmpUp) * invDt, -12f, 12f);

        float strafeVel = FastMath.clamp(tmpDeltaPos.dot(tmpLeft) * invDt, -10f, 10f);
        float forwardVel = FastMath.clamp(tmpDeltaPos.dot(tmpDir) * invDt, -10f, 10f);
        float verticalVel = FastMath.clamp(tmpDeltaPos.dot(tmpUp) * invDt, -10f, 10f);

        float escSway = (0.76f + perfil.peso * 0.28f) * (1f - factorApuntado * 0.78f) * (1f - factorBomba * 0.8f);
        swayPosX.actualizar(FastMath.clamp(-angVelYaw * 0.0046f * escSway, -0.048f, 0.048f), 210f, 26f, dt);
        swayPosY.actualizar(FastMath.clamp(-angVelPitch * 0.0038f * escSway, -0.038f, 0.038f), 210f, 26f, dt);
        swayYaw.actualizar(FastMath.clamp(-angVelYaw * 0.0115f * escSway, -0.13f, 0.13f), 190f, 23f, dt);
        swayPitch.actualizar(FastMath.clamp(angVelPitch * 0.0095f * escSway, -0.10f, 0.10f), 190f, 23f, dt);
        swayRoll.actualizar(FastMath.clamp(angVelYaw * 0.014f * escSway, -0.14f, 0.14f), 185f, 22f, dt);

        float escMove = 1f - factorApuntado * 0.76f;
        movePosX.actualizar(FastMath.clamp(-strafeVel * 0.0042f * escMove, -0.036f, 0.036f), 115f, 19f, dt);
        movePosY.actualizar(FastMath.clamp(-verticalVel * 0.0045f * escMove, -0.034f, 0.034f), 120f, 18f, dt);
        moveRoll.actualizar(FastMath.clamp(-strafeVel * 0.0072f * escMove, -0.055f, 0.055f), 110f, 18f, dt);
        movePitch.actualizar(FastMath.clamp(forwardVel * 0.0050f * escMove, -0.032f, 0.032f), 110f, 19f, dt);

        rotCamAnterior.set(rotCam);
        posCamAnterior.set(posCam);

        // Actualización de muelles de retroceso y aterrizaje
        float kR = perfil.rigidezRec;
        float cR = kR * 0.095f;
        recX.actualizar(0f, kR, cR, dt);
        recY.actualizar(0f, kR * 1.05f, cR, dt);
        recZ.actualizar(0f, kR * 1.15f, cR * 1.04f, dt);
        recPitch.actualizar(0f, kR * 0.96f, cR * 0.92f, dt);
        recYaw.actualizar(0f, kR * 0.98f, cR * 0.95f, dt);
        recRoll.actualizar(0f, kR * 0.92f, cR * 0.90f, dt);

        recX.limitar(-0.04f, 0.04f);
        recY.limitar(-0.05f, 0.06f);
        recZ.limitar(-0.14f, 0.05f);
        recPitch.limitar(-0.34f, 0.20f);
        recYaw.limitar(-0.12f, 0.12f);
        recRoll.limitar(-0.18f, 0.18f);

        landY.actualizar(0f, 170f, 16f, dt);
        landPitch.actualizar(0f, 165f, 16f, dt);
        landRoll.actualizar(0f, 155f, 15f, dt);

        // =============== 3. EVALUACIÓN DE ACCIÓN KEYFRAMED ===============
        boolean accionDirecta = false;
        poseObjetivo.reset();

        if (interactuandoBomba) {
            // C4 centrado con tecleo rítmico
            float p = clamp01(ratioBomba);
            float pulso = Math.max(0f, FastMath.sin(p * TWO_PI * 7f));
            float golpeTecla = pulso * pulso;
            poseObjetivo.y = -0.012f * golpeTecla;
            poseObjetivo.p = 0.055f * golpeTecla;
            poseObjetivo.yw = FastMath.cos(p * TWO_PI * 2f) * 0.032f;
            poseObjetivo.r = golpeTecla * 0.045f;
            accionDirecta = true;
        } else if (tiempoDraw > 0f) {
            tiempoDraw = Math.max(0f, tiempoDraw - dt);
            float p = duracionDraw > 0f ? 1f - (tiempoDraw / duracionDraw) : 1f;
            evaluarPista(seleccionarDraw(), p, poseObjetivo);
            dispararHitosDraw(prevDrawP, p);
            prevDrawP = p;
            accionDirecta = true;
        } else if (recargando) {
            float p = clamp01(ratioRecarga);
            if (!recargandoAnterior) prevReloadP = 0f;
            evaluarReload(p, poseObjetivo);
            dispararHitosReload(prevReloadP, p);
            prevReloadP = p;
            accionDirecta = true;
        } else if (tiempoAtaqueCuchillo > 0f && perfil.tipo == TIPO_CUCHILLO) {
            tiempoAtaqueCuchillo = Math.max(0f, tiempoAtaqueCuchillo - dt);
            float p = duracionAtaqueCuchillo > 0f ? 1f - (tiempoAtaqueCuchillo / duracionAtaqueCuchillo) : 1f;
            Frame[] pistaSlash = ataqueFuerteCuchillo ? STAB_FUERTE
                    : (comboCuchillo == 0 ? SLASH_DER : (comboCuchillo == 1 ? SLASH_IZQ : SLASH_HOOK));
            evaluarPista(pistaSlash, p, poseObjetivo);
            accionDirecta = true;
        } else if (tiempoLanzamientoGranada > 0f && perfil.tipo == TIPO_GRANADA) {
            tiempoLanzamientoGranada = Math.max(0f, tiempoLanzamientoGranada - dt);
            float p = 1f - (tiempoLanzamientoGranada / DURACION_LANZAMIENTO_GRANADA);
            evaluarPista(THROW_GRANADA, p, poseObjetivo);
            accionDirecta = true;
        } else if (esperaCiclo > 0f || tiempoCiclo < duracionCiclo) {
            if (esperaCiclo > 0f) {
                esperaCiclo = Math.max(0f, esperaCiclo - dt);
            } else if (duracionCiclo > 0f) {
                tiempoCiclo = Math.min(duracionCiclo, tiempoCiclo + dt);
                float p = tiempoCiclo / duracionCiclo;
                Frame[] pistaCiclo = perfil.estilo == EstiloAnim.ESCOPETA_PUMP ? CICLO_PUMP : CICLO_CERROJO;
                evaluarPista(pistaCiclo, p, poseObjetivo);
                dispararHitosCiclo(prevCicloP, p);
                prevCicloP = p;
                if (tiempoCiclo >= duracionCiclo) {
                    tiempoCiclo = 0f;
                    duracionCiclo = 0f;
                    prevCicloP = 0f;
                }
                accionDirecta = true;
            }
        } else if (inspeccionando && factorApuntado < 0.12f) {
            tiempoInspeccion += dt;
            if (tiempoInspeccion >= duracionInspeccion) {
                inspeccionando = false;
                tiempoInspeccion = 0f;
                prevInspectP = 0f;
            } else {
                float p = tiempoInspeccion / duracionInspeccion;
                evaluarPista(seleccionarInspect(), p, poseObjetivo);
                dispararHitosInspect(prevInspectP, p);
                prevInspectP = p;
                accionDirecta = true;
            }
        }

        recargandoAnterior = recargando;

        if (accionDirecta) {
            poseAccion.copiarDesde(poseObjetivo);
        } else {
            // Crossfade sedoso si una inspección o acción fue interrumpida
            poseAccion.mezclarHacia(poseObjetivo, factorAmortiguacion(22f, dt));
        }

        // Acotar ángulos para evitar que giros de 360°/720° retuerzan codos y muñeca
        float posePClamp = FastMath.clamp(poseAccion.p, -0.65f, 0.65f);
        float poseYwClamp = FastMath.clamp(poseAccion.yw, -0.65f, 0.65f);
        float poseRClamp = FastMath.clamp(poseAccion.r, -0.65f, 0.65f);

        brazoLagPitch.actualizar(posePClamp * 0.55f + swayPitch.val * 0.7f, 120f, 18f, dt);
        brazoLagYaw.actualizar(poseYwClamp * 0.45f + swayYaw.val * 0.65f, 120f, 18f, dt);
        brazoLagRoll.actualizar(poseRClamp * 0.50f + swayRoll.val * 0.75f, 120f, 18f, dt);
        manoFuertePitch.actualizar(recPitch.val * 0.65f + landPitch.val * 0.45f + swayPitch.val * 0.55f, 165f, 20f, dt);
        manoFuerteRoll.actualizar(recRoll.val * 0.70f + poseRClamp * 0.14f + swayRoll.val * 0.55f, 165f, 20f, dt);

        // =============== 4. COMPOSICIÓN FINAL DEL VIEWMODEL ===============
        float baseX = lerp(-0.205f, -0.012f, factorApuntado);
        float baseY = lerp(-0.118f, -0.058f, factorApuntado);
        float baseZ = lerp(0.405f, 0.285f, factorApuntado);

        // Pose especial al interactuar con la bomba C4
        baseX = lerp(baseX, -0.055f, factorBomba);
        baseY = lerp(baseY, -0.125f, factorBomba);
        baseZ = lerp(baseZ, 0.345f, factorBomba);

        // Micro cant táctico en la transición a ADS
        float cantAds = FastMath.sin(factorApuntado * FastMath.PI) * 0.068f;
        float dipAds = -FastMath.sin(factorApuntado * FastMath.PI) * 0.012f;

        float x = baseX + poseAccion.x + bobX + swayPosX.val + movePosX.val + recX.val + sprintX;
        float y = baseY + poseAccion.y + bobY + respY + swayPosY.val + movePosY.val + recY.val + landY.val + sprintY + dipAds;
        float z = baseZ + poseAccion.z + recZ.val + sprintZ;

        float pitch = lerp(0f, -0.40f, factorBomba)
                + poseAccion.p + bobPitch + respPitch
                + swayPitch.val + movePitch.val + recPitch.val + landPitch.val + sprintPitch;
        float yaw = lerp(0f, 0.06f, factorBomba)
                + poseAccion.yw + swayYaw.val + recYaw.val + sprintYaw;
        float roll = poseAccion.r + bobRoll + swayRoll.val
                + moveRoll.val + recRoll.val + landRoll.val + sprintRoll + cantAds;

        tmpOffset.set(x, y, z);
        rotCam.mult(tmpOffset, tmpPosParte);
        tmpPosParte.addLocal(posCam);
        nodoArma.setLocalTranslation(tmpPosParte);

        componerRotacion(pitch, yaw, roll, tmpGiroFinal);
        tmpRotParte.set(rotCam).multLocal(tmpGiroFinal);
        nodoArma.setLocalRotation(tmpRotParte);

        if (nodoModeloDetalle != null) {
            nodoModeloDetalle.setCullHint(interactuandoBomba ? Spatial.CullHint.Always : Spatial.CullHint.Inherit);
        }
        if (nodoDispositivoC4 != null) {
            nodoDispositivoC4.setCullHint(interactuandoBomba ? Spatial.CullHint.Inherit : Spatial.CullHint.Always);
        }

        // =============== 5. PIEZAS MECÁNICAS, MANOS Y DEDOS ===============
        float cerrojoTotal = perfil.tieneCerrojo ? Math.max(impulsoCorredera, poseAccion.bolt) : 0f;
        aplicarParte(nodoCorredera, 0f, 0f, -0.040f * cerrojoTotal, 0f, 0f, 0f);
        aplicarParte(nodoCerrojo, 0f, 0f, -0.056f * cerrojoTotal, 0f, 0f, 0f);
        aplicarParte(nodoPalanca, 0f, 0f, -0.066f * cerrojoTotal,
                0f, 0f, -0.62f * Math.max(poseAccion.boltLift, cerrojoTotal * 0.35f));

        if (perfil.tieneCargador) {
            aplicarParte(nodoCargador,
                    poseAccion.mx, poseAccion.my, poseAccion.mz,
                    poseAccion.mp, 0f, poseAccion.mr);
        } else {
            aplicarParte(nodoCargador, 0f, 0f, 0f, 0f, 0f, 0f);
        }

        // Respiración + micro-inercia en muñeca y brazo de apoyo
        float respManoY = FastMath.sin(faseRespiracion * 1.05f) * 0.005f * pesoResp;
        float giroSinMano = (poseAccion.hx == 0f && poseAccion.hy == 0f && poseAccion.hz == 0f) ? 1f : 0.35f;

        aplicarParte(nodoManoApoyo,
                poseAccion.hx,
                poseAccion.hy + respManoY - landY.val * 0.18f,
                poseAccion.hz,
                poseAccion.hp + brazoLagPitch.val * 0.22f * giroSinMano - swayPitch.val * 0.18f,
                poseAccion.hyw + brazoLagYaw.val * 0.18f * giroSinMano,
                poseAccion.hr + brazoLagRoll.val * 0.24f * giroSinMano + moveRoll.val * 0.22f);

        // Multiplicadores moderados para no disparar el codo si ManoApoyoArma es su hija
        aplicarParte(nodoCodoApoyo, 0f, 0f, 0f,
                -poseAccion.hy * 0.95f - poseAccion.hz * 0.55f
                        + 0.055f * factorCarrera
                        + FastMath.sin(fasePaso) * 0.042f * intensidadMovimiento
                        + FastMath.sin(faseRespiracion * 0.9f) * 0.014f * pesoResp
                        + brazoLagPitch.val * 0.28f + landPitch.val * 0.22f,
                poseAccion.hx * 0.95f + brazoLagYaw.val * 0.20f,
                -poseAccion.hx * 1.15f - brazoLagRoll.val * 0.24f + moveRoll.val * 0.30f);

        aplicarParte(nodoHombroApoyo, 0f, 0f, 0f,
                poseAccion.hy * 0.45f + 0.04f * factorCarrera
                        + FastMath.sin(faseRespiracion * 0.9f) * 0.009f * pesoResp
                        + brazoLagPitch.val * 0.15f,
                -poseAccion.hx * 0.60f - brazoLagYaw.val * 0.12f,
                poseAccion.hx * 0.55f + brazoLagRoll.val * 0.14f);

        // Brazo fuerte vivo: sigue draw, recarga, inspección, cuchillo y sway
        aplicarParte(nodoCodoFuerte, 0f, 0f, 0f,
                0.045f * factorCarrera
                        + FastMath.sin(fasePaso + 0.55f) * 0.038f * intensidadMovimiento
                        + FastMath.sin(faseRespiracion) * 0.016f * pesoResp
                        + brazoLagPitch.val * 0.32f + landPitch.val * 0.25f - recPitch.val * 0.38f,
                brazoLagYaw.val * 0.28f,
                -0.025f * intensidadMovimiento - brazoLagRoll.val * 0.34f + recRoll.val * 0.38f);

        // Muñeca fuerte (antes nunca se animaba)
        aplicarParte(nodoManoFuerte, 0f, respManoY * 0.5f, 0f,
                manoFuertePitch.val * 0.34f + posePClamp * 0.10f,
                brazoLagYaw.val * 0.22f,
                manoFuerteRoll.val * 0.36f);

        aplicarParte(nodoDedoGatilloFuerte, 0f, 0f, 0f, -0.32f * impulsoGatillo, 0f, 0f);
        aplicarParte(nodoGatillo, 0f, 0f, 0f, -0.14f * impulsoGatillo, 0f, 0f);

        // Articulación orgánica de dedos escalonada (meñique ligeramente adelantado)
        float g = FastMath.clamp(poseAccion.grip, -1f, 1f);
        for (int i = 0; i < dedosApoyo.length; i++) {
            float escalon = 0.78f + i * 0.09f;
            float curl = g >= 0f
                    ? lerp(0.14f, 0.78f, g * escalon)
                    : lerp(0.14f, -0.22f, -g * escalon);
            float spread = g < 0f ? (i - 1.5f) * 0.06f * (-g) : 0f;
            aplicarParte(dedosApoyo[i], 0f, 0f, 0f, -curl, 0f, spread);
            aplicarParte(falangesDistalesApoyo[i], 0f, 0f, 0f, -(0.16f + Math.max(0f, curl) * 0.75f), 0f, 0f);
        }
        if (pulgarApoyo != null) {
            float pinza = g >= 0f ? g : 0f;
            aplicarParte(pulgarApoyo, 0f, 0f, 0f,
                    -0.22f - pinza * 0.44f + Math.max(0f, -g) * 0.20f,
                    0.12f + pinza * 0.24f,
                    -0.24f - pinza * 0.28f);
        }

        // Hoja de cuchillo opcional (giros tipo butterfly / karambit)
        if (perfil.tipo == TIPO_CUCHILLO && nodoHoja != null) {
            aplicarParte(nodoHoja, 0f, 0f, 0f,
                    0f, poseAccion.blade * 0.28f, poseAccion.blade);
        } else {
            aplicarParte(nodoHoja, 0f, 0f, 0f, 0f, 0f, 0f);
        }
    }

    // ===================== SELECTORES DE TIMELINE =====================

    private Frame[] seleccionarDraw() {
        switch (perfil.estilo) {
            case DEAGLE: return DRAW_DEAGLE;
            case DUAL: return DRAW_DUAL;
            case RIFLE_AK: return DRAW_AK;
            case HK_SLAP: return DRAW_HK_SLAP;
            case SNIPER: return DRAW_SNIPER;
            case CUCHILLO: return DRAW_CUCHILLO;
            case GRANADA: return DRAW_GRANADA;
            case PISTOLA_TACTICA:
            case SUBFUSIL: return DRAW_PISTOLA;
            default: return DRAW_TACTICO;
        }
    }

    private Frame[] seleccionarInspect() {
        switch (perfil.estilo) {
            case DEAGLE:
                return varianteInspeccion == 0 ? INSPECT_DEAGLE_RARE : INSPECT_PISTOLA;
            case CUCHILLO:
                return varianteInspeccion == 0 ? INSPECT_CUCHILLO_SPIN : INSPECT_CUCHILLO_FLIP;
            case SNIPER:
                return INSPECT_SNIPER;
            case GRANADA:
                return INSPECT_GRANADA;
            case PISTOLA_TACTICA:
            case DUAL:
                return INSPECT_PISTOLA;
            default:
                return varianteInspeccion == 0 ? INSPECT_RIFLE_A : INSPECT_RIFLE_B;
        }
    }

    private void evaluarReload(float p, EstadoPose out) {
        if (perfil.estilo == EstiloAnim.ESCOPETA_PUMP || perfil.estilo == EstiloAnim.ESCOPETA_AUTO) {
            // Escopeta tubular: inclina para exponer puerto inferior e inserta 4 cartuchos rítmicos
            float env = smooth(tramo(p, 0.00f, 0.14f)) * (1f - smooth(tramo(p, 0.80f, 0.94f)));
            float uCart = tramo(p, 0.15f, 0.79f);
            float pulso = Math.max(0f, FastMath.sin(uCart * FastMath.PI * 4f));
            float pulsoAgudo = pulso * pulso;
            out.reset();
            out.x = 0.044f * env;
            out.y = 0.036f * env + 0.014f * pulsoAgudo * env;
            out.z = -0.016f * env;
            out.p = 0.04f * env - 0.10f * pulsoAgudo * env;
            out.yw = 0.24f * env;
            out.r = -0.46f * env;
            out.hx = 0.022f * env;
            out.hy = (-0.058f + 0.066f * pulsoAgudo) * env;
            out.hz = -0.068f * env;
            out.hp = 0.44f * env;
            out.grip = lerp(0.15f, 0.95f, pulsoAgudo) * env;

            if (perfil.estilo == EstiloAnim.ESCOPETA_PUMP && p > 0.78f) {
                float uPump = tramo(p, 0.78f, 0.99f);
                evaluarPista(CICLO_PUMP, uPump, poseTemp);
                out.x += poseTemp.x; out.y += poseTemp.y; out.z += poseTemp.z;
                out.p += poseTemp.p; out.yw += poseTemp.yw; out.r += poseTemp.r;
                out.hx += poseTemp.hx; out.hy += poseTemp.hy; out.hz += poseTemp.hz;
                out.hp += poseTemp.hp; out.bolt = poseTemp.bolt; out.grip = poseTemp.grip;
            }
            return;
        }

        switch (perfil.estilo) {
            case RIFLE_AK: evaluarPista(RELOAD_AK, p, out); break;
            case HK_SLAP: evaluarPista(RELOAD_HK_SLAP, p, out); break;
            case PISTOLA_TACTICA:
            case DEAGLE: evaluarPista(RELOAD_PISTOLA, p, out); break;
            case DUAL: evaluarPista(RELOAD_DUAL, p, out); break;
            case SNIPER: evaluarPista(RELOAD_SNIPER, p, out); break;
            default: evaluarPista(RELOAD_TACTICO, p, out); break;
        }
    }

    // ===================== HITOS TÁCTILES (IMPULSOS) =====================

    private static boolean cruzado(float prev, float curr, float marca) {
        return prev < marca && curr >= marca;
    }

    private void dispararHitosDraw(float prev, float curr) {
        if (perfil.estilo == EstiloAnim.DEAGLE && cruzado(prev, curr, 0.60f)) {
            recY.impulso(-0.22f);
            recPitch.impulso(0.42f);
            recRoll.impulso(-0.35f);
        } else if (perfil.estilo == EstiloAnim.HK_SLAP && cruzado(prev, curr, 0.56f)) {
            recY.impulso(-0.28f);
            recRoll.impulso(-0.75f);
            recPitch.impulso(0.55f);
        } else if (perfil.estilo == EstiloAnim.RIFLE_AK && cruzado(prev, curr, 0.66f)) {
            recZ.impulso(0.22f);
            recRoll.impulso(0.45f);
        } else if (perfil.estilo == EstiloAnim.CUCHILLO && cruzado(prev, curr, 0.65f)) {
            recRoll.impulso(-0.38f);
            recY.impulso(-0.12f);
        }
    }

    private void dispararHitosReload(float prev, float curr) {
        if (perfil.estilo == EstiloAnim.ESCOPETA_PUMP || perfil.estilo == EstiloAnim.ESCOPETA_AUTO) {
            for (int i = 0; i < 4; i++) {
                float marca = 0.23f + i * 0.16f;
                if (cruzado(prev, curr, marca)) {
                    recY.impulso(0.16f);
                    recPitch.impulso(-0.35f);
                }
            }
            if (perfil.estilo == EstiloAnim.ESCOPETA_PUMP && cruzado(prev, curr, 0.89f)) {
                recZ.impulso(0.28f);
                recPitch.impulso(0.48f);
            }
            return;
        }
        // Sacar cargador -> pequeño tirón suave
        if (cruzado(prev, curr, 0.22f)) {
            recY.impulso(-0.065f);
            recPitch.impulso(-0.14f);
            recRoll.impulso(0.22f);
        }
        // Encajar cargador -> golpe seco hacia arriba
        float marcaIn = (perfil.estilo == EstiloAnim.PISTOLA_TACTICA || perfil.estilo == EstiloAnim.DEAGLE)
                ? 0.64f : 0.57f;
        if (cruzado(prev, curr, marcaIn)) {
            recY.impulso(0.26f);
            recPitch.impulso(-0.48f);
        }
        // Slap / cerrojo al soltar -> latigazo metálico
        if (perfil.estilo == EstiloAnim.HK_SLAP && cruzado(prev, curr, 0.77f)) {
            recY.impulso(-0.32f);
            recRoll.impulso(-0.85f);
            recPitch.impulso(0.62f);
        } else if (perfil.estilo == EstiloAnim.RIFLE_AK && cruzado(prev, curr, 0.82f)) {
            recZ.impulso(0.24f);
            recRoll.impulso(0.55f);
            recPitch.impulso(-0.28f);
        } else if (cruzado(prev, curr, 0.82f)) {
            recZ.impulso(0.16f);
            recPitch.impulso(0.25f);
        }
    }

    private void dispararHitosCiclo(float prev, float curr) {
        if (perfil.estilo == EstiloAnim.ESCOPETA_PUMP) {
            if (cruzado(prev, curr, 0.26f)) recZ.impulso(-0.24f);
            if (cruzado(prev, curr, 0.56f)) { recZ.impulso(0.28f); recPitch.impulso(0.35f); }
        } else {
            if (cruzado(prev, curr, 0.42f)) { recZ.impulso(-0.20f); recRoll.impulso(0.32f); }
            if (cruzado(prev, curr, 0.78f)) { recZ.impulso(0.18f); recRoll.impulso(-0.30f); }
        }
    }

    private void dispararHitosInspect(float prev, float curr) {
        if (perfil.estilo == EstiloAnim.DEAGLE && varianteInspeccion == 0 && cruzado(prev, curr, 0.67f)) {
            recY.impulso(-0.18f);
            recPitch.impulso(0.35f);
        } else if (perfil.estilo == EstiloAnim.CUCHILLO && cruzado(prev, curr, 0.74f)) {
            recRoll.impulso(-0.30f);
        }
    }

    // ===================== EVALUACIÓN DE KEYFRAMES & MATH =====================

    private static void evaluarPista(Frame[] pista, float t, EstadoPose out) {
        if (pista == null || pista.length == 0) {
            out.reset();
            return;
        }
        float c = clamp01(t);
        if (c <= pista[0].t) {
            out.copiar(pista[0]);
            return;
        }
        Frame ultimo = pista[pista.length - 1];
        if (c >= ultimo.t) {
            out.copiar(ultimo);
            return;
        }
        for (int i = 0; i < pista.length - 1; i++) {
            Frame a = pista[i];
            Frame b = pista[i + 1];
            if (c >= a.t && c <= b.t) {
                float span = b.t - a.t;
                float u = span > 0.00001f ? (c - a.t) / span : 1f;
                out.interpolar(a, b, aplicarEase(u, b.ease));
                return;
            }
        }
        out.copiar(ultimo);
    }

    private static float aplicarEase(float u, int ease) {
        float t = clamp01(u);
        switch (ease) {
            case EASE_SMOOTH:
                return t * t * (3f - 2f * t);
            case EASE_SMOOTHER:
                return t * t * t * (t * (t * 6f - 15f) + 10f);
            case EASE_SNAP_OUT: {
                float m = 1f - t;
                return 1f - m * m * m;
            }
            case EASE_SNAP_IN:
                return t * t * t;
            case EASE_HARD_SNAP: {
                float m = 1f - t;
                return 1f - m * m * m * m;
            }
            case EASE_OVERSHOOT:
                return backOut(t, 1.55f);
            case EASE_BOUNCE_SET:
                return backOut(t, 2.30f);
            case EASE_LINEAR:
            default:
                return t;
        }
    }

    private static float backOut(float t, float s) {
        float v = t - 1f;
        return 1f + (s + 1f) * v * v * v + s * v * v;
    }

    private void componerRotacion(float pitch, float yaw, float roll, Quaternion out) {
        tmpYaw.fromAngleNormalAxis(yaw, Vector3f.UNIT_Y);
        tmpPitch.fromAngleNormalAxis(pitch, Vector3f.UNIT_X);
        tmpRoll.fromAngleNormalAxis(roll, Vector3f.UNIT_Z);
        out.set(tmpYaw).multLocal(tmpPitch).multLocal(tmpRoll);
    }

    private void aplicarParte(Spatial s, float dx, float dy, float dz,
                              float dp, float dyw, float dr) {
        if (s == null) return;
        TransformacionBase b = transformacionesBase.get(s);
        if (b == null) return;

        tmpPosParte.set(b.posicion.x + dx, b.posicion.y + dy, b.posicion.z + dz);
        s.setLocalTranslation(tmpPosParte);

        componerRotacion(dp, dyw, dr, tmpGiroParte);
        tmpRotParte.set(b.rotacion).multLocal(tmpGiroParte);
        s.setLocalRotation(tmpRotParte);
    }

    // ===================== VINCULACIÓN DE NODOS =====================

    private void vincularArma(Spatial arma) {
        armaVinculada = arma;
        transformacionesBase.clear();
        nodoCargador = buscar(arma, "CargadorArma");
        nodoCorredera = buscar(arma, "CorrederaArma");
        nodoCerrojo = buscar(arma, "CerrojoArma");
        nodoPalanca = buscar(arma, "PalancaCerrojo");
        nodoHoja = buscar(arma, "CuchilloHoja");
        nodoManoApoyo = buscar(arma, "ManoApoyoArma");
        nodoCodoApoyo = buscar(arma, "CodoApoyoFP");
        nodoHombroApoyo = buscar(arma, "HombroApoyoFP");
        nodoCodoFuerte = buscar(arma, "CodoFuerteFP");
        nodoManoFuerte = buscar(arma, "ManoFuerteArma");
        nodoDedoGatilloFuerte = buscar(arma, "DedoFuerte_3");
        nodoGatillo = buscar(arma, "GatilloArma");
        nodoModeloDetalle = buscarDirecto(arma, "ModeloDetalle");
        nodoDispositivoC4 = buscarDirecto(arma, "DispositivoC4Mano");
        for (int i = 0; i < dedosApoyo.length; i++) {
            dedosApoyo[i] = buscar(arma, "DedoApoyo_" + i);
            falangesDistalesApoyo[i] = buscar(arma, "DedoApoyoDistal_" + i);
        }
        pulgarApoyo = buscar(arma, "PulgarApoyo");
        guardarBaseRecursivo(arma);
    }

    private static Spatial buscarDirecto(Spatial raiz, String nombre) {
        return raiz instanceof Node ? ((Node) raiz).getChild(nombre) : null;
    }

    private static Spatial buscar(Spatial raiz, String nombre) {
        if (raiz == null) return null;
        if (nombre.equals(raiz.getName())) return raiz;
        if (raiz instanceof Node) {
            for (Spatial hijo : ((Node) raiz).getChildren()) {
                Spatial encontrado = buscar(hijo, nombre);
                if (encontrado != null) return encontrado;
            }
        }
        return null;
    }

    private void guardarBaseRecursivo(Spatial s) {
        if (s == null) return;
        transformacionesBase.put(s, new TransformacionBase(s));
        if (s instanceof Node) {
            for (Spatial hijo : ((Node) s).getChildren()) {
                guardarBaseRecursivo(hijo);
            }
        }
    }

    // ===================== UTILIDADES =====================

    private static boolean contiene(String texto, String... fragmentos) {
        if (texto == null || texto.isEmpty()) return false;
        for (String fragmento : fragmentos) {
            if (texto.contains(fragmento)) return true;
        }
        return false;
    }

    private static String nombreLower(int indiceArma) {
        Arsenal.Arma arma = Arsenal.obtenerArma(indiceArma);
        return (arma != null && arma.nombre != null)
                ? arma.nombre.toLowerCase(Locale.ROOT) : "";
    }

    private static float clamp01(float v) {
        return FastMath.clamp(v, 0f, 1f);
    }

    // Sin clamp en t: necesario para que EASE_OVERSHOOT y EASE_BOUNCE_SET rebasen 1.0
    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static float smooth(float x) {
        float t = clamp01(x);
        return t * t * (3f - 2f * t);
    }

    private static float tramo(float p, float a, float b) {
        return b <= a ? 0f : clamp01((p - a) / (b - a));
    }

    private static float factorAmortiguacion(float velocidad, float dt) {
        return 1f - (float) Math.exp(-velocidad * dt);
    }

    private static float amortiguar(float actual, float objetivo, float velocidad, float dt) {
        return lerp(actual, objetivo, factorAmortiguacion(velocidad, dt));
    }
}