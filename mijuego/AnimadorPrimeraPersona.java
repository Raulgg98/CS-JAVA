package com.mijuego;

import com.jme3.asset.AssetManager;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;

public class AnimadorPrimeraPersona {

    public static final int TIPO_PISTOLA = 0;
    public static final int TIPO_SUBFUSIL_ESCOPETA = 1;
    public static final int TIPO_RIFLE = 2;
    public static final int TIPO_SNIPER = 3;
    public static final int TIPO_CUCHILLO = 4;

    private static final int ESTILO_CUCHILLO_MALABARES = 0;
    private static final int ESTILO_PISTOLA_GIRO = 1;
    private static final int ESTILO_RIFLE_RECEPTOR = 2;
    private static final int ESTILO_SNIPER_CERROJO = 3;
    private static final int ESTILO_ESCOPETA_LADEO = 4;
    private static final int ESTILO_SUBFUSIL_AGIL = 5;

    private static final float DURACION_EQUIPAR = 0.32f;
    private static final float DURACION_INSPECCION_ARMA = 2.85f;
    private static final float DURACION_INSPECCION_CUCHILLO = 2.45f;

    private int tipoArmaActual = TIPO_RIFLE;
    private int estiloInspeccionActual = ESTILO_RIFLE_RECEPTOR;
    private float factorPeso = 1.0f;

    private float tiempoEquipar = 0f;
    private float duracionEquiparActual = DURACION_EQUIPAR;

    private float retrocesoZ = 0f;
    private float retrocesoY = 0f;
    private float retrocesoPitch = 0f;
    private float retrocesoYaw = 0f;
    private float retrocesoRoll = 0f;
    private float cicloCerrojoDisparo = 0f;

    private float resorteRoll = 0f;
    private float velResorteRoll = 0f;
    private float resortePitch = 0f;
    private float velResortePitch = 0f;
    private float resorteY = 0f;
    private float velResorteY = 0f;

    private float tiempoCuchillo = 0f;
    private float duracionCuchillo = 0.38f;
    private boolean golpeFuerteCuchillo = false;
    private int comboCuchillo = 0;

    private boolean inspeccionando = false;
    private float tiempoInspeccion = 0f;
    private float duracionInspeccionActual = DURACION_INSPECCION_ARMA;
    private int varianteInspeccion = 0;

    private float golpeAterrizaje = 0f;
    private float factorApuntado = 0f;
    private float faseCaminata = 0f;
    private float intensidadBalanceo = 0f;
    private float faseRespiracion = 0f;
    private float pulsoDisparo = 0f;

    private final Quaternion rotAnteriorCam = new Quaternion();
    private final Vector3f posAnteriorCam = new Vector3f();
    private boolean estadoCamInicializado = false;

    private float swayX = 0f;
    private float swayY = 0f;
    private float swayYaw = 0f;
    private float swayRoll = 0f;
    private float inclineStrafeRoll = 0f;
    private float inclineStrafeX = 0f;

    public AnimadorPrimeraPersona(AssetManager assetManager, Node rootNode) {
    }

    private boolean esNombreCuchillo(String nombre) {
        if (nombre == null) return false;
        String n = nombre.toLowerCase();
        return n.contains("cuchillo") || n.contains("knife") || n.contains("karambit") || n.contains("navaja");
    }

