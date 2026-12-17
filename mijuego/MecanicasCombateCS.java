package com.mijuego;

import com.jme3.collision.CollisionResult;
import com.jme3.math.FastMath;
import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;

public final class MecanicasCombateCS {

    private static final float PENETRACION_POR_DEFECTO = 0.65f;
    private static final float PENETRACION_MIN_WALLBANG = 0.68f;
    private static final float UMBRAL_PENETRACION_PESADA = 0.90f;
    private static final float GROSOR_WALLBANG_PESADO = 1.35f;
    private static final float GROSOR_WALLBANG_LIGERO = 0.65f;
    private static final int MAX_RAFAGA_PATRON = 25;

    public static final class ResultadoWallbang {
        public final boolean penetro;
        public final Vector3f puntoSalida;
        public final float factorDano;

        public ResultadoWallbang(boolean penetro, Vector3f puntoSalida, float factorDano) {
            this.penetro = penetro;
            this.puntoSalida = puntoSalida;
            this.factorDano = factorDano;
        }
    }

    private MecanicasCombateCS() {
    }

    private static boolean esIndiceArmaValido(int idxArma) {
        return idxArma >= 0 && idxArma < Arsenal.ARSENAL.length && Arsenal.ARSENAL[idxArma] != null;
    }

    private static boolean esVectorValido(Vector3f v) {
        return v != null
                && !Float.isNaN(v.x) && !Float.isNaN(v.y) && !Float.isNaN(v.z)
                && !Float.isInfinite(v.x) && !Float.isInfinite(v.y) && !Float.isInfinite(v.z);
    }

    public static float obtenerPenetracionBlindaje(int idxArma) {
        if (esIndiceArmaValido(idxArma)) {
            return FastMath.clamp(Arsenal.ARSENAL[idxArma].penetracionBlindaje, 0f, 1f);
        }
        return PENETRACION_POR_DEFECTO;
    }

    public static int calcularDanoConBlindaje(int danoBase, float penetracionBlindaje, boolean tieneBlindaje) {
        int baseSeguro = Math.max(1, danoBase);
        if (!tieneBlindaje) {
            return baseSeguro;
        }
        float pen = FastMath.clamp(penetracionBlindaje, 0f, 1f);
        float factor = FastMath.clamp(0.45f + pen * 0.55f, 0.45f, 1.0f);
        return Math.max(1, Math.round(baseSeguro * factor));
    }

    /**
     * Aplica dispersion uniforme dentro de un cono circular alrededor de la direccion de mira.
     * Los offsets se calculan sobre la base local de la camara, no sobre los ejes globales,
     * evitando que la precision cambie al mirar hacia arriba, abajo o a los lados.
     *
     * @param direccion direccion central del disparo
     * @param arriba eje vertical de la camara
     * @param izquierda eje lateral de la camara
     * @param dispersion radio angular aproximado en el plano tangente
     * @param muestraRadio valor uniforme [0,1] usado para muestrear el area del disco
     * @param muestraAngulo valor uniforme [0,1] usado para el angulo polar
     * @return nueva direccion normalizada; la entrada no se modifica
     */
    public static Vector3f aplicarDispersionAngular(
            Vector3f direccion, Vector3f arriba, Vector3f izquierda,
            float dispersion, float muestraRadio, float muestraAngulo) {
        if (!esVectorValido(direccion) || !esVectorValido(arriba) || !esVectorValido(izquierda)
                || direccion.lengthSquared() < 1e-8f || dispersion <= 0f) {
            return (direccion != null && esVectorValido(direccion) && direccion.lengthSquared() > 1e-8f)
                    ? direccion.normalize() : Vector3f.UNIT_Z.clone();
        }

        float radio = FastMath.sqrt(FastMath.clamp(muestraRadio, 0f, 1f))
                * FastMath.clamp(dispersion, 0f, 0.75f);
        float angulo = FastMath.clamp(muestraAngulo, 0f, 1f) * FastMath.TWO_PI;
        float offsetArriba = FastMath.cos(angulo) * radio;
        float offsetLateral = FastMath.sin(angulo) * radio;

        Vector3f resultado = direccion.normalize();
        resultado.addLocal(arriba.normalize().multLocal(offsetArriba));
        resultado.addLocal(izquierda.normalize().multLocal(offsetLateral));
        return resultado.normalizeLocal();
    }

