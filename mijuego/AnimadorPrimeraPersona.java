package com.mijuego;

import com.jme3.asset.AssetManager;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;

import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Animador procedural de viewmodel en primera persona.
 *
 * El sistema está organizado por perfiles de arma y capas independientes:
 * pose base, locomoción, respiración, sway de cámara, retroceso, aterrizaje,
 * desenfunde, recarga, inspección e interacción. Los nodos mecánicos son
 * opcionales; cuando existen, sus transformaciones se aplican respecto a la
 * pose original del modelo, nunca respecto a cero.
 */
public class AnimadorPrimeraPersona {

    public static final int TIPO_PISTOLA = 0;
    public static final int TIPO_SUBFUSIL_ESCOPETA = 1;
    public static final int TIPO_RIFLE = 2;
    public static final int TIPO_SNIPER = 3;
    public static final int TIPO_CUCHILLO = 4;
    public static final int TIPO_GRANADA = 5;

    private static final float MAX_DT = 0.05f;
    private static final float DURACION_EQUIPAR = 0.34f;
    private static final float DURACION_INSPECCION_ARMA = 2.45f;
    private static final float DURACION_INSPECCION_CUCHILLO = 2.15f;

    private static final class PerfilArma {
        final int tipo;
        final float peso;
        final float retroceso;
        final float recuperacion;
        final float cadenciaVisual;
        final float balanceo;
        final float amplitudDesenfunde;
        final float velocidadDesenfunde;
        final float inspeccion;
        final boolean cerrojo;
        final boolean cargador;

        PerfilArma(int tipo, float peso, float retroceso, float recuperacion,
                   float cadenciaVisual, float balanceo, float amplitudDesenfunde,
                   float velocidadDesenfunde, float inspeccion,
                   boolean cerrojo, boolean cargador) {
            this.tipo = tipo;
            this.peso = peso;
            this.retroceso = retroceso;
            this.recuperacion = recuperacion;
            this.cadenciaVisual = cadenciaVisual;
            this.balanceo = balanceo;
            this.amplitudDesenfunde = amplitudDesenfunde;
            this.velocidadDesenfunde = velocidadDesenfunde;
            this.inspeccion = inspeccion;
            this.cerrojo = cerrojo;
            this.cargador = cargador;
        }
    }

    private static final PerfilArma PERFIL_PISTOLA = new PerfilArma(
            TIPO_PISTOLA, 0.76f, 0.78f, 1.28f, 1.12f, 0.78f, 0.92f, 1.12f, 0.95f, true, true);
    private static final PerfilArma PERFIL_SUBFUSIL = new PerfilArma(
            TIPO_SUBFUSIL_ESCOPETA, 0.91f, 0.82f, 1.36f, 1.32f, 1.08f, 0.96f, 1.16f, 1.02f, true, true);
    private static final PerfilArma PERFIL_RIFLE = new PerfilArma(
            TIPO_RIFLE, 1.04f, 1.00f, 1.08f, 1.00f, 0.92f, 1.00f, 1.00f, 1.00f, true, true);
    private static final PerfilArma PERFIL_ESCOPETA = new PerfilArma(
            TIPO_SUBFUSIL_ESCOPETA, 1.22f, 1.32f, 0.92f, 0.72f, 1.12f, 1.12f, 0.88f, 1.08f, true, true);
    private static final PerfilArma PERFIL_SNIPER = new PerfilArma(
            TIPO_SNIPER, 1.34f, 1.42f, 0.86f, 0.62f, 0.68f, 1.18f, 0.82f, 1.12f, true, true);
    private static final PerfilArma PERFIL_CUCHILLO = new PerfilArma(
            TIPO_CUCHILLO, 0.62f, 0.28f, 1.75f, 1.45f, 1.12f, 0.84f, 1.28f, 1.20f, false, false);
    private static final PerfilArma PERFIL_GRANADA = new PerfilArma(
            TIPO_GRANADA, 0.70f, 0.18f, 1.45f, 0.92f, 0.72f, 0.88f, 1.05f, 0.90f, false, false);

    private final Map<Spatial, TransformacionBase> transformacionesBase = new IdentityHashMap<>();
    private final Quaternion rotacionCamaraAnterior = new Quaternion();
    private final Vector3f posicionCamaraAnterior = new Vector3f();
    private boolean camaraInicializada;

    private PerfilArma perfil = PERFIL_RIFLE;
    private int indiceArmaActual = -1;
    private Spatial armaVinculada;

    private float tiempoDesenfunde;
    private float duracionDesenfunde = DURACION_EQUIPAR;
    private boolean inspeccionando;
    private float tiempoInspeccion;
    private float duracionInspeccion = DURACION_INSPECCION_ARMA;
    private int varianteInspeccion;

    private float retrocesoTraslacion;
    private float retrocesoPitch;
    private float retrocesoYaw;
    private float retrocesoRoll;
    private float velocidadResortePitch;
    private float velocidadResorteRoll;
    private float resortePitch;
    private float resorteRoll;
    private float impulsoCerrojo;
    private float golpeAterrizaje;
    private float tiempoDesdeDisparo = 1f;
    private int rachaDisparos;