    public void configurarArmaActual(int indiceArma, boolean esCuchillo) {
        Arsenal.Arma arma = Arsenal.obtenerArma(indiceArma);
        String nombre = (arma != null && arma.nombre != null) ? arma.nombre.toLowerCase() : "";

        boolean confirmadoCuchillo = esCuchillo || esNombreCuchillo(nombre);
        if (confirmadoCuchillo) {
            tipoArmaActual = TIPO_CUCHILLO;
            estiloInspeccionActual = ESTILO_CUCHILLO_MALABARES;
            factorPeso = 0.65f;
            return;
        }

        if (arma == null) {
            tipoArmaActual = TIPO_RIFLE;
            estiloInspeccionActual = ESTILO_RIFLE_RECEPTOR;
            factorPeso = 1.0f;
            return;
        }

        int cat = Math.max(TIPO_PISTOLA, Math.min(TIPO_SNIPER, arma.categoria));

        if (Arsenal.esFrancotirador(indiceArma) || nombre.contains("awp") || nombre.contains("sniper") || nombre.contains("scout") || nombre.contains("ssg")) {
            tipoArmaActual = TIPO_SNIPER;
            estiloInspeccionActual = ESTILO_SNIPER_CERROJO;
            factorPeso = 1.32f;
        } else if (Arsenal.esEscopeta(indiceArma) || nombre.contains("escopeta") || nombre.contains("shotgun") || nombre.contains("nova") || nombre.contains("xm1014")) {
            tipoArmaActual = TIPO_SUBFUSIL_ESCOPETA;
            estiloInspeccionActual = ESTILO_ESCOPETA_LADEO;
            factorPeso = 1.18f;
        } else if (cat == TIPO_PISTOLA || nombre.contains("pistola") || nombre.contains("deagle") || nombre.contains("usp") || nombre.contains("glock") || nombre.contains("p250") || nombre.contains("tec-9") || nombre.contains("five-seven") || nombre.contains("berettas")) {
            tipoArmaActual = TIPO_PISTOLA;
            estiloInspeccionActual = ESTILO_PISTOLA_GIRO;
            factorPeso = 0.75f;
        } else if (cat == TIPO_SUBFUSIL_ESCOPETA || nombre.contains("subfusil") || nombre.contains("mp") || nombre.contains("mac") || nombre.contains("p90")) {
            tipoArmaActual = TIPO_SUBFUSIL_ESCOPETA;
            estiloInspeccionActual = ESTILO_SUBFUSIL_AGIL;
            factorPeso = 0.88f;
        } else {
            tipoArmaActual = TIPO_RIFLE;
            estiloInspeccionActual = ESTILO_RIFLE_RECEPTOR;
            factorPeso = 1.02f;
        }

        if (nombre.contains("ak") || nombre.contains("sg 553")) {
            factorPeso = Math.max(factorPeso, 1.10f);
        } else if (nombre.contains("m4") || nombre.contains("famas")) {
            factorPeso = Math.min(factorPeso, 0.98f);
        }
    }

    private float clamp01(float v) {
        return FastMath.clamp(v, 0f, 1f);
    }

    private float smooth(float x) {
        float c = clamp01(x);
        return c * c * (3f - 2f * c);
    }

    private float tramo(float p, float inicio, float fin) {
        if (fin <= inicio) return 0f;
        return clamp01((p - inicio) / (fin - inicio));
    }

    private float campana(float p, float inicio, float fin) {
        if (p < inicio || p > fin) return 0f;
        return FastMath.sin(tramo(p, inicio, fin) * FastMath.PI);
    }

    private void impulsarResorte(float dRoll, float dPitch, float dY) {
        velResorteRoll += dRoll;
        velResortePitch += dPitch;
        velResorteY += dY;
    }

    public void resetearEstados() {
        tiempoEquipar = 0f;
        retrocesoZ = 0f;
        retrocesoY = 0f;
        retrocesoPitch = 0f;
        retrocesoYaw = 0f;
        retrocesoRoll = 0f;
        cicloCerrojoDisparo = 0f;
        resorteRoll = 0f;
        velResorteRoll = 0f;
        resortePitch = 0f;
        velResortePitch = 0f;
        resorteY = 0f;
        velResorteY = 0f;
        tiempoCuchillo = 0f;
        golpeFuerteCuchillo = false;
        comboCuchillo = 0;
        inspeccionando = false;
        tiempoInspeccion = 0f;
        golpeAterrizaje = 0f;
        factorApuntado = 0f;
        intensidadBalanceo = 0f;
        pulsoDisparo = 0f;
        swayX = 0f;
        swayY = 0f;
        swayYaw = 0f;
        swayRoll = 0f;
        inclineStrafeRoll = 0f;
        inclineStrafeX = 0f;
        estadoCamInicializado = false;
    }

    public void iniciarEquipar() {
        iniciarEquipar(tipoArmaActual == TIPO_CUCHILLO);
    }

    public void iniciarEquipar(boolean esCuchillo) {
        if (esCuchillo && tipoArmaActual == TIPO_CUCHILLO) {
            estiloInspeccionActual = ESTILO_CUCHILLO_MALABARES;
            factorPeso = 0.65f;
        }
        boolean cuchilloActivo = (tipoArmaActual == TIPO_CUCHILLO);
        duracionEquiparActual = cuchilloActivo ? 0.28f : (0.29f + factorPeso * 0.06f);
        tiempoEquipar = duracionEquiparActual;
        inspeccionando = false;
        tiempoInspeccion = 0f;

        // Cada arma comienza su animación de desenfunde sin heredar el golpe
        // visual de la anterior. El impulso de equipar se aplica después.
        retrocesoZ = 0f;
        retrocesoY = 0f;
        retrocesoPitch = 0f;
        retrocesoYaw = 0f;
        retrocesoRoll = 0f;
        pulsoDisparo = 0f;
        cicloCerrojoDisparo = 0f;

        impulsarResorte((cuchilloActivo ? 2.6f : -1.4f), -1.2f, 0.16f);
    }