    // Patrones angulares orientativos por familia/arma. Son offsets de dirección,
    // no coordenadas de pantalla: X desplaza lateralmente e Y eleva el cañón.
    private static final float[][] PATRON_AK47 = {
        {0.000f, 0.012f}, {-0.004f, 0.024f}, {-0.009f, 0.036f}, {-0.014f, 0.047f},
        {-0.010f, 0.058f}, {0.000f, 0.067f}, {0.012f, 0.075f}, {0.023f, 0.082f},
        {0.031f, 0.090f}, {0.027f, 0.098f}, {0.015f, 0.106f}, {0.000f, 0.113f}
    };
    private static final float[][] PATRON_M4 = {
        {0.000f, 0.010f}, {0.002f, 0.020f}, {0.006f, 0.030f}, {0.010f, 0.040f},
        {0.009f, 0.050f}, {0.004f, 0.059f}, {-0.004f, 0.067f}, {-0.013f, 0.074f},
        {-0.020f, 0.081f}, {-0.018f, 0.088f}, {-0.010f, 0.094f}, {0.000f, 0.100f}
    };
    private static final float[][] PATRON_GALIL = {
        {0.000f, 0.012f}, {-0.003f, 0.024f}, {-0.008f, 0.036f}, {-0.012f, 0.048f},
        {-0.008f, 0.059f}, {0.002f, 0.069f}, {0.014f, 0.078f}, {0.022f, 0.087f}
    };
    private static final float[][] PATRON_SMG = {
        {0.000f, 0.008f}, {-0.003f, 0.016f}, {-0.006f, 0.024f}, {-0.004f, 0.032f},
        {0.002f, 0.040f}, {0.008f, 0.047f}, {0.011f, 0.054f}, {0.006f, 0.061f}
    };

    public static Vector2f obtenerOffsetPatron(int idxArma, int disparoEnRafaga) {
        if (disparoEnRafaga <= 0 || !esIndiceArmaValido(idxArma)) {
            return new Vector2f(0f, 0f);
        }
        Arsenal.Arma arma = Arsenal.ARSENAL[idxArma];
        String nombre = arma.nombre == null ? "" : arma.nombre.toLowerCase();
        float[][] patron = null;
        if (nombre.contains("ak-47")) patron = PATRON_AK47;
        else if (nombre.contains("m4a4") || nombre.contains("m4a1-s")) patron = PATRON_M4;
        else if (nombre.contains("galil") || nombre.contains("famas")) patron = PATRON_GALIL;
        else if (arma.categoria == 1 && arma.perdigones == 1 && arma.automatica) patron = PATRON_SMG;

        if (patron != null) {
            int indice = Math.min(disparoEnRafaga - 1, patron.length - 1);
            float x = patron[indice][0];
            float y = patron[indice][1];
            // Después de la parte memorizable, el patrón continúa elevando el arma
            // con una oscilación lateral suave en lugar de repetir el último punto.
            if (disparoEnRafaga > patron.length) {
                int extra = disparoEnRafaga - patron.length;
                y += Math.min(0.055f, extra * 0.0045f);
                x += FastMath.sin(extra * 0.52f) * 0.012f;
            }
            return new Vector2f(x, y);
        }

        float retroceso = Math.max(0f, arma.retroceso);
        if (!arma.automatica) {
            float elevacion = Math.min(0.025f, disparoEnRafaga * retroceso * 0.08f);
            return new Vector2f(0f, elevacion);
        }
        int paso = Math.min(disparoEnRafaga, MAX_RAFAGA_PATRON);
        float subida = Math.min(0.095f, paso * retroceso * 0.11f);
        float zigZag = (paso > 5) ? FastMath.sin((paso - 5) * 0.65f) * (retroceso * 0.65f) : 0f;
        return new Vector2f(zigZag, subida);
    }

    public static ResultadoWallbang evaluarPenetracionSuperficie(
            CollisionResult impacto, Vector3f direccionRayo, int idxArma) {
        if (impacto == null || !esVectorValido(direccionRayo) || !esIndiceArmaValido(idxArma)) {
            return new ResultadoWallbang(false, null, 0f);
        }
        Vector3f contacto = impacto.getContactPoint();
        if (!esVectorValido(contacto)) {
            return new ResultadoWallbang(false, null, 0f);
        }
        float lenSq = direccionRayo.lengthSquared();
        if (lenSq < 1e-8f) {
            return new ResultadoWallbang(false, null, 0f);
        }

        float pen = obtenerPenetracionBlindaje(idxArma);
        if (pen < PENETRACION_MIN_WALLBANG) {
            return new ResultadoWallbang(false, null, 0f);
        }

        float grosorMax = (pen >= UMBRAL_PENETRACION_PESADA) ? GROSOR_WALLBANG_PESADO : GROSOR_WALLBANG_LIGERO;
        Vector3f dirNorm = direccionRayo.normalize();
        Vector3f salida = contacto.add(dirNorm.mult(grosorMax));
        float factorDano = FastMath.clamp(pen * 0.48f, 0.20f, 0.55f);
        return new ResultadoWallbang(true, salida, factorDano);
    }
}