    // Ajustes por arma (índice de Arsenal): elevación, deriva lateral,
    // torsión y respuesta del muelle.
    private static final float[][] ESTILOS_DISPARO = {
        // Glock, USP-S, P250, Dual Berettas, Tec-9, Five-SeveN, CZ75, Deagle
        {0.82f, 0.30f, 0.78f, 0.86f}, {0.70f, 0.18f, 0.62f, 0.78f},
        {0.90f, 0.24f, 0.72f, 0.92f}, {0.62f, 0.62f, 1.18f, 0.72f},
        {0.88f, 0.52f, 1.12f, 0.94f}, {0.84f, 0.16f, 0.60f, 0.88f},
        {0.76f, 0.42f, 0.92f, 0.82f}, {1.52f, 0.72f, 1.38f, 1.46f},
        // MAC-10, UMP-45, MP9, MP7, MP5-SD, Bizon, Nova, MAG-7,
        // Sawed-Off, XM1014, P90, Negev
        {0.72f, 0.78f, 1.20f, 0.78f}, {0.94f, 0.32f, 0.78f, 0.98f},
        {0.66f, 0.54f, 0.96f, 0.76f}, {0.68f, 0.28f, 0.72f, 0.78f},
        {0.58f, 0.20f, 0.58f, 0.70f}, {0.70f, 0.86f, 1.28f, 0.82f},
        {1.42f, 0.42f, 1.12f, 1.38f}, {1.58f, 0.58f, 1.32f, 1.48f},
        {1.72f, 0.82f, 1.55f, 1.62f}, {1.22f, 0.48f, 1.16f, 1.20f},
        {0.62f, 0.24f, 0.68f, 0.74f}, {0.64f, 0.62f, 1.08f, 0.82f},
        // Galil, FAMAS, AK-47, M4A1-S, M4A4, SG 553, AUG
        {1.02f, 0.46f, 1.02f, 1.04f}, {0.86f, 0.30f, 0.82f, 0.92f},
        {1.30f, 0.74f, 1.32f, 1.30f}, {0.82f, 0.22f, 0.68f, 0.90f},
        {0.88f, 0.28f, 0.76f, 0.94f}, {1.04f, 0.38f, 0.96f, 1.08f},
        {0.90f, 0.24f, 0.72f, 0.96f},
        // SSG 08, AWP
        {1.34f, 0.26f, 0.88f, 1.34f}, {1.78f, 0.48f, 1.18f, 1.72f}
    };

    private float faseMovimiento;
    private float faseRespiracion;
    private float intensidadMovimiento;
    private float factorApuntado;
    private float swayX, swayY, swayYaw, swayRoll;
    private float inclinacionLateral;

    private float tiempoAtaqueCuchillo;
    private float duracionAtaqueCuchillo = 0.38f;
    private boolean ataqueFuerteCuchillo;
    private int comboCuchillo;
    private float tiempoLanzamientoGranada;
    private static final float DURACION_LANZAMIENTO_GRANADA = 0.58f;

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
    private float impulsoGatillo;
    private Spatial nodoModeloDetalle;
    private Spatial nodoDispositivoC4;
    private final Spatial[] dedosApoyo = new Spatial[4];
    private final Spatial[] falangesDistalesApoyo = new Spatial[4];
    private Spatial pulgarApoyo;
    private float velocidadBalanceo;
    private float inerciaVertical;
    private float inerciaLateral;
    private float faseRespiracionSecundaria;

    private static final class TransformacionBase {
        final Vector3f posicion;
        final Quaternion rotacion;
        final Vector3f escala;
        TransformacionBase(Spatial s) {
            posicion = s.getLocalTranslation().clone();
            rotacion = s.getLocalRotation().clone();
            escala = s.getLocalScale().clone();
        }
    }

    public AnimadorPrimeraPersona(AssetManager assetManager, Node rootNode) {
        // Se conserva la firma pública usada por Juego3D. El modelo concreto
        // se vincula en actualizar(), cuando el arma activa ya está adjunta.
    }