    public void iniciarInspeccion() {
        iniciarInspeccion(tipoArmaActual == TIPO_CUCHILLO);
    }

    public void iniciarInspeccion(boolean esCuchillo) {
        if (esCuchillo && tipoArmaActual == TIPO_CUCHILLO) {
            estiloInspeccionActual = ESTILO_CUCHILLO_MALABARES;
            factorPeso = 0.65f;
        }
        inspeccionando = true;
        tiempoInspeccion = 0f;
        duracionInspeccionActual = (tipoArmaActual == TIPO_CUCHILLO)
                ? DURACION_INSPECCION_CUCHILLO
                : DURACION_INSPECCION_ARMA;
        varianteInspeccion = (varianteInspeccion + 1) % 2;
        impulsarResorte(1.6f, 0.9f, 0.10f);
    }

    public void cancelarInspeccion() {
        inspeccionando = false;
        tiempoInspeccion = 0f;
    }

    public void registrarAterrizaje(float intensidad) {
        float escala = Math.max(0.2f, intensidad) * (0.75f + factorPeso * 0.28f);
        golpeAterrizaje = Math.min(1.10f, Math.max(golpeAterrizaje, escala));
        impulsarResorte((FastMath.nextRandomFloat() - 0.5f) * 1.8f * escala, 1.6f * escala, -0.28f * escala);
    }

    public void registrarDisparo(float fuerzaRetroceso) {
        inspeccionando = false;
        tiempoInspeccion = 0f;
        float fuerza = Math.max(0f, fuerzaRetroceso);
        pulsoDisparo = 1.0f;
        if (tipoArmaActual == TIPO_SNIPER || (tipoArmaActual == TIPO_SUBFUSIL_ESCOPETA && factorPeso > 1.12f)) {
            cicloCerrojoDisparo = 1.0f;
        }
        float dRoll = (FastMath.nextRandomFloat() - 0.5f) * 0.15f;
        retrocesoZ = Math.min(0.15f, retrocesoZ + (0.044f + fuerza * 0.050f) * (0.85f + factorPeso * 0.20f));
        retrocesoY = Math.min(0.042f, retrocesoY + (0.010f + fuerza * 0.013f) * factorPeso);
        retrocesoPitch = Math.min(0.29f, retrocesoPitch + (0.066f + fuerza * 0.105f) * (0.85f + factorPeso * 0.20f));
        retrocesoYaw = FastMath.clamp(retrocesoYaw + (FastMath.nextRandomFloat() - 0.5f) * 0.065f, -0.088f, 0.088f);
        retrocesoRoll = FastMath.clamp(retrocesoRoll + dRoll, -0.18f, 0.18f);
        impulsarResorte(dRoll * 14f, (0.65f + fuerza * 1.1f) * factorPeso, 0.09f * factorPeso);
    }

    public void registrarAtaqueCuchillo(boolean golpeFuerte) {
        inspeccionando = false;
        tiempoInspeccion = 0f;
        golpeFuerteCuchillo = golpeFuerte;
        comboCuchillo = (comboCuchillo + 1) % 3;
        duracionCuchillo = golpeFuerte ? 0.64f : 0.34f;
        tiempoCuchillo = duracionCuchillo;
        impulsarResorte(golpeFuerte ? 2.9f : 2.1f, golpeFuerte ? 1.8f : 0.8f, golpeFuerte ? 0.15f : 0.06f);
    }

    private void actualizarResorte(float dt) {
        float rigidez = FastMath.clamp(220f / Math.max(0.65f, factorPeso), 125f, 265f);
        float amortiguacion = 19.5f;

        float accRoll = -rigidez * resorteRoll - amortiguacion * velResorteRoll;
        velResorteRoll += accRoll * dt;
        resorteRoll = FastMath.clamp(resorteRoll + velResorteRoll * dt, -0.38f, 0.38f);

        float accPitch = -rigidez * resortePitch - amortiguacion * velResortePitch;
        velResortePitch += accPitch * dt;
        resortePitch = FastMath.clamp(resortePitch + velResortePitch * dt, -0.30f, 0.30f);

        float accY = -rigidez * resorteY - amortiguacion * velResorteY;
        velResorteY += accY * dt;
        resorteY = FastMath.clamp(resorteY + velResorteY * dt, -0.055f, 0.055f);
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
            estadoCamInicializado = false;
            return;
        }
        nodoArma.setCullHint(Spatial.CullHint.Inherit);

