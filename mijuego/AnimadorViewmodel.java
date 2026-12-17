package com.mijuego;

import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;

public class AnimadorViewmodel {

    private Spatial ultimoNodoArma = null;
    private Vector3f posicionBase = null;
    private Quaternion rotacionBase = null;

    private Spatial correderaActual = null;
    private Vector3f posCorrederaBase = null;
    private Spatial cargadorActual = null;
    private Vector3f posCargadorBase = null;

    private float faseCaminata = 0f;
    private float retrocesoZ = 0f;
    private float retrocesoPitch = 0f;
    private float retrocesoRoll = 0f;
    private float pulsoCorredera = 0f;
    private float progreRecarga = 0f;

    private boolean inspeccionando = false;
    private float tiempoInspeccion = 0f;
    private static final float DURACION_INSPECCION = 1.45f;

    private float tiempoDesenfunde = 0f;
    private static final float DURACION_DESENFUNDE = 0.24f;

    public void registrarDisparo(float intensidad) {
        inspeccionando = false;
        float mult = Math.max(0.2f, intensidad);
        retrocesoZ = Math.min(0.14f, retrocesoZ + 0.052f * mult);
        retrocesoPitch = Math.min(0.26f, retrocesoPitch + 0.088f * mult);
        pulsoCorredera = Math.min(1.0f, pulsoCorredera + 0.85f * mult);
        float lado = FastMath.nextRandomFloat() < 0.5f ? -1f : 1f;
        retrocesoRoll = FastMath.clamp(retrocesoRoll + lado * 0.025f * mult, -0.085f, 0.085f);
    }

    public void iniciarInspeccion() {
        inspeccionando = true;
        tiempoInspeccion = 0f;
    }

    public void cancelarInspeccion() {
        inspeccionando = false;
        tiempoInspeccion = 0f;
    }

    public void notificarCambioArma(Spatial nodoArma) {
        this.ultimoNodoArma = nodoArma;
        this.tiempoDesenfunde = DURACION_DESENFUNDE;
        this.inspeccionando = false;
        this.tiempoInspeccion = 0f;
        this.retrocesoZ = 0f;
        this.retrocesoPitch = 0f;
        this.retrocesoRoll = 0f;
        this.pulsoCorredera = 0f;
        this.progreRecarga = 0f;

        this.correderaActual = null;
        this.posCorrederaBase = null;
        this.cargadorActual = null;
        this.posCargadorBase = null;

        if (nodoArma != null) {
            this.posicionBase = nodoArma.getLocalTranslation().clone();
            this.rotacionBase = nodoArma.getLocalRotation().clone();
            if (nodoArma instanceof Node) {
                Node nodo = (Node) nodoArma;
                Spatial corr = buscarPorNombre(nodo, "CorrederaArma");
                if (corr != null) {
                    this.correderaActual = corr;
                    this.posCorrederaBase = corr.getLocalTranslation().clone();
                }
                Spatial carg = buscarPorNombre(nodo, "CargadorArma");
                if (carg != null) {
                    this.cargadorActual = carg;
                    this.posCargadorBase = carg.getLocalTranslation().clone();
                }
            }
        }
    }

    private Spatial buscarPorNombre(Node raiz, String nombreBuscado) {
        final Spatial[] encontrado = new Spatial[1];
        raiz.depthFirstTraversal(spatial -> {
            if (encontrado[0] == null && nombreBuscado.equals(spatial.getName())) {
                encontrado[0] = spatial;
            }
        });
        return encontrado[0];
    }

