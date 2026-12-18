package com.mijuego;

import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import java.util.HashMap;
import java.util.Map;

public class AnimadorPersonajes3D {

    private static class EstadoEntidad {
        final Vector3f posAnterior = new Vector3f();
        boolean inicializado = false;
        float fasePaso = 0f;
        float intensidadMovimiento = 0f;
        float strafeSuave = 0f;
        float pulsoRetroceso = 0f;
        float pulsoDano = 0f;
        float progresoMuerte = 0f;
        boolean estabaVivo = true;
        Node nodoRemoto;
        final Vector3f posicionObjetivo = new Vector3f();
        final Vector3f posicionSuave = new Vector3f();
        float rotacionObjetivo = 0f;
        float rotacionSuave = 0f;
        boolean remotoInicializado = false;
        boolean estaVivoRemoto = true;
        boolean disparandoRemoto = false;
        boolean agachadoRemoto = false;
        final Map<String, Vector3f> posBaseHijos = new HashMap<String, Vector3f>();
        final Map<String, Quaternion> rotBaseHijos = new HashMap<String, Quaternion>();
    }

    private final Map<String, EstadoEntidad> estados = new HashMap<String, EstadoEntidad>();

    /**
     * Guarda el último estado recibido por red. La representación visual se
     * interpola después desde el hilo de renderizado, no desde cada paquete.
     */
    public void recibirEstadoRemoto(String clave, Node nodo, Vector3f posicion,
            float rotacionY, boolean estaVivo, boolean disparando, boolean agachado) {
        if (nodo == null || posicion == null) return;

        EstadoEntidad st = estados.get(clave);
        if (st == null) {
            st = new EstadoEntidad();
            estados.put(clave, st);
        }

        st.nodoRemoto = nodo;
        st.posicionObjetivo.set(posicion);
        st.rotacionObjetivo = rotacionY;
        st.estaVivoRemoto = estaVivo;
        st.disparandoRemoto = disparando;
        st.agachadoRemoto = agachado;

        if (!st.remotoInicializado) {
            st.posicionSuave.set(posicion);
            st.rotacionSuave = rotacionY;
            st.remotoInicializado = true;
        }
    }

    /**
     * Avanza la interpolación a cada fotograma. El suavizado exponencial hace
     * que el resultado sea estable tanto a 30 como a 60/144 FPS.
     */
    public void actualizarRemotos(float tpf) {
        float dt = FastMath.clamp(tpf, 0f, 0.1f);
        if (dt <= 0f) return;

        float alpha = 1f - (float) Math.exp(-dt * 16f);
        for (Map.Entry<String, EstadoEntidad> entry : estados.entrySet()) {
            EstadoEntidad st = entry.getValue();
            if (st.nodoRemoto == null || !st.remotoInicializado) continue;

            st.posicionSuave.interpolateLocal(st.posicionObjetivo, alpha);
            float diferenciaYaw = FastMath.atan2(
                    FastMath.sin(st.rotacionObjetivo - st.rotacionSuave),
                    FastMath.cos(st.rotacionObjetivo - st.rotacionSuave));
            st.rotacionSuave += diferenciaYaw * alpha;

            actualizarEntidad(dt, entry.getKey(), st.nodoRemoto,
                    st.posicionSuave, st.rotacionSuave,
                    st.estaVivoRemoto, st.disparandoRemoto, st.agachadoRemoto);
        }
    }

    public void limpiarTodo() {
        estados.clear();
    }

    public void eliminarEntidad(String clave) {
        estados.remove(clave);
    }

    public void registrarDisparoEntidad(String clave) {
        EstadoEntidad st = estados.get(clave);
        if (st != null) {
            st.pulsoRetroceso = 1.0f;
        }
    }

    public void registrarImpactoEntidad(String clave) {
        EstadoEntidad st = estados.get(clave);
        if (st != null) {
            st.pulsoDano = 1.0f;
        }
    }

    private void capturarBasesSiHaceFalta(Node nodo, EstadoEntidad st) {
        if (!st.posBaseHijos.isEmpty()) return;
        for (Spatial hijo : nodo.getChildren()) {
            String nombre = hijo.getName() != null ? hijo.getName() : hijo.toString();
            st.posBaseHijos.put(nombre, hijo.getLocalTranslation().clone());
            st.rotBaseHijos.put(nombre, hijo.getLocalRotation().clone());
        }
    }