        Spatial modeloDetalle = nodoArma.getChild("ModeloDetalle");
        Spatial dispositivoC4 = nodoArma.getChild("DispositivoC4Mano");
        if (modeloDetalle != null) {
            modeloDetalle.setCullHint(interactuandoBomba ? Spatial.CullHint.Always : Spatial.CullHint.Inherit);
        }
        if (dispositivoC4 != null) {
            dispositivoC4.setCullHint(interactuandoBomba ? Spatial.CullHint.Inherit : Spatial.CullHint.Always);
        }

        float dt = Math.min(0.05f, Math.max(0f, tpf));
        if (tiempoEquipar > 0f) tiempoEquipar = Math.max(0f, tiempoEquipar - dt);
        if (tiempoCuchillo > 0f) tiempoCuchillo = Math.max(0f, tiempoCuchillo - dt);
        if (golpeAterrizaje > 0f) golpeAterrizaje = Math.max(0f, golpeAterrizaje - dt * 4.8f);
        if (pulsoDisparo > 0f) pulsoDisparo = Math.max(0f, pulsoDisparo - dt * 11.5f);
        if (cicloCerrojoDisparo > 0f) cicloCerrojoDisparo = Math.max(0f, cicloCerrojoDisparo - dt * 2.6f);

        actualizarResorte(dt);

        float velRecuperacion = FastMath.clamp(1.35f / Math.max(0.65f, factorPeso), 0.90f, 1.55f);
        retrocesoZ = FastMath.interpolateLinear(Math.min(1f, dt * 20f * velRecuperacion), retrocesoZ, 0f);
        retrocesoY = FastMath.interpolateLinear(Math.min(1f, dt * 18f * velRecuperacion), retrocesoY, 0f);
        retrocesoPitch = FastMath.interpolateLinear(Math.min(1f, dt * 17f * velRecuperacion), retrocesoPitch, 0f);
        retrocesoYaw = FastMath.interpolateLinear(Math.min(1f, dt * 16f * velRecuperacion), retrocesoYaw, 0f);
        retrocesoRoll = FastMath.interpolateLinear(Math.min(1f, dt * 16f * velRecuperacion), retrocesoRoll, 0f);

        boolean puedeApuntar = apuntando && !recargando && !interactuandoBomba && tiempoCuchillo <= 0f;
        factorApuntado = FastMath.interpolateLinear(Math.min(1f, dt * 19f), factorApuntado, puedeApuntar ? 1f : 0f);

        float objBalanceo = moviendose ? (corriendo ? 1.55f : (agachado ? 0.42f : 0.95f)) : 0f;
        intensidadBalanceo = FastMath.interpolateLinear(Math.min(1f, dt * 13f), intensidadBalanceo, objBalanceo);
        float velFase = corriendo ? 14.8f : (agachado ? 7.2f : 10.0f);
        faseCaminata += dt * velFase * Math.max(0.20f, intensidadBalanceo);

        float ampBob = FastMath.interpolateLinear(factorApuntado, 1.0f, 0.10f);
        float bobX = FastMath.cos(faseCaminata * 0.5f) * 0.013f * intensidadBalanceo * ampBob;
        float bobY = -Math.abs(FastMath.sin(faseCaminata)) * 0.012f * intensidadBalanceo * ampBob;
        float bobRoll = FastMath.sin(faseCaminata * 0.5f) * 0.024f * intensidadBalanceo * ampBob;

        faseRespiracion += dt * (puedeApuntar ? 1.2f : 2.0f);
        float respAmp = moviendose ? 0.12f : FastMath.interpolateLinear(factorApuntado, 1.0f, 0.22f);
        float respY = FastMath.sin(faseRespiracion) * 0.0035f * respAmp;
        float respZ = FastMath.cos(faseRespiracion * 0.5f) * 0.0018f * respAmp;
        float respPitch = FastMath.cos(faseRespiracion) * 0.0045f * respAmp;

        float landY = -golpeAterrizaje * 0.035f;
        float landPitch = golpeAterrizaje * 0.16f;
        float landRoll = golpeAterrizaje * 0.065f;

        Quaternion rotCam = cam.getRotation();
        Vector3f posCam = cam.getLocation();
        if (!estadoCamInicializado) {
            rotAnteriorCam.set(rotCam);
            posAnteriorCam.set(posCam);
            estadoCamInicializado = true;
        }

        Vector3f frenteAnt = rotAnteriorCam.mult(Vector3f.UNIT_Z);
        Vector3f frenteAct = rotCam.mult(Vector3f.UNIT_Z);
        Vector3f deltaDir = frenteAct.subtract(frenteAnt);
        float deltaYaw = deltaDir.dot(rotCam.mult(Vector3f.UNIT_X));
        float deltaPitch = deltaDir.dot(rotCam.mult(Vector3f.UNIT_Y));