    public void actualizar(
            float tpf,
            Spatial nodoArma,
            boolean moviendose,
            boolean enSuelo,
            boolean apuntando,
            boolean recargando,
            boolean esCuchillo) {

        if (nodoArma == null) {
            return;
        }

        if (nodoArma != ultimoNodoArma || posicionBase == null || rotacionBase == null) {
            notificarCambioArma(nodoArma);
        }

        float dt = Math.min(tpf, 0.05f);

        if (tiempoDesenfunde > 0f) {
            tiempoDesenfunde = Math.max(0f, tiempoDesenfunde - dt);
        }

        progreRecarga = FastMath.interpolateLinear(Math.min(1f, dt * 12f), progreRecarga, recargando ? 1f : 0f);

        float suavizadoRetroceso = Math.min(1f, dt * 17f);
        retrocesoZ = FastMath.interpolateLinear(suavizadoRetroceso, retrocesoZ, 0f);
        retrocesoPitch = FastMath.interpolateLinear(Math.min(1f, dt * 15f), retrocesoPitch, 0f);
        retrocesoRoll = FastMath.interpolateLinear(Math.min(1f, dt * 16f), retrocesoRoll, 0f);
        pulsoCorredera = FastMath.interpolateLinear(Math.min(1f, dt * 21f), pulsoCorredera, 0f);

        if (correderaActual != null && posCorrederaBase != null) {
            correderaActual.setLocalTranslation(
                    posCorrederaBase.x,
                    posCorrederaBase.y,
                    posCorrederaBase.z - (0.024f * pulsoCorredera)
            );
        }

        if (cargadorActual != null && posCargadorBase != null) {
            float dropY = -0.052f * progreRecarga;
            float dropZ = -0.018f * progreRecarga;
            cargadorActual.setLocalTranslation(
                    posCargadorBase.x,
                    posCargadorBase.y + dropY,
                    posCargadorBase.z + dropZ
            );
        }

        float bobX = 0f;
        float bobY = 0f;
        float bobRoll = 0f;

        if (moviendose && enSuelo && !apuntando) {
            faseCaminata += dt * 10.2f;
            bobX = FastMath.cos(faseCaminata * 0.5f) * 0.016f;
            bobY = Math.abs(FastMath.sin(faseCaminata)) * -0.014f;
            bobRoll = FastMath.sin(faseCaminata * 0.5f) * 0.022f;
        } else {
            faseCaminata += dt * 1.7f;
            bobY = FastMath.sin(faseCaminata) * 0.002f;
        }

        float factorDesenfunde = (DURACION_DESENFUNDE > 0f) ? (tiempoDesenfunde / DURACION_DESENFUNDE) : 0f;
        float curvaDesenfunde = factorDesenfunde * factorDesenfunde;
        float offsetDrawY = -0.105f * curvaDesenfunde;
        float rotDrawPitch = -0.32f * curvaDesenfunde;

        float offsetRecargaY = -0.13f * progreRecarga;
        float rotRecargaPitch = -0.42f * progreRecarga;
        float rotRecargaRoll = 0.34f * progreRecarga;

        float inspX = 0f;
        float inspY = 0f;
        float inspYaw = 0f;
        float inspPitch = 0f;
        float inspRoll = 0f;

        if (inspeccionando && !recargando && !apuntando) {
            tiempoInspeccion += dt;
            if (tiempoInspeccion >= DURACION_INSPECCION) {
                inspeccionando = false;
                tiempoInspeccion = 0f;
            } else {
                float p = tiempoInspeccion / DURACION_INSPECCION;
                float curva = FastMath.sin(p * FastMath.PI);
                if (esCuchillo) {
                    inspX = -0.06f * curva;
                    inspY = 0.05f * curva;
                    inspRoll = p * FastMath.TWO_PI;
                    inspPitch = 0.25f * curva;
                } else {
                    inspX = -0.08f * curva;
                    inspY = 0.04f * curva;
                    inspYaw = 0.55f * curva;
                    inspRoll = -0.65f * curva;
                }
            }
        }

        nodoArma.setLocalTranslation(
                posicionBase.x + bobX + inspX,
                posicionBase.y + bobY + offsetRecargaY + offsetDrawY + inspY,
                posicionBase.z + retrocesoZ
        );

        Quaternion rotExtra = new Quaternion().fromAngles(
                retrocesoPitch + rotRecargaPitch + rotDrawPitch + inspPitch,
                inspYaw,
                retrocesoRoll + bobRoll + rotRecargaRoll + inspRoll
        );
        nodoArma.setLocalRotation(rotacionBase.mult(rotExtra));
    }
}