    public void configurarArmaActual(int indiceArma, boolean esCuchillo) {
        indiceArmaActual = indiceArma;
        Arsenal.Arma arma = Arsenal.obtenerArma(indiceArma);
        String nombre = arma != null && arma.nombre != null
                ? arma.nombre.toLowerCase(Locale.ROOT) : "";

        if (indiceArma == -2) {
            perfil = PERFIL_GRANADA;
        } else if (esCuchillo || contiene(nombre, "knife", "cuchillo", "karambit", "navaja")) {
            perfil = PERFIL_CUCHILLO;
        } else if (Arsenal.esFrancotirador(indiceArma)
                || contiene(nombre, "awp", "sniper", "scout", "ssg", "scar")) {
            perfil = PERFIL_SNIPER;
        } else if (Arsenal.esEscopeta(indiceArma)
                || contiene(nombre, "escopeta", "shotgun", "nova", "xm1014", "mag-7")) {
            perfil = PERFIL_ESCOPETA;
        } else if (arma == null) {
            perfil = PERFIL_RIFLE;
        } else if (arma.categoria == TIPO_PISTOLA
                || contiene(nombre, "glock", "usp", "p250", "deagle", "tec-9", "five-seven", "beretta")) {
            perfil = PERFIL_PISTOLA;
        } else if (arma.categoria == TIPO_SUBFUSIL_ESCOPETA
                || contiene(nombre, "mp", "mac", "p90", "ump", "bizon")) {
            perfil = PERFIL_SUBFUSIL;
        } else {
            perfil = PERFIL_RIFLE;
        }

        // El modelo se reconstruye dentro del mismo nodo raíz al cambiar de arma.
        // Invalidar la caché obliga a localizar las piezas del nuevo modelo.
        armaVinculada = null;
        transformacionesBase.clear();
        nodoCargador = nodoCorredera = nodoCerrojo = nodoPalanca = null;
        nodoHoja = nodoManoApoyo = nodoGatillo = null;
        nodoCodoApoyo = nodoHombroApoyo = nodoCodoFuerte = nodoManoFuerte = null;
        nodoDedoGatilloFuerte = null;
        impulsoGatillo = 0f;
        nodoModeloDetalle = nodoDispositivoC4 = null;
        resetearEstados();
    }

    private static boolean contiene(String texto, String... fragmentos) {
        for (String fragmento : fragmentos) if (texto.contains(fragmento)) return true;
        return false;
    }

    private static float clamp01(float v) { return FastMath.clamp(v, 0f, 1f); }
    private static float smooth(float x) {
        float t = clamp01(x);
        return t * t * (3f - 2f * t);
    }
    private static float smoother(float x) {
        float t = clamp01(x);
        return t * t * t * (t * (t * 6f - 15f) + 10f);
    }
    private static float tramo(float p, float a, float b) {
        return b <= a ? 0f : clamp01((p - a) / (b - a));
    }
    private static float campana(float p, float a, float b) {
        if (p <= a || p >= b) return 0f;
        return FastMath.sin(tramo(p, a, b) * FastMath.PI);
    }
    private static float mezclar(float a, float b, float t) { return a + (b - a) * clamp01(t); }

    public void resetearEstados() {
        tiempoDesenfunde = 0f;
        inspeccionando = false;
        tiempoInspeccion = 0f;
        retrocesoTraslacion = retrocesoPitch = retrocesoYaw = retrocesoRoll = 0f;
        velocidadResortePitch = velocidadResorteRoll = 0f;
        resortePitch = resorteRoll = 0f;
        impulsoCerrojo = golpeAterrizaje = 0f;
        faseMovimiento = faseRespiracion = intensidadMovimiento = factorApuntado = 0f;
        swayX = swayY = swayYaw = swayRoll = inclinacionLateral = 0f;
        tiempoAtaqueCuchillo = 0f;
        tiempoLanzamientoGranada = 0f;
        tiempoDesdeDisparo = 1f;
        rachaDisparos = 0;
        comboCuchillo = 0;
        camaraInicializada = false;
    }

    public void iniciarEquipar() { iniciarEquipar(perfil.tipo == TIPO_CUCHILLO); }

    public void iniciarEquipar(boolean esCuchillo) {
        if (esCuchillo) perfil = PERFIL_CUCHILLO;
        duracionDesenfunde = (0.285f + perfil.peso * 0.055f) / perfil.velocidadDesenfunde;
        tiempoDesenfunde = duracionDesenfunde;
        inspeccionando = false;
        tiempoInspeccion = 0f;
        retrocesoTraslacion = retrocesoPitch = retrocesoYaw = retrocesoRoll = 0f;
        velocidadResortePitch = velocidadResorteRoll = 0f;
        resortePitch = resorteRoll = 0f;
        impulsoCerrojo = 0f;
    }

    public void iniciarInspeccion() { iniciarInspeccion(perfil.tipo == TIPO_CUCHILLO); }

    public void iniciarInspeccion(boolean esCuchillo) {
        if (esCuchillo && perfil.tipo != TIPO_CUCHILLO) perfil = PERFIL_CUCHILLO;
        inspeccionando = true;
        tiempoInspeccion = 0f;
        duracionInspeccion = perfil.tipo == TIPO_CUCHILLO
                ? DURACION_INSPECCION_CUCHILLO : DURACION_INSPECCION_ARMA;
        varianteInspeccion = (varianteInspeccion + 1) & 1;
    }

    public void cancelarInspeccion() {
        inspeccionando = false;
        tiempoInspeccion = 0f;
    }

    public void registrarAterrizaje(float intensidad) {
        golpeAterrizaje = Math.max(golpeAterrizaje, clamp01(intensidad) * (0.72f + perfil.peso * 0.22f));
        velocidadResortePitch += 1.8f * golpeAterrizaje;
        velocidadResorteRoll += (FastMath.nextRandomFloat() - 0.5f) * 1.2f * golpeAterrizaje;
    }