        Vector3f deltaPos = posCam.subtract(posAnteriorCam);
        float velStrafe = (dt > 0.0001f) ? (deltaPos.dot(rotCam.getRotationColumn(0)) / dt) : 0f;
        float targetStrafeRoll = FastMath.clamp(-velStrafe * 0.010f * (1f - factorApuntado * 0.75f), -0.05f, 0.05f);
        float targetStrafeX = FastMath.clamp(-velStrafe * 0.0028f * (1f - factorApuntado * 0.80f), -0.014f, 0.014f);

        inclineStrafeRoll = FastMath.interpolateLinear(Math.min(1f, dt * 14f), inclineStrafeRoll, targetStrafeRoll);
        inclineStrafeX = FastMath.interpolateLinear(Math.min(1f, dt * 14f), inclineStrafeX, targetStrafeX);

        float pesoSway = 0.72f + factorPeso * 0.28f;
        swayX = FastMath.interpolateLinear(Math.min(1f, dt * 16f), swayX, FastMath.clamp(-deltaYaw * 0.45f * pesoSway, -0.042f, 0.042f));
        swayY = FastMath.interpolateLinear(Math.min(1f, dt * 16f), swayY, FastMath.clamp(-deltaPitch * 0.45f * pesoSway, -0.042f, 0.042f));
        swayYaw = FastMath.interpolateLinear(Math.min(1f, dt * 14f), swayYaw, FastMath.clamp(deltaYaw * 0.54f * pesoSway, -0.14f, 0.14f));
        swayRoll = FastMath.interpolateLinear(Math.min(1f, dt * 14f), swayRoll, FastMath.clamp(-deltaYaw * 0.72f * pesoSway, -0.13f, 0.13f));

        rotAnteriorCam.set(rotCam);
        posAnteriorCam.set(posCam);

        float baseX = FastMath.interpolateLinear(factorApuntado, -0.225f, 0f);
        float baseY = FastMath.interpolateLinear(factorApuntado, -0.132f, -0.058f);
        float baseZ = FastMath.interpolateLinear(factorApuntado, 0.435f, 0.27f);

        float offsetX = baseX;
        float offsetY = baseY;
        float offsetZ = baseZ;

        float pitchExtra = respPitch + landPitch + resortePitch;
        float yawExtra = retrocesoYaw + swayYaw;
        float rollExtra = bobRoll + landRoll + swayRoll + retrocesoRoll + resorteRoll + inclineStrafeRoll;

        Spatial nodoCargador = nodoArma.getChild("CargadorArma");
        Spatial nodoCorredera = nodoArma.getChild("CorrederaArma");
        Spatial nodoCerrojo = nodoArma.getChild("CerrojoArma");
        Spatial hojaCuchillo = nodoArma.getChild("CuchilloHoja");
        Spatial gatilloArma = nodoArma.getChild("GatilloArma");
        Spatial manoApoyo = nodoArma.getChild("ManoApoyoArma");
        Spatial palancaCerrojo = nodoArma.getChild("PalancaCerrojo");

        float cerrojoDisparoOffset = 0f;
        if (cicloCerrojoDisparo > 0f) {
            float c = 1f - cicloCerrojoDisparo;
            float tirar = campana(c, 0.08f, 0.58f);
            cerrojoDisparoOffset = tirar * 0.075f;
            rollExtra += tirar * 0.15f;
            pitchExtra -= tirar * 0.07f;
        }

        if (nodoCargador != null) {
            nodoCargador.setLocalTranslation(0f, 0f, 0f);
            nodoCargador.setLocalRotation(Quaternion.IDENTITY);
        }
        if (nodoCorredera != null) {
            nodoCorredera.setLocalTranslation(0f, 0f, -(retrocesoZ * 0.65f + cerrojoDisparoOffset));
        }
        if (nodoCerrojo != null) {
            nodoCerrojo.setLocalTranslation(0f, 0f, -(retrocesoZ * 0.75f + cerrojoDisparoOffset));
        }
        if (hojaCuchillo != null) {
            hojaCuchillo.setLocalRotation(Quaternion.IDENTITY);
        }
        if (gatilloArma != null) {
            gatilloArma.setLocalRotation(new Quaternion().fromAngles(-pulsoDisparo * 0.45f, 0f, 0f));
        }
        if (manoApoyo != null) {
            manoApoyo.setLocalTranslation(0f, 0f, 0f);
            manoApoyo.setLocalRotation(Quaternion.IDENTITY);
        }
        if (palancaCerrojo != null) {
            palancaCerrojo.setLocalTranslation(0f, 0f, -(retrocesoZ * 0.55f + cerrojoDisparoOffset));
            palancaCerrojo.setLocalRotation(Quaternion.IDENTITY);
        }

