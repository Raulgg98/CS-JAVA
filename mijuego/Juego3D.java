package com.mijuego;

import java.awt.DisplayMode;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ThreadLocalRandom;
import com.jme3.app.SimpleApplication;
import com.jme3.bullet.BulletAppState;
import com.jme3.bullet.collision.shapes.CapsuleCollisionShape;
import com.jme3.bullet.control.CharacterControl;
import com.jme3.collision.CollisionResult;
import com.jme3.collision.CollisionResults;
import com.jme3.input.KeyInput;
import com.jme3.input.MouseInput;
import com.jme3.input.controls.ActionListener;
import com.jme3.input.controls.AnalogListener;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.input.controls.MouseAxisTrigger;
import com.jme3.input.controls.MouseButtonTrigger;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Ray;
import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.network.Client;
import com.jme3.network.Message;
import com.jme3.network.MessageListener;
import com.jme3.network.Network;
import com.jme3.scene.Geometry;
import com.jme3.scene.Mesh;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.VertexBuffer;
import com.jme3.scene.shape.Box;
import com.jme3.scene.shape.Quad;
import com.jme3.scene.shape.Sphere;
import com.jme3.system.AppSettings;
import com.jme3.util.BufferUtils;

public class Juego3D extends SimpleApplication implements ActionListener, AnalogListener, MessageListener<Client>,
        GestorGranadas.EventosCombateListener, GestorRondas.EventosRondaListener, TiendaUI.AccionesTiendaListener,
        MenuPrincipalUI.AccionesMenuListener, MenuPausaUI.AccionesPausaListener,
        GestorObjetosSuelo.EventoRecogidaListener, LobbyPersonalizadaUI.AccionesLobbyListener {

    private BulletAppState motorFisicas;
    private CharacterControl jugador;
    private final Vector3f direccionCaminar = new Vector3f();
    private final Vector3f velocidadHorizontalActual = new Vector3f();
    private boolean izquierda = false, derecha = false, adelante = false, atras = false;

    private boolean teclaSigiloPresionada = false;
    private boolean sprintPresionado = false;
    private boolean sprintActivo = false;
    private boolean agachado = false;
    private float alturaOjosActual = 0.80f;
    private float energiaSprint = 100f;
    private boolean sprintAgotado = false;

    private boolean mostrandoTabla = false;
    private boolean teclaInteractuarPresionada = false;
    private boolean jugadorTieneC4 = false;
    private float progresoBomba = 0f;
    private Node nodoBombaPlantada;
    private Geometry ledBombaPlantada;
    private boolean estadoLedC4Anterior = false;

    private Node mundoDisparable;
    private Node mapa;
    private Node nodoArma;
    private Geometry fogonazoArma;
    private Node nodoMiraFrancotirador;

    private SistemaAudioCS sistemaAudio;
    private GestorObjetosSuelo gestorObjetosSuelo;
    private GestorEfectosYCadaveres gestorEfectos;
    private float temporizadorPasos = 0f;
    private float temporizadorAvisoSuelo = 0f;

    private GestorGranadas gestorGranadas;
    private GestorRondas gestorRondas;
    private InterfazHUD hud;
    private MinimapaRadar minimapaRadar;
    private TiendaUI tienda;
    private MejorasGraficas mejorasGraficas;
    private AnimadorPrimeraPersona animadorArma;
    private SistemaProgresion sistemaProgresion;
    private ConfiguracionUsuario configUsuario;
    private SistemaSkinsYCajas sistemaCajas;

    // Menu Principal, Pausa, Lobby Personalizada e Inventario CS
    private ConfiguracionPartida configPartida;
    private InventarioJugador inventarioJugador;
    private MenuPrincipalUI menuPrincipal;
    private MenuPausaUI menuPausa;
    private LobbyPersonalizadaUI lobbyUI;
    private boolean enMenuPrincipal = true;
    private boolean enLobbyPersonalizada = false;
    private boolean enPausa = false;

    // Estado del jugador, Victoria, Estadisticas de Partida y Camara de muerte
    private int equipoJugador = ConstantesJuego.EQUIPO_TERRORISTA;
    private int miVida = 100;
    private boolean tieneCasco = false;
    private boolean tieneKitDefuse = false;
    private boolean jugadorVivo = true;
    private float tiempoReaparicionJugador = 0f;
    private float tiempoCamaraMuerte = 0f;
    private Vector3f posicionAsesinoMuerte = null;

    private int bajas = 0;
    private int muertesJugador = 0;
    private int headshotsPartida = 0;
    private int bajasCuchilloPartida = 0;
    private int objetivosBombaPartida = 0;
    private int rondasGanadasJugador = 0;
    private boolean victoriaPartidaActual = false;

    private int rachaSinMorir = 0;
    private int multiKillActual = 0;
    private float ventanaMultiKill = 0f;

    private int dinero = GestorRondas.DINERO_RONDA_PISTOLAS;
    private int nivelGunGameJugador = 0;
    private boolean mostrandoVictoriaPartida = false;
    private float tiempoVictoriaPartida = 0f;

    // Memoria para Recompra rapida [F1]
    private int ultimoPrincipalComprado = -1;
    private int ultimaPistolaComprada = -1;
    private boolean comproBlindajeAnterior = false;
    private boolean comproKitAnterior = false;
    private final int[] ultimasGranadasCompradas = new int[4];

    // Armas, Spray Pattern, Cambio Rapido [Q] e Inspeccion [F]
    private int armaActual = 0;
    private int armaAnterior = -1;
    private int slotPistola = 0;
    private int slotPrincipal = -1;
    private int granadaSeleccionada = ConstantesJuego.GRANADA_FRAG;
    private final int[] inventarioGranadas = new int[4];
    private final boolean[] armasCompradas = new boolean[Arsenal.ARSENAL.length];
    private final int[] balasPorArma = new int[Arsenal.ARSENAL.length];
    private final int[] balasReservaPorArma = new int[Arsenal.ARSENAL.length];

    private boolean recargando = false;
    private float tiempoRecarga = 0f;
    private float enfriamientoDisparo = 0f;
    private float enfriamientoRuedaArma = 0f;
    private boolean gatilloPresionado = false;
    private float retrocesoArma = 0f;
    private int disparosConsecutivos = 0;
    private float tiempoDesdeUltimoDisparo = 0f;
    private float animacionCuchillo = 0f;
    private float tiempoFogonazo = 0f;
    private float temblorCamara = 0f;
    private boolean apuntando = false;
    private float fovActual = 45f;
    private boolean siguientePistolaIzquierda = false;

    private MapaBase mapaActual;
    private int idMapaActual = -1;
    private static final int TOTAL_MAPAS = 5;

    private final List<Bot> listaBots = new ArrayList<Bot>();
    private int contadorIdBots = 1;

    private Client conexion;
    private final Map<Integer, Node> otrosJugadores = new HashMap<Integer, Node>();
    private final AnimadorPersonajes3D animadorRemotos = new AnimadorPersonajes3D();
    private float temporizadorRed = 0f;

    public static void main(String[] args) {
        ConfiguracionUsuario preferenciasInicio = new ConfiguracionUsuario();
        Juego3D app = new Juego3D();

        AppSettings cfg = new AppSettings(true);
        cfg.setTitle("Tactical Strike 3D");
        GraphicsDevice monitor = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        DisplayMode modo = monitor.getDisplayMode();
        // Perfil de bajo consumo para Intel UHD + 8 GB RAM compartida.
        // 960x540 reduce aproximadamente un 44% los pixeles frente a 1280x720.
        // Se usa ventana para no depender de que el monitor anuncie ese modo
        // como resolucion fullscreen soportada.
        float escalaRender = Math.min(1f, Math.min(
                960f / modo.getWidth(),
                540f / modo.getHeight()
        ));
        int anchoRender = Math.max(640, Math.round(modo.getWidth() * escalaRender));
        int altoRender = Math.max(360, Math.round(modo.getHeight() * escalaRender));
        if (preferenciasInicio.isPantallaCompleta()) {
            cfg.setResolution(modo.getWidth(), modo.getHeight());
        } else {
            cfg.setResolution(anchoRender, altoRender);
        }
        cfg.setFrequency(modo.getRefreshRate());
        cfg.setBitsPerPixel(modo.getBitDepth());
        cfg.setFullscreen(preferenciasInicio.isPantallaCompleta());
        cfg.setSamples(0);
        // Evita que VSync fuerce saltos de 60 a 30 FPS cuando no se alcanza el refresco.
        cfg.setVSync(false);
        cfg.setFrameRate(60);

        app.setSettings(cfg);
        app.setShowSettings(false);
        app.setPauseOnLostFocus(false);
        app.start();
    }

    @Override
    public void simpleInitApp() {
        setDisplayFps(true);
        setDisplayStatView(false);

        if (inputManager.hasMapping(INPUT_MAPPING_EXIT)) {
            inputManager.deleteMapping(INPUT_MAPPING_EXIT);
        }
        if (inputManager.hasMapping("FLYCAM_ZoomIn")) {
            inputManager.deleteMapping("FLYCAM_ZoomIn");
        }
        if (inputManager.hasMapping("FLYCAM_ZoomOut")) {
            inputManager.deleteMapping("FLYCAM_ZoomOut");
        }

        motorFisicas = new BulletAppState();
        stateManager.attach(motorFisicas);
        flyCam.setMoveSpeed(0f);
        flyCam.setZoomSpeed(0f);

        configurarLuces();

        mundoDisparable = new Node("MundoDisparable");
        rootNode.attachChild(mundoDisparable);

        RedUtil.leerConfiguracionRed();
        sistemaAudio = new SistemaAudioCS();
        gestorObjetosSuelo = new GestorObjetosSuelo(assetManager, rootNode, mundoDisparable);
        gestorEfectos = new GestorEfectosYCadaveres(assetManager, rootNode);
        sistemaProgresion = new SistemaProgresion();
        configUsuario = new ConfiguracionUsuario();
        sistemaCajas = new SistemaSkinsYCajas();
        sistemaCajas.sincronizarConNivel(sistemaProgresion.getNivel());
        gestorGranadas = new GestorGranadas(assetManager, motorFisicas, rootNode, this);
        hud = new InterfazHUD(assetManager, guiFont, guiNode, settings);
        hud.aplicarConfiguracionMira(configUsuario);
        if (mejorasGraficas != null) {
            mejorasGraficas.setSombrasActivas(configUsuario.isSombrasActivas());
        }
        flyCam.setRotationSpeed(configUsuario.getSensibilidadRaton());
        minimapaRadar = new MinimapaRadar(assetManager, guiFont, guiNode, settings);
        tienda = new TiendaUI(assetManager, guiFont, guiNode, settings, this);
        gestorRondas = new GestorRondas(this);

        hud.actualizarProgresion(sistemaProgresion);

        configPartida = new ConfiguracionPartida();
        inventarioJugador = new InventarioJugador();

        inicializarModeloArma();
        inicializarModeloBombaC4();
        inicializarMiraFrancotirador();

        CapsuleCollisionShape capsulaJugador = new CapsuleCollisionShape(0.5f, 1.8f, 1);
        jugador = new CharacterControl(capsulaJugador, 0.35f);
        jugador.setJumpSpeed(15.5f);
        jugador.setFallSpeed(30f);
        jugador.setGravity(30f);
        motorFisicas.getPhysicsSpace().add(jugador);

        menuPrincipal = new MenuPrincipalUI(assetManager, guiFont, guiNode, settings, this);
        menuPrincipal.vincularSistemas(configUsuario, sistemaCajas, inventarioJugador);
        menuPausa = new MenuPausaUI(assetManager, guiFont, guiNode, settings, this);
        lobbyUI = new LobbyPersonalizadaUI(assetManager, guiFont, guiNode, settings, this);
        cambiarMapa(java.util.concurrent.ThreadLocalRandom.current().nextInt(TOTAL_MAPAS));
        sincronizarMenuPrincipalUI();

        configurarControles();
        entrarEnMenuPrincipal();
    }

    private void sincronizarMenuPrincipalUI() {
        if (menuPrincipal == null) {
            return;
        }
        int mapaIdx = (idMapaActual >= 0) ? idMapaActual : 0;
        int skinIdx = (inventarioJugador != null) ? inventarioJugador.getSkinArma(armaActual) : 0;
        int cuchIdx = (inventarioJugador != null) ? inventarioJugador.getCuchilloEquipado() : 0;
        int botsCfg = (configPartida != null) ? configPartida.getCantidadBots() : 5;
        int diffCfg = (configPartida != null) ? configPartida.getDificultad() : ConfiguracionPartida.DIFICULTAD_TACTICO;
        int modoCfg = (configPartida != null) ? configPartida.getModoJuego() : ConfiguracionPartida.MODO_COMPETITIVO;

        menuPrincipal.sincronizarAjustes(mapaIdx, modoCfg, botsCfg, diffCfg, skinIdx, cuchIdx);
        if (sistemaProgresion != null) {
            menuPrincipal.sincronizarProgresion(
                sistemaProgresion.getNivel(),
                sistemaProgresion.getNombreRango(),
                sistemaProgresion.getProgresoNivel(),
                sistemaProgresion.getPuntosRP(),
                sistemaProgresion.getNombreRangoCompetitivo(),
                sistemaProgresion.getProgresoRangoCompetitivo(),
                sistemaProgresion.getColorRangoCompetitivo(),
                sistemaProgresion.getSkinDesbloqueadaMaxima(),
                sistemaProgresion.getCuchilloDesbloqueadoMaximo()
            );
        }
    }

    private void sumarDinero(int cantidad) {
        if (cantidad == 0) return;
        int tope = configPartida.tieneC4() ? GestorRondas.DINERO_MAXIMO_CS : 99999;
        dinero = Math.max(0, Math.min(tope, dinero + cantidad));
    }

    private boolean esPistola(int idxArma) {
        if (idxArma < 0 || idxArma >= Arsenal.ARSENAL.length) return false;
        return Arsenal.ARSENAL[idxArma].categoria == 0;
    }

    private boolean esFrancotirador(int idxArma) {
        if (idxArma < 0 || idxArma >= Arsenal.ARSENAL.length) return false;
        Arsenal.Arma a = Arsenal.ARSENAL[idxArma];
        String nombre = a.nombre.toLowerCase();
        return a.categoria == 3
            || nombre.contains("awp")
            || nombre.contains("francotirador")
            || nombre.contains("sniper")
            || nombre.contains("scout")
            || nombre.contains("ssg");
    }

    private boolean esRifleConMira(int idxArma) {
        if (idxArma < 0 || idxArma >= Arsenal.ARSENAL.length) return false;
        Arsenal.Arma a = Arsenal.ARSENAL[idxArma];
        return a.categoria == 2 && Arsenal.permiteApuntar(idxArma);
    }

    private float obtenerVelocidadMaximaArmaActual() {
        float multArma = (armaActual >= 0 && armaActual < Arsenal.ARSENAL.length)
            ? Arsenal.ARSENAL[armaActual].multiplicadorVelocidad
            : 1.04f;
        return 0.285f * multArma;
    }

    private void inicializarMiraFrancotirador() {
        nodoMiraFrancotirador = new Node("MiraFrancotirador");
        float w = settings.getWidth();
        float h = settings.getHeight();
        float cx = w * 0.5f;
        float cy = h * 0.5f;
        float radioLente = h * 0.43f;
        float radioExterior = Math.max(w, h) * 1.5f;

        int segmentos = 72;
        float[] vertices = new float[segmentos * 6 * 3];
        int v = 0;
        for (int i = 0; i < segmentos; i++) {
            float a0 = FastMath.TWO_PI * i / segmentos;
            float a1 = FastMath.TWO_PI * (i + 1) / segmentos;

            float ix0 = cx + FastMath.cos(a0) * radioLente;
            float iy0 = cy + FastMath.sin(a0) * radioLente;
            float ox0 = cx + FastMath.cos(a0) * radioExterior;
            float oy0 = cy + FastMath.sin(a0) * radioExterior;

            float ix1 = cx + FastMath.cos(a1) * radioLente;
            float iy1 = cy + FastMath.sin(a1) * radioLente;
            float ox1 = cx + FastMath.cos(a1) * radioExterior;
            float oy1 = cy + FastMath.sin(a1) * radioExterior;

            vertices[v++] = ix0; vertices[v++] = iy0; vertices[v++] = 1f;
            vertices[v++] = ox0; vertices[v++] = oy0; vertices[v++] = 1f;
            vertices[v++] = ox1; vertices[v++] = oy1; vertices[v++] = 1f;

            vertices[v++] = ix0; vertices[v++] = iy0; vertices[v++] = 1f;
            vertices[v++] = ox1; vertices[v++] = oy1; vertices[v++] = 1f;
            vertices[v++] = ix1; vertices[v++] = iy1; vertices[v++] = 1f;
        }

        Mesh mallaLente = new Mesh();
        mallaLente.setBuffer(VertexBuffer.Type.Position, 3, BufferUtils.createFloatBuffer(vertices));
        mallaLente.updateBound();

        Geometry geoLente = new Geometry("LenteNegroSniper", mallaLente);
        Material matNegro = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        matNegro.setColor("Color", ColorRGBA.Black);
        geoLente.setMaterial(matNegro);
        nodoMiraFrancotirador.attachChild(geoLente);

        Geometry lineaH = new Geometry("SniperLineaH", new Quad(radioLente * 2f, 2f));
        lineaH.setMaterial(matNegro);
        lineaH.setLocalTranslation(cx - radioLente, cy - 1f, 2f);
        nodoMiraFrancotirador.attachChild(lineaH);

        Geometry lineaV = new Geometry("SniperLineaV", new Quad(2f, radioLente * 2f));
        lineaV.setMaterial(matNegro);
        lineaV.setLocalTranslation(cx - 1f, cy - radioLente, 2f);
        nodoMiraFrancotirador.attachChild(lineaV);

        float[] distancias = {60f, 120f, 180f};
        for (int i = 0; i < distancias.length; i++) {
            float d = distancias[i];
            float[] signos = {-1f, 1f};
            for (float s : signos) {
                Geometry tickH = new Geometry("TickH_" + i + "_" + s, new Quad(2f, 10f));
                tickH.setMaterial(matNegro);
                tickH.setLocalTranslation(cx + s * d - 1f, cy - 5f, 2f);
                nodoMiraFrancotirador.attachChild(tickH);

                Geometry tickV = new Geometry("TickV_" + i + "_" + s, new Quad(10f, 2f));
                tickV.setMaterial(matNegro);
                tickV.setLocalTranslation(cx - 5f, cy + s * d - 1f, 2f);
                nodoMiraFrancotirador.attachChild(tickV);
            }
        }

        Geometry puntoCentro = new Geometry("PuntoRojoSniper", new Quad(4f, 4f));
        Material matRojo = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        matRojo.setColor("Color", ColorRGBA.Red);
        puntoCentro.setMaterial(matRojo);
        puntoCentro.setLocalTranslation(cx - 2f, cy - 2f, 3f);
        nodoMiraFrancotirador.attachChild(puntoCentro);

        nodoMiraFrancotirador.setCullHint(Spatial.CullHint.Always);
        guiNode.attachChild(nodoMiraFrancotirador);
    }

    private void inicializarModeloArma() {
        nodoArma = new Node("NodoArma");
        rootNode.attachChild(nodoArma);

        Sphere esferaFogonazo = new Sphere(6, 6, 0.08f);
        fogonazoArma = new Geometry("Fogonazo", esferaFogonazo);
        Material matFogonazo = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        matFogonazo.setColor("Color", new ColorRGBA(1f, 0.85f, 0.2f, 1f));
        fogonazoArma.setMaterial(matFogonazo);
        fogonazoArma.setCullHint(Spatial.CullHint.Always);
    }

    private void inicializarModeloBombaC4() {
        nodoBombaPlantada = ModelosDetallados.crearModeloC4(assetManager, true);
        Spatial ledSpatial = nodoBombaPlantada.getChild("LedC4");
        if (ledSpatial instanceof Geometry) {
            ledBombaPlantada = (Geometry) ledSpatial;
        } else {
            ledBombaPlantada = new Geometry("LedC4", new Box(0.035f, 0.02f, 0.035f));
            Material matLed = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
            matLed.setColor("Color", ColorRGBA.Red);
            ledBombaPlantada.setMaterial(matLed);
            ledBombaPlantada.setLocalTranslation(0f, 0.14f, 0f);
            nodoBombaPlantada.attachChild(ledBombaPlantada);
        }
        nodoBombaPlantada.setCullHint(Spatial.CullHint.Always);
        rootNode.attachChild(nodoBombaPlantada);
    }


    private void configurarLuces() {
        mejorasGraficas = new MejorasGraficas();
        mejorasGraficas.inicializar(assetManager, rootNode, viewPort);
        animadorArma = new AnimadorPrimeraPersona(assetManager, rootNode);
    }

    private void entrarEnMenuPrincipal() {
        enMenuPrincipal = true;
        enLobbyPersonalizada = false;
        enPausa = false;
        mostrandoVictoriaPartida = false;
        apuntando = false;
        disparosConsecutivos = 0;
        retrocesoArma = 0f;
        velocidadHorizontalActual.set(Vector3f.ZERO);
        fovActual = 45f;
        if (nodoMiraFrancotirador != null) {
            nodoMiraFrancotirador.setCullHint(Spatial.CullHint.Always);
        }
        cerrarTienda();
        menuPausa.cerrar();
        if (lobbyUI != null) {
            lobbyUI.ocultar();
        }
        hud.ocultarAnimacionVictoria();
        hud.setVisible(false);
        if (minimapaRadar != null) {
            minimapaRadar.setVisible(false);
        }
        nodoArma.setCullHint(Spatial.CullHint.Always);
        nodoBombaPlantada.setCullHint(Spatial.CullHint.Always);

        limpiarTodosLosBots();
        gestorGranadas.limpiarTodoRonda();
        if (gestorObjetosSuelo != null) gestorObjetosSuelo.limpiarTodo();
        if (gestorEfectos != null) gestorEfectos.limpiarTodo();

        for (Node nodoRemoto : otrosJugadores.values()) {
            if (nodoRemoto != null) {
                mundoDisparable.detachChild(nodoRemoto);
            }
        }
        otrosJugadores.clear();
        animadorRemotos.limpiarTodo();

        if (conexion != null && conexion.isConnected()) {
            conexion.close();
            conexion = null;
        }

        flyCam.setEnabled(false);
        inputManager.setCursorVisible(true);
        sincronizarMenuPrincipalUI();
        menuPrincipal.volverAInicio();
        menuPrincipal.setVisible(true);
    }

    private void limpiarTodosLosBots() {
        for (Bot b : listaBots) {
            gestorGranadas.limpiarBot(b.getId());
            b.eliminar(motorFisicas, mundoDisparable);
        }
        listaBots.clear();
        contadorIdBots = 1;
    }

    @Override
    public void alIniciarPartidaRapida() {
        enMenuPrincipal = false;
        enLobbyPersonalizada = false;
        enPausa = false;
        mostrandoVictoriaPartida = false;
        armaAnterior = -1;
        disparosConsecutivos = 0;
        retrocesoArma = 0f;
        velocidadHorizontalActual.set(Vector3f.ZERO);
        if (sistemaProgresion != null) {
            sistemaProgresion.limpiarUltimoResultadoPartida();
        }
        hud.ocultarAnimacionVictoria();
        menuPrincipal.setVisible(false);
        if (lobbyUI != null) {
            lobbyUI.ocultar();
        }
        menuPausa.cerrar();
        hud.setVisible(true);
        hud.actualizarProgresion(sistemaProgresion);
        if (minimapaRadar != null) {
            minimapaRadar.setVisible(true);
        }

        flyCam.setEnabled(true);
        inputManager.setCursorVisible(false);

        equipoJugador = configPartida.getEquipoInicial();
        bajas = 0;
        muertesJugador = 0;
        headshotsPartida = 0;
        bajasCuchilloPartida = 0;
        objetivosBombaPartida = 0;
        rondasGanadasJugador = 0;
        victoriaPartidaActual = false;

        rachaSinMorir = 0;
        multiKillActual = 0;
        ventanaMultiKill = 0f;
        nivelGunGameJugador = 0;
        tieneCasco = false;
        tieneKitDefuse = false;
        dinero = configPartida.tieneC4() ? GestorRondas.DINERO_RONDA_PISTOLAS : 8000;
        jugadorVivo = false;

        ultimoPrincipalComprado = -1;
        ultimaPistolaComprada = -1;
        comproBlindajeAnterior = false;
        comproKitAnterior = false;
        for (int i = 0; i < 4; i++) ultimasGranadasCompradas[i] = 0;

        if (configPartida.isIntentarMultijugador()) {
            conectarAlServidor();
        }
        if (conexion != null && conexion.isConnected()) {
            if (idMapaActual != 0) {
                cambiarMapa(0);
            }
        } else if (idMapaActual < 0) {
            elegirMapaAleatorio();
        }

        limpiarTodosLosBots();
        int totalBots = configPartida.getCantidadBotsEfectiva();
        for (int i = 0; i < totalBots; i++) {
            anadirBotEquilibrado();
        }

        gestorRondas.iniciarPartida(configPartida.getModoJuego());
    }

    @Override
    public void alAbrirLobbyMultijugador() {
        conectarAlServidor();
        boolean conectado = (conexion != null && conexion.isConnected());
        menuPrincipal.abrirPantallaLobbyBrowser(
            conectado ? "Conectado al servidor. Crea o unete a una sala." : "Sin conexion TCP activa al servidor."
        );
        if (conectado) {
            conexion.send(new MsgLobbyAccion(MsgLobbyAccion.LISTAR, -1, "", "Peke", 0, 0, 0));
        }
    }

    @Override
    public void alCrearSalaLobby(String nombreSala, int idMapa, int modoJuego, int cantidadBots) {
        conectarAlServidor();
        if (conexion != null && conexion.isConnected()) {
            menuPrincipal.setEstadoRed("Creando sala...");
            conexion.send(new MsgLobbyAccion(MsgLobbyAccion.CREAR, -1, nombreSala, "Peke", idMapa, modoJuego, cantidadBots));
        } else {
            menuPrincipal.setEstadoRed("No se pudo conectar al servidor.");
        }
    }

    @Override
    public void alUnirseSalaLobby(int idSala) {
        conectarAlServidor();
        if (conexion != null && conexion.isConnected()) {
            conexion.send(new MsgLobbyAccion(MsgLobbyAccion.UNIRSE, idSala, "", "Peke", 0, 0, 0));
        } else {
            menuPrincipal.setEstadoRed("No se pudo conectar al servidor.");
        }
    }

    @Override
    public void alRefrescarSalasLobby() {
        if (conexion != null && conexion.isConnected()) {
            conexion.send(new MsgLobbyAccion(MsgLobbyAccion.LISTAR, -1, "", "Peke", 0, 0, 0));
        } else {
            conectarAlServidor();
            if (conexion != null && conexion.isConnected()) {
                conexion.send(new MsgLobbyAccion(MsgLobbyAccion.LISTAR, -1, "", "Peke", 0, 0, 0));
            }
        }
    }

    @Override
    public void alCambiarEquipoLobby() {
        if (conexion != null && conexion.isConnected()) {
            conexion.send(new MsgLobbyAccion(MsgLobbyAccion.CAMBIAR_EQUIPO, -1, "", "Peke", 0, 0, 0));
        }
    }

    @Override
    public void alConfigurarLobby(int idMapa, int modoJuego, int cantidadBots) {
        if (conexion != null && conexion.isConnected()) {
            conexion.send(new MsgLobbyAccion(MsgLobbyAccion.CONFIGURAR, -1, "", "Peke", idMapa, modoJuego, cantidadBots));
        }
    }

    @Override
    public void alIniciarPartidaDesdeLobby() {
        if (conexion != null && conexion.isConnected()) {
            conexion.send(new MsgLobbyAccion(MsgLobbyAccion.INICIAR, -1, "", "Peke", 0, 0, 0));
        } else {
            alIniciarPartidaRapida();
        }
    }

    @Override
    public void alSalirLobbyAInicio() {
        if (conexion != null && conexion.isConnected()) {
            conexion.send(new MsgLobbyAccion(MsgLobbyAccion.SALIR, -1, "", "Peke", 0, 0, 0));
        }
    }

    @Override
    public void alCambiarMapaSeleccionado(int nuevoMapa) {
        cambiarMapa(nuevoMapa);
        sincronizarMenuPrincipalUI();
    }

    @Override
    public void alCambiarModoSeleccionado(int nuevoModo) {
        configPartida.setModoJuego(nuevoModo);
        sincronizarMenuPrincipalUI();
    }

    @Override
    public void alCambiarBotsSeleccionados(int nuevaCantidad) {
        configPartida.setCantidadBots(nuevaCantidad);
        sincronizarMenuPrincipalUI();
    }

    @Override
    public void alCambiarDificultadSeleccionada(int nuevaDificultad) {
        configPartida.setDificultad(nuevaDificultad);
        sincronizarMenuPrincipalUI();
    }

    @Override
    public void alCambiarSkinArma(int indiceArma, int nuevaSkin) {
        if (inventarioJugador == null) return;
        int idx = (indiceArma >= 0 && indiceArma < Arsenal.ARSENAL.length) ? indiceArma : armaActual;
        inventarioJugador.setSkinArma(idx, nuevaSkin);
        if (!enMenuPrincipal && idx == armaActual) {
            reconstruirModeloArmaActual();
        }
    }

    @Override
    public void alCambiarSkinSeleccionada(int nuevaSkin) {
        alCambiarSkinArma(armaActual, nuevaSkin);
    }

    @Override
    public void alCambiarArmaFavorita(int indiceArma) {
        if (inventarioJugador == null || indiceArma < 0 || indiceArma >= Arsenal.ARSENAL.length) return;
        Arsenal.Arma a = Arsenal.ARSENAL[indiceArma];
        if (a == null) return;
        boolean paraT = (a.equipoExclusivo == 0 || a.equipoExclusivo == ConstantesJuego.EQUIPO_TERRORISTA);
        boolean paraCT = (a.equipoExclusivo == 0 || a.equipoExclusivo == ConstantesJuego.EQUIPO_ANTITERRORISTA);
        if (a.categoria == 0) {
            if (paraT) inventarioJugador.setPistolaInicial(ConstantesJuego.EQUIPO_TERRORISTA, indiceArma);
            if (paraCT) inventarioJugador.setPistolaInicial(ConstantesJuego.EQUIPO_ANTITERRORISTA, indiceArma);
        } else {
            if (paraT) inventarioJugador.setArmaFavorita(ConstantesJuego.EQUIPO_TERRORISTA, indiceArma);
            if (paraCT) inventarioJugador.setArmaFavorita(ConstantesJuego.EQUIPO_ANTITERRORISTA, indiceArma);
        }
    }

    @Override
    public void alCambiarCuchilloSeleccionado(int nuevoCuchillo) {
        inventarioJugador.setCuchilloEquipado(nuevoCuchillo);
        if (!enMenuPrincipal) {
            reconstruirModeloArmaActual();
        }
    }

    @Override
    public void alAbrirControles() {
        // Gestionado internamente por MenuPrincipalUI
    }

    @Override
    public void alCambiarAjustes() {
        if (configUsuario != null) {
            if (flyCam != null) {
                flyCam.setRotationSpeed(configUsuario.getSensibilidadRaton());
            }
            if (hud != null) {
                hud.aplicarConfiguracionMira(configUsuario);
            }
            if (mejorasGraficas != null) {
                mejorasGraficas.setSombrasActivas(configUsuario.isSombrasActivas());
            }
            reaplicarTeclasConfiguradas();
        }
    }

    @Override
    public void alSolicitarRebindTecla(String accion) {
        if (menuPrincipal != null) {
            menuPrincipal.setTeclaEsperandoRebind(accion);
        }
    }

    @Override
    public void alAbrirCajaRuleta() {
        if (sistemaCajas != null && menuPrincipal != null && sistemaCajas.getCajasDisponibles() > 0) {
            List<SistemaSkinsYCajas.ItemRuleta> tirada = sistemaCajas.generarTiradaRuleta(38, 30);
            menuPrincipal.iniciarAnimacionRuleta(tirada, 30);
        }
    }

    @Override
    public void alSalirJuego() {
        stop();
    }

    private void alternarPausa() {
        if (enMenuPrincipal) return;
        if (tienda.estaAbierta()) {
            cerrarTienda();
            return;
        }
        if (!enPausa) {
            enPausa = true;
            gatilloPresionado = false;
            apuntando = false;
                velocidadHorizontalActual.set(Vector3f.ZERO);
            flyCam.setEnabled(false);
            inputManager.setCursorVisible(true);
            menuPausa.abrir();
        } else {
            alReanudarPartida();
        }
    }

    @Override
    public void alReanudarPartida() {
        enPausa = false;
        menuPausa.cerrar();
        flyCam.setEnabled(true);
        inputManager.setCursorVisible(false);
    }

    @Override
    public void alCambiarBandoDesdePausa() {
        alReanudarPartida();
        cambiarBandoJugador();
    }

    @Override
    public void alVolverMenuPrincipal() {
        entrarEnMenuPrincipal();
    }

    @Override
    public void alSalirDesdePausa() {
        stop();
    }

    private void conectarAlServidor() {
        try {
            if (conexion != null && conexion.isConnected()) return;
            RedUtil.registrarMensajes();
            RedUtil.ConfigRed cfg = RedUtil.leerConfiguracionRed();

            // Tercer parametro en -1: solo conexion TCP saliente (sin sockets UDP locales)
            conexion = Network.connectToServer(cfg.ip, cfg.puerto, -1);
            conexion.addMessageListener(
                    this,
                    MsgPosicion.class,
                    MsgDisparo.class,
                    MsgDesconexion.class,
                    MsgGranada.class,
                    MsgBombaC4.class,
                    MsgKillfeed.class,
                    MsgEstadoRonda.class,
                    MsgListaSalas.class,
                    MsgEstadoLobby.class,
                    MsgIniciarPartidaLobby.class
            );
            conexion.start();
            hud.mostrarAviso("Conectado online (TCP) a " + cfg.ip + ":" + cfg.puerto, ColorRGBA.Green);
        } catch (Exception e) {
            conexion = null;
            e.printStackTrace();
            hud.mostrarAviso("Error de conexion: " + e.getMessage(), ColorRGBA.Yellow);
        }
    }

    public void abrirPartidaPersonalizada() {
        enLobbyPersonalizada = true;
        menuPrincipal.setVisible(false);
        conectarAlServidor();
        int idConn = (conexion != null && conexion.isConnected()) ? conexion.getId() : -1;
        lobbyUI.mostrar(idConn, "Peke");
        if (conexion != null && conexion.isConnected()) {
            lobbyUI.setMensajeEstado("Conectado al servidor. Crea una sala o unete a una existente.", ColorRGBA.Green);
        } else {
            lobbyUI.setMensajeEstado("Sin conexion al servidor. Revisa la consola de Juego3D.", ColorRGBA.Red);
        }
    }

    @Override
    public void alCrearSalaLobby(String nombreSala, String nombreJugador, int idMapa, int modoJuego, int cantidadBots) {
        if (conexion != null && conexion.isConnected()) {
            lobbyUI.setIdConexion(conexion.getId());
            conexion.send(new MsgLobbyAccion(MsgLobbyAccion.CREAR, -1, nombreSala, nombreJugador, idMapa, modoJuego, cantidadBots));
        } else {
            lobbyUI.setMensajeEstado("No hay conexion con el servidor.", ColorRGBA.Red);
        }
    }

    @Override
    public void alUnirseSalaLobby(int idSala, String nombreJugador) {
        if (conexion != null && conexion.isConnected()) {
            lobbyUI.setIdConexion(conexion.getId());
            conexion.send(new MsgLobbyAccion(MsgLobbyAccion.UNIRSE, idSala, "", nombreJugador, 0, 0, 0));
        }
    }

    @Override
    public void alActualizarListaSalas() {
        if (conexion != null && conexion.isConnected()) {
            lobbyUI.setIdConexion(conexion.getId());
            conexion.send(new MsgLobbyAccion(MsgLobbyAccion.LISTAR, -1, "", "", 0, 0, 0));
        }
    }

    @Override
    public void alActualizarConfigSala(int idMapa, int modoJuego, int cantidadBots) {
        if (conexion != null && conexion.isConnected()) {
            conexion.send(new MsgLobbyAccion(MsgLobbyAccion.CONFIGURAR, -1, "", "", idMapa, modoJuego, cantidadBots));
        }
    }

    @Override
    public void alAbandonarSalaLobby() {
        if (conexion != null && conexion.isConnected()) {
            conexion.send(new MsgLobbyAccion(MsgLobbyAccion.SALIR, -1, "", "", 0, 0, 0));
        }
    }

    @Override
    public void alPulsarIniciarPartidaLobby() {
        if (conexion != null && conexion.isConnected()) {
            conexion.send(new MsgLobbyAccion(MsgLobbyAccion.INICIAR, -1, "", "", 0, 0, 0));
        }
    }

    @Override
    public void alCerrarPantallaLobby() {
        if (conexion != null && conexion.isConnected()) {
            conexion.send(new MsgLobbyAccion(MsgLobbyAccion.SALIR, -1, "", "", 0, 0, 0));
        }
        enLobbyPersonalizada = false;
        lobbyUI.ocultar();
        menuPrincipal.setVisible(true);
    }

    private void arrancarPartidaSincronizadaDesdeLobby(int idMapa, int modoJuego, int cantidadBots) {
        int equipoElegido = lobbyUI.obtenerMiEquipoEnLobby();
        enLobbyPersonalizada = false;
        enMenuPrincipal = false;
        enPausa = false;
        mostrandoVictoriaPartida = false;
        armaAnterior = -1;
        disparosConsecutivos = 0;
        retrocesoArma = 0f;
        velocidadHorizontalActual.set(Vector3f.ZERO);

        if (sistemaProgresion != null) {
            sistemaProgresion.limpiarUltimoResultadoPartida();
        }
        hud.ocultarAnimacionVictoria();
        lobbyUI.ocultar();
        menuPrincipal.setVisible(false);
        menuPausa.cerrar();

        hud.setVisible(true);
        hud.actualizarProgresion(sistemaProgresion);
        if (minimapaRadar != null) {
            minimapaRadar.setVisible(true);
        }
        flyCam.setEnabled(true);
        inputManager.setCursorVisible(false);

        configPartida.setModoJuego(modoJuego);
        equipoJugador = equipoElegido;
        bajas = 0;
        muertesJugador = 0;
        headshotsPartida = 0;
        bajasCuchilloPartida = 0;
        objetivosBombaPartida = 0;
        rondasGanadasJugador = 0;
        victoriaPartidaActual = false;

        rachaSinMorir = 0;
        multiKillActual = 0;
        ventanaMultiKill = 0f;
        nivelGunGameJugador = 0;
        tieneCasco = false;
        tieneKitDefuse = false;
        dinero = configPartida.tieneC4() ? GestorRondas.DINERO_RONDA_PISTOLAS : 8000;
        jugadorVivo = false;

        ultimoPrincipalComprado = -1;
        ultimaPistolaComprada = -1;
        comproBlindajeAnterior = false;
        comproKitAnterior = false;
        for (int i = 0; i < 4; i++) ultimasGranadasCompradas[i] = 0;

        cambiarMapa(idMapa);
        limpiarTodosLosBots();
        for (int i = 0; i < cantidadBots; i++) {
            anadirBotEquilibrado();
        }
        gestorRondas.iniciarPartida(modoJuego);
    }

    private int obtenerEquipoEnemigo() {
        return (equipoJugador == ConstantesJuego.EQUIPO_TERRORISTA)
            ? ConstantesJuego.EQUIPO_ANTITERRORISTA
            : ConstantesJuego.EQUIPO_TERRORISTA;
    }

    private void anadirBotEquilibrado() {
        int totalT = (equipoJugador == ConstantesJuego.EQUIPO_TERRORISTA) ? 1 : 0;
        int totalCT = (equipoJugador == ConstantesJuego.EQUIPO_ANTITERRORISTA) ? 1 : 0;
        for (Bot b : listaBots) {
            if (b.getEquipo() == ConstantesJuego.EQUIPO_TERRORISTA) totalT++;
            else totalCT++;
        }
        int equipoAsignado = (totalT <= totalCT)
            ? ConstantesJuego.EQUIPO_TERRORISTA
            : ConstantesJuego.EQUIPO_ANTITERRORISTA;

        Bot nuevoBot = new Bot(contadorIdBots++, equipoAsignado, assetManager, motorFisicas, mundoDisparable, mapaActual);
        nuevoBot.actualizarAspectoModo(!configPartida.esModoPorEquipos());
        listaBots.add(nuevoBot);
        actualizarHUDCompleto();
    }

    private void quitarBot() {
        if (configPartida.esCompetitivo()) {
            hud.mostrarAviso("En Competitivo 5v5 los equipos son fijos", ColorRGBA.Yellow);
            return;
        }
        if (!listaBots.isEmpty()) {
            Bot ultimo = listaBots.remove(listaBots.size() - 1);
            boolean teniaC4 = ultimo.tieneC4();
            gestorGranadas.limpiarBot(ultimo.getId());
            ultimo.eliminar(motorFisicas, mundoDisparable);
            if (teniaC4 && configPartida.tieneC4()) {
                reasignarC4ATerroristaVivo();
            }
            actualizarHUDCompleto();
        }
    }

    private void reasignarC4ATerroristaVivo() {
        jugadorTieneC4 = false;
        for (Bot b : listaBots) {
            b.setTieneC4(false);
        }
        if (!configPartida.tieneC4() || gestorRondas.isBombaPlantada()) {
            return;
        }
        if (gestorObjetosSuelo != null && gestorObjetosSuelo.getPosicionC4Caida() != null) {
            return;
        }
        if (jugadorVivo && equipoJugador == ConstantesJuego.EQUIPO_TERRORISTA) {
            jugadorTieneC4 = true;
            return;
        }
        for (Bot b : listaBots) {
            if (b.estaVivo() && b.getEquipo() == ConstantesJuego.EQUIPO_TERRORISTA) {
                b.setTieneC4(true);
                return;
            }
        }
    }

    private int contarVivosEquipo(int equipo) {
        int vivos = (jugadorVivo && equipoJugador == equipo) ? 1 : 0;
        for (Bot b : listaBots) {
            if (b.estaVivo() && b.getEquipo() == equipo) vivos++;
        }
        return vivos;
    }

    private int contarTotalesEquipo(int equipo) {
        int totales = (equipoJugador == equipo) ? 1 : 0;
        for (Bot b : listaBots) {
            if (b.getEquipo() == equipo) totales++;
        }
        return totales;
    }

    private int totalGranadas() {
        return inventarioGranadas[0] + inventarioGranadas[1] + inventarioGranadas[2] + inventarioGranadas[3];
    }

    private void reconstruirModeloArmaActual() {
        int skin = inventarioJugador.getSkinArma(armaActual);
        if (skin == 0 && sistemaProgresion != null) {
            skin = sistemaProgresion.getSkinDesbloqueadaMaxima();
        }
        int cuchillo = Math.max(
            inventarioJugador.getCuchilloEquipado(),
            sistemaProgresion != null ? sistemaProgresion.getCuchilloDesbloqueadoMaximo() : 0
        );
        Arsenal.construirModeloPrimeraPersona(
            assetManager, nodoArma, fogonazoArma, armaActual, granadaSeleccionada,
            cuchillo, skin
        );
        if (animadorArma != null) {
            animadorArma.configurarArmaActual(armaActual, armaActual == ConstantesJuego.INDICE_CUCHILLO);
        }
        if (nodoArma != null) {
            nodoArma.setShadowMode(com.jme3.renderer.queue.RenderQueue.ShadowMode.Off);
        }
    }

    private void actualizarHUDCompleto() {
        int vivosT = contarVivosEquipo(ConstantesJuego.EQUIPO_TERRORISTA);
        int vivosCT = contarVivosEquipo(ConstantesJuego.EQUIPO_ANTITERRORISTA);
        int idxCuchillo = Math.max(
            inventarioJugador.getCuchilloEquipado(),
            sistemaProgresion != null ? sistemaProgresion.getCuchilloDesbloqueadoMaximo() : 0
        );
        String nombreCuchillo = InventarioJugador.NOMBRES_CUCHILLOS[idxCuchillo];

        hud.actualizarMarcador(equipoJugador, bajas, dinero, vivosT, vivosCT, gestorRondas, nivelGunGameJugador);
        hud.actualizarSlots(armaActual, slotPistola, slotPrincipal, granadaSeleccionada, totalGranadas(), nombreCuchillo);
        hud.actualizarHintsTienda(jugadorVivo && puedeComprarAhora(), configPartida.tieneTienda());

        String sitioCercano = (jugadorVivo && jugador != null && configPartida.tieneC4())
                ? mapaActual.obtenerSitioBombaEnPosicion(jugador.getPhysicsLocation())
                : null;
        hud.actualizarEstadoBomba(gestorRondas, jugadorTieneC4, sitioCercano, equipoJugador == ConstantesJuego.EQUIPO_ANTITERRORISTA);

        if (tienda.estaAbierta()) {
            tienda.actualizarContextoCS(
                equipoJugador,
                Math.max(0, miVida - 100),
                tieneCasco,
                tieneKitDefuse,
                gestorRondas.getBonusDerrotaActual(equipoJugador)
            );
            tienda.actualizarEstado(dinero, armaActual, armasCompradas, inventarioGranadas);
        }
    }

    private void configurarControles() {
        inputManager.addMapping("Pausa", new KeyTrigger(KeyInput.KEY_ESCAPE));
        inputManager.addMapping("AbrirLobby", new KeyTrigger(KeyInput.KEY_L));
        inputManager.addMapping("Izquierda", new KeyTrigger(configUsuario != null ? configUsuario.getKeyIzquierda() : KeyInput.KEY_A));
        inputManager.addMapping("Derecha", new KeyTrigger(configUsuario != null ? configUsuario.getKeyDerecha() : KeyInput.KEY_D));
        inputManager.addMapping("Adelante", new KeyTrigger(configUsuario != null ? configUsuario.getKeyAdelante() : KeyInput.KEY_W));
        inputManager.addMapping("Atras", new KeyTrigger(configUsuario != null ? configUsuario.getKeyAtras() : KeyInput.KEY_S));
        inputManager.addMapping("Sigilo", new KeyTrigger(configUsuario != null ? configUsuario.getKeySigilo() : KeyInput.KEY_LMENU));
        inputManager.addMapping("Sprint", new KeyTrigger(configUsuario != null ? configUsuario.getKeySprint() : KeyInput.KEY_LSHIFT));
        inputManager.addMapping("Agacharse", new KeyTrigger(configUsuario != null ? configUsuario.getKeyAgacharse() : KeyInput.KEY_LCONTROL));
        inputManager.addMapping("Interactuar", new KeyTrigger(configUsuario != null ? configUsuario.getKeyInteractuar() : KeyInput.KEY_E));
        inputManager.addMapping("TablaPuntuacion", new KeyTrigger(KeyInput.KEY_TAB));
        inputManager.addMapping("Saltar", new KeyTrigger(configUsuario != null ? configUsuario.getKeySaltar() : KeyInput.KEY_SPACE));
        inputManager.addMapping("Recargar", new KeyTrigger(configUsuario != null ? configUsuario.getKeyRecargar() : KeyInput.KEY_R));

        // Controles tacticos estilo CS2
        inputManager.addMapping("Tienda", new KeyTrigger(configUsuario != null ? configUsuario.getKeyTienda() : KeyInput.KEY_B));
        inputManager.addMapping("TiendaAlt", new KeyTrigger(KeyInput.KEY_T));
        inputManager.addMapping("CambioRapidoQ", new KeyTrigger(configUsuario != null ? configUsuario.getKeyCambioRapido() : KeyInput.KEY_Q));
        inputManager.addMapping("InspeccionarArma", new KeyTrigger(configUsuario != null ? configUsuario.getKeyInspeccionar() : KeyInput.KEY_F));
        inputManager.addMapping("RecompraF1", new KeyTrigger(KeyInput.KEY_F1));
        inputManager.addMapping("AutoCompraF2", new KeyTrigger(KeyInput.KEY_F2));
        inputManager.addMapping("SoltarOGranadaG", new KeyTrigger(configUsuario != null ? configUsuario.getKeySoltar() : KeyInput.KEY_G));
        inputManager.addMapping("CambiarBando", new KeyTrigger(KeyInput.KEY_M));

        inputManager.addMapping("Slot1", new KeyTrigger(KeyInput.KEY_1));
        inputManager.addMapping("Slot2", new KeyTrigger(KeyInput.KEY_2));
        inputManager.addMapping("Slot3", new KeyTrigger(KeyInput.KEY_3));
        inputManager.addMapping("Slot4", new KeyTrigger(KeyInput.KEY_4));

        // Teclas numericas extra para compra rapida dentro de la tienda [5..0]
        inputManager.addMapping("BuyNum5", new KeyTrigger(KeyInput.KEY_5));
        inputManager.addMapping("BuyNum6", new KeyTrigger(KeyInput.KEY_6));
        inputManager.addMapping("BuyNum7", new KeyTrigger(KeyInput.KEY_7));
        inputManager.addMapping("BuyNum8", new KeyTrigger(KeyInput.KEY_8));
        inputManager.addMapping("BuyNum9", new KeyTrigger(KeyInput.KEY_9));
        inputManager.addMapping("BuyNum0", new KeyTrigger(KeyInput.KEY_0));

        inputManager.addMapping("AnadirBot", new KeyTrigger(KeyInput.KEY_F3));
        inputManager.addMapping("QuitarBot", new KeyTrigger(KeyInput.KEY_F4));
        inputManager.addMapping("QuitarBotAlt", new KeyTrigger(KeyInput.KEY_N));

        inputManager.addMapping("Disparar", new MouseButtonTrigger(MouseInput.BUTTON_LEFT));
        inputManager.addMapping("Apuntar", new MouseButtonTrigger(MouseInput.BUTTON_RIGHT));

        inputManager.addMapping("RuedaArriba", new MouseAxisTrigger(MouseInput.AXIS_WHEEL, false));
        inputManager.addMapping("RuedaAbajo", new MouseAxisTrigger(MouseInput.AXIS_WHEEL, true));

        inputManager.addListener((ActionListener) this,
            "Pausa", "AbrirLobby", "Izquierda", "Derecha", "Adelante", "Atras", "Sigilo", "Sprint", "Agacharse",
            "Interactuar", "TablaPuntuacion", "Saltar", "Recargar",
            "Tienda", "TiendaAlt", "CambioRapidoQ", "InspeccionarArma",
            "RecompraF1", "AutoCompraF2", "SoltarOGranadaG", "CambiarBando",
            "Slot1", "Slot2", "Slot3", "Slot4",
            "BuyNum5", "BuyNum6", "BuyNum7", "BuyNum8", "BuyNum9", "BuyNum0",
            "AnadirBot", "QuitarBot", "QuitarBotAlt", "Disparar", "Apuntar"
        );
        inputManager.addListener((AnalogListener) this, "RuedaArriba", "RuedaAbajo");
        inputManager.addRawInputListener(new com.jme3.input.RawInputListener() {
            @Override public void beginInput() {}
            @Override public void endInput() {}
            @Override public void onJoyAxisEvent(com.jme3.input.event.JoyAxisEvent evt) {}
            @Override public void onJoyButtonEvent(com.jme3.input.event.JoyButtonEvent evt) {}
            @Override public void onMouseMotionEvent(com.jme3.input.event.MouseMotionEvent evt) {}
            @Override public void onMouseButtonEvent(com.jme3.input.event.MouseButtonEvent evt) {}
            @Override public void onTouchEvent(com.jme3.input.event.TouchEvent evt) {}
            @Override
            public void onKeyEvent(com.jme3.input.event.KeyInputEvent evt) {
                if (!evt.isPressed() || menuPrincipal == null || configUsuario == null) return;
                String esperando = menuPrincipal.getTeclaEsperandoRebind();
                if (esperando == null) return;
                int kc = evt.getKeyCode();
                if (kc == KeyInput.KEY_ESCAPE) {
                    menuPrincipal.setTeclaEsperandoRebind(null);
                    return;
                }
                if ("Adelante".equals(esperando)) configUsuario.setKeyAdelante(kc);
                else if ("Atras".equals(esperando)) configUsuario.setKeyAtras(kc);
                else if ("Izquierda".equals(esperando)) configUsuario.setKeyIzquierda(kc);
                else if ("Derecha".equals(esperando)) configUsuario.setKeyDerecha(kc);
                else if ("Saltar".equals(esperando)) configUsuario.setKeySaltar(kc);
                else if ("Agacharse".equals(esperando)) configUsuario.setKeyAgacharse(kc);
                else if ("Sigilo".equals(esperando)) configUsuario.setKeySigilo(kc);
                else if ("Recargar".equals(esperando)) configUsuario.setKeyRecargar(kc);
                else if ("Interactuar".equals(esperando)) configUsuario.setKeyInteractuar(kc);
                else if ("Tienda".equals(esperando)) configUsuario.setKeyTienda(kc);
                else if ("SoltarOGranadaG".equals(esperando)) configUsuario.setKeySoltar(kc);
                configUsuario.guardar();
                reaplicarTeclasConfiguradas();
                menuPrincipal.setTeclaEsperandoRebind(null);
            }
        });
    }

    private void reaplicarTeclasConfiguradas() {
        if (configUsuario == null || inputManager == null) return;
        String[] acciones = {"Adelante", "Atras", "Izquierda", "Derecha", "Saltar", "Agacharse", "Sigilo", "Recargar", "Interactuar", "Tienda", "SoltarOGranadaG"};
        int[] teclas = {
            configUsuario.getKeyAdelante(), configUsuario.getKeyAtras(), configUsuario.getKeyIzquierda(), configUsuario.getKeyDerecha(),
            configUsuario.getKeySaltar(), configUsuario.getKeyAgacharse(), configUsuario.getKeySigilo(), configUsuario.getKeyRecargar(),
            configUsuario.getKeyInteractuar(), configUsuario.getKeyTienda(), configUsuario.getKeySoltar()
        };
        for (int i = 0; i < acciones.length; i++) {
            if (inputManager.hasMapping(acciones[i])) {
                inputManager.deleteMapping(acciones[i]);
            }
            inputManager.addMapping(acciones[i], new KeyTrigger(teclas[i]));
        }
        inputManager.addListener((ActionListener) this, acciones);
    }

    @Override
    public void onAnalog(String accion, float valor, float tpf) {
        if (enMenuPrincipal || enLobbyPersonalizada || enPausa || tienda.estaAbierta() || !jugadorVivo || mostrandoVictoriaPartida) return;
        if (enfriamientoRuedaArma > 0f) return;

        if (accion.equals("RuedaArriba")) {
            cambiarArmaConRueda(-1);
            enfriamientoRuedaArma = 0.11f;
        } else if (accion.equals("RuedaAbajo")) {
            cambiarArmaConRueda(1);
            enfriamientoRuedaArma = 0.11f;
        }
    }

    private void cambiarArmaConRueda(int direccion) {
        List<Integer> armasDisponibles = new ArrayList<Integer>();
        if (slotPrincipal >= 0) {
            armasDisponibles.add(slotPrincipal);
        }
        if (slotPistola >= 0 && !armasDisponibles.contains(slotPistola)) {
            armasDisponibles.add(slotPistola);
        }
        armasDisponibles.add(ConstantesJuego.INDICE_CUCHILLO);
        if (totalGranadas() > 0) {
            armasDisponibles.add(ConstantesJuego.INDICE_GRANADA);
        }

        if (armasDisponibles.size() <= 1) return;

        int posActual = armasDisponibles.indexOf(armaActual);
        if (posActual < 0) posActual = 0;

        int siguiente = (posActual + direccion + armasDisponibles.size()) % armasDisponibles.size();
        equiparArma(armasDisponibles.get(siguiente));
        actualizarHUDCompleto();
    }

    private void ejecutarCambioRapidoQ() {
        if (!jugadorVivo || tienda.estaAbierta()) return;

        int candidato = armaAnterior;
        boolean candidatoValido = false;

        if (candidato >= 0 && candidato != armaActual) {
            if (candidato == ConstantesJuego.INDICE_CUCHILLO) {
                candidatoValido = true;
            } else if (candidato == ConstantesJuego.INDICE_GRANADA) {
                candidatoValido = totalGranadas() > 0;
            } else if (candidato < Arsenal.ARSENAL.length) {
                candidatoValido = armasCompradas[candidato];
            }
        }

        if (!candidatoValido) {
            if (armaActual != slotPrincipal && slotPrincipal >= 0) {
                candidato = slotPrincipal;
                candidatoValido = true;
            } else if (armaActual != slotPistola && slotPistola >= 0) {
                candidato = slotPistola;
                candidatoValido = true;
            } else if (armaActual != ConstantesJuego.INDICE_CUCHILLO) {
                candidato = ConstantesJuego.INDICE_CUCHILLO;
                candidatoValido = true;
            }
        }

        if (candidatoValido) {
            equiparArma(candidato);
            actualizarHUDCompleto();
        }
    }

    private void ejecutarSoltarOGranadaG(boolean enFaseCompra) {
        if (!jugadorVivo || tienda.estaAbierta()) return;

        if (armaActual >= 0 && armaActual < Arsenal.ARSENAL.length && configPartida.tieneTienda()) {
            int idxSoltada = armaActual;
            Arsenal.Arma a = Arsenal.ARSENAL[idxSoltada];

            if (gestorObjetosSuelo != null) {
                gestorObjetosSuelo.soltarArma(
                        idxSoltada,
                        balasPorArma[idxSoltada],
                        balasReservaPorArma[idxSoltada],
                        cam.getLocation().add(cam.getDirection().mult(0.7f)),
                        cam.getDirection(),
                        0.75f
                );
            }

            armasCompradas[idxSoltada] = false;
            if (a.categoria == 0) {
                slotPistola = -1;
            } else {
                slotPrincipal = -1;
            }

            int siguienteArma = (slotPrincipal >= 0)
                    ? slotPrincipal
                    : (slotPistola >= 0 ? slotPistola : ConstantesJuego.INDICE_CUCHILLO);
            equiparArma(siguienteArma);
            actualizarHUDCompleto();
            hud.mostrarAviso("Arma soltada: " + a.nombre + " (mira y pulsa [E] para recoger)", ColorRGBA.Yellow);
            return;
        }

        if (armaActual == ConstantesJuego.INDICE_CUCHILLO && jugadorTieneC4 && configPartida.tieneC4() && !gestorRondas.isBombaPlantada()) {
            jugadorTieneC4 = false;
            if (gestorObjetosSuelo != null) {
                gestorObjetosSuelo.soltarC4(cam.getLocation().add(cam.getDirection().mult(0.7f)), cam.getDirection(), 0.85f);
            }
            actualizarHUDCompleto();
            hud.mostrarAviso("Has soltado la bomba C4 en el suelo", ColorRGBA.Orange);
            return;
        }

        if (!enFaseCompra && configPartida.getModoJuego() != ConfiguracionPartida.MODO_CARRERA_ARMAMENTO) {
            lanzarGranadaActual(true);
        }
    }

    private void iniciarInspeccionArma() {
        if (!jugadorVivo || tienda.estaAbierta() || recargando || apuntando) return;
        if (animadorArma != null) {
            animadorArma.iniciarInspeccion(armaActual == ConstantesJuego.INDICE_CUCHILLO);
        }
    }

    private void cambiarBandoJugador() {
        if (!configPartida.esModoPorEquipos()) {
            hud.mostrarAviso("En este modo no hay bandos", ColorRGBA.Yellow);
            return;
        }
        int equipoAnterior = equipoJugador;
        equipoJugador = obtenerEquipoEnemigo();
        for (Bot b : listaBots) {
            if (b.getEquipo() == equipoJugador) {
                b.setEquipo(equipoAnterior);
                break;
            }
        }
        bajas = 0;
        muertesJugador = 0;
        headshotsPartida = 0;
        bajasCuchilloPartida = 0;
        objetivosBombaPartida = 0;
        rondasGanadasJugador = 0;
        rachaSinMorir = 0;
        tieneCasco = false;
        tieneKitDefuse = false;
        dinero = configPartida.tieneC4() ? GestorRondas.DINERO_RONDA_PISTOLAS : 8000;
        jugadorVivo = false;
        mostrandoVictoriaPartida = false;
        hud.ocultarAnimacionVictoria();
        for (Bot b : listaBots) {
            b.reiniciarEstadisticas();
        }
        ColorRGBA colorBando = (equipoJugador == ConstantesJuego.EQUIPO_TERRORISTA) ? ColorRGBA.Orange : ColorRGBA.Cyan;
        hud.mostrarAviso("Bando cambiado a: " + ConstantesJuego.nombreCompletoEquipo(equipoJugador), colorBando);
        gestorRondas.iniciarPartida(configPartida.getModoJuego());
    }

    @Override
    public void onAction(String accion, boolean presionada, float tpf) {
        if (enLobbyPersonalizada) {
            if (accion.equals("Pausa") && presionada) {
                alCerrarPantallaLobby();
            } else if (accion.equals("Disparar") && presionada) {
                lobbyUI.procesarClic(inputManager.getCursorPosition());
            }
            return;
        }

        if (accion.equals("Pausa") && presionada) {
            if (!enMenuPrincipal) {
                alternarPausa();
            }
            return;
        }

        if (enMenuPrincipal) {
            if (accion.equals("AbrirLobby") && presionada) {
                abrirPartidaPersonalizada();
                return;
            }
            if (accion.equals("Disparar") && presionada) {
                menuPrincipal.procesarClic(inputManager.getCursorPosition());
            }
            return;
        }

        if (enPausa) {
            if (accion.equals("Disparar") && presionada) {
                menuPausa.procesarClic(inputManager.getCursorPosition());
            }
            return;
        }

        if (mostrandoVictoriaPartida) {
            if (accion.equals("TablaPuntuacion")) {
                mostrandoTabla = presionada;
            }
            return;
        }

        if (tienda.estaAbierta() && presionada) {
            int numAtajo = obtenerNumeroAtajoTienda(accion);
            if (numAtajo >= 0) {
                tienda.procesarTeclaNumerica(numAtajo);
                return;
            }
        }

        boolean enFaseCompra = (gestorRondas.getEstado() == GestorRondas.EstadoRonda.FASE_COMPRA);

        if (accion.equals("Izquierda")) izquierda = presionada;
        else if (accion.equals("Derecha")) derecha = presionada;
        else if (accion.equals("Adelante")) adelante = presionada;
        else if (accion.equals("Atras")) atras = presionada;
        else if (accion.equals("Sigilo")) teclaSigiloPresionada = presionada;
        else if (accion.equals("Sprint")) sprintPresionado = presionada;
        else if (accion.equals("Agacharse")) agachado = presionada;
        else if (accion.equals("Interactuar")) {
            teclaInteractuarPresionada = presionada;
            if (!presionada) {
                progresoBomba = 0f;
            } else if (!tienda.estaAbierta() && jugadorVivo && gestorObjetosSuelo != null) {
                GestorObjetosSuelo.ObjetoSuelo mirado = gestorObjetosSuelo.buscarObjetoMirado(cam.getLocation(), cam.getDirection(), 3.2f);
                if (mirado != null) {
                    gestorObjetosSuelo.recogerObjetoManual(mirado, this);
                }
            }
        } else if (accion.equals("TablaPuntuacion")) {
            mostrandoTabla = presionada;
        } else if (accion.equals("Saltar") && presionada && !tienda.estaAbierta() && jugadorVivo) {
            if (enFaseCompra) {
                hud.mostrarAviso("Espera a que termine el tiempo de compra para moverte", ColorRGBA.Yellow);
            } else if (!agachado) {
                jugador.jump();
            }
        } else if (accion.equals("Recargar") && presionada && !tienda.estaAbierta() && jugadorVivo) {
            iniciarRecarga();
        } else if ((accion.equals("Tienda") || accion.equals("TiendaAlt")) && presionada) {
            alternarTienda();
        } else if (accion.equals("CambioRapidoQ") && presionada) {
            ejecutarCambioRapidoQ();
        } else if (accion.equals("InspeccionarArma") && presionada) {
            iniciarInspeccionArma();
        } else if (accion.equals("RecompraF1") && presionada) {
            ejecutarRecompraRapidaF1();
        } else if (accion.equals("AutoCompraF2") && presionada) {
            ejecutarAutoCompraRapidaF2();
        } else if (accion.equals("SoltarOGranadaG") && presionada) {
            ejecutarSoltarOGranadaG(enFaseCompra);
        } else if (accion.equals("CambiarBando") && presionada && !tienda.estaAbierta()) {
            cambiarBandoJugador();
        } else if (accion.equals("Slot1") && presionada && !tienda.estaAbierta() && jugadorVivo) {
            equiparSlotTactico(1);
        } else if (accion.equals("Slot2") && presionada && !tienda.estaAbierta() && jugadorVivo) {
            equiparSlotTactico(2);
        } else if (accion.equals("Slot3") && presionada && !tienda.estaAbierta() && jugadorVivo) {
            equiparSlotTactico(3);
        } else if (accion.equals("Slot4") && presionada && !tienda.estaAbierta() && jugadorVivo) {
            equiparSlotTactico(4);
        } else if (accion.equals("AnadirBot") && presionada) {
            if (configPartida.esCompetitivo()) {
                hud.mostrarAviso("En Competitivo 5v5 los equipos son fijos", ColorRGBA.Yellow);
            } else {
                anadirBotEquilibrado();
            }
        } else if ((accion.equals("QuitarBot") || accion.equals("QuitarBotAlt")) && presionada) {
            quitarBot();
        } else if (accion.equals("Disparar")) {
            if (tienda.estaAbierta()) {
                if (presionada) tienda.procesarClic(inputManager.getCursorPosition());
            } else if (jugadorVivo && !enFaseCompra) {
                gatilloPresionado = presionada;
                if (presionada) {
                                if (armaActual == ConstantesJuego.INDICE_CUCHILLO) atacarConCuchillo(false);
                    else if (armaActual == ConstantesJuego.INDICE_GRANADA) lanzarGranadaActual(true);
                    else disparar();
                }
            } else if (presionada && enFaseCompra) {
                hud.mostrarAviso("Armas bloqueadas durante la fase de compra [B / T]", ColorRGBA.Yellow);
            }
        } else if (accion.equals("Apuntar")) {
            if (!tienda.estaAbierta() && jugadorVivo) {
                        if (armaActual == ConstantesJuego.INDICE_CUCHILLO) {
                    if (presionada && !enFaseCompra) atacarConCuchillo(true);
                } else if (armaActual == ConstantesJuego.INDICE_GRANADA) {
                    if (presionada && !enFaseCompra) lanzarGranadaActual(false);
                } else if (Arsenal.permiteApuntar(armaActual)) {
                    apuntando = presionada;
                } else if (presionada) {
                    apuntando = false;
                }
            }
        }
    }

    @Override
    public void alRecogerC4Jugador() {
        if (!jugadorVivo || equipoJugador != ConstantesJuego.EQUIPO_TERRORISTA || !configPartida.tieneC4()) return;
        jugadorTieneC4 = true;
        for (Bot b : listaBots) {
            b.setTieneC4(false);
        }
        if (sistemaAudio != null) {
            sistemaAudio.reproducirRecarga(cam.getLocation(), true);
        }
        actualizarHUDCompleto();
        hud.mostrarAviso("Has recogido la bomba C4", ColorRGBA.Orange);
    }

    @Override
    public boolean alRecogerArmaJugador(int indiceArma, int balasCargador, int balasReserva, boolean esAutomatico) {
        if (!jugadorVivo || indiceArma < 0 || indiceArma >= Arsenal.ARSENAL.length) return false;
        if (configPartida.getModoJuego() == ConfiguracionPartida.MODO_CARRERA_ARMAMENTO) return false;

        Arsenal.Arma nueva = Arsenal.ARSENAL[indiceArma];
        int slotAnteriorMismaCategoria = (nueva.categoria == 0) ? slotPistola : slotPrincipal;

        if (!esAutomatico && slotAnteriorMismaCategoria >= 0 && slotAnteriorMismaCategoria != indiceArma) {
            if (gestorObjetosSuelo != null) {
                gestorObjetosSuelo.soltarArma(
                        slotAnteriorMismaCategoria,
                        balasPorArma[slotAnteriorMismaCategoria],
                        balasReservaPorArma[slotAnteriorMismaCategoria],
                        cam.getLocation().add(cam.getDirection().mult(0.6f)),
                        cam.getDirection(),
                        0.75f
                );
            }
            armasCompradas[slotAnteriorMismaCategoria] = false;
        }

        armasCompradas[indiceArma] = true;
        balasPorArma[indiceArma] = Math.max(0, Math.min(nueva.cargador, balasCargador));
        balasReservaPorArma[indiceArma] = Math.max(0, balasReserva);

        if (nueva.categoria == 0) {
            slotPistola = indiceArma;
        } else {
            slotPrincipal = indiceArma;
        }

        equiparArma(indiceArma);
        if (sistemaAudio != null) {
            sistemaAudio.reproducirRecarga(cam.getLocation(), true);
        }
        actualizarHUDCompleto();
        hud.mostrarAviso("Arma recogida: " + nueva.nombre, ColorRGBA.Green);
        return true;
    }

    private int obtenerNumeroAtajoTienda(String accion) {
        if (accion.equals("Slot1")) return 1;
        if (accion.equals("Slot2")) return 2;
        if (accion.equals("Slot3")) return 3;
        if (accion.equals("Slot4")) return 4;
        if (accion.equals("BuyNum5")) return 5;
        if (accion.equals("BuyNum6")) return 6;
        if (accion.equals("BuyNum7")) return 7;
        if (accion.equals("BuyNum8")) return 8;
        if (accion.equals("BuyNum9")) return 9;
        if (accion.equals("BuyNum0")) return 0;
        return -1;
    }

    private boolean puedeComprarAhora() {
        if (!configPartida.tieneTienda()) return false;
        if (configPartida.tieneC4()) {
            return gestorRondas.puedeComprarAhora()
                && mapaActual.estaEnZonaSpawn(jugador.getPhysicsLocation(), equipoJugador);
        }
        return true;
    }

    private boolean comprarArmaInterna(int idxArma) {
        if (idxArma < 0 || idxArma >= Arsenal.ARSENAL.length) return false;
        if (configPartida.tieneC4() && !Arsenal.esArmaDeEquipo(idxArma, equipoJugador)) {
            return false;
        }
        Arsenal.Arma a = Arsenal.ARSENAL[idxArma];
        if (!armasCompradas[idxArma]) {
            if (dinero < a.precio) return false;
            dinero -= a.precio;
            armasCompradas[idxArma] = true;
            balasPorArma[idxArma] = a.cargador;
            balasReservaPorArma[idxArma] = a.cargador * 3;
        }
        if (a.categoria == 0) {
            slotPistola = idxArma;
            ultimaPistolaComprada = idxArma;
        } else {
            slotPrincipal = idxArma;
            ultimoPrincipalComprado = idxArma;
        }
        return true;
    }

    @Override
    public void alSolicitarRecompraRapida() {
        ejecutarRecompraRapidaF1();
    }

    @Override
    public void alSolicitarAutoCompra() {
        ejecutarAutoCompraRapidaF2();
    }

    private void ejecutarRecompraRapidaF1() {
        if (!configPartida.tieneTienda() || !jugadorVivo || !puedeComprarAhora()) {
            hud.mostrarAviso("Solo puedes usar [F1] Recompra en zona de compra y dentro de tiempo", ColorRGBA.Yellow);
            return;
        }
        if (ultimoPrincipalComprado < 0 && ultimaPistolaComprada < 0 && !comproBlindajeAnterior && !comproKitAnterior) {
            hud.mostrarAviso("No hay compra anterior registrada (usa [F2] Auto-Compra)", ColorRGBA.Yellow);
            return;
        }

        List<String> adquiridos = new ArrayList<String>();
        if (ultimoPrincipalComprado >= 0 && comprarArmaInterna(ultimoPrincipalComprado)) {
            equiparArma(ultimoPrincipalComprado);
            adquiridos.add(Arsenal.ARSENAL[ultimoPrincipalComprado].nombre);
        }
        if (ultimaPistolaComprada >= 0 && comprarArmaInterna(ultimaPistolaComprada)) {
            if (slotPrincipal < 0) equiparArma(ultimaPistolaComprada);
            adquiridos.add(Arsenal.ARSENAL[ultimaPistolaComprada].nombre);
        }
        if (comproBlindajeAnterior && (miVida < 150 || !tieneCasco) && dinero >= ConstantesJuego.PRECIO_BLINDAJE) {
            dinero -= ConstantesJuego.PRECIO_BLINDAJE;
            miVida = 150;
            tieneCasco = true;
            hud.actualizarVida(miVida);
            adquiridos.add("Kevlar+Casco");
        }
        if (comproKitAnterior && !tieneKitDefuse && equipoJugador == ConstantesJuego.EQUIPO_ANTITERRORISTA
                && dinero >= ConstantesJuego.PRECIO_BOTIQUIN) {
            dinero -= ConstantesJuego.PRECIO_BOTIQUIN;
            tieneKitDefuse = true;
            adquiridos.add("Kit Defuse");
        }
        for (int g = 0; g < 4; g++) {
            while (inventarioGranadas[g] < ultimasGranadasCompradas[g]
                    && (!configPartida.tieneC4() || totalGranadas() < 4)
                    && dinero >= ConstantesJuego.PRECIOS_GRANADAS[g]) {
                dinero -= ConstantesJuego.PRECIOS_GRANADAS[g];
                inventarioGranadas[g]++;
                granadaSeleccionada = g;
                adquiridos.add(ConstantesJuego.NOMBRES_GRANADAS[g]);
            }
        }

        actualizarHUDCompleto();
        if (adquiridos.isEmpty()) {
            hud.mostrarAviso("Sin dinero suficiente o ya llevas todo equipado", ColorRGBA.Yellow);
        } else {
            hud.mostrarAviso("[F1] Recomprado: " + String.join(" + ", adquiridos), ColorRGBA.Green);
        }
    }

    private void aplicarImpactoFisicoBot(Bot bot, Vector3f direccionDisparo, int idxArma) {
        if (bot == null || !bot.estaVivo() || direccionDisparo == null) return;
        Arsenal.Arma a = (idxArma >= 0 && idxArma < Arsenal.ARSENAL.length) ? Arsenal.ARSENAL[idxArma] : null;
        boolean esEscopeta = (a != null && a.perdigones > 1);
        boolean esSniper = esFrancotirador(idxArma);

        if (!esEscopeta && !esSniper) return;

        float fuerzaEmpuje = esSniper ? 0.35f : 0.18f;
        Vector3f empDir = new Vector3f(direccionDisparo.x, 0f, direccionDisparo.z);
        if (empDir.lengthSquared() > 0.0001f) {
            empDir.normalizeLocal().multLocal(fuerzaEmpuje);
            Vector3f posActual = bot.getPosicion();
            if (posActual != null) {
                bot.getPosicion().addLocal(empDir);
            }
        }
    }

    private void ejecutarAutoCompraRapidaF2() {
        if (!configPartida.tieneTienda() || !jugadorVivo || !puedeComprarAhora()) {
            hud.mostrarAviso("Solo puedes usar [F2] Auto-Compra en zona de compra y dentro de tiempo", ColorRGBA.Yellow);
            return;
        }

        List<String> adquiridos = new ArrayList<String>();

        int reservaBlindaje = ((miVida < 150 || !tieneCasco) && dinero >= 1800) ? ConstantesJuego.PRECIO_BLINDAJE : 0;
        int presupuestoArma = dinero - reservaBlindaje;

        int mejorPrincipal = -1;
        int mejorPuntuacion = -1;
        for (int i = 0; i < Arsenal.ARSENAL.length; i++) {
            Arsenal.Arma a = Arsenal.ARSENAL[i];
            if (a.categoria == 0 || esFrancotirador(i)) continue;
            if (configPartida.tieneC4() && !Arsenal.esArmaDeEquipo(i, equipoJugador)) continue;
            if (armasCompradas[i] || a.precio <= presupuestoArma) {
                int score = a.danoCuerpo * 10 + a.precio / 50;
                if (score > mejorPuntuacion) {
                    mejorPuntuacion = score;
                    mejorPrincipal = i;
                }
            }
        }

        if (mejorPrincipal >= 0 && comprarArmaInterna(mejorPrincipal)) {
            equiparArma(mejorPrincipal);
            adquiridos.add(Arsenal.ARSENAL[mejorPrincipal].nombre);
        } else {
            int mejorPistola = -1;
            int scorePist = -1;
            for (int i = 0; i < Arsenal.ARSENAL.length; i++) {
                Arsenal.Arma a = Arsenal.ARSENAL[i];
                if (a.categoria != 0) continue;
                if (configPartida.tieneC4() && !Arsenal.esArmaDeEquipo(i, equipoJugador)) continue;
                if (!armasCompradas[i] && a.precio <= dinero && a.danoCuerpo > scorePist) {
                    scorePist = a.danoCuerpo;
                    mejorPistola = i;
                }
            }
            if (mejorPistola >= 0 && comprarArmaInterna(mejorPistola)) {
                equiparArma(mejorPistola);
                adquiridos.add(Arsenal.ARSENAL[mejorPistola].nombre);
            }
        }

        if ((miVida < 150 || !tieneCasco) && dinero >= ConstantesJuego.PRECIO_BLINDAJE) {
            dinero -= ConstantesJuego.PRECIO_BLINDAJE;
            miVida = 150;
            tieneCasco = true;
            comproBlindajeAnterior = true;
            hud.actualizarVida(miVida);
            adquiridos.add("Kevlar+Casco");
        } else if (miVida < 100 && dinero >= ConstantesJuego.PRECIO_BOTIQUIN) {
            dinero -= ConstantesJuego.PRECIO_BOTIQUIN;
            miVida = Math.min(100, miVida + 50);
            hud.actualizarVida(miVida);
            adquiridos.add("Botiquin");
        }

        if (configPartida.tieneC4() && equipoJugador == ConstantesJuego.EQUIPO_ANTITERRORISTA
                && !tieneKitDefuse && dinero >= ConstantesJuego.PRECIO_BOTIQUIN) {
            dinero -= ConstantesJuego.PRECIO_BOTIQUIN;
            tieneKitDefuse = true;
            comproKitAnterior = true;
            adquiridos.add("Kit Defuse");
        }

        int[] ordenGranadas = {
            ConstantesJuego.GRANADA_FRAG,
            ConstantesJuego.GRANADA_FLASH,
            ConstantesJuego.GRANADA_HUMO
        };
        for (int g : ordenGranadas) {
            if (configPartida.tieneC4() && totalGranadas() >= 4) break;
            if (inventarioGranadas[g] == 0 && dinero >= ConstantesJuego.PRECIOS_GRANADAS[g]) {
                dinero -= ConstantesJuego.PRECIOS_GRANADAS[g];
                inventarioGranadas[g]++;
                ultimasGranadasCompradas[g] = inventarioGranadas[g];
                granadaSeleccionada = g;
                adquiridos.add(ConstantesJuego.NOMBRES_GRANADAS[g]);
            }
        }

        actualizarHUDCompleto();
        if (adquiridos.isEmpty()) {
            hud.mostrarAviso("[F2] Presupuesto bajo: guardando economia", ColorRGBA.Yellow);
        } else {
            hud.mostrarAviso("[F2] Auto-Compra: " + String.join(" + ", adquiridos), ColorRGBA.Cyan);
        }
    }

    private void alternarTienda() {
        if (!tienda.estaAbierta()) {
            if (!configPartida.tieneTienda()) {
                hud.mostrarAviso("En Carrera de Armamento las armas suben por bajas", ColorRGBA.Yellow);
                return;
            }
            if (!jugadorVivo) {
                hud.mostrarAviso("No puedes abrir la tienda estando eliminado", ColorRGBA.Red);
                return;
            }
            if (!puedeComprarAhora()) {
                String msg = !gestorRondas.puedeComprarAhora()
                    ? "Tiempo de compra expirado (20s)"
                    : "Solo puedes abrir la tienda en tu zona de spawn";
                hud.mostrarAviso(msg, ColorRGBA.Yellow);
                return;
            }
            apuntando = false;
            gatilloPresionado = false;
                flyCam.setEnabled(false);
            inputManager.setCursorVisible(true);
            int equipoTienda = configPartida.tieneC4() ? equipoJugador : 0;
            tienda.abrir(
                dinero,
                armaActual,
                armasCompradas,
                inventarioGranadas,
                equipoTienda,
                Math.max(0, miVida - 100),
                tieneCasco,
                tieneKitDefuse,
                gestorRondas.getBonusDerrotaActual(equipoJugador)
            );
        } else {
            cerrarTienda();
        }
    }

    private void cerrarTienda() {
        if (tienda.estaAbierta()) {
            tienda.cerrar();
            if (!enMenuPrincipal && !enLobbyPersonalizada && !enPausa) {
                flyCam.setEnabled(true);
                inputManager.setCursorVisible(false);
            }
        }
    }

    @Override
    public void alSolicitarCerrarTienda() {
        cerrarTienda();
    }

    @Override
    public void alComprarOEquiparArma(int indiceArma) {
        if (animadorArma != null) {
            animadorArma.configurarArmaActual(armaActual, armaActual == ConstantesJuego.INDICE_CUCHILLO);
        }

        if (!puedeComprarAhora()) {
            cerrarTienda();
            hud.mostrarAviso("Fuera de zona o tiempo de compra", ColorRGBA.Red);
            return;
        }
        if (configPartida.tieneC4() && !Arsenal.esArmaDeEquipo(indiceArma, equipoJugador)) {
            hud.mostrarAviso("Arma exclusiva de " + Arsenal.obtenerEtiquetaFaccion(indiceArma), ColorRGBA.Yellow);
            return;
        }
        Arsenal.Arma a = Arsenal.ARSENAL[indiceArma];
        if (!armasCompradas[indiceArma]) {
            if (dinero < a.precio) {
                hud.mostrarAviso("Dinero insuficiente (Necesitas $" + a.precio + ")", ColorRGBA.Red);
                return;
            }
            dinero -= a.precio;
            armasCompradas[indiceArma] = true;
            balasPorArma[indiceArma] = a.cargador;
            balasReservaPorArma[indiceArma] = a.cargador * 3;
            hud.mostrarAviso("Comprado: " + a.nombre, ColorRGBA.Green);
        }

        if (a.categoria == 0) {
            slotPistola = indiceArma;
            ultimaPistolaComprada = indiceArma;
        } else {
            slotPrincipal = indiceArma;
            ultimoPrincipalComprado = indiceArma;
        }

        equiparArma(indiceArma);
        actualizarHUDCompleto();
        cerrarTienda();
    }

    @Override
    public void alComprarGranada(int tipoGranada) {
        if (!puedeComprarAhora()) {
            cerrarTienda();
            hud.mostrarAviso("Fuera de zona o tiempo de compra", ColorRGBA.Red);
            return;
        }
        if (configPartida.tieneC4() && totalGranadas() >= 4) {
            hud.mostrarAviso("Limite tactico de 4 granadas alcanzado", ColorRGBA.Yellow);
            return;
        }
        int maxTipo = configPartida.tieneC4() ? ((tipoGranada == ConstantesJuego.GRANADA_FLASH) ? 2 : 1) : 2;
        if (inventarioGranadas[tipoGranada] >= maxTipo) {
            granadaSeleccionada = tipoGranada;
            hud.mostrarAviso("Ya llevas el maximo (" + maxTipo + ") de " + ConstantesJuego.NOMBRES_GRANADAS[tipoGranada], ColorRGBA.Yellow);
            return;
        }
        int precio = ConstantesJuego.PRECIOS_GRANADAS[tipoGranada];
        if (dinero < precio) {
            hud.mostrarAviso("Dinero insuficiente (Necesitas $" + precio + ")", ColorRGBA.Red);
            return;
        }
        dinero -= precio;
        inventarioGranadas[tipoGranada]++;
        ultimasGranadasCompradas[tipoGranada] = inventarioGranadas[tipoGranada];
        granadaSeleccionada = tipoGranada;
        if (armaActual == ConstantesJuego.INDICE_GRANADA) {
            reconstruirModeloArmaActual();
            actualizarMunicionHUD();
        }
        actualizarHUDCompleto();
        hud.mostrarAviso("Granada " + ConstantesJuego.NOMBRES_GRANADAS[tipoGranada] + " comprada", ColorRGBA.Green);
    }

    @Override
    public void alComprarEquipamiento(boolean esBlindaje) {
        if (!puedeComprarAhora()) {
            cerrarTienda();
            hud.mostrarAviso("Fuera de zona o tiempo de compra", ColorRGBA.Red);
            return;
        }
        if (!esBlindaje) {
            boolean esCTEnBomba = configPartida.tieneC4() && equipoJugador == ConstantesJuego.EQUIPO_ANTITERRORISTA;
            if (esCTEnBomba) {
                if (tieneKitDefuse && miVida >= 100) {
                    hud.mostrarAviso("Ya llevas el Kit de Desactivacion equipado", ColorRGBA.Yellow);
                } else if (dinero >= ConstantesJuego.PRECIO_BOTIQUIN) {
                    dinero -= ConstantesJuego.PRECIO_BOTIQUIN;
                    tieneKitDefuse = true;
                    comproKitAnterior = true;
                    if (miVida < 100) {
                        miVida = Math.min(100, miVida + 50);
                        hud.actualizarVida(miVida);
                    }
                    actualizarHUDCompleto();
                    hud.mostrarAviso("Kit de Desactivacion equipado (C4 en 5s)", ColorRGBA.Cyan);
                } else {
                    hud.mostrarAviso("Dinero insuficiente (Necesitas $" + ConstantesJuego.PRECIO_BOTIQUIN + ")", ColorRGBA.Red);
                }
            } else {
                if (miVida >= 100) {
                    hud.mostrarAviso("Ya tienes la salud base al maximo (100)", ColorRGBA.Yellow);
                } else if (dinero >= ConstantesJuego.PRECIO_BOTIQUIN) {
                    dinero -= ConstantesJuego.PRECIO_BOTIQUIN;
                    miVida = Math.min(100, miVida + 50);
                    hud.actualizarVida(miVida);
                    actualizarHUDCompleto();
                    hud.mostrarAviso("Botiquin usado (+50 Vida)", ColorRGBA.Green);
                } else {
                    hud.mostrarAviso("Dinero insuficiente (Necesitas $" + ConstantesJuego.PRECIO_BOTIQUIN + ")", ColorRGBA.Red);
                }
            }
        } else {
            if (miVida >= 150 && tieneCasco) {
                hud.mostrarAviso("Ya llevas Kevlar + Casco al maximo (150)", ColorRGBA.Yellow);
            } else if (dinero >= ConstantesJuego.PRECIO_BLINDAJE) {
                dinero -= ConstantesJuego.PRECIO_BLINDAJE;
                miVida = 150;
                tieneCasco = true;
                comproBlindajeAnterior = true;
                hud.actualizarVida(miVida);
                actualizarHUDCompleto();
                hud.mostrarAviso("Kevlar + Casco equipado (Blindaje 150)", ColorRGBA.Cyan);
            } else {
                hud.mostrarAviso("Dinero insuficiente (Necesitas $" + ConstantesJuego.PRECIO_BLINDAJE + ")", ColorRGBA.Red);
            }
        }
    }

    private int obtenerPistolaPorBando() {
        return (equipoJugador == ConstantesJuego.EQUIPO_TERRORISTA) ? 0 : 1;
    }

    private void aplicarLoadoutJugador(boolean conservarArmasPrevias) {
        int modo = configPartida.getModoJuego();
        int pistEq = obtenerPistolaPorBando();
        int favEq = inventarioJugador.getArmaFavorita(equipoJugador);

        if (modo == ConfiguracionPartida.MODO_CARRERA_ARMAMENTO) {
            for (int i = 0; i < Arsenal.ARSENAL.length; i++) {
                armasCompradas[i] = false;
                balasPorArma[i] = Arsenal.ARSENAL[i].cargador;
                balasReservaPorArma[i] = Arsenal.ARSENAL[i].cargador * 3;
            }
            inventarioGranadas[0] = inventarioGranadas[1] = inventarioGranadas[2] = inventarioGranadas[3] = 0;
            if (nivelGunGameJugador < Arsenal.ARSENAL.length) {
                armasCompradas[nivelGunGameJugador] = true;
                if (Arsenal.ARSENAL[nivelGunGameJugador].categoria == 0) {
                    slotPistola = nivelGunGameJugador;
                    slotPrincipal = -1;
                } else {
                    slotPistola = pistEq;
                    slotPrincipal = nivelGunGameJugador;
                }
                armaActual = nivelGunGameJugador;
            } else {
                slotPistola = pistEq;
                slotPrincipal = -1;
                armaActual = ConstantesJuego.INDICE_CUCHILLO;
            }
            armaAnterior = -1;
            return;
        }

        if (!conservarArmasPrevias) {
            for (int i = 0; i < Arsenal.ARSENAL.length; i++) {
                armasCompradas[i] = (i == pistEq);
                balasPorArma[i] = Arsenal.ARSENAL[i].cargador;
                balasReservaPorArma[i] = Arsenal.ARSENAL[i].cargador * 3;
            }
            slotPistola = pistEq;
            slotPrincipal = -1;
            armaActual = pistEq;
            armaAnterior = ConstantesJuego.INDICE_CUCHILLO;

            inventarioGranadas[ConstantesJuego.GRANADA_FRAG] = configPartida.tieneC4() ? 0 : 1;
            inventarioGranadas[ConstantesJuego.GRANADA_FLASH] = 0;
            inventarioGranadas[ConstantesJuego.GRANADA_HUMO] = 0;
            inventarioGranadas[ConstantesJuego.GRANADA_MOLOTOV] = 0;
            granadaSeleccionada = ConstantesJuego.GRANADA_FRAG;

            if (modo == ConfiguracionPartida.MODO_DUELO_EQUIPOS || modo == ConfiguracionPartida.MODO_TODOS_CONTRA_TODOS) {
                armasCompradas[favEq] = true;
                slotPrincipal = favEq;
                armaActual = favEq;
                armaAnterior = pistEq;
            }
        } else {
            for (int i = 0; i < Arsenal.ARSENAL.length; i++) {
                balasPorArma[i] = Arsenal.ARSENAL[i].cargador;
                balasReservaPorArma[i] = Arsenal.ARSENAL[i].cargador * 3;
            }
            if (!armasCompradas[pistEq]) {
                armasCompradas[pistEq] = true;
            }
            if (slotPistola < 0) {
                slotPistola = pistEq;
            }
        }
    }


    private void reaparecerJugadorArcade() {
        jugadorVivo = true;
        tiempoCamaraMuerte = 0f;
        posicionAsesinoMuerte = null;
        miVida = 100;
        tieneCasco = false;
        tieneKitDefuse = false;
        energiaSprint = 100f;
        sprintAgotado = false;
        recargando = false;
        apuntando = false;
        disparosConsecutivos = 0;
        retrocesoArma = 0f;
        velocidadHorizontalActual.set(Vector3f.ZERO);
        fovActual = 45f;
        gatilloPresionado = false;
        if (nodoMiraFrancotirador != null) {
            nodoMiraFrancotirador.setCullHint(Spatial.CullHint.Always);
        }
        nodoArma.setCullHint(Spatial.CullHint.Inherit);

        aplicarLoadoutJugador(false);
        reconstruirModeloArmaActual();
        if (animadorArma != null) {
            animadorArma.iniciarEquipar();
        }
        hud.actualizarVida(miVida);
        actualizarMunicionHUD();

        boolean esFFA = !configPartida.esModoPorEquipos();
        Vector3f spawnJugador = esFFA
                ? mapaActual.obtenerSpawnFFA()
                : mapaActual.obtenerSpawnPorIndice(equipoJugador, 0);

        jugador.setWalkDirection(Vector3f.ZERO);
        jugador.setPhysicsLocation(spawnJugador);
        cam.setLocation(spawnJugador.add(0f, 0.8f, 0f));
    }

    private void elegirMapaAleatorio() {
        int nuevoId = java.util.concurrent.ThreadLocalRandom.current().nextInt(TOTAL_MAPAS);
        if (TOTAL_MAPAS > 1 && nuevoId == idMapaActual) {
            nuevoId = (nuevoId + 1 + java.util.concurrent.ThreadLocalRandom.current().nextInt(TOTAL_MAPAS - 1)) % TOTAL_MAPAS;
        }
        cambiarMapa(nuevoId);
    }

    private void cambiarMapa(int idMapa) {
        if (mapaActual != null) {
            mapaActual.desmontarDeEscena(mundoDisparable, motorFisicas);
        }

        idMapaActual = idMapa;
        switch (idMapa) {
            case 0:
                mapaActual = new MapaInstalacion();
                break;
            case 1:
                mapaActual = new MapaAlmacen();
                break;
            case 2:
                mapaActual = new MapaDesierto();
                break;
            case 3:
                mapaActual = new MapaCiudadela();
                break;
            default:
                mapaActual = new MapaEstacion();
                break;
        }

        mapaActual.montarEnEscena(assetManager, mundoDisparable, motorFisicas);
        mapa = mapaActual.getNodoMapa();

        if (minimapaRadar != null) {
            minimapaRadar.cargarMapa(mapa);
        }

        float aspecto = (float) settings.getWidth() / (float) settings.getHeight();
        cam.setFrustumPerspective(fovActual, aspecto, 0.08f, 600f);

        if (jugador != null) {
            jugador.setPhysicsLocation(mapaActual.obtenerSpawnAleatorio(equipoJugador));
        }

        if (mejorasGraficas != null) {
            mejorasGraficas.aplicarAtmosferaMapa(assetManager, rootNode, idMapa, nodoArma);
        }
    }

    @Override
    public void alIniciarRonda(int numeroRonda, float duracionCompra) {
        cerrarTienda();
        gestorGranadas.limpiarTodoRonda();
        if (gestorObjetosSuelo != null) gestorObjetosSuelo.limpiarTodo();
        if (gestorEfectos != null) gestorEfectos.limpiarTodo();
        if (minimapaRadar != null) {
            minimapaRadar.limpiarAvistamientos();
        }
        nodoBombaPlantada.setCullHint(Spatial.CullHint.Always);
        progresoBomba = 0f;
        estadoLedC4Anterior = false;
        hud.actualizarBarraProgresoBomba(false, "", 0f, ColorRGBA.Orange);

        boolean esFFA = !configPartida.esModoPorEquipos();
        boolean cambioDeBando = gestorRondas.esCambioDeBando();
        int topeDinero = configPartida.esCompetitivo()
                ? GestorEconomiaCS.TOPE_DINERO_COMPETITIVO
                : GestorEconomiaCS.TOPE_DINERO_CASUAL;

        if (cambioDeBando && configPartida.esModoPorEquipos()) {
            equipoJugador = obtenerEquipoEnemigo();
            for (Bot b : listaBots) {
                int nuevoEqBot = (b.getEquipo() == ConstantesJuego.EQUIPO_TERRORISTA)
                    ? ConstantesJuego.EQUIPO_ANTITERRORISTA
                    : ConstantesJuego.EQUIPO_TERRORISTA;
                b.setEquipo(nuevoEqBot);
                b.setDineroBot(GestorEconomiaCS.DINERO_INICIAL_RONDA_PISTOLAS, topeDinero);
                b.marcarMuerteFinRonda();
            }
            dinero = GestorRondas.DINERO_RONDA_PISTOLAS;
            tieneCasco = false;
            tieneKitDefuse = false;
            ultimoPrincipalComprado = -1;
            ultimaPistolaComprada = -1;
            comproBlindajeAnterior = false;
            comproKitAnterior = false;
            for (int i = 0; i < 4; i++) ultimasGranadasCompradas[i] = 0;
        }

        boolean sobrevivioRondaAnterior = !cambioDeBando && jugadorVivo && configPartida.tieneC4();
        if (!sobrevivioRondaAnterior) {
            tieneCasco = false;
            tieneKitDefuse = false;
        }

        jugadorVivo = true;
        tiempoCamaraMuerte = 0f;
        posicionAsesinoMuerte = null;
        miVida = sobrevivioRondaAnterior ? Math.max(100, miVida) : 100;
        energiaSprint = 100f;
        sprintAgotado = false;
        disparosConsecutivos = 0;
        retrocesoArma = 0f;
        velocidadHorizontalActual.set(Vector3f.ZERO);

        aplicarLoadoutJugador(sobrevivioRondaAnterior);

        recargando = false;
        apuntando = false;
        fovActual = 45f;
        gatilloPresionado = false;
        if (nodoMiraFrancotirador != null) {
            nodoMiraFrancotirador.setCullHint(Spatial.CullHint.Always);
        }
        nodoArma.setCullHint(Spatial.CullHint.Inherit);

        reconstruirModeloArmaActual();
        if (animadorArma != null) {
            animadorArma.iniciarEquipar();
        }
        hud.actualizarVida(miVida);
        actualizarMunicionHUD();

        Vector3f spawnJugador = esFFA
                ? mapaActual.obtenerSpawnFFA()
                : mapaActual.obtenerSpawnPorIndice(equipoJugador, 0);
        jugador.setWalkDirection(Vector3f.ZERO);
        jugador.setPhysicsLocation(spawnJugador);
        cam.setLocation(spawnJugador.add(0f, 0.8f, 0f));
        cam.lookAt(new Vector3f(0f, 2.5f, 0f), Vector3f.UNIT_Y);

        boolean rondaPistolas = gestorRondas.esRondaDePistolas();
        for (Bot bot : listaBots) {
            bot.reaparecer(motorFisicas, mundoDisparable, esFFA, mapaActual);
            int bonusEquipo = gestorRondas.getBonusDerrotaActual(bot.getEquipo());
            bot.decidirCompraRonda(numeroRonda, bonusEquipo, rondaPistolas, topeDinero);
        }

        reasignarC4ATerroristaVivo();
        actualizarHUDCompleto();

        if (!mostrandoVictoriaPartida) {
            if (configPartida.tieneC4()) {
                String extraC4 = jugadorTieneC4 ? " - LLEVAS EL C4" : "";
                String prefijo = cambioDeBando
                    ? "CAMBIO DE BANDO -> " + ConstantesJuego.nombreCompletoEquipo(equipoJugador) + " | "
                    : (configPartida.esCompetitivo() ? "[COMPETITIVO] RONDA " : "RONDA ");
                String tagPistolas = gestorRondas.esRondaDePistolas() ? " [PISTOLAS $800]" : "";
                hud.mostrarBannerRonda(prefijo + numeroRonda + tagPistolas + " - COMPRA [B / F1 / F2] (" + (int) duracionCompra + "s)" + extraC4, ColorRGBA.Cyan, 4.2f);
            } else {
                hud.mostrarBannerRonda(ConfiguracionPartida.NOMBRES_MODOS[configPartida.getModoJuego()].toUpperCase(), ColorRGBA.Orange, 3.5f);
            }
        }
    }


    @Override
    public void alComenzarCombate(int numeroRonda) {
        actualizarHUDCompleto();
        if (!mostrandoVictoriaPartida && configPartida.tieneC4()) {
            String prefijo = configPartida.esCompetitivo() ? "RONDA COMPETITIVA " : "RONDA ";
            hud.mostrarBannerRonda(prefijo + numeroRonda + " EN MARCHA! (Sitios A y B activos)", ColorRGBA.Orange, 3.0f);
        }
    }

    @Override
    public void alPlantarBomba(String sitio, Vector3f posicion) {
        cerrarTienda();
        jugadorTieneC4 = false;
        for (Bot b : listaBots) {
            b.setTieneC4(false);
        }

        nodoBombaPlantada.setLocalTranslation(posicion.x, 0.02f, posicion.z);
        nodoBombaPlantada.setCullHint(Spatial.CullHint.Inherit);
        estadoLedC4Anterior = false;

        if (sistemaAudio != null) {
            sistemaAudio.reproducirC4("plantar", posicion, 0f);
        }

        if (conexion != null && conexion.isConnected()) {
            conexion.send(new MsgBombaC4(MsgBombaC4.PLANTADA, sitio, posicion.x, posicion.y, posicion.z, equipoJugador));
        }

        if (equipoJugador == ConstantesJuego.EQUIPO_TERRORISTA) {
            sumarDinero(GestorRondas.RECOMPENSA_PLANTAR_O_DESACTIVAR_INDIVIDUAL);
        }
        actualizarHUDCompleto();
        hud.mostrarBannerRonda("BOMBA C4 PLANTADA EN PUNTO " + sitio + "!", ColorRGBA.Red, 4.0f);
    }

    @Override
    public void alDetonarBomba(Vector3f posicion) {
        nodoBombaPlantada.setCullHint(Spatial.CullHint.Always);
        temblorCamara = 0.90f;
        hud.activarOverlayFlash(0.85f);
        if (mejorasGraficas != null) {
            mejorasGraficas.activarFlashExplosion(posicion, new ColorRGBA(1.0f, 0.55f, 0.14f, 1f));
        }

        if (sistemaAudio != null) {
            sistemaAudio.reproducirC4("explosion", posicion, 1.0f);
        }

        if (conexion != null && conexion.isConnected()) {
            conexion.send(new MsgBombaC4(MsgBombaC4.DETONADA, "", posicion.x, posicion.y, posicion.z, ConstantesJuego.EQUIPO_TERRORISTA));
        }

        if (jugadorVivo) {
            float distJugador = jugador.getPhysicsLocation().distance(posicion);
            if (distJugador < 34f) {
                int danoExp = Math.round(240f * (1f - distJugador / 34f));
                alDanarJugadorConOrigen(danoExp, "Onda expansiva del C4 (-" + danoExp + ")", ColorRGBA.Red, posicion);
            }
        }
        for (Bot b : listaBots) {
            if (!b.estaVivo()) continue;
            float distBot = b.getPosicion().distance(posicion);
            if (distBot < 34f) {
                int danoExp = Math.round(240f * (1f - distBot / 34f));
                if (b.recibirDano(danoExp) <= 0) {
                    if (gestorEfectos != null) {
                        gestorEfectos.crearCadaverBot(b.getPosicion(), b.getDireccionVista(), b.getEquipo(), !configPartida.esModoPorEquipos(), b.getId(), false);
                    }
                    gestorGranadas.limpiarBot(b.getId());
                    b.morir(motorFisicas, mundoDisparable);
                }
            }
        }
    }

    @Override
    public void alTerminarRonda(int equipoGanador, String motivo, int recompensaJugador) {
        cerrarTienda();
        apuntando = false;
        fovActual = 45f;
        int topeDinero = configPartida.esCompetitivo()
                ? GestorEconomiaCS.TOPE_DINERO_COMPETITIVO
                : GestorEconomiaCS.TOPE_DINERO_CASUAL;
        for (Bot bot : listaBots) {
            if (!bot.estaVivo()) {
                bot.marcarMuerteFinRonda();
            }
            int pagoBot = (bot.getEquipo() == equipoGanador)
                    ? GestorEconomiaCS.RECOMPENSA_VICTORIA_ESTANDAR
                    : gestorRondas.getBonusDerrotaActual(bot.getEquipo());
            bot.sumarDineroBot(pagoBot, topeDinero);
        }

        if (nodoMiraFrancotirador != null) {
            nodoMiraFrancotirador.setCullHint(Spatial.CullHint.Always);
        }
        progresoBomba = 0f;
        hud.actualizarBarraProgresoBomba(false, "", 0f, ColorRGBA.Orange);
        sumarDinero(recompensaJugador);

        if (sistemaAudio != null && motivo != null && motivo.toUpperCase().contains("DESACTIV")) {
            sistemaAudio.reproducirC4("desactivar", gestorRondas.getPosBombaPlantada(), 0f);
        }

        if (equipoGanador == equipoJugador) {
            rondasGanadasJugador++;
        }
        actualizarHUDCompleto();

        if (!mostrandoVictoriaPartida) {
            String nombreGanador = ConstantesJuego.nombreCompletoEquipo(equipoGanador);
            ColorRGBA colorBanner = (equipoGanador == equipoJugador) ? ColorRGBA.Green : ColorRGBA.Red;
            String detalleEco = gestorRondas.getUltimoConceptoEconomia(equipoJugador);
            hud.mostrarBannerRonda("GANAN " + nombreGanador + " (" + motivo + ")  |  " + detalleEco, colorBanner, 3.6f);
        }
    }

    private void finalizarPartidaConVictoria(int equipoCampeon, String resumenCampeon) {
        if (mostrandoVictoriaPartida) return;

        cerrarTienda();
        apuntando = false;
        gatilloPresionado = false;
        fovActual = 45f;
        if (nodoMiraFrancotirador != null) {
            nodoMiraFrancotirador.setCullHint(Spatial.CullHint.Always);
        }
        progresoBomba = 0f;
        hud.actualizarBarraProgresoBomba(false, "", 0f, ColorRGBA.Orange);

        mostrandoVictoriaPartida = true;
        tiempoVictoriaPartida = 3.8f;

        victoriaPartidaActual = (equipoCampeon == equipoJugador)
                || (resumenCampeon != null && resumenCampeon.toUpperCase().contains("TU"));

        String titulo = victoriaPartidaActual ? "VICTORIA!" : "FIN DE PARTIDA";
        String subtitulo = resumenCampeon + "  -  Calculando recompensas en el menu...";
        hud.mostrarAnimacionVictoria(victoriaPartidaActual, titulo, subtitulo, tiempoVictoriaPartida);
    }

    @Override
    public void alTerminarPartida(int equipoCampeon, String resumenCampeon) {
        finalizarPartidaConVictoria(equipoCampeon, resumenCampeon);
    }

    private void equiparSlotTactico(int slot) {
        if (slot == 1) {
            if (slotPistola < 0) {
                hud.mostrarAviso("No llevas pistola equipada", ColorRGBA.Yellow);
                return;
            }
            equiparArma(slotPistola);
        } else if (slot == 2) {
            if (slotPrincipal < 0) {
                hud.mostrarAviso("Sin arma principal: pulsa [B / T] o [F2]", ColorRGBA.Yellow);
                return;
            }
            equiparArma(slotPrincipal);
        } else if (slot == 3) {
            equiparArma(ConstantesJuego.INDICE_CUCHILLO);
        } else if (slot == 4) {
            if (totalGranadas() <= 0) {
                hud.mostrarAviso("No te quedan granadas: pulsa [B / T]", ColorRGBA.Yellow);
                return;
            }
            if (armaActual == ConstantesJuego.INDICE_GRANADA) {
                seleccionarSiguienteGranadaDisponible();
                reconstruirModeloArmaActual();
                actualizarMunicionHUD();
            } else {
                if (inventarioGranadas[granadaSeleccionada] <= 0) {
                    seleccionarSiguienteGranadaDisponible();
                }
                equiparArma(ConstantesJuego.INDICE_GRANADA);
            }
        }
        actualizarHUDCompleto();
    }

    private void seleccionarSiguienteGranadaDisponible() {
        for (int i = 1; i <= 4; i++) {
            int candidato = (granadaSeleccionada + i) % 4;
            if (inventarioGranadas[candidato] > 0) {
                granadaSeleccionada = candidato;
                return;
            }
        }
    }

    private void equiparArma(int indiceArma) {
        if (indiceArma == armaActual) return;
        armaAnterior = armaActual;
        armaActual = indiceArma;
        recargando = false;
        tiempoRecarga = 0f;
        apuntando = false;
        fovActual = 45f;
        if (nodoMiraFrancotirador != null) {
            nodoMiraFrancotirador.setCullHint(Spatial.CullHint.Always);
        }
        gatilloPresionado = false;
        retrocesoArma = 0f;
        disparosConsecutivos = 0;
        animacionCuchillo = 0f;
        reconstruirModeloArmaActual();
        actualizarMunicionHUD();
        if (animadorArma != null) {
            animadorArma.iniciarEquipar();
        }
    }

    private void actualizarMunicionHUD() {
        int balas = (armaActual >= 0 && armaActual < Arsenal.ARSENAL.length) ? balasPorArma[armaActual] : 0;
        int reserva = (armaActual >= 0 && armaActual < Arsenal.ARSENAL.length) ? balasReservaPorArma[armaActual] : 0;
        int idxCuchillo = Math.max(
            inventarioJugador.getCuchilloEquipado(),
            sistemaProgresion != null ? sistemaProgresion.getCuchilloDesbloqueadoMaximo() : 0
        );
        String nombreCuchillo = InventarioJugador.NOMBRES_CUCHILLOS[idxCuchillo];
        hud.actualizarTextoMunicion(armaActual, balas, reserva, granadaSeleccionada, inventarioGranadas[granadaSeleccionada], recargando, nombreCuchillo);
    }

    private void lanzarGranadaActual(boolean lanzamientoLargo) {
        if (enfriamientoDisparo > 0f) return;
        if (totalGranadas() <= 0) {
            hud.mostrarAviso("No te quedan granadas (Pulsa [B / T])", ColorRGBA.Yellow);
            return;
        }
        if (inventarioGranadas[granadaSeleccionada] <= 0) {
            seleccionarSiguienteGranadaDisponible();
        }

        int tipo = granadaSeleccionada;
        inventarioGranadas[tipo]--;
        enfriamientoDisparo = 0.55f;

        Vector3f origen = cam.getLocation();
        Vector3f dir = cam.getDirection();
        gestorGranadas.lanzarGranada(tipo, origen, dir, lanzamientoLargo);

        if (conexion != null && conexion.isConnected()) {
            conexion.send(new MsgGranada(
                    conexion.getId(), tipo,
                    origen.x, origen.y, origen.z,
                    dir.x, dir.y, dir.z,
                    lanzamientoLargo
            ));
        }

        if (armaActual == ConstantesJuego.INDICE_GRANADA) {
            if (totalGranadas() <= 0) {
                int siguiente = (slotPrincipal >= 0) ? slotPrincipal : (slotPistola >= 0 ? slotPistola : ConstantesJuego.INDICE_CUCHILLO);
                equiparArma(siguiente);
            } else {
                if (inventarioGranadas[granadaSeleccionada] <= 0) {
                    seleccionarSiguienteGranadaDisponible();
                }
                reconstruirModeloArmaActual();
                if (animadorArma != null) {
                    animadorArma.registrarLanzamientoGranada();
                }
                actualizarMunicionHUD();
            }
        }
        actualizarHUDCompleto();
    }

    private void iniciarRecarga() {
        if (armaActual < 0 || armaActual >= Arsenal.ARSENAL.length) return;
        Arsenal.Arma a = Arsenal.ARSENAL[armaActual];
        if (!recargando && balasPorArma[armaActual] < a.cargador) {
            if (balasReservaPorArma[armaActual] <= 0) {
                hud.mostrarAviso("Sin municion de reserva", ColorRGBA.Red);
                return;
            }
            recargando = true;
            tiempoRecarga = 0f;
                disparosConsecutivos = 0;
            apuntando = false;
            if (sistemaAudio != null) {
                sistemaAudio.reproducirRecarga(cam.getLocation(), true);
            }
            actualizarMunicionHUD();
        }
    }

    private void atacarConCuchillo(boolean golpeFuerte) {
        if (enfriamientoDisparo > 0f) return;

        enfriamientoDisparo = golpeFuerte ? 0.72f : 0.36f;
        animacionCuchillo = 1.0f;
        if (animadorArma != null) {
            animadorArma.registrarAtaqueCuchillo(golpeFuerte);
        }
        if (sistemaAudio != null) {
            sistemaAudio.reproducirDisparo("Karambit", cam.getLocation(), true);
        }

        CollisionResults resultados = new CollisionResults();
        Ray rayo = new Ray(cam.getLocation(), cam.getDirection());
        mundoDisparable.collideWith(rayo, resultados);

        if (resultados.size() > 0) {
            CollisionResult impacto = resultados.getClosestCollision();
            if (impacto.getDistance() <= 2.9f) {
                Boolean esCabeza = impacto.getGeometry().getUserData("esCabeza");
                boolean headshot = (esCabeza != null && esCabeza);
                int danoBase = golpeFuerte ? 100 : 65;
                int dano = headshot ? danoBase * 2 : danoBase;

                Integer idBot = impacto.getGeometry().getUserData("idBot");
                if (idBot != null) {
                    Bot botImpactado = buscarBotPorId(idBot);
                    if (botImpactado != null && botImpactado.estaVivo()) {
                        if (configPartida.esModoPorEquipos() && botImpactado.getEquipo() == equipoJugador) {
                            hud.mostrarAviso("Es tu aliado! Fuego amigo desactivado", ColorRGBA.Cyan);
                        } else {
                            if (gestorEfectos != null) {
                                gestorEfectos.crearEfectoImpactoSangre(impacto.getContactPoint(), cam.getDirection(), headshot);
                            }
                            hud.mostrarHitmarker(headshot || golpeFuerte);
                            alDanarBot(botImpactado, dano, "BAJA A CUCHILLO! +$1500", 1500, false);
                        }
                    }
                }

                Integer idVictima = impacto.getGeometry().getUserData("idJugador");
                if (idVictima != null && conexion != null && conexion.isConnected()) {
                    if (gestorEfectos != null) {
                        gestorEfectos.crearEfectoImpactoSangre(impacto.getContactPoint(), cam.getDirection(), headshot);
                    }
                    hud.mostrarHitmarker(headshot || golpeFuerte);
                    conexion.send(new MsgDisparo(conexion.getId(), idVictima, ConstantesJuego.INDICE_CUCHILLO, headshot, dano));
                }
            }
        }
    }

    private float calcularDispersionActual() {
        if (armaActual < 0 || armaActual >= Arsenal.ARSENAL.length) {
            return 0.02f;
        }
        Arsenal.Arma a = Arsenal.ARSENAL[armaActual];
        boolean enElAire = (jugador != null && !jugador.onGround());
        float velActual = velocidadHorizontalActual.length();
        float umbralPrecisionCS = obtenerVelocidadMaximaArmaActual() * 0.34f;
        boolean moviendoseRapido = velActual > umbralPrecisionCS;
        boolean esSniper = esFrancotirador(armaActual);

        float baseArma = a.dispersion * (apuntando ? 0.45f : 1.0f);
        if (sprintActivo) baseArma += 0.075f;

        // En parado, las tres primeras balas de un arma de proyectil único
        // parten del centro de la mira. El patrón y la dispersión empiezan después.
        if (a.perdigones == 1 && !enElAire && !moviendoseRapido
                && disparosConsecutivos < 3) {
            return 0f;
        }

        if (a.perdigones > 1) {
            return baseArma + (moviendoseRapido ? 0.055f : 0f) + (enElAire ? 0.14f : 0f);
        }
        if (enElAire) {
            return Math.max(baseArma + 0.18f, 0.22f);
        }
        if (esSniper && !apuntando) {
            return moviendoseRapido ? 0.19f : 0.13f;
        }
        if (moviendoseRapido) {
            float exceso = FastMath.clamp((velActual - umbralPrecisionCS) / Math.max(0.05f, obtenerVelocidadMaximaArmaActual()), 0f, 1f);
            float penalizacionMov = teclaSigiloPresionada ? 0.024f : 0.115f;
            return baseArma + penalizacionMov * (0.35f + 0.65f * exceso);
        }
        if (disparosConsecutivos > 0) {
            float factorAgachado = agachado ? 0.65f : 1.0f;
            return baseArma + Math.min(0.036f, disparosConsecutivos * 0.0024f * factorAgachado);
        }
        return baseArma;
    }

    private void registrarImpactoEnEntidad(
            CollisionResult impacto,
            int idxArmaDisparada,
            float factorWallbang,
            boolean esWallbang,
            Map<Integer, Integer> danoTotalBot,
            Map<Integer, Boolean> headshotBot,
            Map<Integer, Boolean> wallbangBot,
            boolean[] flagsImpacto) {

        Boolean esCabeza = impacto.getGeometry().getUserData("esCabeza");
        boolean headshot = (esCabeza != null && esCabeza);
        Arsenal.Arma a = Arsenal.ARSENAL[idxArmaDisparada];
        int danoBase = headshot ? a.danoCabeza : a.danoCuerpo;

        boolean objetivoConBlindaje = configPartida.tieneC4() && !gestorRondas.esRondaDePistolas();
        float penetracionArmor = Math.max(a.penetracionBlindaje, MecanicasCombateCS.obtenerPenetracionBlindaje(idxArmaDisparada));
        int danoCalculado = MecanicasCombateCS.calcularDanoConBlindaje(danoBase, penetracionArmor, objetivoConBlindaje);

        if (esWallbang) {
            danoCalculado = Math.max(1, Math.round(danoCalculado * factorWallbang));
        }

        Integer idBot = impacto.getGeometry().getUserData("idBot");
        if (idBot != null) {
            Bot botObj = buscarBotPorId(idBot);
            if (botObj != null && configPartida.esModoPorEquipos() && botObj.getEquipo() == equipoJugador) {
                flagsImpacto[2] = true;
            } else {
                flagsImpacto[0] = true;
                if (headshot) flagsImpacto[1] = true;
                danoTotalBot.put(idBot, danoTotalBot.getOrDefault(idBot, 0) + danoCalculado);
                if (headshot) headshotBot.put(idBot, true);
                if (esWallbang) wallbangBot.put(idBot, true);
                if (gestorEfectos != null) {
                    gestorEfectos.crearEfectoImpactoSangre(impacto.getContactPoint(), cam.getDirection(), headshot);
                }
            }
        }

        Integer idVictima = impacto.getGeometry().getUserData("idJugador");
        if (idVictima != null && conexion != null && conexion.isConnected()) {
            flagsImpacto[0] = true;
            if (headshot) flagsImpacto[1] = true;
            if (gestorEfectos != null) {
                gestorEfectos.crearEfectoImpactoSangre(impacto.getContactPoint(), cam.getDirection(), headshot);
            }
            conexion.send(new MsgDisparo(conexion.getId(), idVictima, idxArmaDisparada, headshot, danoCalculado));
        }
    }

    private void disparar() {
        if (recargando || armaActual < 0 || armaActual >= Arsenal.ARSENAL.length) return;
        final int idxArmaDisparada = armaActual;
        boolean pistolaSinCooldown = esPistola(idxArmaDisparada);
        if (!pistolaSinCooldown && enfriamientoDisparo > 0f) return;

        if (balasPorArma[idxArmaDisparada] <= 0) {
            iniciarRecarga();
            return;
        }

        Arsenal.Arma a = Arsenal.ARSENAL[idxArmaDisparada];
        boolean esSniper = esFrancotirador(idxArmaDisparada);
        balasPorArma[idxArmaDisparada]--;
        enfriamientoDisparo = pistolaSinCooldown ? Math.max(0.08f, a.cadencia * 0.82f) : a.cadencia;
        tiempoDesdeUltimoDisparo = 0f;

        if (sistemaAudio != null) {
            sistemaAudio.reproducirDisparo(a.nombre, cam.getLocation(), true);
        }

        int disparoActualRafaga = disparosConsecutivos;
        float dispersionTotal = calcularDispersionActual();
        Vector2f offsetPatron = (a.perdigones == 1 && disparoActualRafaga < 3)
                ? Vector2f.ZERO.clone()
                : MecanicasCombateCS.obtenerOffsetPatron(idxArmaDisparada,
                        Math.max(1, disparoActualRafaga - 2));

        disparosConsecutivos++;
        retrocesoArma = Math.min(1.5f, retrocesoArma + a.retroceso);
        if (animadorArma != null) {
            animadorArma.registrarDisparo(a.retroceso);
        }

        tiempoFogonazo = 0.05f;
        fogonazoArma.setCullHint(Spatial.CullHint.Inherit);
        actualizarMunicionHUD();

        for (Bot b : listaBots) {
            b.alertarPorRuido(cam.getLocation(), 40f);
        }

        Vector3f origenTrazadora = fogonazoArma.getWorldTranslation().clone();
        Vector3f arribaCam = cam.getUp().clone().normalizeLocal();
        Vector3f izquierdaCam = cam.getLeft().clone().normalizeLocal();
        if (mejorasGraficas != null) {
            mejorasGraficas.activarFlashDisparo(origenTrazadora, a.colorTrazadora);
        }
        if (gestorEfectos != null && !esSniper) {
            gestorEfectos.crearCasquilloExpulsado(
                    cam.getLocation().add(cam.getDirection().mult(0.45f)).addLocal(izquierdaCam.mult(-0.18f)),
                    izquierdaCam.negate(),
                    arribaCam
            );
        }

        Map<Integer, Integer> danoTotalBot = new HashMap<Integer, Integer>();
        Map<Integer, Boolean> headshotBot = new HashMap<Integer, Boolean>();
        Map<Integer, Boolean> wallbangBot = new HashMap<Integer, Boolean>();
        boolean[] flagsImpacto = new boolean[]{false, false, false};

        float escalaPatron = (agachado ? 0.78f : 1.0f) * (a.retroceso / 0.05f);

        for (int i = 0; i < a.perdigones; i++) {
            Vector3f direccionRayo = cam.getDirection().clone();

            if (a.perdigones == 1 && (offsetPatron.x != 0f || offsetPatron.y != 0f)) {
                direccionRayo.addLocal(arribaCam.mult(offsetPatron.y * escalaPatron));
                direccionRayo.addLocal(izquierdaCam.mult(-offsetPatron.x * escalaPatron));
                direccionRayo.normalizeLocal();
            }

            if (dispersionTotal > 0f) {
                ThreadLocalRandom aleatorio = ThreadLocalRandom.current();
                direccionRayo = MecanicasCombateCS.aplicarDispersionAngular(
                        direccionRayo, arribaCam, izquierdaCam,
                        dispersionTotal, aleatorio.nextFloat(), aleatorio.nextFloat());
            }

            CollisionResults resultados = new CollisionResults();
            Ray rayo = new Ray(cam.getLocation(), direccionRayo);
            mundoDisparable.collideWith(rayo, resultados);

            if (resultados.size() > 0) {
                CollisionResult impacto = resultados.getClosestCollision();
                Vector3f puntoImpacto = impacto.getContactPoint();

                gestorGranadas.crearTrazadora(origenTrazadora, puntoImpacto, a.colorTrazadora);
                gestorGranadas.registrarMarcaImpacto(puntoImpacto);

                Integer idBot = impacto.getGeometry().getUserData("idBot");
                Integer idVictima = impacto.getGeometry().getUserData("idJugador");

                if (idBot != null || idVictima != null) {
                    registrarImpactoEnEntidad(
                        impacto, idxArmaDisparada, 1.0f, false,
                        danoTotalBot, headshotBot, wallbangBot, flagsImpacto
                    );
                } else {
                    if (gestorEfectos != null) {
                        gestorEfectos.crearEfectoImpactoSuperficie(puntoImpacto, impacto.getContactNormal(), a.colorTrazadora);
                    }
                    MecanicasCombateCS.ResultadoWallbang wb = MecanicasCombateCS.evaluarPenetracionSuperficie(
                        impacto, direccionRayo, idxArmaDisparada
                    );
                    if (wb.penetro && wb.puntoSalida != null) {
                        gestorGranadas.registrarMarcaImpacto(wb.puntoSalida);
                        Vector3f origenSalida = wb.puntoSalida.add(direccionRayo.mult(0.03f));
                        CollisionResults resTrasPared = new CollisionResults();
                        Ray rayoWallbang = new Ray(origenSalida, direccionRayo);
                        mundoDisparable.collideWith(rayoWallbang, resTrasPared);

                        if (resTrasPared.size() > 0) {
                            CollisionResult impactoTrasPared = resTrasPared.getClosestCollision();
                            Vector3f puntoFinalWB = impactoTrasPared.getContactPoint();
                            gestorGranadas.crearTrazadora(origenSalida, puntoFinalWB, a.colorTrazadora);
                            gestorGranadas.registrarMarcaImpacto(puntoFinalWB);

                            registrarImpactoEnEntidad(
                                impactoTrasPared, idxArmaDisparada, wb.factorDano, true,
                                danoTotalBot, headshotBot, wallbangBot, flagsImpacto
                            );
                        } else {
                            gestorGranadas.crearTrazadora(origenSalida, origenSalida.add(direccionRayo.mult(45f)), a.colorTrazadora);
                        }
                    }
                }
            } else {
                Vector3f puntoLejano = cam.getLocation().add(direccionRayo.mult(120f));
                gestorGranadas.crearTrazadora(origenTrazadora, puntoLejano, a.colorTrazadora);
            }
        }

        if (flagsImpacto[0]) {
            hud.mostrarHitmarker(flagsImpacto[1]);
        } else if (flagsImpacto[2]) {
            hud.mostrarAviso("Cuidado! Es un aliado de tu equipo", ColorRGBA.Cyan);
        }

        for (Map.Entry<Integer, Integer> entrada : danoTotalBot.entrySet()) {
            Bot botImpactado = buscarBotPorId(entrada.getKey());
            if (botImpactado != null && botImpactado.estaVivo()) {
                int dano = entrada.getValue();
                boolean huboHeadshot = headshotBot.getOrDefault(entrada.getKey(), false);
                boolean huboWallbang = wallbangBot.getOrDefault(entrada.getKey(), false);
                int recompensa = Arsenal.obtenerRecompensaBaja(idxArmaDisparada);
                String tagWB = huboWallbang ? " [WALLBANG]" : "";
                String msg = huboHeadshot
                    ? "HEADSHOT" + tagWB + "! +$" + recompensa + " (Bot #" + botImpactado.getId() + ")"
                    : "Bot #" + botImpactado.getId() + " eliminado" + tagWB + "! +$" + recompensa;
                aplicarImpactoFisicoBot(botImpactado, cam.getDirection(), idxArmaDisparada);
                alDanarBot(botImpactado, dano, msg, recompensa, huboWallbang);
            }
        }

        if (armaActual == idxArmaDisparada && balasPorArma[idxArmaDisparada] == 0) {
            iniciarRecarga();
        }
        if (esSniper && a.cadencia >= 0.75f) {
            apuntando = false;
        }
    }

    private Bot buscarBotPorId(int id) {
        for (Bot b : listaBots) {
            if (b.getId() == id) return b;
        }
        return null;
    }

    private Bot buscarAliadoVivo() {
        if (!configPartida.esModoPorEquipos()) return null;
        for (Bot b : listaBots) {
            if (b.estaVivo() && b.getEquipo() == equipoJugador) return b;
        }
        return null;
    }

    private Vector3f obtenerPosicionBombaRadar() {
        if (!configPartida.tieneC4()) return null;
        if (gestorRondas.isBombaPlantada()) return gestorRondas.getPosBombaPlantada();
        if (gestorObjetosSuelo != null) {
            Vector3f c4Caida = gestorObjetosSuelo.getPosicionC4Caida();
            if (c4Caida != null) return c4Caida;
        }
        if (equipoJugador == ConstantesJuego.EQUIPO_TERRORISTA) {
            for (Bot b : listaBots) {
                if (b.estaVivo() && b.tieneC4()) return b.getPosicion();
            }
        }
        return null;
    }

    private void avanzarArmaGunGameJugador() {
        if (nivelGunGameJugador >= Arsenal.ARSENAL.length) {
            finalizarPartidaConVictoria(equipoJugador, "TU (JUGADOR) - CARRERA COMPLETADA");
            return;
        }
        nivelGunGameJugador++;
        if (nivelGunGameJugador < Arsenal.ARSENAL.length) {
            armasCompradas[nivelGunGameJugador] = true;
            balasPorArma[nivelGunGameJugador] = Arsenal.ARSENAL[nivelGunGameJugador].cargador;
            balasReservaPorArma[nivelGunGameJugador] = Arsenal.ARSENAL[nivelGunGameJugador].cargador * 3;
            if (Arsenal.ARSENAL[nivelGunGameJugador].categoria == 0) slotPistola = nivelGunGameJugador;
            else slotPrincipal = nivelGunGameJugador;
            equiparArma(nivelGunGameJugador);
            hud.mostrarAviso("ASCENSO DE ARMA! -> " + Arsenal.ARSENAL[nivelGunGameJugador].nombre, ColorRGBA.Cyan);
        } else {
            equiparArma(ConstantesJuego.INDICE_CUCHILLO);
            hud.mostrarAviso("ULTIMO NIVEL! Consigue una baja con CUCHILLO para ganar", ColorRGBA.Orange);
        }
    }

    private void registrarEstadisticaYBannerRacha(boolean esHS, boolean esCuchillo) {
        rachaSinMorir++;
        multiKillActual++;
        ventanaMultiKill = 5.5f;

        if (esHS) headshotsPartida++;
        if (esCuchillo) bajasCuchilloPartida++;

        String tituloRacha = null;
        ColorRGBA colorRacha = new ColorRGBA(1.0f, 0.84f, 0.22f, 1f);

        if (multiKillActual == 2) {
            tituloRacha = "DOBLE BAJA!";
        } else if (multiKillActual == 3) {
            tituloRacha = "TRIPLE BAJA!";
            colorRacha = ColorRGBA.Orange;
        } else if (multiKillActual == 4) {
            tituloRacha = "CUADRUPLE BAJA!";
            colorRacha = new ColorRGBA(1.0f, 0.45f, 0.20f, 1f);
        } else if (multiKillActual >= 5) {
            tituloRacha = "MASACRE x" + multiKillActual + "!";
            colorRacha = new ColorRGBA(1.0f, 0.25f, 0.25f, 1f);
        } else if (rachaSinMorir == 5) {
            tituloRacha = "RACHA DE 5 BAJAS!";
            colorRacha = ColorRGBA.Cyan;
        } else if (rachaSinMorir == 8) {
            tituloRacha = "IMPARABLE (8 BAJAS)!";
            colorRacha = ColorRGBA.Cyan;
        } else if (rachaSinMorir >= 12 && rachaSinMorir % 4 == 0) {
            tituloRacha = "LEYENDA (" + rachaSinMorir + " BAJAS)!";
            colorRacha = new ColorRGBA(0.75f, 0.52f, 1.0f, 1f);
        }

        if (tituloRacha != null) {
            hud.mostrarBannerRacha(tituloRacha, "Racha sin morir: " + rachaSinMorir, colorRacha);
        }
    }

    private void procesarMuerteBot(Bot bot, boolean esHS) {
        boolean llevabaC4 = bot.tieneC4();
        Vector3f posBot = bot.getPosicion().clone();
        Vector3f dirBot = bot.getDireccionVista().clone();
        int idxArmaBot = bot.getIndiceArmaActual();

        if (gestorEfectos != null) {
            gestorEfectos.crearCadaverBot(posBot, dirBot, bot.getEquipo(), !configPartida.esModoPorEquipos(), bot.getId(), esHS);
        }
        if (gestorObjetosSuelo != null && configPartida.tieneTienda() && idxArmaBot >= 0 && idxArmaBot < Arsenal.ARSENAL.length) {
            Arsenal.Arma aBot = Arsenal.ARSENAL[idxArmaBot];
            gestorObjetosSuelo.soltarArma(idxArmaBot, aBot.cargador, aBot.cargador * 2, posBot.add(0f, 1.1f, 0f), dirBot, 0.25f);
        }

        gestorGranadas.limpiarBot(bot.getId());
        bot.morir(motorFisicas, mundoDisparable);

        if (llevabaC4 && configPartida.tieneC4() && !gestorRondas.isBombaPlantada()) {
            if (gestorObjetosSuelo != null) {
                gestorObjetosSuelo.soltarC4(posBot.add(0f, 1.0f, 0f), dirBot, 0.20f);
                hud.mostrarAviso("El portador del C4 ha caido! El C4 esta en el suelo", ColorRGBA.Orange);
            } else {
                reasignarC4ATerroristaVivo();
            }
        }
    }

    public void alDanarBot(Bot bot, int dano, String mensajeMuerte, int recompensa, boolean esWallbang) {
        if (!bot.estaVivo() || mostrandoVictoriaPartida) return;
        boolean esHS = mensajeMuerte != null && mensajeMuerte.toUpperCase().contains("HEADSHOT");

        if (sistemaAudio != null) {
            boolean conBlindaje = configPartida.tieneC4() && !gestorRondas.esRondaDePistolas();
            sistemaAudio.reproducirImpacto(esHS, conBlindaje, bot.getPosicion().add(0f, 1.5f, 0f), true);
        }

        int vidaRestante = bot.recibirDano(dano);
        if (vidaRestante <= 0) {
            bajas++;
            sumarDinero(recompensa);
            gestorRondas.registrarBajaEquipo(equipoJugador);
            procesarMuerteBot(bot, esHS);

            boolean esCuchillo = (armaActual == ConstantesJuego.INDICE_CUCHILLO);
            String armaUsada = (armaActual >= 0 && armaActual < Arsenal.ARSENAL.length)
                    ? Arsenal.ARSENAL[armaActual].nombre
                    : (esCuchillo ? "Cuchillo" : "Granada");
            if (esWallbang) {
                armaUsada += " [WB]";
            }
            hud.registrarBajaKillfeed("Tu", equipoJugador, "Bot #" + bot.getId(), bot.getEquipo(), armaUsada, esHS);
            registrarEstadisticaYBannerRacha(esHS, esCuchillo);

            if (configPartida.getModoJuego() == ConfiguracionPartida.MODO_CARRERA_ARMAMENTO) {
                avanzarArmaGunGameJugador();
            } else {
                hud.mostrarAviso(mensajeMuerte, ColorRGBA.Orange);
            }
            actualizarHUDCompleto();
        } else {
            String tagWB = esWallbang ? " [WALLBANG]" : "";
            hud.mostrarAviso("Impacto" + tagWB + " (-" + dano + ")", ColorRGBA.White);
        }
    }

    @Override
    public void alDanarBot(Bot bot, int dano, String mensajeMuerte, int recompensa) {
        alDanarBot(bot, dano, mensajeMuerte, recompensa, false);
    }

    private void mostrarIndicadorDireccionalDesde(Vector3f origenAtacante) {
        if (origenAtacante == null || cam == null) return;
        Vector3f dirAtacante = origenAtacante.subtract(cam.getLocation());
        dirAtacante.y = 0f;
        if (dirAtacante.lengthSquared() <= 0.001f) return;
        dirAtacante.normalizeLocal();

        Vector3f frente = cam.getDirection().clone();
        frente.y = 0f;
        if (frente.lengthSquared() <= 0.001f) return;
        frente.normalizeLocal();

        Vector3f derechaCam = frente.cross(Vector3f.UNIT_Y).normalizeLocal();
        float dotFrente = frente.dot(dirAtacante);
        float dotDer = derechaCam.dot(dirAtacante);
        float angulo = FastMath.atan2(-dotDer, dotFrente);
        hud.mostrarIndicadorDanoDireccional(angulo);
    }

    public void alDanarJugadorConOrigen(int dano, String mensajeAviso, ColorRGBA colorAviso, Vector3f origenAtacante) {
        if (!jugadorVivo || mostrandoVictoriaPartida) return;
        mostrarIndicadorDireccionalDesde(origenAtacante);
        hud.activarOverlayDano(0.38f);

        if (sistemaAudio != null) {
            sistemaAudio.reproducirImpacto(false, miVida > 100, cam.getLocation(), true);
        }

        int danoFinal = dano;
        if (miVida > 100) {
            float penetracionBot = tieneCasco ? 0.72f : 0.82f;
            danoFinal = MecanicasCombateCS.calcularDanoConBlindaje(dano, penetracionBot, true);
        }

        miVida -= danoFinal;
        if (miVida <= 100) {
            tieneCasco = false;
        }
        hud.actualizarVida(miVida);
        if (miVida <= 0) {
            Vector3f posMuerte = jugador.getPhysicsLocation().clone();
            jugadorVivo = false;
            tieneCasco = false;
            tieneKitDefuse = false;
            muertesJugador++;
            rachaSinMorir = 0;
            multiKillActual = 0;
                disparosConsecutivos = 0;
            velocidadHorizontalActual.set(Vector3f.ZERO);
            tiempoReaparicionJugador = 2.8f;

            if (gestorObjetosSuelo != null && configPartida.tieneTienda() && slotPrincipal >= 0 && slotPrincipal < Arsenal.ARSENAL.length) {
                gestorObjetosSuelo.soltarArma(
                        slotPrincipal,
                        balasPorArma[slotPrincipal],
                        balasReservaPorArma[slotPrincipal],
                        posMuerte.add(0f, 0.8f, 0f),
                        cam.getDirection(),
                        0.4f
                );
            }

            if (origenAtacante != null) {
                posicionAsesinoMuerte = origenAtacante.clone();
                tiempoCamaraMuerte = 2.0f;
            } else {
                posicionAsesinoMuerte = null;
                tiempoCamaraMuerte = 0f;
            }

            apuntando = false;
            fovActual = 45f;
            if (nodoMiraFrancotirador != null) {
                nodoMiraFrancotirador.setCullHint(Spatial.CullHint.Always);
            }
            gatilloPresionado = false;
            progresoBomba = 0f;
            hud.actualizarBarraProgresoBomba(false, "", 0f, ColorRGBA.Orange);
            cerrarTienda();
            nodoArma.setCullHint(Spatial.CullHint.Always);

            if (jugadorTieneC4) {
                jugadorTieneC4 = false;
                if (gestorObjetosSuelo != null && !gestorRondas.isBombaPlantada()) {
                    gestorObjetosSuelo.soltarC4(posMuerte.add(0f, 0.8f, 0f), cam.getDirection(), 0.35f);
                } else {
                    reasignarC4ATerroristaVivo();
                }
            }

            String msgMuerte = configPartida.permiteReaparicion()
                ? "ELIMINADO! Reapareciendo en 3 segundos..."
                : "HAS SIDO ELIMINADO! Observando aliados...";
            hud.mostrarAviso(msgMuerte, ColorRGBA.Red);
        } else {
            hud.mostrarAviso(mensajeAviso, colorAviso);
        }
    }

    @Override
    public void alDanarJugador(int dano, String mensajeAviso, ColorRGBA colorAviso) {
        alDanarJugadorConOrigen(dano, mensajeAviso, colorAviso, null);
    }

    @Override
    public void alDanarJugadorRemoto(int idVictima, int dano) {
        if (conexion != null && conexion.isConnected()) {
            conexion.send(new MsgDisparo(conexion.getId(), idVictima, 0, false, dano));
        }
    }

    @Override
    public void alMostrarHitmarker(boolean critico) { hud.mostrarHitmarker(critico); }

    @Override
    public void alMostrarAviso(String mensaje, ColorRGBA color) { hud.mostrarAviso(mensaje, color); }

    @Override
    public void alAplicarFlashJugador(float intensidad) {
        hud.activarOverlayFlash(intensidad);
        if (sistemaAudio != null) {
            sistemaAudio.reproducirGranada("flash", cam.getLocation());
        }
    }

    @Override
    public void alAplicarTemblorCamara(float intensidad) {
        temblorCamara = Math.max(temblorCamara, intensidad);
        if (mejorasGraficas != null && intensidad >= 0.35f) {
            mejorasGraficas.activarFlashExplosion(cam.getLocation(), new ColorRGBA(1.0f, 0.58f, 0.16f, 1f));
        }
        if (sistemaAudio != null && intensidad >= 0.4f) {
            sistemaAudio.reproducirGranada("frag", cam.getLocation());
        }
    }

    @Override
    public void simpleUpdate(float tpf) {
        animadorRemotos.actualizarRemotos(tpf);
        if (gestorEfectos != null) {
            gestorEfectos.actualizar(tpf);
        }

        if (apuntando && !Arsenal.permiteApuntar(armaActual)) {
            apuntando = false;
        }
        boolean mostrarMiraSniper = jugadorVivo && apuntando && !tienda.estaAbierta()
                && !recargando && esFrancotirador(armaActual) && !mostrandoVictoriaPartida;
        boolean mostrarMiraHolo = jugadorVivo && apuntando && !tienda.estaAbierta()
                && !recargando && esRifleConMira(armaActual) && !mostrandoVictoriaPartida;

        if (nodoMiraFrancotirador != null) {
            nodoMiraFrancotirador.setCullHint(mostrarMiraSniper ? Spatial.CullHint.Inherit : Spatial.CullHint.Always);
        }
        hud.setModoMiraHolo(mostrarMiraHolo, configUsuario != null ? configUsuario.getColorMira() : ColorRGBA.Green);
        hud.actualizarMiraDinamica(calcularDispersionActual(), mostrarMiraSniper || mostrarMiraHolo || !jugadorVivo || enMenuPrincipal || enLobbyPersonalizada || mostrandoVictoriaPartida);

        if (ventanaMultiKill > 0f) {
            ventanaMultiKill -= tpf;
            if (ventanaMultiKill <= 0f) {
                multiKillActual = 0;
            }
        }

        if (enMenuPrincipal) {
            if (enLobbyPersonalizada) {
                lobbyUI.actualizarHover(inputManager.getCursorPosition());
            } else {
                menuPrincipal.actualizarHover(inputManager.getCursorPosition());
                menuPrincipal.actualizarRuleta(tpf, sistemaAudio);
            }
            float angulo = timer.getTimeInSeconds() * 0.14f;
            cam.setLocation(new Vector3f(FastMath.cos(angulo) * 48f, 22f, FastMath.sin(angulo) * 48f));
            cam.lookAt(new Vector3f(0f, 3f, 0f), Vector3f.UNIT_Y);
            if (mejorasGraficas != null) {
                mejorasGraficas.actualizar(tpf, cam.getLocation());
            }
            return;
        }

        if (enPausa) {
            menuPausa.actualizarHover(inputManager.getCursorPosition());
            jugador.setWalkDirection(Vector3f.ZERO);
            return;
        }

        if (mapaActual != null && jugador != null && hud != null) {
            hud.actualizarZonaMapa(mapaActual.obtenerNombreZona(jugador.getPhysicsLocation()));
        }

        Vector3f pos = jugador.getPhysicsLocation();
        boolean esFFA = !configPartida.esModoPorEquipos();

        if (mostrandoVictoriaPartida) {
            jugador.setWalkDirection(Vector3f.ZERO);
            tiempoVictoriaPartida -= tpf;

            if (mejorasGraficas != null) {
                mejorasGraficas.actualizar(tpf, cam.getLocation());
            }
            hud.actualizarTablaPuntuacion(
                mostrandoTabla, gestorRondas, equipoJugador, jugadorVivo, jugadorTieneC4,
                bajas, muertesJugador, dinero, nivelGunGameJugador, listaBots
            );
            hud.actualizar(tpf, pos, cam.getDirection(), listaBots, otrosJugadores, obtenerPosicionBombaRadar(), esFFA);
            if (minimapaRadar != null) {
                minimapaRadar.actualizar(tpf, pos, cam.getDirection(), equipoJugador, listaBots, otrosJugadores, obtenerPosicionBombaRadar(), esFFA);
            }

            if (tiempoVictoriaPartida <= 0f) {
                mostrandoVictoriaPartida = false;
                hud.ocultarAnimacionVictoria();

                if (sistemaProgresion != null) {
                    sistemaProgresion.registrarFinPartida(
                        victoriaPartidaActual,
                        configPartida.esCompetitivo(),
                        bajas,
                        muertesJugador,
                        headshotsPartida,
                        bajasCuchilloPartida,
                        objetivosBombaPartida,
                        rondasGanadasJugador
                    );
                    hud.actualizarProgresion(sistemaProgresion);
                    if (sistemaCajas != null) {
                        sistemaCajas.sincronizarConNivel(sistemaProgresion.getNivel());
                    }
                }

                entrarEnMenuPrincipal();
            }
            return;
        }

        boolean enFaseCompra = (gestorRondas.getEstado() == GestorRondas.EstadoRonda.FASE_COMPRA);
        boolean combateActivo = (gestorRondas.getEstado() == GestorRondas.EstadoRonda.EN_CURSO);

        if (!jugadorVivo && configPartida.permiteReaparicion() && combateActivo) {
            tiempoReaparicionJugador -= tpf;
            if (tiempoReaparicionJugador <= 0f) {
                reaparecerJugadorArcade();
                pos = jugador.getPhysicsLocation();
            }
        }

        if (tienda.estaAbierta()) {
            tienda.actualizarHover(inputManager.getCursorPosition());
            if (!puedeComprarAhora()) {
                cerrarTienda();
                hud.mostrarAviso("Compra cerrada: fuera de zona o tiempo de compra", ColorRGBA.Yellow);
            }
        }

        if (gestorObjetosSuelo != null) {
            gestorObjetosSuelo.actualizar(
                    tpf,
                    pos,
                    jugadorVivo,
                    equipoJugador,
                    jugadorTieneC4,
                    slotPistola,
                    slotPrincipal,
                    listaBots,
                    configPartida.tieneC4(),
                    gestorRondas.isBombaPlantada(),
                    this
            );

            if (jugadorVivo && !tienda.estaAbierta()) {
                temporizadorAvisoSuelo += tpf;
                if (temporizadorAvisoSuelo >= 0.45f) {
                    temporizadorAvisoSuelo = 0f;
                    String textoMirado = gestorObjetosSuelo.obtenerTextoInteraccion(cam.getLocation(), cam.getDirection());
                    if (textoMirado != null) {
                        hud.mostrarAviso(textoMirado, ColorRGBA.Cyan);
                    }
                }
            }
        }

        boolean interactuandoBomba = false;
        if (configPartida.tieneC4() && jugadorVivo && combateActivo && teclaInteractuarPresionada && !tienda.estaAbierta()) {
            if (!gestorRondas.isBombaPlantada()) {
                if (!jugadorTieneC4) {
                    if (progresoBomba == 0f && mapaActual.obtenerSitioBombaEnPosicion(pos) != null) {
                        hud.mostrarAviso("Solo el Terrorista que lleva el C4 puede plantar", ColorRGBA.Yellow);
                    }
                } else {
                    String sitio = mapaActual.obtenerSitioBombaEnPosicion(pos);
                    if (sitio != null) {
                        cerrarTienda();
                        interactuandoBomba = true;
                        progresoBomba += tpf;
                        float ratioPlantar = progresoBomba / ConstantesJuego.TIEMPO_PLANTAR_C4;
                        hud.actualizarBarraProgresoBomba(true, "PLANTANDO C4 EN PUNTO " + sitio + "...", ratioPlantar, ColorRGBA.Orange);
                        if (progresoBomba >= ConstantesJuego.TIEMPO_PLANTAR_C4) {
                            progresoBomba = 0f;
                            hud.actualizarBarraProgresoBomba(false, "", 0f, ColorRGBA.Orange);
                            objetivosBombaPartida++;
                            gestorRondas.plantarBomba(sitio, pos);
                        }
                    }
                }
            } else if (equipoJugador == ConstantesJuego.EQUIPO_ANTITERRORISTA) {
                Vector3f posC4 = gestorRondas.getPosBombaPlantada();
                if (posC4 != null && pos.distance(posC4) <= 3.5f) {
                    interactuandoBomba = true;
                    progresoBomba += tpf;
                    float tiempoDefuseEfectivo = tieneKitDefuse
                        ? (ConstantesJuego.TIEMPO_DESACTIVAR_C4 * 0.5f)
                        : ConstantesJuego.TIEMPO_DESACTIVAR_C4;
                    float ratio = progresoBomba / tiempoDefuseEfectivo;
                    String etiquetaDefuse = tieneKitDefuse ? "DESACTIVANDO C4 [KIT 5s]..." : "DESACTIVANDO C4...";
                    hud.actualizarBarraProgresoBomba(true, etiquetaDefuse, ratio, ColorRGBA.Cyan);
                    if (progresoBomba >= tiempoDefuseEfectivo) {
                        progresoBomba = 0f;
                        hud.actualizarBarraProgresoBomba(false, "", 0f, ColorRGBA.Cyan);
                        objetivosBombaPartida++;
                        sumarDinero(GestorRondas.RECOMPENSA_PLANTAR_O_DESACTIVAR_INDIVIDUAL);
                        if (conexion != null && conexion.isConnected()) {
                            conexion.send(new MsgBombaC4(MsgBombaC4.DESACTIVADA, "", posC4.x, posC4.y, posC4.z, equipoJugador));
                        }
                        gestorRondas.desactivarBomba(equipoJugador);
                    }
                }
            }
        }
        if (!interactuandoBomba && progresoBomba > 0f) {
            progresoBomba = 0f;
            hud.actualizarBarraProgresoBomba(false, "", 0f, ColorRGBA.Orange);
        }

        if (gestorRondas.isBombaPlantada()) {
            boolean encendido = ((int) (timer.getTimeInSeconds() * 6f) % 2) == 0;
            ledBombaPlantada.setCullHint(encendido ? Spatial.CullHint.Inherit : Spatial.CullHint.Always);
            if (encendido && !estadoLedC4Anterior && sistemaAudio != null) {
                sistemaAudio.reproducirC4("bip", gestorRondas.getPosBombaPlantada(), 0.45f);
            }
            estadoLedC4Anterior = encendido;
        }

        boolean caminandoEnSigilo = false;
        if (jugadorVivo) {
            float alturaObjetivo = agachado ? 0.42f : 0.80f;
            alturaOjosActual = FastMath.interpolateLinear(Math.min(1f, tpf * 12f), alturaOjosActual, alturaObjetivo);

            boolean intentandoMoverse = (izquierda || derecha || adelante || atras) && !tienda.estaAbierta() && !enFaseCompra;
            caminandoEnSigilo = (teclaSigiloPresionada || agachado) && intentandoMoverse;
            sprintActivo = sprintPresionado && intentandoMoverse && jugador.onGround()
                    && !caminandoEnSigilo && !apuntando && energiaSprint > 0f;

            if (sprintActivo) {
                energiaSprint = Math.max(0f, energiaSprint - tpf * 34f);
                if (energiaSprint <= 0.01f) {
                    sprintActivo = false;
                    sprintAgotado = true;
                }
            } else {
                energiaSprint = Math.min(100f, energiaSprint + tpf * 23f);
                if (energiaSprint >= 28f) sprintAgotado = false;
            }

            if (intentandoMoverse && !caminandoEnSigilo && jugador.onGround()) {
                temporizadorPasos += tpf;
                if (temporizadorPasos >= (sprintActivo ? 0.29f : 0.42f)) {
                    temporizadorPasos = 0f;
                    if (sistemaAudio != null) {
                        sistemaAudio.reproducirPaso(pos, true);
                    }
                }
                for (Bot b : listaBots) {
                    b.alertarPorRuido(pos, 16f);
                }
            }

            direccionCaminar.set(Vector3f.ZERO);
            if (!enFaseCompra && !tienda.estaAbierta()) {
                Vector3f frenteCam = cam.getDirection().clone();
                frenteCam.y = 0f;
                if (frenteCam.lengthSquared() > 0f) frenteCam.normalizeLocal();

                Vector3f izquierdaCam = cam.getLeft().clone();
                izquierdaCam.y = 0f;
                if (izquierdaCam.lengthSquared() > 0f) izquierdaCam.normalizeLocal();

                if (adelante) direccionCaminar.addLocal(frenteCam);
                if (atras) direccionCaminar.subtractLocal(frenteCam);
                if (izquierda) direccionCaminar.addLocal(izquierdaCam);
                if (derecha) direccionCaminar.subtractLocal(izquierdaCam);

                if (direccionCaminar.lengthSquared() > 0f) {
                    direccionCaminar.normalizeLocal();
                    float velocidadObjetivo = obtenerVelocidadMaximaArmaActual();
                    if (agachado) velocidadObjetivo *= 0.42f;
                    else if (teclaSigiloPresionada) velocidadObjetivo *= 0.56f;
                    else if (sprintActivo) velocidadObjetivo *= 1.62f;
                    else if (apuntando) velocidadObjetivo *= 0.68f;
                    direccionCaminar.multLocal(velocidadObjetivo);
                }
            }

            boolean enSuelo = jugador.onGround();
            // Aceleracion por proyeccion y friccion tipo FPS tactico. Al invertir
            // la direccion, el input contrario frena primero la velocidad existente
            // (counter-strafe) en vez de girarla instantaneamente.
            MovimientoTacticoCS.actualizar(velocidadHorizontalActual, direccionCaminar, enSuelo, tpf);
            jugador.setWalkDirection(velocidadHorizontalActual);

            Vector3f posOjos = jugador.getPhysicsLocation().add(0f, alturaOjosActual, 0f);
            if (temblorCamara > 0f) {
                posOjos.addLocal(
                    (FastMath.nextRandomFloat() - 0.5f) * temblorCamara * 0.35f,
                    (FastMath.nextRandomFloat() - 0.5f) * temblorCamara * 0.35f,
                    (FastMath.nextRandomFloat() - 0.5f) * temblorCamara * 0.35f
                );
                temblorCamara = Math.max(0f, temblorCamara - tpf * 2.2f);
            }
            cam.setLocation(posOjos);
        } else {
            velocidadHorizontalActual.set(Vector3f.ZERO);
            jugador.setWalkDirection(Vector3f.ZERO);
            if (tiempoCamaraMuerte > 0f && posicionAsesinoMuerte != null) {
                tiempoCamaraMuerte -= tpf;
                Vector3f objetivoMuerte = posicionAsesinoMuerte.add(0f, 1.3f, 0f);
                Quaternion rotActual = cam.getRotation().clone();
                cam.lookAt(objetivoMuerte, Vector3f.UNIT_Y);
                Quaternion rotObjetivo = cam.getRotation().clone();
                rotActual.slerp(rotObjetivo, Math.min(1f, tpf * 6.5f));
                cam.setRotation(rotActual);
            } else {
                Bot aliado = buscarAliadoVivo();
                if (aliado != null) {
                    Vector3f posAliado = aliado.getPosicion();
                    cam.setLocation(posAliado.add(0f, 1.9f, 0f).subtract(cam.getDirection().mult(2.6f)));
                }
            }
        }

        float fovObjetivo = 45f;
        if (apuntando && jugadorVivo && Arsenal.permiteApuntar(armaActual)) {
            fovObjetivo = Arsenal.ARSENAL[armaActual].fovZoom;
        }
        if (Math.abs(fovActual - fovObjetivo) > 0.05f) {
            fovActual = FastMath.interpolateLinear(Math.min(1f, tpf * 14f), fovActual, fovObjetivo);
            float aspecto = (float) settings.getWidth() / (float) settings.getHeight();
            cam.setFrustumPerspective(fovActual, aspecto, 0.08f, 600f);
        }

        if (enfriamientoDisparo > 0f) {
            enfriamientoDisparo = Math.max(0f, enfriamientoDisparo - tpf);
        }
        if (enfriamientoRuedaArma > 0f) {
            enfriamientoRuedaArma = Math.max(0f, enfriamientoRuedaArma - tpf);
        }

        if (jugadorVivo && combateActivo && gatilloPresionado && !tienda.estaAbierta() && !recargando) {
            if (armaActual >= 0 && armaActual < Arsenal.ARSENAL.length && Arsenal.ARSENAL[armaActual].automatica && enfriamientoDisparo <= 0f) {
                disparar();
            }
        }

        if (recargando && armaActual >= 0 && armaActual < Arsenal.ARSENAL.length) {
            Arsenal.Arma a = Arsenal.ARSENAL[armaActual];
            tiempoRecarga += tpf;
            if (tiempoRecarga >= a.tiempoRecarga) {
                recargando = false;
                tiempoRecarga = 0f;
                int necesarias = a.cargador - balasPorArma[armaActual];
                int aCargar = Math.min(necesarias, balasReservaPorArma[armaActual]);
                balasPorArma[armaActual] += aCargar;
                balasReservaPorArma[armaActual] -= aCargar;
                actualizarMunicionHUD();
            }
        }

        if (tiempoFogonazo > 0f) {
            tiempoFogonazo -= tpf;
            if (tiempoFogonazo <= 0f) {
                fogonazoArma.setCullHint(Spatial.CullHint.Always);
            }
        }

        tiempoDesdeUltimoDisparo += tpf;
        retrocesoArma = Math.max(0f, retrocesoArma - tpf * 1.35f);
        if (disparosConsecutivos > 0 && tiempoDesdeUltimoDisparo > 0.22f) {
            int bajar = Math.max(1, (int) (tpf * 24f));
            disparosConsecutivos = Math.max(0, disparosConsecutivos - bajar);
        }
        animacionCuchillo = Math.max(0f, animacionCuchillo - tpf * 3.5f);

        if (mejorasGraficas != null) {
            mejorasGraficas.actualizar(tpf, cam.getLocation());
        }

        if (animadorArma != null) {
            // El temporizador cuenta hacia atrás; el animador necesita progreso 0 -> 1.
            float ratioRecarga = (recargando && armaActual >= 0 && armaActual < Arsenal.ARSENAL.length)
                    ? FastMath.clamp(1f - tiempoRecarga / Arsenal.ARSENAL[armaActual].tiempoRecarga, 0f, 1f)
                    : 0f;

            float duracionBomba = gestorRondas.isBombaPlantada()
                    ? (tieneKitDefuse ? ConstantesJuego.TIEMPO_DESACTIVAR_C4 * 0.5f : ConstantesJuego.TIEMPO_DESACTIVAR_C4)
                    : ConstantesJuego.TIEMPO_PLANTAR_C4;
            float ratioBomba = interactuandoBomba ? (progresoBomba / duracionBomba) : 0f;

            boolean moviendoseAhora = velocidadHorizontalActual.lengthSquared() > 0.0005f;

            animadorArma.actualizar(
                    tpf, cam, nodoArma, jugadorVivo, mostrarMiraSniper, apuntando,
                    recargando, ratioRecarga, interactuandoBomba, ratioBomba,
                    moviendoseAhora, !caminandoEnSigilo && moviendoseAhora, agachado
            );
        }

        int vivosT = contarVivosEquipo(ConstantesJuego.EQUIPO_TERRORISTA);
        int vivosCT = contarVivosEquipo(ConstantesJuego.EQUIPO_ANTITERRORISTA);
        int totalesT = contarTotalesEquipo(ConstantesJuego.EQUIPO_TERRORISTA);
        int totalesCT = contarTotalesEquipo(ConstantesJuego.EQUIPO_ANTITERRORISTA);

        int maxBajasFFA = bajas;
        String liderFFA = "Tu (Jugador)";
        for (Bot b : listaBots) {
            if (b.getBajas() > maxBajasFFA) {
                maxBajasFFA = b.getBajas();
                liderFFA = "Bot #" + b.getId();
            }
        }

        gestorRondas.actualizar(tpf, vivosT, vivosCT, totalesT, totalesCT, equipoJugador, maxBajasFFA, liderFFA);
        gestorGranadas.actualizar(tpf, pos, cam.getLocation(), cam.getDirection(), jugadorVivo, listaBots, otrosJugadores);

        int dificultadActual = configPartida.getDificultadEfectiva();
        Vector3f posC4Caida = (gestorObjetosSuelo != null) ? gestorObjetosSuelo.getPosicionC4Caida() : null;
        for (Bot bot : listaBots) {
            if (!bot.estaVivo() && configPartida.permiteReaparicion() && combateActivo) {
                bot.reducirTiempoReaparicion(tpf);
                if (bot.getTiempoParaReaparecer() <= 0f) {
                    bot.reaparecer(motorFisicas, mundoDisparable, esFFA, mapaActual);
                }
                continue;
            }

            boolean cegado = gestorGranadas.actualizarCegueraBot(tpf, bot);
            if (!bot.estaVivo() || !combateActivo || cegado || mostrandoVictoriaPartida) {
                continue;
            }

            bot.actualizar(
                    tpf, cam.getLocation(), jugadorVivo, equipoJugador, listaBots, mapaActual, gestorGranadas,
                    configPartida.tieneC4(), gestorRondas.isBombaPlantada(), gestorRondas.getPosBombaPlantada(),
                    posC4Caida, esFFA, dificultadActual
            );

            if (bot.haLanzadoGranada()) {
                gestorGranadas.lanzarGranada(
                        bot.getTipoGranadaLanzada(),
                        bot.getOrigenGranadaLanzada(),
                        bot.getDirGranadaLanzada(),
                        true
                );
            }

            if (bot.haDisparado()) {
                if (sistemaAudio != null) {
                    sistemaAudio.reproducirDisparo(bot.getNombreArmaActual(), bot.getOrigenDisparo(), false);
                }
                if (mejorasGraficas != null) {
                    mejorasGraficas.activarFlashDisparo(bot.getOrigenDisparo(), ColorRGBA.Orange);
                }
                gestorGranadas.crearTrazadora(bot.getOrigenDisparo(), bot.getDestinoDisparo(), ColorRGBA.Yellow);
                int danoBot = bot.getDanoRealizado();
                boolean botHS = bot.haHechoHeadshot();
                if (danoBot > 0) {
                    if (bot.haImpactadoJugador() && jugadorVivo) {
                        if (gestorEfectos != null) {
                            gestorEfectos.crearEfectoImpactoSangre(cam.getLocation(), bot.getDireccionVista(), botHS);
                        }
                        String msgImpactoBot = botHS
                                ? "Bot #" + bot.getId() + " te dio en la CABEZA! (-" + danoBot + ")"
                                : "Bot #" + bot.getId() + " te ha impactado (-" + danoBot + ")";
                        alDanarJugadorConOrigen(danoBot, msgImpactoBot, ColorRGBA.Red, bot.getPosicion());
                        if (!jugadorVivo) {
                            bot.registrarBaja();
                            gestorRondas.registrarBajaEquipo(bot.getEquipo());
                            hud.registrarBajaKillfeed("Bot #" + bot.getId(), bot.getEquipo(), "Tu", equipoJugador, bot.getNombreArmaActual(), botHS);
                            if (configPartida.getModoJuego() == ConfiguracionPartida.MODO_CARRERA_ARMAMENTO
                                    && bot.getNivelArmaGunGame() > Arsenal.ARSENAL.length) {
                                finalizarPartidaConVictoria(bot.getEquipo(), "BOT #" + bot.getId() + " - CARRERA COMPLETADA");
                            }
                        }
                    } else if (bot.getBotImpactado() != null && bot.getBotImpactado().estaVivo()) {
                        Bot victima = bot.getBotImpactado();
                        if (gestorEfectos != null) {
                            gestorEfectos.crearEfectoImpactoSangre(victima.getPosicion().add(0f, 1.3f, 0f), bot.getDireccionVista(), botHS);
                        }
                        if (victima.recibirDano(danoBot) <= 0) {
                            bot.registrarBaja();
                            gestorRondas.registrarBajaEquipo(bot.getEquipo());
                            hud.registrarBajaKillfeed("Bot #" + bot.getId(), bot.getEquipo(), "Bot #" + victima.getId(), victima.getEquipo(), bot.getNombreArmaActual(), botHS);
                            procesarMuerteBot(victima, botHS);
                            if (configPartida.getModoJuego() == ConfiguracionPartida.MODO_CARRERA_ARMAMENTO
                                    && bot.getNivelArmaGunGame() > Arsenal.ARSENAL.length) {
                                finalizarPartidaConVictoria(bot.getEquipo(), "BOT #" + bot.getId() + " - CARRERA COMPLETADA");
                            }
                        }
                    }
                } else if (gestorEfectos != null) {
                    gestorEfectos.crearEfectoImpactoSuperficie(bot.getDestinoDisparo(), Vector3f.UNIT_Y, ColorRGBA.Yellow);
                }
            }

            if (bot.haPlantadoBomba()) {
                gestorRondas.plantarBomba(bot.getSitioPlantado(), bot.getPosicion());
            }
            if (bot.haDesactivadoBomba()) {
                gestorRondas.desactivarBomba(bot.getEquipo());
            }
        }

        hud.actualizarEnergiaSprint(energiaSprint, sprintAgotado, !caminandoEnSigilo && velocidadHorizontalActual.lengthSquared() > 0.0005f, agachado);
        hud.actualizarTablaPuntuacion(
            mostrandoTabla, gestorRondas, equipoJugador, jugadorVivo, jugadorTieneC4,
            bajas, muertesJugador, dinero, nivelGunGameJugador, listaBots
        );
        hud.actualizar(tpf, pos, cam.getDirection(), listaBots, otrosJugadores, obtenerPosicionBombaRadar(), esFFA);

        if (minimapaRadar != null) {
            minimapaRadar.actualizar(tpf, pos, cam.getDirection(), equipoJugador, listaBots, otrosJugadores, obtenerPosicionBombaRadar(), esFFA);
        }

        actualizarHUDCompleto();

        if (conexion != null && conexion.isConnected() && jugadorVivo) {
            temporizadorRed += tpf;
            if (temporizadorRed >= 0.05f) {
                temporizadorRed = 0f;
                Vector3f p = jugador.getPhysicsLocation();
                float[] angulos = cam.getRotation().toAngles(null);
                conexion.send(new MsgPosicion(conexion.getId(), p.x, p.y, p.z, angulos[1], equipoJugador, armaActual));
            }
        }
    }

    @Override
    public void messageReceived(Client source, final Message m) {
        enqueue(new Callable<Void>() {
            @Override
            public Void call() {
                if (m instanceof MsgPosicion) {
                    MsgPosicion msg = (MsgPosicion) m;
                    if (conexion != null && msg.idJugador == conexion.getId()) return null;

                    Node nodoRemoto = otrosJugadores.get(msg.idJugador);
                    if (nodoRemoto == null) {
                        nodoRemoto = ModelosDetallados.crearModeloJugadorTactico(
                                assetManager,
                                "JugadorRemoto_" + msg.idJugador,
                                msg.equipo,
                                !configPartida.esModoPorEquipos(),
                                msg.armaActual,
                                "idJugador",
                                msg.idJugador
                        );
                        nodoRemoto.setLocalScale(1.10f);
                        mundoDisparable.attachChild(nodoRemoto);
                        otrosJugadores.put(msg.idJugador, nodoRemoto);
                    }
                    animadorRemotos.recibirEstadoRemoto(
                            "Jugador_" + msg.idJugador,
                            nodoRemoto,
                            new Vector3f(msg.x, msg.y - 1.36f, msg.z),
                            msg.rotY,
                            true,
                            false,
                            false
                    );

                } else if (m instanceof MsgDisparo) {
                    MsgDisparo msg = (MsgDisparo) m;
                    if (conexion != null && msg.idVictima == conexion.getId()) {
                        String aviso = msg.headshot
                                ? "IMPACTO EN LA CABEZA! (-" + msg.dano + ")"
                                : "Te han disparado! (-" + msg.dano + ")";
                        Node atacanteNode = otrosJugadores.get(msg.idAtacante);
                        Vector3f posAtacante = (atacanteNode != null) ? atacanteNode.getWorldTranslation() : null;
                        boolean estabaVivo = jugadorVivo;
                        alDanarJugadorConOrigen(msg.dano, aviso, ColorRGBA.Red, posAtacante);
                        if (estabaVivo && !jugadorVivo && conexion != null && conexion.isConnected()) {
                            String nombreArma = (msg.arma >= 0 && msg.arma < Arsenal.ARSENAL.length)
                                    ? Arsenal.ARSENAL[msg.arma].nombre : "Cuchillo";
                            conexion.send(new MsgKillfeed(
                                    "Jugador #" + msg.idAtacante, obtenerEquipoEnemigo(),
                                    "Jugador #" + conexion.getId(), equipoJugador,
                                    nombreArma, msg.headshot, msg.idAtacante, conexion.getId()
                            ));
                        }
                    }

                } else if (m instanceof MsgGranada) {
                    MsgGranada msg = (MsgGranada) m;
                    if (conexion != null && msg.idLanzador == conexion.getId()) return null;
                    gestorGranadas.lanzarGranada(
                            msg.tipoGranada,
                            new Vector3f(msg.ox, msg.oy, msg.oz),
                            new Vector3f(msg.dx, msg.dy, msg.dz),
                            msg.lanzamientoLargo
                    );

                } else if (m instanceof MsgBombaC4) {
                    MsgBombaC4 msg = (MsgBombaC4) m;
                    if (msg.accion == MsgBombaC4.PLANTADA && !gestorRondas.isBombaPlantada()) {
                        gestorRondas.plantarBomba(msg.sitio, new Vector3f(msg.x, msg.y, msg.z));
                    } else if (msg.accion == MsgBombaC4.DESACTIVADA && gestorRondas.isBombaPlantada()) {
                        gestorRondas.desactivarBomba(msg.equipoActor);
                    } else if (msg.accion == MsgBombaC4.DETONADA && gestorRondas.isBombaPlantada()) {
                        alDetonarBomba(new Vector3f(msg.x, msg.y, msg.z));
                    }

                } else if (m instanceof MsgKillfeed) {
                    MsgKillfeed msg = (MsgKillfeed) m;
                    hud.registrarBajaKillfeed(msg.atacante, msg.eqAtacante, msg.victima, msg.eqVictima, msg.arma, msg.headshot);
                    if (conexion != null && msg.idVictima != conexion.getId()) {
                        animadorRemotos.eliminarEntidad("Jugador_" + msg.idVictima);
                        Node nodoVictima = otrosJugadores.remove(msg.idVictima);
                        if (nodoVictima != null) {
                            if (gestorEfectos != null) {
                                gestorEfectos.crearCadaverBot(
                                        nodoVictima.getWorldTranslation(),
                                        Vector3f.UNIT_Z,
                                        msg.eqVictima,
                                        !configPartida.esModoPorEquipos(),
                                        msg.idVictima,
                                        msg.headshot
                                );
                            }
                            mundoDisparable.detachChild(nodoVictima);
                        }
                    }
                    if (conexion != null && msg.idAtacante == conexion.getId()) {
                        bajas++;
                        sumarDinero(300);
                        registrarEstadisticaYBannerRacha(msg.headshot, "Cuchillo".equalsIgnoreCase(msg.arma));
                        actualizarHUDCompleto();
                    }

                } else if (m instanceof MsgDesconexion) {
                    MsgDesconexion msg = (MsgDesconexion) m;
                    animadorRemotos.eliminarEntidad("Jugador_" + msg.idJugador);
                    Node nodoDesconectado = otrosJugadores.remove(msg.idJugador);
                    if (nodoDesconectado != null) {
                        mundoDisparable.detachChild(nodoDesconectado);
                    }

                } else if (m instanceof MsgListaSalas) {
                    MsgListaSalas lista = (MsgListaSalas) m;
                    if (lobbyUI != null && enLobbyPersonalizada) {
                        lobbyUI.actualizarListaSalas(lista);
                    }
                    if (menuPrincipal != null) {
                        menuPrincipal.actualizarListaSalas(lista);
                    }

                } else if (m instanceof MsgEstadoLobby) {
                    MsgEstadoLobby estLobby = (MsgEstadoLobby) m;
                    int miId = (conexion != null) ? conexion.getId() : -1;
                    if (lobbyUI != null && enLobbyPersonalizada) {
                        lobbyUI.actualizarEstadoSala(estLobby);
                    }
                    if (menuPrincipal != null) {
                        menuPrincipal.actualizarEstadoLobby(estLobby, miId);
                    }

                } else if (m instanceof MsgIniciarPartidaLobby) {
                    MsgIniciarPartidaLobby inicio = (MsgIniciarPartidaLobby) m;
                    arrancarPartidaSincronizadaDesdeLobby(inicio.idMapa, inicio.modoJuego, inicio.cantidadBots);
                }
                return null;
            }
        });
    }

    @Override
    public void destroy() {
        try {
            if (sistemaAudio != null) {
                sistemaAudio.cerrar();
            }
        } catch (Exception ignored) {
        }
        MotorHilosCS.apagar();
        super.destroy();
    }
}