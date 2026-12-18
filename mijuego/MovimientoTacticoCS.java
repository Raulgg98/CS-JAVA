package com.mijuego;

import com.jme3.math.Vector3f;

/**
 * Movimiento horizontal de estilo FPS tactico inspirado en los shooters competitivos.
 * Implementa friccion de suelo, aceleracion limitada por proyeccion y control aereo.
 * No gestiona gravedad ni saltos: esos siguen siendo responsabilidad de CharacterControl.
 */
public final class MovimientoTacticoCS {
    private static final float FRICCION_SUELO = 5.2f;
    private static final float VELOCIDAD_PARADA = 2.2f;
    private static final float ACELERACION_SUELO = 7.0f;
    private static final float ACELERACION_AIRE = 1.35f;
    private static final float FACTOR_CONTROL_AIRE = 0.30f;
    private static final float EPSILON = 0.0001f;

    private MovimientoTacticoCS() {
    }

    /**
     * Actualiza y devuelve la velocidad horizontal actual.
     * currentVelocity se modifica in-place; desiredVelocity no se modifica.
     */
    public static Vector3f actualizar(Vector3f currentVelocity, Vector3f desiredVelocity,
                                      boolean enSuelo, float tpf) {
        if (currentVelocity == null || desiredVelocity == null) {
            throw new IllegalArgumentException("Las velocidades no pueden ser null");
        }

        float dt = Math.max(0f, Math.min(tpf, 0.05f));
        if (dt <= 0f) {
            currentVelocity.y = 0f;
            return currentVelocity;
        }

        currentVelocity.y = 0f;
        float wishX = desiredVelocity.x;
        float wishZ = desiredVelocity.z;
        float wishSpeed = (float) Math.sqrt(wishX * wishX + wishZ * wishZ);

        if (enSuelo) {
            aplicarFriccionSuelo(currentVelocity, dt);
        }

        if (wishSpeed > EPSILON) {
            float wishDirX = wishX / wishSpeed;
            float wishDirZ = wishZ / wishSpeed;
            float velocidadEnDireccion = currentVelocity.x * wishDirX + currentVelocity.z * wishDirZ;
            float velocidadAdicional = wishSpeed - velocidadEnDireccion;

            if (velocidadAdicional > 0f) {
                float aceleracion = enSuelo ? ACELERACION_SUELO : ACELERACION_AIRE;
                float limiteWish = enSuelo ? wishSpeed : wishSpeed * FACTOR_CONTROL_AIRE;
                float incremento = Math.min(aceleracion * dt * wishSpeed, velocidadAdicional);
                if (!enSuelo) {
                    float velocidadAereaEnDireccion = Math.max(0f, velocidadEnDireccion);
                    float margenAereo = Math.max(0f, limiteWish - velocidadAereaEnDireccion);
                    incremento = Math.min(incremento, margenAereo);
                }
                currentVelocity.x += incremento * wishDirX;
                currentVelocity.z += incremento * wishDirZ;
            }
        }

        return currentVelocity;
    }

    private static void aplicarFriccionSuelo(Vector3f velocidad, float dt) {
        float speed = (float) Math.sqrt(velocidad.x * velocidad.x + velocidad.z * velocidad.z);
        if (speed < EPSILON) {
            velocidad.x = 0f;
            velocidad.z = 0f;
            return;
        }

        float control = Math.max(speed, VELOCIDAD_PARADA);
        float perdida = control * FRICCION_SUELO * dt;
        float nuevaVelocidad = Math.max(0f, speed - perdida);
        float escala = nuevaVelocidad / speed;
        velocidad.x *= escala;
        velocidad.z *= escala;
    }
}