        if (tiempoEquipar > 0f) {
            float p = 1f - (tiempoEquipar / duracionEquiparActual);
            float subir = 1f - smooth(p);
            float giro = campana(p, 0.08f, 0.88f);
            offsetY -= subir * 0.115f;
            offsetZ += subir * 0.045f;
            pitchExtra += subir * 0.45f;
            if (tipoArmaActual == TIPO_PISTOLA || tipoArmaActual == TIPO_CUCHILLO) {
                yawExtra += giro * 0.75f;
                rollExtra -= subir * 0.32f + giro * 1.10f;
            } else {
                yawExtra -= giro * 0.28f;
                rollExtra -= subir * 0.30f + giro * 0.22f;
            }
        }

        if (corriendo && factorApuntado < 0.15f && !recargando && tiempoCuchillo <= 0f) {
            float paso = FastMath.sin(faseCaminata);
            offsetX += 0.082f + paso * 0.013f;
            offsetY -= 0.024f + Math.abs(paso) * 0.009f;
            offsetZ -= 0.028f;
            yawExtra += 0.56f + paso * 0.075f;
            pitchExtra += 0.19f;
            rollExtra += 0.34f + paso * 0.055f;
        }

        if (recargando) {
            inspeccionando = false;
            tiempoInspeccion = 0f;
            float p = clamp01(ratioRecarga);

            float fSacar = smooth(tramo(p, 0.05f, 0.38f));
            float fMeter = smooth(tramo(p, 0.38f, 0.72f));
            float fCerrojo = campana(p, 0.72f, 0.96f);

            float inclinacionActiva = clamp01(fSacar * (1f - fMeter * 0.5f) + fCerrojo * 0.35f);
            offsetX = FastMath.interpolateLinear(inclinacionActiva, baseX, -0.14f);
            offsetY = FastMath.interpolateLinear(inclinacionActiva, baseY, -0.105f) + inclinacionActiva * 0.03f;
            offsetZ = 0.43f + inclinacionActiva * 0.025f;

            rollExtra += inclinacionActiva * 0.74f - fCerrojo * 0.22f;
            pitchExtra -= inclinacionActiva * 0.24f - fCerrojo * 0.08f;
            yawExtra += inclinacionActiva * 0.28f;

            if (nodoCargador != null) {
                float magDespl = fSacar * (1f - fMeter);
                float golpecitoEncaje = campana(p, 0.68f, 0.77f) * -0.065f;
                nodoCargador.setLocalTranslation(0f, -(magDespl * 0.19f + golpecitoEncaje), -magDespl * 0.05f);
                nodoCargador.setLocalRotation(new Quaternion().fromAngles(magDespl * 0.38f, 0f, magDespl * 0.70f));
            }
            if (nodoCorredera != null) {
                nodoCorredera.setLocalTranslation(0f, 0f, -fCerrojo * 0.08f);
            }
            if (nodoCerrojo != null) {
                nodoCerrojo.setLocalTranslation(0f, 0f, -fCerrojo * 0.09f);
            }
            if (manoApoyo != null) {
                float apoyoY = -fSacar * 0.15f + fMeter * 0.09f;
                float apoyoZ = -fSacar * 0.055f + fCerrojo * 0.065f;
                manoApoyo.setLocalTranslation(0f, apoyoY, apoyoZ);
                manoApoyo.setLocalRotation(new Quaternion().fromAngles(fSacar * 0.28f, 0f, -inclinacionActiva * 0.38f));
            }
            if (palancaCerrojo != null) {
                palancaCerrojo.setLocalTranslation(0f, 0f, -fCerrojo * 0.095f);
            }
        }

        if (tiempoCuchillo > 0f && tipoArmaActual == TIPO_CUCHILLO) {
            inspeccionando = false;
            tiempoInspeccion = 0f;
            float p = 1f - (tiempoCuchillo / duracionCuchillo);
            float prep = campana(p, 0.00f, 0.28f);
            float golpe = campana(p, 0.24f, 0.72f);
            float malabarRec = campana(p, 0.68f, 1.00f);

            if (golpeFuerteCuchillo) {
                offsetX += golpe * 0.20f - prep * 0.065f;
                offsetY += golpe * 0.055f - prep * 0.04f + malabarRec * 0.025f;
                offsetZ += golpe * 0.25f - prep * 0.05f;
                pitchExtra += golpe * 0.68f - prep * 0.26f;
                rollExtra += golpe * 0.90f - prep * 0.32f + malabarRec * 1.35f;
            } else {
                float dir = (comboCuchillo % 2 == 0) ? 1f : -1f;
                offsetX += (golpe * 0.28f - prep * 0.075f) * dir;
                offsetY -= golpe * 0.028f - malabarRec * 0.018f;
                offsetZ += golpe * 0.17f - prep * 0.04f;
                yawExtra += (golpe * 1.10f - prep * 0.35f) * dir;
                rollExtra += (golpe * 0.98f - prep * 0.26f + malabarRec * 1.15f) * dir;
                pitchExtra += golpe * 0.20f;
            }

            if (hojaCuchillo != null) {
                hojaCuchillo.setLocalRotation(new Quaternion().fromAngles(0.2f * malabarRec, 0.55f * golpe, golpe * 0.85f + malabarRec * 2.1f));
            }
        }