    public void registrarDisparo(float fuerzaRetroceso) {
        inspeccionando = false;
        tiempoInspeccion = 0f;

        // Una pausa corta reinicia el patrón; las automáticas acumulan una
        // subida progresiva durante la ráfaga, distinta en cada arma.
        if (tiempoDesdeDisparo > 0.22f) rachaDisparos = 0;
        rachaDisparos = Math.min(rachaDisparos + 1, 8);
        tiempoDesdeDisparo = 0f;
        impulsoGatillo = 1f;

        float fuerza = FastMath.clamp(fuerzaRetroceso, 0.15f, 2.2f);
        float[] estilo = indiceArmaActual >= 0 && indiceArmaActual < ESTILOS_DISPARO.length
                ? ESTILOS_DISPARO[indiceArmaActual] : null;
        float elevacion = estilo != null ? estilo[0] : 1f;
        float deriva = estilo != null ? estilo[1] : 0.35f;
        float torsion = estilo != null ? estilo[2] : 1f;
        float respuestaMuelle = estilo != null ? estilo[3] : 1f;

        Arsenal.Arma armaDisparo = Arsenal.obtenerArma(indiceArmaActual);
        boolean automatica = armaDisparo != null && armaDisparo.automatica;
        float acumulacion = automatica
                ? 1f + Math.min(rachaDisparos - 1, 5) * 0.055f : 1f;
        float escala = perfil.retroceso * fuerza * elevacion * acumulacion;
        retrocesoTraslacion = Math.min(0.22f, retrocesoTraslacion + 0.046f * escala);
        retrocesoPitch = Math.min(0.39f, retrocesoPitch + 0.072f * escala);

        float lateralAleatorio = (FastMath.nextRandomFloat() - 0.5f) * 0.028f * escala;
        float lateralDirigido = (FastMath.nextRandomFloat() - 0.5f) * 0.018f * deriva * escala;
        float lateral = lateralAleatorio + lateralDirigido;
        retrocesoYaw = FastMath.clamp(retrocesoYaw + lateral, -0.085f, 0.085f);
        retrocesoRoll = FastMath.clamp(retrocesoRoll - lateral * (1.05f + torsion * 0.32f),
                -0.11f, 0.11f);

        velocidadResortePitch += (0.9f + fuerza * 0.55f) * perfil.peso * respuestaMuelle;
        velocidadResorteRoll += lateral * 8f * torsion;
        if (perfil.cerrojo) {
            impulsoCerrojo = Math.min(1f, impulsoCerrojo + 0.82f * fuerza * elevacion);
        }
    }

    public void registrarLanzamientoGranada() {
        inspeccionando = false;
        tiempoInspeccion = 0f;
        tiempoLanzamientoGranada = DURACION_LANZAMIENTO_GRANADA;
    }

    public void registrarAtaqueCuchillo(boolean golpeFuerte) {
        inspeccionando = false;
        tiempoInspeccion = 0f;
        ataqueFuerteCuchillo = golpeFuerte;
        comboCuchillo = (comboCuchillo + 1) % 3;
        duracionAtaqueCuchillo = golpeFuerte ? 0.62f : 0.36f;
        tiempoAtaqueCuchillo = duracionAtaqueCuchillo;
    }