    public void actualizarEntidad(
            float tpf,
            String clave,
            Node nodoPersonaje,
            Vector3f posicionActual,
            float rotacionY,
            boolean estaVivo,
            boolean disparando,
            boolean agachado) {

        if (nodoPersonaje == null || posicionActual == null) return;

        float dt = Math.min(0.05f, Math.max(0f, tpf));
        EstadoEntidad st = estados.get(clave);
        if (st == null) {
            st = new EstadoEntidad();
            st.posAnterior.set(posicionActual);
            st.estabaVivo = estaVivo;
            estados.put(clave, st);
        }

        capturarBasesSiHaceFalta(nodoPersonaje, st);

        if (!st.inicializado) {
            st.posAnterior.set(posicionActual);
            st.inicializado = true;
        }

        float dx = posicionActual.x - st.posAnterior.x;
        float dz = posicionActual.z - st.posAnterior.z;
        float velX = (dt > 0.0001f) ? (dx / dt) : 0f;
        float velZ = (dt > 0.0001f) ? (dz / dt) : 0f;
        float velHorizontal = FastMath.sqrt(velX * velX + velZ * velZ);
        st.posAnterior.set(posicionActual);

        float objetivoMov = estaVivo ? FastMath.clamp(velHorizontal / 6.5f, 0f, 1.4f) : 0f;
        st.intensidadMovimiento = FastMath.interpolateLinear(Math.min(1f, dt * 13f), st.intensidadMovimiento, objetivoMov);

        // Componente lateral relativa a la orientacion Y del personaje
        float sinY = FastMath.sin(rotacionY);
        float cosY = FastMath.cos(rotacionY);
        float rightX = cosY;
        float rightZ = -sinY;
        float velLateral = estaVivo ? FastMath.clamp((velX * rightX + velZ * rightZ) / 6.5f, -1.2f, 1.2f) : 0f;
        st.strafeSuave = FastMath.interpolateLinear(Math.min(1f, dt * 12f), st.strafeSuave, velLateral);

        if (disparando) {
            st.pulsoRetroceso = 1.0f;
        } else {
            st.pulsoRetroceso = Math.max(0f, st.pulsoRetroceso - dt * 9.0f);
        }
        st.pulsoDano = Math.max(0f, st.pulsoDano - dt * 6.0f);

        if (!estaVivo) {
            st.progresoMuerte = Math.min(1f, st.progresoMuerte + dt * 3.6f);
        } else {
            st.progresoMuerte = Math.max(0f, st.progresoMuerte - dt * 8.0f);
        }
        st.estabaVivo = estaVivo;

        st.fasePaso += dt * (6.5f + st.intensidadMovimiento * 8.5f);

        float balanceoPiernas = FastMath.sin(st.fasePaso) * 0.68f * st.intensidadMovimiento;
        float elevacionPaso = Math.max(0f, FastMath.cos(st.fasePaso)) * 0.14f * st.intensidadMovimiento;
        float inclinacionStrafeZ = -st.strafeSuave * 0.09f;
        float balanceoTorsoZ = FastMath.sin(st.fasePaso) * 0.055f * st.intensidadMovimiento + inclinacionStrafeZ;
        float reboteTorsoY = -Math.abs(FastMath.sin(st.fasePaso)) * 0.048f * st.intensidadMovimiento;
        float agacheY = agachado ? -0.35f : 0f;

        float caidaPitch = st.progresoMuerte * (FastMath.HALF_PI * 0.88f);
        float caidaY = -st.progresoMuerte * 0.45f;

        Quaternion rotBasePersonaje = new Quaternion().fromAngleAxis(rotacionY, Vector3f.UNIT_Y);
        Quaternion rotEstado = new Quaternion().fromAngles(
            caidaPitch + st.pulsoDano * 0.14f,
            0f,
            balanceoTorsoZ
        );

        nodoPersonaje.setLocalTranslation(
            posicionActual.x,
            posicionActual.y + reboteTorsoY + agacheY + caidaY,
            posicionActual.z
        );
        nodoPersonaje.setLocalRotation(rotBasePersonaje.mult(rotEstado));

        for (Spatial hijo : nodoPersonaje.getChildren()) {
            String nombre = hijo.getName() != null ? hijo.getName().toLowerCase() : "";
            Vector3f posBase = st.posBaseHijos.get(hijo.getName() != null ? hijo.getName() : hijo.toString());
            Quaternion rotBase = st.rotBaseHijos.get(hijo.getName() != null ? hijo.getName() : hijo.toString());
            if (posBase == null || rotBase == null) continue;

            if (nombre.contains("piernaizq") || nombre.contains("leg_l")) {
                float flexAgache = agachado ? -0.45f : 0f;
                hijo.setLocalRotation(rotBase.mult(new Quaternion().fromAngles(balanceoPiernas + flexAgache, 0f, -st.strafeSuave * 0.14f)));
                hijo.setLocalTranslation(posBase.x, posBase.y + elevacionPaso, posBase.z);
            } else if (nombre.contains("piernader") || nombre.contains("leg_r")) {
                float flexAgache = agachado ? 0.35f : 0f;
                hijo.setLocalRotation(rotBase.mult(new Quaternion().fromAngles(-balanceoPiernas + flexAgache, 0f, -st.strafeSuave * 0.14f)));
                hijo.setLocalTranslation(posBase.x, posBase.y + Math.max(0f, -FastMath.cos(st.fasePaso)) * 0.14f * st.intensidadMovimiento, posBase.z);
            } else if (nombre.contains("brazoder") || nombre.contains("arm_r")) {
                hijo.setLocalRotation(rotBase.mult(new Quaternion().fromAngles(-balanceoPiernas * 0.45f - st.pulsoRetroceso * 0.28f, 0f, 0f)));
                hijo.setLocalTranslation(posBase.x, posBase.y, posBase.z - st.pulsoRetroceso * 0.05f);
            } else if (nombre.contains("brazoizq") || nombre.contains("arm_l")) {
                hijo.setLocalRotation(rotBase.mult(new Quaternion().fromAngles(balanceoPiernas * 0.45f - st.pulsoRetroceso * 0.14f, 0f, 0f)));
            } else if (nombre.contains("cabeza") || nombre.contains("head")) {
                hijo.setLocalRotation(rotBase.mult(new Quaternion().fromAngles(-st.pulsoRetroceso * 0.12f, FastMath.sin(st.fasePaso * 0.5f) * 0.08f * st.intensidadMovimiento, st.pulsoDano * 0.22f)));
            } else if (nombre.contains("arma")) {
                hijo.setLocalTranslation(posBase.x, posBase.y + st.pulsoRetroceso * 0.03f, posBase.z - st.pulsoRetroceso * 0.10f);
                hijo.setLocalRotation(rotBase.mult(new Quaternion().fromAngles(-st.pulsoRetroceso * 0.24f, 0f, 0f)));
            }
        }
    }
}