        if (inspeccionando && !recargando && factorApuntado < 0.1f && !interactuandoBomba && tiempoCuchillo <= 0f) {
            tiempoInspeccion += dt;
            if (tiempoInspeccion >= duracionInspeccionActual) {
                inspeccionando = false;
                tiempoInspeccion = 0f;
            } else {
                float p = tiempoInspeccion / duracionInspeccionActual;
                float presentar = smooth(tramo(p, 0.00f, 0.18f));
                float recoger = 1f - smooth(tramo(p, 0.82f, 1.00f));
                float marco = presentar * recoger;

                float etapa1 = campana(p, 0.12f, 0.44f);
                float etapa2 = campana(p, 0.40f, 0.74f);
                float remate = campana(p, 0.72f, 0.95f);
                float signo = (varianteInspeccion == 0) ? 1f : -1f;

                int estiloSeguro = (tipoArmaActual == TIPO_CUCHILLO)
                        ? ESTILO_CUCHILLO_MALABARES
                        : (estiloInspeccionActual == ESTILO_CUCHILLO_MALABARES ? ESTILO_RIFLE_RECEPTOR : estiloInspeccionActual);

                switch (estiloSeguro) {
                    case ESTILO_CUCHILLO_MALABARES: {
                        float vuelo1 = campana(p, 0.08f, 0.46f);
                        float giroAire1 = smooth(tramo(p, 0.10f, 0.44f)) * FastMath.TWO_PI;
                        float paseLateral = campana(p, 0.38f, 0.74f);
                        float giroAire2 = smooth(tramo(p, 0.44f, 0.76f)) * FastMath.TWO_PI * 0.75f;
                        float reboteFinal = campana(p, 0.74f, 0.96f);

                        offsetX += -0.07f * marco + 0.11f * FastMath.sin(p * FastMath.PI * 2f) * marco;
                        offsetY += 0.085f * vuelo1 + 0.06f * paseLateral + 0.03f * reboteFinal;
                        offsetZ += 0.065f * vuelo1 + 0.04f * paseLateral;

                        rollExtra += (giroAire1 + giroAire2) * signo + 0.45f * reboteFinal;
                        yawExtra += (0.70f * FastMath.sin(p * FastMath.PI * 3f) * marco + 0.42f * paseLateral) * signo;
                        pitchExtra += 0.32f * vuelo1 - 0.25f * paseLateral + 0.20f * reboteFinal;

                        if (hojaCuchillo != null) {
                            hojaCuchillo.setLocalRotation(new Quaternion().fromAngles(
                                    0.35f * paseLateral,
                                    0.75f * reboteFinal,
                                    (giroAire1 + giroAire2) * 0.65f
                            ));
                        }
                        break;
                    }
                    case ESTILO_PISTOLA_GIRO: {
                        offsetX += -0.08f * marco + 0.07f * etapa1 - 0.06f * etapa2;
                        offsetY += 0.068f * marco + 0.018f * remate;
                        offsetZ += 0.045f * etapa1;
                        rollExtra += (-1.28f * etapa1 + 0.84f * etapa2 - 0.35f * remate) * signo;
                        yawExtra += (0.82f * etapa1 - 0.66f * etapa2 + 0.28f * remate) * signo;
                        pitchExtra += 0.24f * etapa1 - 0.35f * etapa2 + 0.15f * remate;
                        if (nodoCorredera != null) {
                            nodoCorredera.setLocalTranslation(0f, 0f, -campana(p, 0.46f, 0.70f) * 0.05f);
                        }
                        if (manoApoyo != null) {
                            manoApoyo.setLocalTranslation(0f, -0.035f * etapa2, 0.025f * etapa2);
                        }
                        break;
                    }
                    case ESTILO_SNIPER_CERROJO: {
                        offsetX += -0.10f * marco + 0.04f * etapa2;
                        offsetY += 0.068f * marco + 0.028f * etapa2;
                        offsetZ += -0.045f * etapa2;
                        yawExtra += 0.70f * etapa1 - 0.45f * etapa2;
                        rollExtra += -0.82f * etapa1 + 0.52f * etapa2 - 0.20f * remate;
                        pitchExtra += -0.28f * etapa1 + 0.26f * etapa2 - 0.12f * remate;
                        if (nodoCerrojo != null) {
                            nodoCerrojo.setLocalTranslation(0f, 0f, -etapa2 * 0.09f);
                        }
                        if (palancaCerrojo != null) {
                            palancaCerrojo.setLocalTranslation(0f, 0f, -etapa2 * 0.105f);
                            palancaCerrojo.setLocalRotation(new Quaternion().fromAngles(0f, 0f, -etapa2 * 0.42f));
                        }
                        break;
                    }
                    case ESTILO_ESCOPETA_LADEO: {
                        offsetX += -0.11f * etapa1 + 0.038f * etapa2;
                        offsetY += 0.058f * marco;
                        offsetZ += 0.038f * etapa2;
                        rollExtra += (-1.02f * etapa1 + 0.56f * etapa2 + 0.30f * remate) * signo;
                        yawExtra += 0.58f * etapa1 - 0.42f * etapa2 - 0.22f * remate;
                        pitchExtra += 0.26f * etapa1 - 0.26f * etapa2 - 0.18f * remate;
                        if (nodoCargador != null) {
                            nodoCargador.setLocalTranslation(0f, -0.035f * etapa1, 0f);
                        }
                        if (manoApoyo != null) {
                            manoApoyo.setLocalTranslation(0f, -0.025f * etapa2, -0.045f * etapa2);
                        }
                        break;
                    }
                    case ESTILO_SUBFUSIL_AGIL: {
                        offsetX += (-0.09f * etapa1 + 0.09f * etapa2) * signo;
                        offsetY += 0.064f * marco + 0.022f * remate;
                        offsetZ += 0.032f * (etapa1 + etapa2);
                        yawExtra += (0.85f * etapa1 - 0.80f * etapa2) * signo;
                        rollExtra += (-0.90f * etapa1 + 0.88f * etapa2) * signo;
                        pitchExtra += 0.20f * etapa1 - 0.30f * etapa2;
                        if (nodoCorredera != null) {
                            nodoCorredera.setLocalTranslation(0f, 0f, -campana(p, 0.52f, 0.76f) * 0.045f);
                        }
                        break;
                    }
                    case ESTILO_RIFLE_RECEPTOR:
                    default: {
                        offsetX += -0.10f * etapa1 - 0.045f * etapa2;
                        offsetY += 0.058f * marco + 0.035f * etapa2;
                        offsetZ += 0.028f * etapa1;
                        yawExtra += 0.88f * etapa1 - 0.38f * etapa2;
                        rollExtra += -1.08f * etapa1 + 0.42f * etapa2 + 0.22f * remate;
                        pitchExtra += 0.26f * etapa1 - 0.42f * etapa2 - 0.16f * remate;
                        if (nodoCargador != null) {
                            nodoCargador.setLocalTranslation(0f, -0.038f * etapa1, 0f);
                        }
                        if (nodoCerrojo != null) {
                            nodoCerrojo.setLocalTranslation(0f, 0f, -campana(p, 0.50f, 0.74f) * 0.05f);
                        }
                        break;
                    }
                }
            }
        }

        if (interactuandoBomba) {
            float progBomba = clamp01(ratioBomba);
            float tecleo = Math.abs(FastMath.sin(progBomba * FastMath.TWO_PI * 7f));
            offsetX = -0.06f;
            offsetY = -0.13f - tecleo * 0.016f;
            offsetZ = 0.36f;
            pitchExtra = -0.45f + tecleo * 0.09f;
            yawExtra = 0.08f + FastMath.cos(progBomba * FastMath.PI * 4f) * 0.045f;
            rollExtra = tecleo * 0.06f;
        }

        offsetX += bobX + swayX + inclineStrafeX;
        offsetY += bobY + respY + landY + swayY + retrocesoY + retrocesoPitch * 0.080f + resorteY;
        offsetZ += respZ - retrocesoZ;
        pitchExtra -= retrocesoPitch;

        Vector3f posFinal = cam.getLocation().add(rotCam.mult(new Vector3f(offsetX, offsetY, offsetZ)));
        nodoArma.setLocalTranslation(posFinal);

        Quaternion rotLocal = new Quaternion().fromAngles(pitchExtra, yawExtra, rollExtra);
        nodoArma.setLocalRotation(rotCam.mult(rotLocal));
    }
}