    private void actualizarResortes(float dt) {
        float rigidez = 175f / Math.max(0.65f, perfil.peso);
        float amortiguacion = 21f;
        float accPitch = -rigidez * resortePitch - amortiguacion * velocidadResortePitch;
        float accRoll = -rigidez * resorteRoll - amortiguacion * velocidadResorteRoll;
        velocidadResortePitch += accPitch * dt;
        velocidadResorteRoll += accRoll * dt;
        resortePitch = FastMath.clamp(resortePitch + velocidadResortePitch * dt, -0.24f, 0.24f);
        resorteRoll = FastMath.clamp(resorteRoll + velocidadResorteRoll * dt, -0.20f, 0.20f);
    }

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
            Node n = (Node) raiz;
            for (Spatial hijo : n.getChildren()) {
                Spatial encontrado = buscar(hijo, nombre);
                if (encontrado != null) return encontrado;
            }
        }
        return null;
    }

    private void guardarBaseRecursivo(Spatial s) {
        transformacionesBase.put(s, new TransformacionBase(s));
        if (s instanceof Node) for (Spatial hijo : ((Node) s).getChildren()) guardarBaseRecursivo(hijo);
    }

    private TransformacionBase base(Spatial s) { return transformacionesBase.get(s); }

    private void aplicarParte(Spatial s, Vector3f desplazamiento, Quaternion giro) {
        if (s == null) return;
        TransformacionBase b = base(s);
        if (b == null) return;
        s.setLocalTranslation(b.posicion.add(desplazamiento));
        s.setLocalRotation(b.rotacion.mult(giro));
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
        if (tiempoDesdeDisparo > 0.22f) rachaDisparos = 0;
        tiempoDesenfunde = Math.max(0f, tiempoDesenfunde - dt);
        tiempoAtaqueCuchillo = Math.max(0f, tiempoAtaqueCuchillo - dt);
        tiempoLanzamientoGranada = Math.max(0f, tiempoLanzamientoGranada - dt);
        golpeAterrizaje = Math.max(0f, golpeAterrizaje - dt * 3.8f);
        impulsoCerrojo = Math.max(0f, impulsoCerrojo - dt * 5.2f);
        impulsoGatillo = Math.max(0f, impulsoGatillo - dt * 13f);
        actualizarResortes(dt);

        float recuperacion = perfil.recuperacion;
        retrocesoTraslacion = mezclar(retrocesoTraslacion, 0f, clamp01(dt * 14f * recuperacion));
        retrocesoPitch = mezclar(retrocesoPitch, 0f, clamp01(dt * 11.5f * recuperacion));
        retrocesoYaw = mezclar(retrocesoYaw, 0f, clamp01(dt * 13f * recuperacion));
        retrocesoRoll = mezclar(retrocesoRoll, 0f, clamp01(dt * 13f * recuperacion));

        boolean apuntadoReal = apuntando && !recargando && !interactuandoBomba
                && tiempoAtaqueCuchillo <= 0f && perfil.tipo != TIPO_CUCHILLO;
        factorApuntado = mezclar(factorApuntado, apuntadoReal ? 1f : 0f, clamp01(dt * 13f));

        float movimientoObjetivo = moviendose ? (agachado ? 0.38f : (corriendo ? 1.25f : 0.82f)) : 0f;
        intensidadMovimiento = mezclar(intensidadMovimiento, movimientoObjetivo, clamp01(dt * 8.5f));
        float ritmo = agachado ? 7.0f : (corriendo ? 13.4f : 9.1f);
        faseMovimiento += dt * ritmo * (0.25f + intensidadMovimiento) * perfil.cadenciaVisual;
        faseRespiracion += dt * (apuntadoReal ? 1.05f : 1.7f);
        faseRespiracionSecundaria += dt * (apuntadoReal ? 0.63f : 1.13f);

        float escalaLocomocion = perfil.balanceo * (1f - factorApuntado * 0.82f);
        // Locomoción en dos frecuencias: apoyo del pie + oscilación del torso.
        // La carrera baja el arma y aumenta la inercia; al apuntar se amortigua.
        float fasePaso = faseMovimiento;
        float faseTorso = fasePaso * 0.5f + 0.22f;
        float carrera = corriendo && moviendose ? 1f : 0f;
        float bobX = (FastMath.cos(faseTorso) * 0.010f
                + FastMath.sin(fasePaso) * 0.0035f) * intensidadMovimiento * escalaLocomocion;
        float bobY = (-FastMath.abs(FastMath.sin(fasePaso)) * 0.0125f
                - FastMath.abs(FastMath.sin(faseTorso * 2f)) * 0.0025f)
                * intensidadMovimiento * escalaLocomocion;
        float bobRoll = (FastMath.sin(faseTorso) * 0.026f
                + FastMath.sin(fasePaso) * 0.008f) * intensidadMovimiento * escalaLocomocion;
        float bobPitch = FastMath.sin(fasePaso * 2f + 0.4f) * 0.018f
                * intensidadMovimiento * escalaLocomocion;
        float respiracion = moviendose ? 0.16f : 1f;
        float breathY = (FastMath.sin(faseRespiracion) * 0.0028f
                + FastMath.sin(faseRespiracionSecundaria) * 0.0011f) * respiracion;
        float breathPitch = FastMath.cos(faseRespiracion) * 0.0038f * respiracion;

        Quaternion rotCam = cam.getRotation();
        Vector3f posCam = cam.getLocation();
        if (!camaraInicializada) {
            rotacionCamaraAnterior.set(rotCam);
            posicionCamaraAnterior.set(posCam);
            camaraInicializada = true;
        }
        Vector3f deltaFrente = rotCam.mult(Vector3f.UNIT_Z).subtractLocal(
                rotacionCamaraAnterior.mult(Vector3f.UNIT_Z));
        float deltaYaw = deltaFrente.dot(rotCam.mult(Vector3f.UNIT_X));
        float deltaPitch = deltaFrente.dot(rotCam.mult(Vector3f.UNIT_Y));
        Vector3f deltaPos = posCam.subtract(posicionCamaraAnterior);
        float strafeVel = dt > 0.0001f ? deltaPos.dot(rotCam.getRotationColumn(0)) / dt : 0f;
        float forwardVel = dt > 0.0001f ? deltaPos.dot(rotCam.getRotationColumn(2)) / dt : 0f;
        float verticalVel = dt > 0.0001f ? deltaPos.dot(rotCam.getRotationColumn(1)) / dt : 0f;
        float factorSway = 0.72f + perfil.peso * 0.28f;
        float inerciaObjetivoX = FastMath.clamp(-strafeVel * 0.0048f, -0.052f, 0.052f);
        float inerciaObjetivoY = FastMath.clamp(-verticalVel * 0.0035f, -0.026f, 0.026f);
        inerciaLateral = mezclar(inerciaLateral, inerciaObjetivoX, clamp01(dt * 7.5f));
        inerciaVertical = mezclar(inerciaVertical, inerciaObjetivoY, clamp01(dt * 8f));
        velocidadBalanceo = mezclar(velocidadBalanceo,
                FastMath.clamp(forwardVel * 0.0018f, -0.035f, 0.035f), clamp01(dt * 5.5f));
        swayX = mezclar(swayX, FastMath.clamp(-deltaYaw * 0.40f * factorSway, -0.035f, 0.035f), clamp01(dt * 14f));
        swayY = mezclar(swayY, FastMath.clamp(-deltaPitch * 0.40f * factorSway, -0.032f, 0.032f), clamp01(dt * 14f));
        swayYaw = mezclar(swayYaw, FastMath.clamp(deltaYaw * 0.48f * factorSway, -0.11f, 0.11f), clamp01(dt * 12f));
        swayRoll = mezclar(swayRoll, FastMath.clamp(-deltaYaw * 0.62f * factorSway, -0.10f, 0.10f), clamp01(dt * 12f));
        float strafeObjetivo = FastMath.clamp(-strafeVel * 0.008f * (1f - factorApuntado * 0.72f), -0.045f, 0.045f);
        inclinacionLateral = mezclar(inclinacionLateral, strafeObjetivo, clamp01(dt * 10f));
        rotacionCamaraAnterior.set(rotCam);
        posicionCamaraAnterior.set(posCam);

        float drawP = duracionDesenfunde > 0f ? 1f - tiempoDesenfunde / duracionDesenfunde : 1f;
        float draw = 1f - smoother(drawP);
        float drawScale = perfil.amplitudDesenfunde;
        float drawY = -0.105f * draw * drawScale;
        float drawZ = -0.045f * draw * drawScale;
        float drawPitch = -0.31f * draw * drawScale;
        float drawRoll = 0.10f * FastMath.sin(drawP * FastMath.PI) * draw;

        float reload = recargando ? clamp01(ratioRecarga) : 0f;
        boolean recargaEscopeta = Arsenal.esEscopeta(indiceArmaActual);
        float reloadIn = smooth(tramo(reload, 0.025f, 0.18f));
        float reloadOut = 1f - smooth(tramo(reload, 0.78f, 0.99f));
        float reloadBody = reloadIn * reloadOut;
        float extraer;
        float insertar;
        float accionar;

        if (recargaEscopeta) {
            // Las escopetas se alimentan por cartuchos: la mano vuelve al
            // guardamanos en pulsos repetidos, no en un único cambio de cargador.
            float faseCartuchos = tramo(reload, 0.20f, 0.88f);
            float pulsoCartucho = FastMath.max(0f, FastMath.sin(faseCartuchos * FastMath.PI * 6f));
            float envolventeCartuchos = campana(reload, 0.18f, 0.92f);
            extraer = 0f;
            insertar = pulsoCartucho * envolventeCartuchos;
            accionar = campana(reload, 0.84f, 0.99f);
        } else if (perfil.tipo == TIPO_SNIPER) {
            // Francotirador: manipulación más pausada y cierre final marcado.
            extraer = campana(reload, 0.10f, 0.34f);
            insertar = campana(reload, 0.36f, 0.66f);
            accionar = campana(reload, 0.68f, 0.98f);
        } else if (perfil.tipo == TIPO_PISTOLA) {
            extraer = campana(reload, 0.16f, 0.39f);
            insertar = campana(reload, 0.42f, 0.70f);
            accionar = campana(reload, 0.72f, 0.92f);
        } else {
            extraer = campana(reload, 0.11f, 0.37f);
            insertar = campana(reload, 0.39f, 0.69f);
            accionar = campana(reload, 0.70f, 0.95f);
        }

        float baseX = mezclar(-0.205f, -0.012f, factorApuntado);
        float baseY = mezclar(-0.118f, -0.058f, factorApuntado);
        float baseZ = mezclar(0.405f, 0.285f, factorApuntado);
        float x = baseX + bobX + swayX + inerciaLateral;
        float y = baseY + bobY + breathY + drawY - 0.105f * reloadBody + inerciaVertical;
        float z = baseZ + drawZ - retrocesoTraslacion - velocidadBalanceo - 0.030f * carrera;
        float pitch = breathPitch + bobPitch + drawPitch - retrocesoPitch + resortePitch + golpeAterrizaje * 0.13f
                + velocidadBalanceo * 0.9f + 0.035f * carrera;
        float yaw = swayYaw + retrocesoYaw + inerciaLateral * 0.65f;
        float roll = bobRoll + swayRoll + inclinacionLateral + retrocesoRoll + resorteRoll + drawRoll
                + inerciaLateral * 0.42f;
        y -= golpeAterrizaje * 0.026f;
        pitch += retrocesoPitch * 0.04f;

        float inspeccionAlcanceMano = 0f;
        float inspeccionGiroMano = 0f;
        if (inspeccionando && !recargando && factorApuntado < 0.08f && !interactuandoBomba
                && tiempoAtaqueCuchillo <= 0f) {
            tiempoInspeccion += dt;
            if (tiempoInspeccion >= duracionInspeccion) {
                inspeccionando = false;
                tiempoInspeccion = 0f;
            } else {
                float p = tiempoInspeccion / duracionInspeccion;
                float entrada = smooth(tramo(p, 0f, 0.16f));
                float salida = 1f - smooth(tramo(p, 0.82f, 1f));
                float marco = entrada * salida;
                float faseA = campana(p, 0.16f, 0.48f);
                float faseB = campana(p, 0.46f, 0.78f);
                inspeccionAlcanceMano = faseA * 0.75f - faseB * 0.35f;
                inspeccionGiroMano = faseA * 0.30f - faseB * 0.22f;
                float signo = varianteInspeccion == 0 ? 1f : -1f;
                x += -0.065f * marco + 0.035f * (faseA - faseB) * signo;
                y += 0.055f * marco + 0.018f * faseB;
                z += 0.018f * faseA;
                pitch += 0.18f * faseA - 0.15f * faseB;
                yaw += signo * (0.48f * faseA - 0.36f * faseB);
                roll += signo * (-0.62f * faseA + 0.44f * faseB);
            }
        }

        if (tiempoAtaqueCuchillo > 0f && perfil.tipo == TIPO_CUCHILLO) {
            float p = 1f - tiempoAtaqueCuchillo / duracionAtaqueCuchillo;
            float preparar = campana(p, 0f, 0.30f);
            float golpe = campana(p, 0.25f, 0.72f);
            float recuperar = campana(p, 0.68f, 1f);
            float direccion = (comboCuchillo & 1) == 0 ? 1f : -1f;
            x += direccion * (golpe * (ataqueFuerteCuchillo ? 0.12f : 0.095f) - preparar * 0.035f);
            y += golpe * 0.025f - preparar * 0.025f;
            z += golpe * (ataqueFuerteCuchillo ? 0.19f : 0.13f);
            pitch += golpe * (ataqueFuerteCuchillo ? 0.52f : 0.28f) - preparar * 0.16f;
            yaw += direccion * golpe * (ataqueFuerteCuchillo ? 0.42f : 0.62f);
            roll += direccion * (golpe * 0.72f + recuperar * 0.55f - preparar * 0.22f);
        }

        if (tiempoLanzamientoGranada > 0f && perfil.tipo == TIPO_GRANADA) {
            float p = 1f - tiempoLanzamientoGranada / DURACION_LANZAMIENTO_GRANADA;
            float preparar = smooth(tramo(p, 0.00f, 0.34f));
            float soltar = campana(p, 0.30f, 0.72f);
            float recuperar = smooth(tramo(p, 0.68f, 1.00f));
            x += 0.035f * preparar - 0.10f * soltar + 0.055f * recuperar;
            y += -0.035f * preparar + 0.065f * soltar - 0.025f * recuperar;
            z += -0.035f * preparar + 0.12f * soltar;
            pitch += -0.18f * preparar + 0.58f * soltar - 0.12f * recuperar;
            yaw += -0.12f * preparar + 0.24f * soltar;
            roll += 0.18f * preparar - 0.42f * soltar + 0.12f * recuperar;
        }

        if (interactuandoBomba) {
            float p = clamp01(ratioBomba);
            float tecla = FastMath.abs(FastMath.sin(p * FastMath.TWO_PI * 6f));
            x = -0.055f;
            y = -0.125f - tecla * 0.012f;
            z = 0.345f;
            pitch = -0.40f + tecla * 0.065f;
            yaw = 0.06f + FastMath.cos(p * FastMath.TWO_PI * 2f) * 0.035f;
            roll = tecla * 0.045f;
        }

        Vector3f posicionFinal = posCam.add(rotCam.mult(new Vector3f(x, y, z)));
        nodoArma.setLocalTranslation(posicionFinal);
        Quaternion giroFinal = new Quaternion().fromAngles(pitch, yaw, roll);
        nodoArma.setLocalRotation(rotCam.mult(giroFinal));

        if (nodoModeloDetalle != null) {
            nodoModeloDetalle.setCullHint(interactuandoBomba ? Spatial.CullHint.Always : Spatial.CullHint.Inherit);
        }
        if (nodoDispositivoC4 != null) {
            nodoDispositivoC4.setCullHint(interactuandoBomba ? Spatial.CullHint.Inherit : Spatial.CullHint.Always);
        }

        // Mecánica secundaria: desplazamientos relativos a la pose importada.
        float cerrojo = perfil.cerrojo ? impulsoCerrojo : 0f;
        aplicarParte(nodoCorredera, new Vector3f(0f, 0f, -0.035f * cerrojo), Quaternion.IDENTITY);
        aplicarParte(nodoCerrojo, new Vector3f(0f, 0f, -0.050f * Math.max(cerrojo, accionar)), Quaternion.IDENTITY);
        aplicarParte(nodoPalanca, new Vector3f(0f, 0f, -0.060f * Math.max(cerrojo, accionar)),
                new Quaternion().fromAngles(0f, 0f, -0.20f * Math.max(cerrojo, accionar)));

        float cargadorFuera = perfil.cargador ? extraer : 0f;
        Vector3f cargadorOffset = new Vector3f(0f, -0.085f * cargadorFuera + 0.018f * insertar,
                -0.018f * cargadorFuera);
        Quaternion giroCargador = new Quaternion().fromAngles(0.16f * cargadorFuera, 0f, -0.12f * cargadorFuera);
        aplicarParte(nodoCargador, cargadorOffset, giroCargador);
        // La mano de apoyo abandona el guardamanos, busca el brocal,
        // acompaña el cargador y vuelve a cerrar el agarre al terminar.
        aplicarParte(nodoManoApoyo,
                new Vector3f(0.014f * (extraer + insertar) - 0.018f * inspeccionAlcanceMano,
                        -0.070f * extraer - 0.034f * insertar
                                + 0.012f * FastMath.sin(faseRespiracion) * (1f - intensidadMovimiento),
                        -0.108f * extraer - 0.082f * insertar
                                + 0.018f * accionar + 0.012f * inspeccionAlcanceMano),
                new Quaternion().fromAngles(
                        0.52f * extraer + 0.24f * insertar + inspeccionGiroMano,
                        0.10f * (extraer + insertar),
                        -0.26f * extraer + 0.18f * insertar - inspeccionGiroMano * 0.65f));
        aplicarParte(nodoCodoApoyo, Vector3f.ZERO,
                new Quaternion().fromAngles(
                        0.34f * extraer - 0.20f * insertar + 0.08f * accionar
                                + 0.06f * carrera + 0.04f * FastMath.sin(faseMovimiento) * intensidadMovimiento,
                        0.10f * (extraer - insertar),
                        -0.12f * extraer + 0.08f * insertar));
        aplicarParte(nodoHombroApoyo, Vector3f.ZERO,
                new Quaternion().fromAngles(
                        -0.18f * extraer + 0.10f * insertar + 0.05f * carrera,
                        -0.08f * extraer + 0.04f * insertar,
                        0.06f * extraer - 0.04f * insertar));
        aplicarParte(nodoCodoFuerte, Vector3f.ZERO,
                new Quaternion().fromAngles(0.035f * carrera + 0.025f * FastMath.sin(faseMovimiento) * intensidadMovimiento
                        + 0.10f * retrocesoPitch,
                        0f, -0.025f * intensidadMovimiento + 0.045f * retrocesoRoll));
        aplicarParte(nodoDedoGatilloFuerte, Vector3f.ZERO,
                new Quaternion().fromAngles(-0.22f * impulsoGatillo, 0f, 0f));
        aplicarParte(nodoGatillo, Vector3f.ZERO,
                new Quaternion().fromAngles(-0.08f * (impulsoCerrojo > 0f ? impulsoCerrojo : 0f), 0f, 0f));

        // Los dedos ya no son una única pieza rígida: se flexionan por separado
        // al soltar, buscar, encajar y asegurar el cargador.
        float abrirMano = clamp01(extraer * 1.10f + insertar * 0.22f);
        float cerrarMano = clamp01(insertar * 0.82f + accionar * 0.45f);
        for (int i = 0; i < dedosApoyo.length; i++) {
            float dedoPeso = 0.72f + i * 0.085f;
            float curl = FastMath.clamp(0.10f + abrirMano * 0.10f
                    + cerrarMano * 0.62f * dedoPeso, 0f, 0.82f);
            aplicarParte(dedosApoyo[i], Vector3f.ZERO,
                    new Quaternion().fromAngles(-curl, 0f, (i - 1.5f) * 0.025f * abrirMano));
            float distalCurl = 0.18f + curl * 0.72f;
            aplicarParte(falangesDistalesApoyo[i], Vector3f.ZERO,
                    new Quaternion().fromAngles(-distalCurl, 0f, 0f));
        }
        if (pulgarApoyo != null) {
            float pinza = clamp01(extraer * 0.25f + insertar * 0.95f);
            aplicarParte(pulgarApoyo, Vector3f.ZERO,
                    new Quaternion().fromAngles(-0.22f - pinza * 0.42f,
                            0.12f + pinza * 0.26f, -0.24f - pinza * 0.30f));
        }
        if (nodoHoja != null && perfil.tipo == TIPO_CUCHILLO && tiempoAtaqueCuchillo > 0f) {
            float p = 1f - tiempoAtaqueCuchillo / duracionAtaqueCuchillo;
            float giro = campana(p, 0.62f, 0.98f) * (ataqueFuerteCuchillo ? 1.4f : 0.95f);
            aplicarParte(nodoHoja, Vector3f.ZERO, new Quaternion().fromAngles(0f, 0.25f * giro, giro));
        } else {
            aplicarParte(nodoHoja, Vector3f.ZERO, Quaternion.IDENTITY);
        }
    }
}