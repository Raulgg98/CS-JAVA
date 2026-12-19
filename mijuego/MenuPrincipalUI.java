package com.mijuego;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector2f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.system.AppSettings;

public class MenuPrincipalUI {

    public interface AccionesMenuListener {
        void alIniciarPartidaRapida();
        void alAbrirLobbyMultijugador();
        void alCrearSalaLobby(String nombreSala, int idMapa, int modoJuego, int cantidadBots);
        void alUnirseSalaLobby(int idSala);
        void alRefrescarSalasLobby();
        void alCambiarEquipoLobby();
        void alConfigurarLobby(int idMapa, int modoJuego, int cantidadBots);
        void alIniciarPartidaDesdeLobby();
        void alSalirLobbyAInicio();
        void alCambiarMapaSeleccionado(int nuevoMapa);
        void alCambiarModoSeleccionado(int nuevoModo);
        void alCambiarBotsSeleccionados(int nuevaCantidad);
        void alCambiarDificultadSeleccionada(int nuevaDificultad);
        void alCambiarSkinArma(int indiceArma, int nuevaSkin);
        void alCambiarSkinSeleccionada(int nuevaSkin);
        void alCambiarArmaFavorita(int indiceArma);
        void alCambiarCuchilloSeleccionado(int nuevoCuchillo);
        void alAbrirControles();
        void alCambiarAjustes();
        void alSolicitarRebindTecla(String accion);
        void alAbrirCajaRuleta();
        void alSalirJuego();
    }

    private enum PantallaMenu {
        JUGAR,
        EQUIPAMIENTO,
        CAJAS,
        LOBBY_BROWSER,
        LOBBY_SALA,
        AJUSTES,
        CONTROLES
    }

    private static final class BotonUI {
        final String id;
        final float x, y, w, h;
        final Geometry fondo;
        final Geometry acento;
        final ColorRGBA colorNormal;
        final ColorRGBA colorHover;
        final ColorRGBA colorAcento;
        boolean estadoHover;

        BotonUI(String id, float x, float y, float w, float h,
                Geometry fondo, Geometry acento,
                ColorRGBA cNorm, ColorRGBA cHov, ColorRGBA cAcento) {
            this.id = id;
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.fondo = fondo;
            this.acento = acento;
            this.colorNormal = cNorm;
            this.colorHover = cHov;
            this.colorAcento = cAcento;
            this.estadoHover = false;
        }

        boolean contiene(Vector2f cursor) {
            return cursor != null && cursor.x >= x && cursor.x <= x + w && cursor.y >= y && cursor.y <= y + h;
        }
    }

    private final AssetManager assetManager;
    private final BitmapFont guiFont;
    private final Node guiNode;
    private final AppSettings settings;
    private final AccionesMenuListener listener;

    private final Node nodoRaiz;
    private final Node nodoDinamico;
    private final List<BotonUI> botones = new ArrayList<BotonUI>();
    private final Map<String, Boolean> hoverPrevio = new HashMap<String, Boolean>();

    private PantallaMenu pantallaActual = PantallaMenu.JUGAR;
    private boolean visible = true;
    private boolean desplegableBotsAbierto = false;
    private boolean desplegableMapaLobbyAbierto = false;
    private boolean desplegableModoLobbyAbierto = false;

    private int mapaSeleccionado = 0;
    private int modoSeleccionado = ConfiguracionPartida.MODO_COMPETITIVO;
    private int botsSeleccionados = 5;
    private int dificultadSeleccionada = ConfiguracionPartida.DIFICULTAD_TACTICO;
    private int skinSeleccionada = 0;
    private int cuchilloSeleccionado = 0;
    private int nivelJugador = 1;
    private String rangoJugador = "RECLUTA";
    private float progresoNivel = 0f;
    private int puntosRP = 0;
    private String rangoCompetitivo = "HIERRO I";
    private float progresoRP = 0f;
    private ColorRGBA colorRangoComp = new ColorRGBA(0.62f, 0.65f, 0.70f, 1f);
    private int maxSkinDesbloqueada = 4;
    private int maxCuchilloDesbloqueado = 2;

    private ConfiguracionUsuario configUsuario;
    private SistemaSkinsYCajas sistemaCajas;
    private InventarioJugador inventarioRef;
    private int armaInspeccionadaInv = 21; // AK-47 por defecto en inventario
    private String teclaEsperandoRebind = null;

    // Estado de ruleta animada CS2
    private boolean ruletaActiva = false;
    private float progresoRuleta = 0f;
    private List<SistemaSkinsYCajas.ItemRuleta> itemsRuleta = new ArrayList<SistemaSkinsYCajas.ItemRuleta>();
    private int indiceGanadorRuleta = 30;
    private int ultimoItemSonadoRuleta = -1;
    private SistemaSkinsYCajas.ItemRuleta ultimoPremioRuleta = null;

    private String estadoRedTexto = "SERVIDOR TCP LISTO";
    private int idSalaActual = -1;
    private String nombreSalaActual = "";
    private int idHostActual = -1;
    private int miIdRedActual = -1;
    private int[] idsJugadoresLobby = new int[0];
    private String[] nombresJugadoresLobby = new String[0];
    private int[] equiposJugadoresLobby = new int[0];

    private int[] idsSalas = new int[0];
    private String[] nombresSalas = new String[0];
    private String[] hostsSalas = new String[0];
    private int[] jugadoresActualesSalas = new int[0];
    private int[] jugadoresMaximosSalas = new int[0];
    private int[] mapasSalas = new int[0];
    private int[] modosSalas = new int[0];
    private boolean[] enCursoSalas = new boolean[0];

    private static final ColorRGBA COL_VELO_FONDO = new ColorRGBA(0.012f, 0.022f, 0.040f, 0.82f);
    private static final ColorRGBA COL_PANEL_BASE = new ColorRGBA(0.035f, 0.055f, 0.090f, 0.94f);
    private static final ColorRGBA COL_TARJETA = new ColorRGBA(0.065f, 0.095f, 0.145f, 0.96f);
    private static final ColorRGBA COL_TARJETA_HOVER = new ColorRGBA(0.105f, 0.165f, 0.235f, 0.99f);
    private static final ColorRGBA COL_TARJETA_ACTIVA = new ColorRGBA(0.12f, 0.27f, 0.36f, 0.96f);
    private static final ColorRGBA COL_BLOQUEADO = new ColorRGBA(0.06f, 0.07f, 0.10f, 0.75f);
    private static final ColorRGBA COL_CIAN = new ColorRGBA(0.18f, 0.84f, 1.00f, 1f);
    private static final ColorRGBA COL_VERDE = new ColorRGBA(0.14f, 0.78f, 0.44f, 1f);
    private static final ColorRGBA COL_VERDE_HOVER = new ColorRGBA(0.22f, 0.92f, 0.54f, 1f);
    private static final ColorRGBA COL_NARANJA = new ColorRGBA(0.95f, 0.52f, 0.12f, 1f);
    private static final ColorRGBA COL_NARANJA_HOVER = new ColorRGBA(1.00f, 0.65f, 0.22f, 1f);
    private static final ColorRGBA COL_ROJO = new ColorRGBA(0.78f, 0.18f, 0.22f, 1f);
    private static final ColorRGBA COL_ROJO_HOVER = new ColorRGBA(0.94f, 0.25f, 0.28f, 1f);
    private static final ColorRGBA COL_DORADO = new ColorRGBA(1.00f, 0.82f, 0.24f, 1f);
    private static final ColorRGBA COL_DESACTIVADO = new ColorRGBA(0.18f, 0.21f, 0.26f, 0.85f);

    public MenuPrincipalUI(AssetManager assetManager, BitmapFont guiFont, Node guiNode,
                           AppSettings settings, AccionesMenuListener listener) {
        this.assetManager = assetManager;
        this.guiFont = guiFont;
        this.guiNode = guiNode;
        this.settings = settings;
        this.listener = listener;

        this.nodoRaiz = new Node("MenuPrincipalUI");
        this.nodoDinamico = new Node("ContenidoMenuDinamico");
        this.nodoRaiz.attachChild(nodoDinamico);
        this.nodoRaiz.setLocalTranslation(0f, 0f, 20f);
        guiNode.attachChild(nodoRaiz);

        reconstruir();
    }

    public void vincularSistemas(ConfiguracionUsuario cfg, SistemaSkinsYCajas cajas, InventarioJugador inv) {
        this.configUsuario = cfg;
        this.sistemaCajas = cajas;
        this.inventarioRef = inv;
        int akIdx = Arsenal.buscarIndicePorNombre("ak-47");
        if (akIdx >= 0) {
            this.armaInspeccionadaInv = akIdx;
        }
        if (visible) {
            reconstruir();
        }
    }

    public void vincularSistemas(ConfiguracionUsuario cfg, SistemaSkinsYCajas cajas) {
        vincularSistemas(cfg, cajas, this.inventarioRef);
    }

    public void setTeclaEsperandoRebind(String accion) {
        this.teclaEsperandoRebind = accion;
        if (visible) {
            reconstruir();
        }
    }

    public String getTeclaEsperandoRebind() {
        return teclaEsperandoRebind;
    }

    public void iniciarAnimacionRuleta(List<SistemaSkinsYCajas.ItemRuleta> items, int indiceGanador) {
        if (items == null || items.isEmpty()) return;
        this.itemsRuleta = items;
        this.indiceGanadorRuleta = indiceGanador;
        this.progresoRuleta = 0f;
        this.ultimoItemSonadoRuleta = -1;
        this.ultimoPremioRuleta = null;
        this.ruletaActiva = true;
        if (visible) {
            reconstruir();
        }
    }

    public boolean actualizarRuleta(float tpf, SistemaAudioCS audio) {
        if (!ruletaActiva || itemsRuleta.isEmpty()) return false;
        progresoRuleta = Math.min(1f, progresoRuleta + tpf * 0.24f);
        float ease = 1f - (float) Math.pow(1f - progresoRuleta, 3.0);
        int idxActual = Math.min(itemsRuleta.size() - 1, (int) (ease * indiceGanadorRuleta));
        if (idxActual != ultimoItemSonadoRuleta) {
            ultimoItemSonadoRuleta = idxActual;
            if (audio != null) {
                audio.reproducirTickRuleta();
            }
        }
        if (progresoRuleta >= 1f) {
            ruletaActiva = false;
            ultimoPremioRuleta = itemsRuleta.get(Math.min(indiceGanadorRuleta, itemsRuleta.size() - 1));
            if (sistemaCajas != null) {
                sistemaCajas.aplicarPremio(ultimoPremioRuleta);
            }
            if (audio != null) {
                boolean raro = ultimoPremioRuleta.rareza.ordinal() >= SistemaSkinsYCajas.Rareza.CLASIFICADO.ordinal();
                audio.reproducirPremioRuleta(raro);
            }
            reconstruir();
            return true;
        }
        if (visible && (pantallaActual == PantallaMenu.EQUIPAMIENTO || pantallaActual == PantallaMenu.CAJAS)) {
            reconstruir();
        }
        return false;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
        if (!visible) {
            desplegableBotsAbierto = false;
            desplegableMapaLobbyAbierto = false;
            desplegableModoLobbyAbierto = false;
        }
        nodoRaiz.setCullHint(visible ? Spatial.CullHint.Inherit : Spatial.CullHint.Always);
        if (visible) {
            reconstruir();
        }
    }

    public boolean estaVisible() {
        return visible;
    }

    public void sincronizarAjustes(int mapa, int modo, int bots, int skin, int cuchillo) {
        sincronizarAjustes(mapa, modo, bots, dificultadSeleccionada, skin, cuchillo);
    }

    public void sincronizarAjustes(int mapa, int modo, int bots, int dificultad, int skin, int cuchillo) {
        this.mapaSeleccionado = Math.max(0, mapa);
        this.modoSeleccionado = sanitizarModo(modo);
        this.botsSeleccionados = Math.max(0, Math.min(11, bots));
        this.dificultadSeleccionada = Math.max(0, Math.min(ConfiguracionPartida.NOMBRES_DIFICULTAD.length - 1, dificultad));
        this.skinSeleccionada = Math.max(0, Math.min(maxSkinDesbloqueada, skin));
        this.cuchilloSeleccionado = Math.max(0, Math.min(maxCuchilloDesbloqueado, cuchillo));
        if (visible) {
            reconstruir();
        }
    }

    public void sincronizarProgresion(int nivel, String rango, float progreso,
                                     int puntosRP, String rangoCompetitivo, float progresoRP,
                                     ColorRGBA colorRangoComp,
                                     int maxSkinDesbloqueada, int maxCuchilloDesbloqueado) {
        this.nivelJugador = Math.max(1, nivel);
        this.rangoJugador = (rango != null && !rango.isEmpty()) ? rango : "RECLUTA";
        this.progresoNivel = Math.max(0f, Math.min(1f, progreso));
        this.puntosRP = Math.max(0, puntosRP);
        this.rangoCompetitivo = (rangoCompetitivo != null && !rangoCompetitivo.isEmpty()) ? rangoCompetitivo : "HIERRO I";
        this.progresoRP = Math.max(0f, Math.min(1f, progresoRP));
        if (colorRangoComp != null) {
            this.colorRangoComp = colorRangoComp;
        }
        this.maxSkinDesbloqueada = Math.max(0, maxSkinDesbloqueada);
        this.maxCuchilloDesbloqueado = Math.max(0, maxCuchilloDesbloqueado);
        this.skinSeleccionada = Math.max(0, Math.min(this.maxSkinDesbloqueada, this.skinSeleccionada));
        this.cuchilloSeleccionado = Math.max(0, Math.min(this.maxCuchilloDesbloqueado, this.cuchilloSeleccionado));
        if (visible) {
            reconstruir();
        }
    }

    public void setEstadoRed(String texto) {
        this.estadoRedTexto = (texto != null) ? texto : "";
        if (visible) {
            reconstruir();
        }
    }

    public void abrirPantallaLobbyBrowser(String estado) {
        this.pantallaActual = PantallaMenu.LOBBY_BROWSER;
        cerrarDesplegables();
        if (estado != null) {
            this.estadoRedTexto = estado;
        }
        if (visible) {
            reconstruir();
        }
    }

    public void volverAInicio() {
        this.pantallaActual = PantallaMenu.JUGAR;
        this.idSalaActual = -1;
        cerrarDesplegables();
        if (visible) {
            reconstruir();
        }
    }

    public void actualizarListaSalas(MsgListaSalas msg) {
        if (msg == null) {
            return;
        }
        this.idsSalas = msg.idsSalas != null ? msg.idsSalas : new int[0];
        this.nombresSalas = msg.nombresSalas != null ? msg.nombresSalas : new String[0];
        this.hostsSalas = msg.hostsSalas != null ? msg.hostsSalas : new String[0];
        this.jugadoresActualesSalas = msg.jugadoresActuales != null ? msg.jugadoresActuales : new int[0];
        this.jugadoresMaximosSalas = msg.jugadoresMaximos != null ? msg.jugadoresMaximos : new int[0];
        this.mapasSalas = msg.mapasSalas != null ? msg.mapasSalas : new int[0];
        this.modosSalas = msg.modosSalas != null ? msg.modosSalas : new int[0];
        this.enCursoSalas = msg.enCurso != null ? msg.enCurso : new boolean[0];
        if (visible && pantallaActual == PantallaMenu.LOBBY_BROWSER) {
            reconstruir();
        }
    }

    public void actualizarEstadoLobby(MsgEstadoLobby msg, int miIdRed) {
        if (msg == null) {
            return;
        }
        if (msg.mensajeError != null && !msg.mensajeError.isEmpty()) {
            this.estadoRedTexto = msg.mensajeError;
            if (visible) {
                reconstruir();
            }
            return;
        }
        this.miIdRedActual = miIdRed;
        this.idSalaActual = msg.idSala;
        this.nombreSalaActual = msg.nombreSala != null ? msg.nombreSala : ("Sala #" + msg.idSala);
        this.idHostActual = msg.idHost;
        this.mapaSeleccionado = Math.max(0, msg.idMapa);
        this.modoSeleccionado = sanitizarModo(msg.modoJuego);
        this.botsSeleccionados = Math.max(0, Math.min(11, msg.cantidadBots));
        this.idsJugadoresLobby = msg.idsJugadores != null ? msg.idsJugadores : new int[0];
        this.nombresJugadoresLobby = msg.nombresJugadores != null ? msg.nombresJugadores : new String[0];
        this.equiposJugadoresLobby = msg.equiposJugadores != null ? msg.equiposJugadores : new int[0];
        this.pantallaActual = PantallaMenu.LOBBY_SALA;
        cerrarDesplegables();
        this.estadoRedTexto = "SALA ACTIVA: " + nombreSalaActual + " (" + idsJugadoresLobby.length + "/" + Math.max(1, msg.maxJugadores) + ")";
        if (visible) {
            reconstruir();
        }
    }

    private void cerrarDesplegables() {
        desplegableBotsAbierto = false;
        desplegableMapaLobbyAbierto = false;
        desplegableModoLobbyAbierto = false;
    }

    private int sanitizarModo(int modo) {
        if (modo < 0 || modo >= ConfiguracionPartida.NOMBRES_MODOS.length) {
            return ConfiguracionPartida.MODO_COMPETITIVO;
        }
        return modo;
    }

    private String nombreModoSeguro(int modo) {
        return ConfiguracionPartida.NOMBRES_MODOS[sanitizarModo(modo)];
    }

    private String nombreSkinSeguro(int skin) {
        if (skin >= 0 && skin < InventarioJugador.NOMBRES_SKINS.length) {
            return InventarioJugador.NOMBRES_SKINS[skin];
        }
        return "Skin #" + Math.max(0, skin);
    }

    private String nombreCuchilloSeguro(int id) {
        if (id >= 0 && id < InventarioJugador.NOMBRES_CUCHILLOS.length) {
            return InventarioJugador.NOMBRES_CUCHILLOS[id];
        }
        return "Cuchillo #" + Math.max(0, id);
    }

    private String recortarTexto(String texto, int maxChars) {
        if (texto == null) {
            return "";
        }
        if (maxChars <= 3 || texto.length() <= maxChars) {
            return texto;
        }
        return texto.substring(0, maxChars - 3) + "...";
    }

    private void reconstruir() {
        for (BotonUI b : botones) {
            hoverPrevio.put(b.id, b.estadoHover);
        }
        nodoDinamico.detachAllChildren();
        botones.clear();

        float w = settings != null ? settings.getWidth() : 1280f;
        float h = settings != null ? settings.getHeight() : 720f;

        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "VeloPanorama", 0f, 0f, w, h, 0f, COL_VELO_FONDO));
        // Rail lateral y linea superior unifican visualmente las distintas pantallas.
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "UIRailLeft", 0f, 58f, 3f, Math.max(0f, h - 116f), 0.8f, COL_CIAN.clone()));
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "UIRailTop", 0f, h - 58f, w, 2f, 0.9f, new ColorRGBA(0.22f, 0.42f, 0.58f, 0.78f)));
        construirBarraSuperiorCS(w, h);

        if (pantallaActual == PantallaMenu.EQUIPAMIENTO) {
            construirPantallaEquipamiento(w, h);
        } else if (pantallaActual == PantallaMenu.CAJAS) {
            construirPantallaCajas(w, h);
        } else if (pantallaActual == PantallaMenu.AJUSTES) {
            construirPantallaAjustes(w, h);
        } else if (pantallaActual == PantallaMenu.CONTROLES) {
            construirPantallaControles(w, h);
        } else if (pantallaActual == PantallaMenu.LOBBY_BROWSER) {
            construirPantallaLobbyBrowser(w, h);
        } else if (pantallaActual == PantallaMenu.LOBBY_SALA) {
            construirPantallaLobbySala(w, h);
        } else {
            construirPantallaJugarVisual(w, h);
        }

        construirBarraInferiorCS(w, h);

        for (BotonUI b : botones) {
            Boolean prev = hoverPrevio.get(b.id);
            if (prev != null && prev) {
                b.estadoHover = true;
                b.fondo.getMaterial().setColor("Color", b.colorHover);
                if (b.acento != null) {
                    b.acento.getMaterial().setColor("Color", COL_DORADO);
                }
            }
        }
    }

    private void construirBarraSuperiorCS(float w, float h) {
        float topH = 56f;
        float y = h - topH;

        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "TopBarCS", 0f, y, w, topH, 1f, COL_PANEL_BASE));
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "TopBarLinea", 0f, y, w, 2f, 1.2f, COL_CIAN));
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "BrandMarker", 18f, y + 15f, 4f, 26f, 1.5f, COL_NARANJA));
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "BrandUnderline", 27f, y + 10f, 150f, 2f, 1.5f, new ColorRGBA(0.20f, 0.58f, 0.74f, 0.85f)));

        agregarTexto("TACTICAL STRIKE 3D", 30f, y + 38f, 1.05f, ColorRGBA.White);

        float tabW = 104f;
        float tabH = 34f;
        float tabY = y + 11f;
        float startX = Math.max(230f, (w - tabW * 6f - 40f) * 0.5f);
        int nCajas = (sistemaCajas != null) ? sistemaCajas.getCajasDisponibles() : 0;

        agregarPestana("TAB_JUGAR", startX, tabY, tabW, tabH, "JUGAR", pantallaActual == PantallaMenu.JUGAR);
        agregarPestana("TAB_EQUIPO", startX + (tabW + 8f), tabY, tabW, tabH, "INVENTARIO", pantallaActual == PantallaMenu.EQUIPAMIENTO);
        agregarPestana("TAB_CAJAS", startX + (tabW + 8f) * 2f, tabY, tabW, tabH, "CAJAS (" + nCajas + ")", pantallaActual == PantallaMenu.CAJAS);
        agregarPestana("TAB_LOBBY", startX + (tabW + 8f) * 3f, tabY, tabW, tabH, "LOBBY", pantallaActual == PantallaMenu.LOBBY_BROWSER || pantallaActual == PantallaMenu.LOBBY_SALA);
        agregarPestana("TAB_AJUSTES", startX + (tabW + 8f) * 4f, tabY, tabW, tabH, "AJUSTES", pantallaActual == PantallaMenu.AJUSTES);
        agregarPestana("TAB_CONTROLES", startX + (tabW + 8f) * 5f, tabY, tabW, tabH, "CONTROLES", pantallaActual == PantallaMenu.CONTROLES);

        float perfilW = Math.min(280f, Math.max(190f, w * 0.21f));
        float px = w - perfilW - 16f;
        agregarTexto("NVL " + nivelJugador + " • " + recortarTexto(rangoJugador, 12), px, y + 40f, 0.76f, ColorRGBA.White);
        agregarTexto(recortarTexto(rangoCompetitivo, 14) + " (" + puntosRP + " RP)", px, y + 20f, 0.70f, colorRangoComp);
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "TopXpBg", px, y + 8f, perfilW, 5f, 1.2f, new ColorRGBA(0.14f, 0.19f, 0.28f, 0.9f)));
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "TopXpFg", px, y + 8f, Math.max(5f, perfilW * progresoNivel), 5f, 1.4f, COL_CIAN));
    }

    private void construirBarraInferiorCS(float w, float h) {
        float botH = 54f;
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "BotBarCS", 0f, 0f, w, botH, 1f, COL_PANEL_BASE));
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "BotBarLinea", 0f, botH, w, 2f, 1.2f, new ColorRGBA(0.25f, 0.34f, 0.48f, 0.8f)));

        agregarBotonVisual("SALIR_JUEGO", 16f, 10f, 110f, 34f, "SALIR", COL_ROJO, COL_ROJO_HOVER, ColorRGBA.White, 0.82f, false);
        agregarTexto(recortarTexto(estadoRedTexto, 58), 142f, 32f, 0.74f, COL_CIAN);
        agregarTexto("LOADOUT: " + recortarTexto(nombreSkinSeguro(skinSeleccionada), 18)
                + "  |  " + recortarTexto(nombreCuchilloSeguro(cuchilloSeleccionado), 16),
                142f, 14f, 0.70f, ColorRGBA.LightGray);
    }

    private void construirPantallaJugarVisual(float w, float h) {
        float topY = h - 72f;
        float botY = 68f;

        // 1. Pestañas visuales de modo de juego
        int totalModos = Math.max(1, ConfiguracionPartida.NOMBRES_MODOS.length);
        float gapM = 8f;
        float modeW = (w - 48f - gapM * (totalModos - 1)) / totalModos;
        float modeH = 38f;
        float modeY = topY - modeH;

        for (int m = 0; m < totalModos; m++) {
            float mx = 24f + m * (modeW + gapM);
            boolean activo = (m == modoSeleccionado);
            agregarBotonVisual("SELEC_MODO_" + m, mx, modeY, modeW, modeH,
                    recortarTexto(ConfiguracionPartida.NOMBRES_MODOS[m].toUpperCase(), 18),
                    activo ? COL_NARANJA : COL_TARJETA,
                    COL_NARANJA_HOVER,
                    activo ? COL_DORADO : COL_CIAN,
                    0.78f, activo);
        }

        // 2. Cuadrícula visual de mapas con emblemas dibujados por código
        int totalMapas = Math.max(1, ConfiguracionPartida.totalMapas());
        float gridTop = modeY - 14f;
        float footerPanelH = 62f;
        float gridBot = botY + footerPanelH + 14f;
        float gridH = Math.max(120f, gridTop - gridBot);

        int cols = totalMapas <= 4 ? totalMapas : (totalMapas <= 6 ? 3 : 4);
        int rows = (int) Math.ceil((double) totalMapas / cols);
        float gapC = 12f;
        float cardW = (w - 48f - gapC * (cols - 1)) / cols;
        float cardH = (gridH - gapC * (rows - 1)) / rows;

        for (int idx = 0; idx < totalMapas; idx++) {
            int col = idx % cols;
            int row = idx / cols;
            float cx = 24f + col * (cardW + gapC);
            float cy = gridTop - (row + 1) * cardH - row * gapC;
            if (cy < gridBot) {
                break;
            }
            boolean elegido = (idx == mapaSeleccionado);
            ColorRGBA cFondo = elegido ? COL_TARJETA_ACTIVA : COL_TARJETA;
            ColorRGBA cAcc = elegido ? COL_VERDE : COL_CIAN;

            Geometry card = DibujosTacticosUI.crearRect(assetManager, "MapaCard_" + idx, cx, cy, cardW, cardH, 1.3f, cFondo);
            nodoDinamico.attachChild(card);
            DibujosTacticosUI.dibujarMarcoEsquinas(nodoDinamico, assetManager, cx, cy, cardW, cardH,
                    1.35f, 10f, elegido ? 2.2f : 1.1f, elegido ? COL_CIAN.clone() : new ColorRGBA(0.28f, 0.39f, 0.52f, 0.72f));

            // Zona superior de la tarjeta con el emblema/símbolo dibujado del mapa
            float emblemAreaH = Math.max(38f, cardH * 0.56f);
            float emblemAreaY = cy + cardH - emblemAreaH;
            ColorRGBA cBanner = elegido ? new ColorRGBA(0.09f, 0.28f, 0.25f, 0.95f) : new ColorRGBA(0.12f, 0.18f, 0.29f, 0.95f);
            nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "MapaBanner_" + idx, cx, emblemAreaY, cardW, emblemAreaH, 1.4f, cBanner));

            dibujarEmblemaMapa(idx, cx, emblemAreaY, cardW, emblemAreaH, elegido);

            String codigoMapa = "0" + (idx + 1);
            agregarTexto(codigoMapa, cx + 10f, cy + cardH - 8f, 0.72f, elegido ? COL_VERDE_HOVER : COL_CIAN);
            String estadoCheck = elegido ? "[ACTIVO]" : "[ELEGIR]";
            agregarTexto(estadoCheck, cx + cardW - 74f, cy + cardH - 8f, 0.72f, elegido ? COL_DORADO : ColorRGBA.LightGray);

            String nombreMapa = ConfiguracionPartida.nombreMapa(idx);
            agregarTexto(recortarTexto(nombreMapa.toUpperCase(), 20), cx + 12f, emblemAreaY - 10f, 1.02f, ColorRGBA.White);
            agregarTexto(etiquetaTipoMapa(idx), cx + 12f, cy + 14f, 0.70f, elegido ? COL_VERDE_HOVER : ColorRGBA.LightGray);

            Geometry hit = DibujosTacticosUI.crearRect(assetManager, "MapaHit_" + idx, cx, cy, cardW, cardH, 1.6f, new ColorRGBA(1f, 1f, 1f, 0.01f));
            nodoDinamico.attachChild(hit);
            botones.add(new BotonUI("SELEC_MAPA_" + idx, cx, cy, cardW, cardH, hit, null,
                    new ColorRGBA(1f, 1f, 1f, 0.01f),
                    new ColorRGBA(0.25f, 0.75f, 1.00f, 0.14f),
                    cAcc));
        }

        // 3. Barra inferior de despliegue: selector de Dificultad, menú desplegable de BOTS + botón GO
        float actY = botY + 8f;
        float dropW = 220f;
        float diffW = 190f;

        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "DeployStrip", 24f, actY, w - 48f, 44f, 1.2f, COL_PANEL_BASE));
        agregarTexto("MAPA: " + recortarTexto(ConfiguracionPartida.nombreMapa(mapaSeleccionado).toUpperCase(), 16)
                + "  •  " + recortarTexto(nombreModoSeguro(modoSeleccionado).toUpperCase(), 15),
                38f, actY + 28f, 0.80f, ColorRGBA.White);

        String nomDiff = ConfiguracionPartida.NOMBRES_DIFICULTAD[dificultadSeleccionada].toUpperCase();
        ColorRGBA colDiff = (dificultadSeleccionada == ConfiguracionPartida.DIFICULTAD_RECLUTA) ? COL_VERDE
                : (dificultadSeleccionada == ConfiguracionPartida.DIFICULTAD_ELITE ? COL_ROJO : COL_NARANJA);
        float goX = w - 24f - 185f;
        float dropX = goX - 10f - dropW;
        float diffX = dropX - 10f - diffW;

        agregarBotonVisual("CYCLE_DIFICULTAD", diffX, actY + 4f, diffW, 36f,
                "IA: " + nomDiff,
                COL_TARJETA, COL_TARJETA_HOVER, colDiff, 0.80f, true);

        agregarBotonVisual("TOGGLE_BOTS_DROPDOWN", dropX, actY + 4f, dropW, 36f,
                "BOTS: " + botsSeleccionados + (botsSeleccionados == 1 ? " BOT  v" : " BOTS  v"),
                desplegableBotsAbierto ? COL_TARJETA_ACTIVA : COL_TARJETA,
                COL_TARJETA_HOVER, COL_CIAN, 0.80f, desplegableBotsAbierto);

        agregarBotonVisual("JUGAR_RAPIDO", goX, actY + 4f, 185f, 36f,
                "DESPLEGAR [GO]", COL_VERDE, COL_VERDE_HOVER, COL_DORADO, 0.90f, true);

        if (desplegableBotsAbierto) {
            int[] opcionesBots = {0, 1, 2, 5, 8, 10, 11};
            float itemH = 28f;
            float menuH = opcionesBots.length * itemH + 8f;
            float menuY = actY + 44f;

            nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "BotsDropBg", dropX, menuY, dropW, menuH, 3.5f, COL_PANEL_BASE));
            nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "BotsDropBorder", dropX, menuY + menuH - 2f, dropW, 2f, 3.6f, COL_CIAN));

            for (int i = 0; i < opcionesBots.length; i++) {
                int cant = opcionesBots[i];
                float iy = menuY + menuH - 4f - (i + 1) * itemH;
                boolean sel = (cant == botsSeleccionados);
                String etq = cant == 0 ? "0 BOTS (SOLO)" : (cant == 1 ? "1 OPERADOR" : (cant + " OPERADORES"));
                agregarBotonVisual("SET_BOTS_" + cant, dropX + 4f, iy + 2f, dropW - 8f, itemH - 4f,
                        etq, sel ? COL_VERDE : COL_TARJETA, COL_TARJETA_HOVER, COL_DORADO, 0.78f, sel);
            }
        }
    }

    private String etiquetaTipoMapa(int idx) {
        switch (idx) {
            case 0:
                return "NUKE / VERTIGO • HEAVEN A";
            case 1:
                return "OVERPASS / TRAIN • CARGA";
            case 2:
                return "MIRAGE / DUST2 • MID & PALACIO";
            case 3:
                return "ASCENT / INFERNO • PUENTE";
            default:
                return "CACHE / TRAIN • ESTACION";
        }
    }

    /**
     * Dibuja un mini radar tactico esquematico del mapa (Sitio A naranja, Sitio B azul, carriles y Mid).
     */
    private void dibujarEmblemaMapa(int idx, float x, float y, float w, float h, boolean activo) {
        float cx = x + w * 0.5f;
        float cy = y + h * 0.50f;
        float rw = Math.min(w * 0.72f, h * 1.10f);
        float rh = h * 0.76f;
        float z = 1.5f;

        ColorRGBA colMuro = activo ? new ColorRGBA(0.45f, 0.58f, 0.72f, 0.9f) : new ColorRGBA(0.28f, 0.35f, 0.46f, 0.85f);
        ColorRGBA colSitioA = COL_NARANJA;
        ColorRGBA colSitioB = COL_CIAN;
        ColorRGBA colRuta = new ColorRGBA(0.18f, 0.24f, 0.34f, 0.95f);

        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "RadarBg_" + idx, cx - rw * 0.5f, cy - rh * 0.5f, rw, rh, z, new ColorRGBA(0.05f, 0.08f, 0.12f, 0.92f)));
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "LaneA_" + idx, cx - rw * 0.40f, cy - rh * 0.38f, rw * 0.14f, rh * 0.76f, z + 0.1f, colRuta));
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "LaneM_" + idx, cx - rw * 0.08f, cy - rh * 0.38f, rw * 0.16f, rh * 0.76f, z + 0.1f, colRuta));
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "LaneB_" + idx, cx + rw * 0.26f, cy - rh * 0.38f, rw * 0.14f, rh * 0.76f, z + 0.1f, colRuta));
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "ConTop_" + idx, cx - rw * 0.38f, cy + rh * 0.18f, rw * 0.76f, rh * 0.11f, z + 0.1f, colMuro));
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "ConMid_" + idx, cx - rw * 0.24f, cy - rh * 0.04f, rw * 0.48f, rh * 0.08f, z + 0.1f, colMuro));

        float sz = Math.max(8f, Math.min(rw, rh) * 0.20f);
        float offsetA = (idx == 1) ? -rw * 0.30f : -rw * 0.32f;
        float offsetB = (idx == 2) ? rw * 0.30f : rw * 0.28f;
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "SiteA_" + idx, cx + offsetA - sz * 0.5f, cy + rh * 0.18f, sz, sz, z + 0.2f, colSitioA));
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "SiteB_" + idx, cx + offsetB - sz * 0.5f, cy + rh * 0.18f, sz, sz, z + 0.2f, colSitioB));
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "SpawnT_" + idx, cx - sz * 0.6f, cy - rh * 0.42f, sz * 1.2f, 4f, z + 0.2f, colSitioA));
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "SpawnCT_" + idx, cx - sz * 0.6f, cy + rh * 0.38f, sz * 1.2f, 4f, z + 0.2f, colSitioB));
    }

    private void construirPantallaEquipamiento(float w, float h) {
        float topY = h - 74f;
        float botY = 70f;
        float panelH = Math.max(260f, topY - botY);
        float gap = 16f;
        float col1W = (w - 48f - gap * 2f) * 0.36f;
        float col2W = (w - 48f - gap * 2f) * 0.34f;
        float col3W = (w - 48f - gap * 2f) * 0.30f;

        float col1X = 24f;
        float col2X = col1X + col1W + gap;
        float col3X = col2X + col2W + gap;

        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "InvCol1Bg", col1X, botY, col1W, panelH, 1.2f, COL_PANEL_BASE));
        DibujosTacticosUI.dibujarMarcoEsquinas(nodoDinamico, assetManager, col1X, botY, col1W, panelH, 1.3f, 12f, 1.5f, COL_CIAN.clone());
        agregarTexto("ARMA EN LOADOUT", col1X + 16f, topY - 16f, 0.96f, COL_CIAN);

        Arsenal.Arma armaSel = Arsenal.obtenerArma(armaInspeccionadaInv);
        String nomArma = (armaSel != null) ? armaSel.nombre.toUpperCase() : "RIFLE";
        int skinEqArma = (inventarioRef != null) ? inventarioRef.getSkinArma(armaInspeccionadaInv) : skinSeleccionada;

        agregarBotonVisual("INV_ARMA_PREV", col1X + 16f, topY - 70f, 46f, 34f, "<", COL_TARJETA, COL_TARJETA_HOVER, COL_CIAN, 0.95f, false);
        agregarBotonVisual("INV_ARMA_NEXT", col1X + col1W - 62f, topY - 70f, 46f, 34f, ">", COL_TARJETA, COL_TARJETA_HOVER, COL_CIAN, 0.95f, false);
        agregarTexto(recortarTexto(nomArma, 18), col1X + 74f, topY - 46f, 0.96f, COL_DORADO);

        float boxVisH = 110f;
        float boxVisY = topY - 190f;
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "InvArmaVis", col1X + 16f, boxVisY, col1W - 32f, boxVisH, 1.4f, COL_TARJETA));
        ColorRGBA colSkinP = Arsenal.obtenerColorPrincipalSkin(skinEqArma);
        ColorRGBA colSkinS = Arsenal.obtenerColorSecundarioSkin(skinEqArma);
        nodoDinamico.attachChild(DibujosTacticosUI.dibujarSiluetaArma(assetManager, armaInspeccionadaInv,
                col1X + col1W * 0.5f, boxVisY + boxVisH * 0.52f, Math.min(180f, col1W * 0.55f), 2.2f, colSkinP, colSkinS));
        agregarTexto("SKIN: " + nombreSkinSeguro(skinEqArma).toUpperCase(), col1X + 26f, boxVisY + 18f, 0.72f, colSkinP);

        if (armaSel != null) {
            float stY = boxVisY - 26f;
            dibujarBarraStatInv(col1X + 16f, stY, col1W - 32f, "DANO CABEZA: " + armaSel.danoCabeza, Math.min(1f, armaSel.danoCabeza / 150f), COL_NARANJA);
            dibujarBarraStatInv(col1X + 16f, stY - 38f, col1W - 32f, "PEN. BLINDAJE: " + Math.round(armaSel.penetracionBlindaje * 100) + "%", armaSel.penetracionBlindaje, COL_CIAN);
            dibujarBarraStatInv(col1X + 16f, stY - 76f, col1W - 32f, "CADENCIA / PREC.", Math.min(1f, 0.10f / Math.max(0.06f, armaSel.cadencia)), COL_VERDE);
            agregarTexto("PRECIO TIENDA: $" + armaSel.precio + "  |  RECOMPENSA: +$" + armaSel.recompensaBaja,
                    col1X + 16f, stY - 108f, 0.70f, COL_DORADO);
        }

        if (armaSel != null && armaSel.categoria > 0) {
            boolean esFav = (inventarioRef != null) && (inventarioRef.getArmaFavorita(ConstantesJuego.EQUIPO_TERRORISTA) == armaInspeccionadaInv
                    || inventarioRef.getArmaFavorita(ConstantesJuego.EQUIPO_ANTITERRORISTA) == armaInspeccionadaInv);
            agregarBotonVisual("INV_SET_FAV", col1X + 16f, botY + 14f, col1W - 32f, 36f,
                    esFav ? "ARMA FAVORITA EQUIPADA" : "MARCAR COMO FAVORITA (DM)",
                    esFav ? COL_TARJETA_ACTIVA : COL_TARJETA, COL_TARJETA_HOVER, COL_DORADO, 0.74f, esFav);
        }

        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "ColSkinsBg", col2X, botY, col2W, panelH, 1.2f, COL_PANEL_BASE));
        DibujosTacticosUI.dibujarMarcoEsquinas(nodoDinamico, assetManager, col2X, botY, col2W, panelH, 1.3f, 12f, 1.5f, COL_CIAN.clone());
        agregarTexto("SKINS PARA " + recortarTexto(nomArma, 12), col2X + 16f, topY - 16f, 0.96f, COL_CIAN);

        int totalSkins = InventarioJugador.NOMBRES_SKINS.length;
        float itemH = Math.min(48f, (panelH - 58f) / Math.max(1, totalSkins));
        for (int s = 0; s < totalSkins; s++) {
            float sy = topY - 46f - (s + 1) * itemH + 4f;
            float fh = Math.max(32f, itemH - 8f);
            boolean desbloqueada = s == 0 || (sistemaCajas != null && sistemaCajas.isSkinArmaDesbloqueada(armaInspeccionadaInv, s));
            boolean equipada = (s == skinEqArma);
            String label = InventarioJugador.NOMBRES_SKINS[s].toUpperCase()
                    + (equipada ? "  [EQUIPADA]" : (!desbloqueada ? "  [EN CAJAS]" : ""));

            agregarBotonVisual("SELEC_SKIN_" + s, col2X + 14f, sy, col2W - 28f, fh,
                    label,
                    !desbloqueada ? COL_BLOQUEADO : (equipada ? COL_TARJETA_ACTIVA : COL_TARJETA),
                    !desbloqueada ? COL_BLOQUEADO : COL_TARJETA_HOVER,
                    equipada ? COL_DORADO : Arsenal.obtenerColorPrincipalSkin(s),
                    0.76f, equipada);
        }

        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "ColCuchBg", col3X, botY, col3W, panelH, 1.2f, COL_PANEL_BASE));
        DibujosTacticosUI.dibujarMarcoEsquinas(nodoDinamico, assetManager, col3X, botY, col3W, panelH, 1.3f, 12f, 1.5f, COL_NARANJA.clone());
        agregarTexto("CUCHILLOS CS2", col3X + 16f, topY - 16f, 0.96f, COL_NARANJA);

        int totalCuch = InventarioJugador.NOMBRES_CUCHILLOS.length;
        float cItemH = Math.min(58f, (panelH - 130f) / totalCuch);
        for (int c = 0; c < totalCuch; c++) {
            float cy = topY - 46f - (c + 1) * cItemH + 6f;
            float fh = Math.max(36f, cItemH - 10f);
            boolean desbloqueado = c <= maxCuchilloDesbloqueado || (sistemaCajas != null && sistemaCajas.isCuchilloDesbloqueado(c));
            boolean equipado = (c == cuchilloSeleccionado);
            String label = nombreCuchilloSeguro(c).toUpperCase()
                    + (equipado ? "  [EQUIPADO]" : (!desbloqueado ? "  [DORADO]" : ""));

            nodoDinamico.attachChild(DibujosTacticosUI.dibujarCuchillo(assetManager,
                    col3X + 28f, cy + fh * 0.52f, 30f, 2.4f,
                    equipado ? COL_DORADO.clone() : new ColorRGBA(0.70f, 0.78f, 0.88f, 0.95f)));
            agregarBotonVisual("SELEC_CUCHILLO_" + c, col3X + 48f, cy, col3W - 62f, fh,
                    label,
                    !desbloqueado ? COL_BLOQUEADO : (equipado ? COL_TARJETA_ACTIVA : COL_TARJETA),
                    !desbloqueado ? COL_BLOQUEADO : COL_TARJETA_HOVER,
                    equipado ? COL_DORADO : COL_NARANJA,
                    0.76f, equipado);
        }

        int numCajas = (sistemaCajas != null) ? sistemaCajas.getCajasDisponibles() : 0;
        agregarBotonVisual("IR_A_CAJAS", col3X + 14f, botY + 14f, col3W - 28f, 44f,
                "ABRIR CAJAS (" + numCajas + ") ->", numCajas > 0 ? COL_VERDE : COL_TARJETA, COL_VERDE_HOVER, COL_DORADO, 0.80f, numCajas > 0);
    }

    private void dibujarBarraStatInv(float x, float y, float w, String titulo, float ratio, ColorRGBA color) {
        agregarTexto(titulo, x, y + 18f, 0.68f, ColorRGBA.LightGray);
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "StatBg_" + titulo.hashCode(), x, y, w, 7f, 1.4f, new ColorRGBA(0.08f, 0.11f, 0.16f, 0.95f)));
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "StatFg_" + titulo.hashCode(), x, y, Math.max(4f, w * Math.min(1f, Math.max(0.05f, ratio))), 7f, 1.5f, color));
    }

    private void construirPantallaCajas(float w, float h) {
        float topY = h - 74f;
        float botY = 70f;
        float panelW = w - 48f;
        float panelH = Math.max(260f, topY - botY);
        float px = 24f;

        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "CajasBg", px, botY, panelW, panelH, 1.2f, COL_PANEL_BASE));
        int numCajas = (sistemaCajas != null) ? sistemaCajas.getCajasDisponibles() : 0;
        agregarTexto("CAJA DE SUMINISTRO TACTICA CS2", px + 22f, topY - 18f, 1.15f, COL_DORADO);
        agregarTexto("Cajas disponibles: " + numCajas + "  (Recibes 1 caja cada vez que subes de nivel)", px + 22f, topY - 46f, 0.82f, ColorRGBA.White);

        String txtBtnCaja = ruletaActiva ? "ABRIENDO CAJA..." : (numCajas > 0 ? "DESBLOQUEAR Y GIRAR RULETA" : "SIN CAJAS (SUBE DE NIVEL)");
        ColorRGBA colBtnCaja = (numCajas > 0 && !ruletaActiva) ? COL_VERDE : COL_DESACTIVADO;
        agregarBotonVisual("ABRIR_CAJA_RULETA", px + panelW - 290f, topY - 62f, 268f, 44f, txtBtnCaja, colBtnCaja, COL_VERDE_HOVER, COL_DORADO, 0.82f, numCajas > 0);

        float rulX = px + 22f;
        float rulW = panelW - 44f;
        float rulH = 128f;
        float rulY = topY - 210f;
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "RuletaBgBig", rulX, rulY, rulW, rulH, 1.4f, new ColorRGBA(0.03f, 0.05f, 0.09f, 0.96f)));
        DibujosTacticosUI.dibujarMarcoEsquinas(nodoDinamico, assetManager, rulX, rulY, rulW, rulH, 1.5f, 16f, 2f, COL_DORADO);

        if (ruletaActiva && !itemsRuleta.isEmpty()) {
            float ease = 1f - (float) Math.pow(1f - progresoRuleta, 3.0);
            float cardW = 132f;
            float cardGap = 10f;
            float paso = cardW + cardGap;
            float offset = ease * (indiceGanadorRuleta * paso);
            float centroRul = rulX + rulW * 0.5f;

            for (int i = 0; i < itemsRuleta.size(); i++) {
                float cx = centroRul + i * paso - offset - cardW * 0.5f;
                if (cx + cardW < rulX || cx > rulX + rulW) continue;
                SistemaSkinsYCajas.ItemRuleta it = itemsRuleta.get(i);
                float visW = Math.min(cardW, rulX + rulW - cx);
                if (visW < 24f) continue;
                float drawX = Math.max(rulX, cx);
                nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "RulCard_" + i, drawX, rulY + 10f, visW, rulH - 20f, 1.6f, COL_TARJETA));
                nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "RulBar_" + i, drawX, rulY + 10f, visW, 8f, 1.7f, it.rareza.color));
                if (cx >= rulX && cx + cardW <= rulX + rulW) {
                    agregarTexto(recortarTexto(it.nombreArma, 14), cx + 8f, rulY + rulH - 18f, 0.74f, ColorRGBA.White);
                    agregarTexto(recortarTexto(it.nombreSkin, 14), cx + 8f, rulY + 48f, 0.68f, it.rareza.color);
                    agregarTexto(it.rareza == SistemaSkinsYCajas.Rareza.DORADO ? "MUY RARO" : it.rareza.nombre.split(" ")[0], cx + 8f, rulY + 26f, 0.60f, ColorRGBA.LightGray);
                }
            }
            nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "RuletaAguja", centroRul - 2f, rulY, 4f, rulH, 2.5f, COL_DORADO));
        } else if (ultimoPremioRuleta != null) {
            nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "PremioBar", rulX + 18f, rulY + 16f, 10f, rulH - 32f, 1.6f, ultimoPremioRuleta.rareza.color));
            agregarTexto("OBJETO CONSEGUIDO: " + ultimoPremioRuleta.nombreArma.toUpperCase() + "  |  " + ultimoPremioRuleta.nombreSkin.toUpperCase(),
                    rulX + 42f, rulY + rulH - 26f, 1.05f, ultimoPremioRuleta.rareza.color);
            agregarTexto("CATEGORIA: " + ultimoPremioRuleta.rareza.nombre.toUpperCase() + "  —  Ya puedes equiparlo en INVENTARIO",
                    rulX + 42f, rulY + 44f, 0.80f, ColorRGBA.LightGray);
        } else {
            agregarTexto("Pulsa DESBLOQUEAR Y GIRAR RULETA para abrir una caja y obtener skins para tus armas o cuchillos.",
                    rulX + 24f, rulY + 72f, 0.84f, ColorRGBA.LightGray);
        }

        float colW = (rulW - 20f) * 0.5f;
        float infoTop = rulY - 16f;
        float infoH = Math.max(80f, infoTop - botY - 16f);
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "OddsBg", rulX, botY + 16f, colW, infoH, 1.4f, COL_TARJETA));
        agregarTexto("PROBABILIDADES OFICIALES CS2", rulX + 14f, infoTop - 14f, 0.82f, COL_CIAN);
        SistemaSkinsYCajas.Rareza[] rars = SistemaSkinsYCajas.Rareza.values();
        for (int i = 0; i < rars.length; i++) {
            float ry = infoTop - 40f - i * 24f;
            if (ry < botY + 24f) break;
            agregarTexto(String.format("%-22s  %.2f%%", rars[i].nombre, rars[i].probabilidad), rulX + 14f, ry, 0.72f, rars[i].color);
        }

        float histX = rulX + colW + 20f;
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "HistBg", histX, botY + 16f, colW, infoH, 1.4f, COL_TARJETA));
        agregarTexto("ULTIMAS SKINS DESBLOQUEADAS", histX + 14f, infoTop - 14f, 0.82f, COL_NARANJA);
        if (sistemaCajas != null && !sistemaCajas.getHistorialPremios().isEmpty()) {
            List<String> hist = sistemaCajas.getHistorialPremios();
            for (int i = 0; i < hist.size(); i++) {
                float ry = infoTop - 40f - i * 22f;
                if (ry < botY + 24f) break;
                agregarTexto(recortarTexto(hist.get(i), 42), histX + 14f, ry, 0.70f, ColorRGBA.White);
            }
        } else {
            agregarTexto("Aun no has abierto ninguna caja en esta sesion.", histX + 14f, infoTop - 44f, 0.72f, ColorRGBA.LightGray);
        }
    }

    private void construirPantallaAjustes(float w, float h) {
        float topY = h - 74f;
        float botY = 70f;
        float panelH = Math.max(260f, topY - botY);
        float gap = 20f;
        float colW = (w - 48f - gap) * 0.5f;

        float leftX = 24f;
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "AjIzqBg", leftX, botY, colW, panelH, 1.2f, COL_PANEL_BASE));
        agregarTexto("RATON, GRAFICOS Y MIRA CS2", leftX + 18f, topY - 16f, 0.96f, COL_CIAN);

        if (configUsuario != null) {
            float prevW = colW - 36f;
            float prevH = 88f;
            float prevX = leftX + 18f;
            float prevY = topY - 38f - prevH;
            nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "MiraPrevBg", prevX, prevY, prevW, prevH, 1.4f, new ColorRGBA(0.08f, 0.12f, 0.16f, 0.95f)));
            agregarTexto("VISTA PREVIA MIRA", prevX + 10f, prevY + prevH - 12f, 0.66f, ColorRGBA.LightGray);

            float mcx = prevX + prevW * 0.5f;
            float mcy = prevY + prevH * 0.48f;
            float mTam = configUsuario.getTamanoMira();
            float mGro = configUsuario.getGrosorMira();
            float mHue = configUsuario.getHuecoMira();
            ColorRGBA mCol = configUsuario.getColorMira();
            nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "PrevMiraU", mcx - mGro * 0.5f, mcy + mHue, mGro, mTam, 2.0f, mCol));
            nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "PrevMiraD", mcx - mGro * 0.5f, mcy - mHue - mTam, mGro, mTam, 2.0f, mCol));
            nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "PrevMiraL", mcx - mHue - mTam, mcy - mGro * 0.5f, mTam, mGro, 2.0f, mCol));
            nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "PrevMiraR", mcx + mHue, mcy - mGro * 0.5f, mTam, mGro, 2.0f, mCol));
            if (configUsuario.isPuntoCentralMira()) {
                nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "PrevMiraC", mcx - mGro * 0.5f, mcy - mGro * 0.5f, mGro, mGro, 2.0f, mCol));
            }

            float y = prevY - 40f;
            agregarTexto(String.format("Sensibilidad: %.2f", configUsuario.getSensibilidadRaton()), leftX + 18f, y + 16f, 0.80f, ColorRGBA.White);
            agregarBotonVisual("SENS_MENOS", leftX + colW - 146f, y, 58f, 28f, "-", COL_TARJETA, COL_TARJETA_HOVER, COL_CIAN, 0.88f, false);
            agregarBotonVisual("SENS_MAS", leftX + colW - 78f, y, 58f, 28f, "+", COL_TARJETA, COL_TARJETA_HOVER, COL_CIAN, 0.88f, false);
            y -= 40f;

            agregarTexto("Color Mira: " + ConfiguracionUsuario.NOMBRES_COLORES_MIRA[configUsuario.getColorMiraIdx()], leftX + 18f, y + 16f, 0.80f, mCol);
            agregarBotonVisual("MIRA_COLOR", leftX + colW - 146f, y, 126f, 28f, "CAMBIAR", COL_TARJETA, COL_TARJETA_HOVER, COL_DORADO, 0.74f, false);
            y -= 40f;

            agregarTexto("Tamano: " + (int) mTam + "  |  Hueco: " + (int) mHue, leftX + 18f, y + 16f, 0.76f, ColorRGBA.White);
            agregarBotonVisual("MIRA_TAM_MENOS", leftX + colW - 220f, y, 46f, 28f, "T-", COL_TARJETA, COL_TARJETA_HOVER, COL_CIAN, 0.74f, false);
            agregarBotonVisual("MIRA_TAM_MAS", leftX + colW - 168f, y, 46f, 28f, "T+", COL_TARJETA, COL_TARJETA_HOVER, COL_CIAN, 0.74f, false);
            agregarBotonVisual("MIRA_HUECO_MENOS", leftX + colW - 116f, y, 46f, 28f, "H-", COL_TARJETA, COL_TARJETA_HOVER, COL_CIAN, 0.74f, false);
            agregarBotonVisual("MIRA_HUECO_MAS", leftX + colW - 64f, y, 46f, 28f, "H+", COL_TARJETA, COL_TARJETA_HOVER, COL_CIAN, 0.74f, false);
            y -= 40f;

            agregarTexto("Grosor: " + (int) mGro + "  |  Punto Central: " + (configUsuario.isPuntoCentralMira() ? "SI" : "NO"), leftX + 18f, y + 16f, 0.76f, ColorRGBA.White);
            agregarBotonVisual("MIRA_GROSOR", leftX + colW - 200f, y, 88f, 28f, "GROSOR", COL_TARJETA, COL_TARJETA_HOVER, COL_CIAN, 0.72f, false);
            agregarBotonVisual("MIRA_PUNTO", leftX + colW - 104f, y, 84f, 28f, configUsuario.isPuntoCentralMira() ? "PUNTO ON" : "PUNTO OFF",
                    configUsuario.isPuntoCentralMira() ? COL_VERDE : COL_TARJETA, COL_TARJETA_HOVER, COL_DORADO, 0.70f, false);
            y -= 40f;

            agregarTexto("Sombras 3D en tiempo real:", leftX + 18f, y + 16f, 0.78f, ColorRGBA.White);
            agregarBotonVisual("GRAF_SOMBRAS", leftX + colW - 146f, y, 126f, 28f, configUsuario.isSombrasActivas() ? "ACTIVADAS" : "DESACTIVADAS",
                    configUsuario.isSombrasActivas() ? COL_VERDE : COL_TARJETA, COL_TARJETA_HOVER, COL_DORADO, 0.72f, false);
            y -= 40f;

            agregarTexto("Pantalla completa (requiere reinicio):", leftX + 18f, y + 16f, 0.70f, ColorRGBA.White);
            agregarBotonVisual("PANTALLA_COMPLETA", leftX + colW - 146f, y, 126f, 28f,
                    configUsuario.isPantallaCompleta() ? "ACTIVADA" : "DESACTIVADA",
                    configUsuario.isPantallaCompleta() ? COL_VERDE : COL_TARJETA,
                    COL_TARJETA_HOVER, COL_DORADO, 0.72f, false);
            y -= 34f;
            agregarTexto("SHIFT: correr  |  ALT: caminar despacio  |  CTRL: agacharse",
                    leftX + 18f, y + 12f, 0.62f, ColorRGBA.LightGray);
        }

        // Columna Derecha: Teclas configurables
        float rightX = leftX + colW + gap;
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "AjDerBg", rightX, botY, colW, panelH, 1.2f, COL_PANEL_BASE));
        agregarTexto("ASIGNACION DE TECLAS (CLIC PARA CAMBIAR)", rightX + 18f, topY - 16f, 0.98f, COL_NARANJA);

        if (configUsuario != null) {
            String[][] binds = {
                {"Adelante", "Adelante", ConfiguracionUsuario.nombreTecla(configUsuario.getKeyAdelante())},
                {"Atras", "Atras", ConfiguracionUsuario.nombreTecla(configUsuario.getKeyAtras())},
                {"Izquierda", "Izquierda", ConfiguracionUsuario.nombreTecla(configUsuario.getKeyIzquierda())},
                {"Derecha", "Derecha", ConfiguracionUsuario.nombreTecla(configUsuario.getKeyDerecha())},
                {"Saltar", "Saltar", ConfiguracionUsuario.nombreTecla(configUsuario.getKeySaltar())},
                {"Agacharse", "Agacharse", ConfiguracionUsuario.nombreTecla(configUsuario.getKeyAgacharse())},
                {"Sigilo", "Sigilo", ConfiguracionUsuario.nombreTecla(configUsuario.getKeySigilo())},
                {"Recargar", "Recargar", ConfiguracionUsuario.nombreTecla(configUsuario.getKeyRecargar())},
                {"Interactuar / C4", "Interactuar", ConfiguracionUsuario.nombreTecla(configUsuario.getKeyInteractuar())},
                {"Tienda", "Tienda", ConfiguracionUsuario.nombreTecla(configUsuario.getKeyTienda())},
                {"Soltar Arma/C4", "SoltarOGranadaG", ConfiguracionUsuario.nombreTecla(configUsuario.getKeySoltar())}
            };
            float rowH = Math.min(34f, (panelH - 54f) / binds.length);
            for (int i = 0; i < binds.length; i++) {
                float ry = topY - 46f - (i + 1) * rowH + 4f;
                String accion = binds[i][1];
                boolean esperando = accion.equals(teclaEsperandoRebind);
                agregarTexto(binds[i][0], rightX + 20f, ry + 18f, 0.78f, ColorRGBA.White);
                agregarBotonVisual("REBIND_" + accion, rightX + colW - 180f, ry, 160f, Math.max(24f, rowH - 6f),
                        esperando ? "PULSA TECLA..." : binds[i][2],
                        esperando ? COL_NARANJA : COL_TARJETA,
                        COL_TARJETA_HOVER, esperando ? COL_DORADO : COL_CIAN, 0.74f, esperando);
            }
        }
    }

    private void construirPantallaLobbyBrowser(float w, float h) {
        float panelW = Math.min(1180f, w - 48f);
        float panelH = Math.min(580f, h - 136f);
        float px = (w - panelW) * 0.5f;
        float py = (h - panelH) * 0.5f;

        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "BrowserPanel", px, py, panelW, panelH, 1.2f, COL_PANEL_BASE));
        agregarTexto("SALAS MULTIJUGADOR", px + 24f, py + panelH - 22f, 1.25f, ColorRGBA.White);
        agregarTexto(recortarTexto(estadoRedTexto, 65), px + 24f, py + panelH - 48f, 0.76f, COL_CIAN);

        agregarBotonVisual("CREAR_SALA", px + panelW - 310f, py + panelH - 58f, 155f, 36f, "CREAR SALA", COL_VERDE, COL_VERDE_HOVER, COL_DORADO, 0.82f, true);
        agregarBotonVisual("REFRESCAR_SALAS", px + panelW - 143f, py + panelH - 58f, 119f, 36f, "ACTUALIZAR", COL_TARJETA, COL_TARJETA_HOVER, COL_CIAN, 0.80f, false);

        float listTop = py + panelH - 78f;
        float listBottom = py + 20f;
        float rowH = 52f;
        float gap = 8f;

        if (idsSalas.length == 0) {
            agregarTexto("No hay salas activas. Pulsa CREAR SALA para abrir una partida.",
                    px + 28f, listTop - 34f, 0.88f, ColorRGBA.LightGray);
            return;
        }

        int maxFilas = Math.max(1, (int) ((listTop - listBottom) / (rowH + gap)));
        int count = Math.min(idsSalas.length, maxFilas);
        for (int i = 0; i < count; i++) {
            float ry = listTop - (i + 1) * rowH - i * gap;
            if (ry < listBottom) {
                break;
            }
            nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "FilaSala_" + i, px + 24f, ry, panelW - 48f, rowH, 1.4f, COL_TARJETA));
            String nomSala = (i < nombresSalas.length && nombresSalas[i] != null) ? nombresSalas[i] : ("Sala #" + idsSalas[i]);
            String hostSala = (i < hostsSalas.length && hostsSalas[i] != null) ? hostsSalas[i] : "Host";
            int act = i < jugadoresActualesSalas.length ? jugadoresActualesSalas[i] : 0;
            int max = i < jugadoresMaximosSalas.length ? jugadoresMaximosSalas[i] : 10;
            int mp = i < mapasSalas.length ? mapasSalas[i] : 0;
            int md = i < modosSalas.length ? modosSalas[i] : 0;
            boolean curso = i < enCursoSalas.length && enCursoSalas[i];

            agregarTexto(recortarTexto(nomSala, 32) + "  (Host: " + recortarTexto(hostSala, 16) + ")", px + 36f, ry + 35f, 0.82f, ColorRGBA.White);
            agregarTexto("Mapa: " + ConfiguracionPartida.nombreMapa(mp) + " | Modo: " + nombreModoSeguro(md)
                    + " | " + act + "/" + max + " | " + (curso ? "EN PARTIDA" : "ESPERANDO"),
                    px + 36f, ry + 15f, 0.72f, curso ? COL_DORADO : COL_VERDE);

            boolean llena = act >= max;
            agregarBotonVisual("UNIR_SALA_" + idsSalas[i], px + panelW - 156f, ry + 9f, 118f, 34f,
                    llena ? "LLENA" : "UNIRSE",
                    llena ? COL_DESACTIVADO : COL_CIAN,
                    llena ? COL_DESACTIVADO : COL_VERDE_HOVER,
                    COL_DORADO, 0.80f, !llena);
        }
    }

    private void construirPantallaLobbySala(float w, float h) {
        float panelW = Math.min(1180f, w - 48f);
        float panelH = Math.min(580f, h - 136f);
        float px = (w - panelW) * 0.5f;
        float py = (h - panelH) * 0.5f;

        boolean esHost = (miIdRedActual != -1 && miIdRedActual == idHostActual);

        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "SalaPanel", px, py, panelW, panelH, 1.2f, COL_PANEL_BASE));
        agregarTexto("SALA: " + recortarTexto(nombreSalaActual, 34) + (esHost ? "  [ANFITRION]" : "  [INVITADO]"),
                px + 24f, py + panelH - 22f, 1.22f, ColorRGBA.White);
        agregarTexto(recortarTexto(estadoRedTexto, 65), px + 24f, py + panelH - 48f, 0.76f, COL_VERDE);

        agregarBotonVisual("SALIR_SALA", px + panelW - 140f, py + panelH - 58f, 116f, 36f, "SALIR SALA", COL_ROJO, COL_ROJO_HOVER, ColorRGBA.White, 0.80f, false);

        float colW = (panelW - 72f) * 0.5f;
        float leftX = px + 24f;
        float rightX = leftX + colW + 24f;
        float cardY = py + 76f;
        float cardH = panelH - 152f;

        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "JugLobbyCard", leftX, cardY, colW, cardH, 1.4f, COL_TARJETA));
        agregarTexto("JUGADORES EN LA SALA (" + idsJugadoresLobby.length + ")", leftX + 14f, cardY + cardH - 12f, 0.84f, COL_CIAN);

        float jy = cardY + cardH - 42f;
        for (int i = 0; i < idsJugadoresLobby.length && jy > cardY + 12f; i++) {
            String nom = (i < nombresJugadoresLobby.length && nombresJugadoresLobby[i] != null)
                    ? nombresJugadoresLobby[i] : ("Jugador #" + idsJugadoresLobby[i]);
            int eq = (i < equiposJugadoresLobby.length) ? equiposJugadoresLobby[i] : ConstantesJuego.EQUIPO_TERRORISTA;
            String eqStr = (eq == ConstantesJuego.EQUIPO_TERRORISTA) ? "[T]" : "[CT]";
            ColorRGBA colEq = (eq == ConstantesJuego.EQUIPO_TERRORISTA) ? COL_NARANJA : COL_CIAN;
            String tagHost = (idsJugadoresLobby[i] == idHostActual) ? " (HOST)" : "";
            agregarTexto(eqStr + " " + recortarTexto(nom, 24) + tagHost, leftX + 14f, jy, 0.80f, colEq);
            jy -= 26f;
        }

        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "CfgLobbyCard", rightX, cardY, colW, cardH, 1.4f, COL_TARJETA));
        agregarTexto("CONFIGURACION DE LA SALA", rightX + 14f, cardY + cardH - 12f, 0.84f, COL_DORADO);

        float cy = cardY + cardH - 52f;
        agregarTexto("Mapa: " + recortarTexto(ConfiguracionPartida.nombreMapa(mapaSeleccionado), 24), rightX + 14f, cy, 0.82f, ColorRGBA.White);
        if (esHost) {
            agregarBotonVisual("TOGGLE_LOBBY_MAPA", rightX + colW - 180f, cy - 8f, 164f, 30f,
                    "CAMBIAR MAPA  v", COL_PANEL_BASE, COL_TARJETA_HOVER, COL_CIAN, 0.76f, desplegableMapaLobbyAbierto);
        }
        cy -= 48f;

        agregarTexto("Modo: " + recortarTexto(nombreModoSeguro(modoSeleccionado), 24), rightX + 14f, cy, 0.82f, COL_DORADO);
        if (esHost) {
            agregarBotonVisual("TOGGLE_LOBBY_MODO", rightX + colW - 180f, cy - 8f, 164f, 30f,
                    "CAMBIAR MODO  v", COL_PANEL_BASE, COL_TARJETA_HOVER, COL_DORADO, 0.76f, desplegableModoLobbyAbierto);
        }
        cy -= 48f;

        agregarTexto("Bots: " + botsSeleccionados, rightX + 14f, cy, 0.82f, ColorRGBA.White);
        if (esHost) {
            int[] opsBots = {0, 1, 4, 8, 10};
            for (int b = 0; b < opsBots.length; b++) {
                float bx = rightX + 106f + b * 54f;
                agregarBotonVisual("LOBBY_SET_BOTS_" + opsBots[b], bx, cy - 8f, 48f, 30f,
                        String.valueOf(opsBots[b]),
                        botsSeleccionados == opsBots[b] ? COL_CIAN : COL_PANEL_BASE,
                        COL_TARJETA_HOVER, COL_DORADO, 0.76f, botsSeleccionados == opsBots[b]);
            }
        }

        agregarBotonVisual("CAMBIAR_EQUIPO_LOBBY", px + 24f, py + 20f, 220f, 40f, "CAMBIAR EQUIPO [T/CT]", COL_TARJETA, COL_TARJETA_HOVER, COL_CIAN, 0.80f, false);
        if (esHost) {
            agregarBotonVisual("INICIAR_PARTIDA_LOBBY", px + panelW - 264f, py + 20f, 240f, 40f, "INICIAR PARTIDA", COL_VERDE, COL_VERDE_HOVER, COL_DORADO, 0.86f, true);
        } else {
            agregarTexto("Esperando a que el anfitrion inicie la partida...", px + panelW - 390f, py + 34f, 0.80f, COL_DORADO);
        }

        if (desplegableMapaLobbyAbierto && esHost) {
            int totalMapas = Math.max(1, ConfiguracionPartida.totalMapas());
            float mw = 220f;
            float mh = totalMapas * 28f + 6f;
            float mx = rightX + colW - mw - 16f;
            float my = cardY + cardH - 86f - mh;
            nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "LobbyMapDrop", mx, my, mw, mh, 3.5f, COL_PANEL_BASE));
            for (int m = 0; m < totalMapas; m++) {
                float iy = my + mh - 3f - (m + 1) * 28f;
                agregarBotonVisual("LOBBY_SET_MAPA_" + m, mx + 3f, iy + 2f, mw - 6f, 24f,
                        ConfiguracionPartida.nombreMapa(m),
                        m == mapaSeleccionado ? COL_TARJETA_ACTIVA : COL_TARJETA,
                        COL_TARJETA_HOVER, COL_CIAN, 0.74f, m == mapaSeleccionado);
            }
        }

        if (desplegableModoLobbyAbierto && esHost) {
            int totalModos = ConfiguracionPartida.NOMBRES_MODOS.length;
            float mw = 220f;
            float mh = totalModos * 28f + 6f;
            float mx = rightX + colW - mw - 16f;
            float my = cardY + cardH - 134f - mh;
            nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "LobbyModoDrop", mx, my, mw, mh, 3.5f, COL_PANEL_BASE));
            for (int md = 0; md < totalModos; md++) {
                float iy = my + mh - 3f - (md + 1) * 28f;
                agregarBotonVisual("LOBBY_SET_MODO_" + md, mx + 3f, iy + 2f, mw - 6f, 24f,
                        ConfiguracionPartida.NOMBRES_MODOS[md],
                        md == modoSeleccionado ? COL_TARJETA_ACTIVA : COL_TARJETA,
                        COL_TARJETA_HOVER, COL_DORADO, 0.74f, md == modoSeleccionado);
            }
        }
    }

    private void construirPantallaControles(float w, float h) {
        float panelW = Math.min(980f, w - 60f);
        float panelH = Math.min(520f, h - 140f);
        float px = (w - panelW) * 0.5f;
        float py = (h - panelH) * 0.5f;

        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "CtrlPanel", px, py, panelW, panelH, 1.2f, COL_PANEL_BASE));
        agregarTexto("CONTROLES Y ATAJOS TACTICOS", px + 28f, py + panelH - 22f, 1.25f, ColorRGBA.White);

        String[] lineas = {
            "W / A / S / D  : Moverse   |   SHIFT : Caminar silencioso   |   ESPACIO : Saltar   |   CTRL : Agacharse",
            "CLIC IZQ       : Disparar / Ataque cuchillo   |   CLIC DER : Apuntar / Zoom o ataque secundario",
            "R              : Recargar cargador   |   1 / 2 / 3 / 4 : Principal / Secundaria / Cuchillo / Granadas",
            "B / T          : Abrir Tienda   |   F1 / F2 : Recompra / Auto-compra   |   Q : Cambio rapido   |   F : Inspeccionar",
            "E              : Plantar / desactivar C4 o recoger   |   G : Soltar arma/C4   |   TAB : Marcador   |   ESC : Pausa"
        };

        float y = py + panelH - 76f;
        for (String l : lineas) {
            agregarTexto(l, px + 28f, y, 0.80f, ColorRGBA.LightGray);
            y -= 50f;
        }
    }

    private void agregarPestana(String id, float x, float y, float w, float h, String etiqueta, boolean activa) {
        ColorRGBA fondo = activa ? COL_TARJETA_ACTIVA : COL_TARJETA;
        ColorRGBA acento = activa ? COL_NARANJA : COL_CIAN;
        agregarBotonVisual(id, x, y, w, h, etiqueta, fondo, COL_TARJETA_HOVER, acento, 0.84f, activa);
    }

    private void agregarBotonVisual(String id, float x, float y, float w, float h, String etiqueta,
                                    ColorRGBA cNorm, ColorRGBA cHov, ColorRGBA cAcento,
                                    float escalaTexto, boolean destacarBordeInferior) {
        Geometry fondo = DibujosTacticosUI.crearRect(assetManager, "BtnVis_" + id, x, y, w, h, 2.0f, cNorm);
        nodoDinamico.attachChild(fondo);

        Geometry acento = null;
        if (destacarBordeInferior) {
            acento = DibujosTacticosUI.crearRect(assetManager, "BtnAcc_" + id, x, y, w, 3f, 2.2f, cAcento);
            nodoDinamico.attachChild(acento);
        }

        if (etiqueta != null && !etiqueta.isEmpty()) {
            BitmapText bt = new BitmapText(guiFont);
            bt.setSize(guiFont.getCharSet().getRenderedSize() * escalaTexto);
            bt.setText(etiqueta);
            bt.setColor(ColorRGBA.White);
            float tx = x + (w - bt.getLineWidth()) * 0.5f;
            float ty = y + (h + bt.getLineHeight()) * 0.5f;
            bt.setLocalTranslation(tx, ty, 2.4f);
            nodoDinamico.attachChild(bt);
        }

        botones.add(new BotonUI(id, x, y, w, h, fondo, acento, cNorm, cHov, cAcento));
    }

    private BitmapText agregarTexto(String texto, float x, float y, float escala, ColorRGBA color) {
        BitmapText bt = new BitmapText(guiFont);
        bt.setSize(guiFont.getCharSet().getRenderedSize() * escala);
        bt.setText(texto != null ? texto : "");
        bt.setColor(color != null ? color : ColorRGBA.White);
        bt.setLocalTranslation(x, y, 2.5f);
        nodoDinamico.attachChild(bt);
        return bt;
    }

    public void actualizarHover(Vector2f cursor) {
        if (!visible || cursor == null) {
            return;
        }
        for (BotonUI b : botones) {
            boolean estaEncima = b.contiene(cursor);
            if (estaEncima != b.estadoHover) {
                b.estadoHover = estaEncima;
                b.fondo.getMaterial().setColor("Color", estaEncima ? b.colorHover : b.colorNormal);
                if (b.acento != null) {
                    b.acento.getMaterial().setColor("Color", estaEncima ? COL_DORADO : b.colorAcento);
                }
            }
        }
    }

    public void procesarClic(Vector2f cursor) {
        if (!visible || cursor == null || listener == null) {
            return;
        }
        if (desplegableBotsAbierto) {
            for (BotonUI b : botones) {
                if (b.id.startsWith("SET_BOTS_") && b.contiene(cursor)) {
                    ejecutarAccion(b.id);
                    return;
                }
            }
        }
        for (BotonUI b : botones) {
            if (!b.contiene(cursor)) {
                continue;
            }
            ejecutarAccion(b.id);
            return;
        }
        if (desplegableBotsAbierto || desplegableMapaLobbyAbierto || desplegableModoLobbyAbierto) {
            cerrarDesplegables();
            reconstruir();
        }
    }

    private void ejecutarAccion(String id) {
        if ("TAB_JUGAR".equals(id)) {
            pantallaActual = PantallaMenu.JUGAR;
            cerrarDesplegables();
            reconstruir();
        } else if ("TAB_EQUIPO".equals(id)) {
            pantallaActual = PantallaMenu.EQUIPAMIENTO;
            cerrarDesplegables();
            reconstruir();
        } else if ("TAB_CAJAS".equals(id) || "IR_A_CAJAS".equals(id)) {
            pantallaActual = PantallaMenu.CAJAS;
            cerrarDesplegables();
            reconstruir();
        } else if ("INV_ARMA_PREV".equals(id)) {
            armaInspeccionadaInv = (armaInspeccionadaInv - 1 + Arsenal.ARSENAL.length) % Arsenal.ARSENAL.length;
            reconstruir();
        } else if ("INV_ARMA_NEXT".equals(id)) {
            armaInspeccionadaInv = (armaInspeccionadaInv + 1) % Arsenal.ARSENAL.length;
            reconstruir();
        } else if ("INV_SET_FAV".equals(id)) {
            listener.alCambiarArmaFavorita(armaInspeccionadaInv);
            reconstruir();
        } else if ("TAB_LOBBY".equals(id)) {
            cerrarDesplegables();
            listener.alAbrirLobbyMultijugador();
        } else if ("TAB_AJUSTES".equals(id)) {
            pantallaActual = PantallaMenu.AJUSTES;
            cerrarDesplegables();
            reconstruir();
        } else if ("TAB_CONTROLES".equals(id)) {
            pantallaActual = PantallaMenu.CONTROLES;
            cerrarDesplegables();
            reconstruir();
        } else if ("JUGAR_RAPIDO".equals(id)) {
            cerrarDesplegables();
            listener.alIniciarPartidaRapida();
        } else if ("SALIR_JUEGO".equals(id)) {
            listener.alSalirJuego();
        } else if ("CYCLE_DIFICULTAD".equals(id)) {
            dificultadSeleccionada = (dificultadSeleccionada + 1) % ConfiguracionPartida.NOMBRES_DIFICULTAD.length;
            listener.alCambiarDificultadSeleccionada(dificultadSeleccionada);
            reconstruir();
        } else if ("TOGGLE_BOTS_DROPDOWN".equals(id)) {
            desplegableBotsAbierto = !desplegableBotsAbierto;
            reconstruir();
        } else if (id.startsWith("SET_BOTS_")) {
            try {
                botsSeleccionados = Integer.parseInt(id.substring("SET_BOTS_".length()));
                desplegableBotsAbierto = false;
                listener.alCambiarBotsSeleccionados(botsSeleccionados);
                reconstruir();
            } catch (NumberFormatException ignored) {
            }
        } else if (id.startsWith("SELEC_MAPA_")) {
            try {
                mapaSeleccionado = Integer.parseInt(id.substring("SELEC_MAPA_".length()));
                cerrarDesplegables();
                listener.alCambiarMapaSeleccionado(mapaSeleccionado);
                reconstruir();
            } catch (NumberFormatException ignored) {
            }
        } else if (id.startsWith("SELEC_MODO_")) {
            try {
                modoSeleccionado = sanitizarModo(Integer.parseInt(id.substring("SELEC_MODO_".length())));
                cerrarDesplegables();
                listener.alCambiarModoSeleccionado(modoSeleccionado);
                reconstruir();
            } catch (NumberFormatException ignored) {
            }
        } else if (id.startsWith("SELEC_SKIN_")) {
            try {
                int s = Integer.parseInt(id.substring("SELEC_SKIN_".length()));
                boolean desbl = s == 0 || (sistemaCajas != null && sistemaCajas.isSkinArmaDesbloqueada(armaInspeccionadaInv, s));
                if (s >= 0 && desbl) {
                    skinSeleccionada = s;
                    listener.alCambiarSkinArma(armaInspeccionadaInv, skinSeleccionada);
                    listener.alCambiarSkinSeleccionada(skinSeleccionada);
                    reconstruir();
                }
            } catch (NumberFormatException ignored) {
            }
        } else if ("GRAF_SOMBRAS".equals(id) && configUsuario != null) {
            configUsuario.setSombrasActivas(!configUsuario.isSombrasActivas());
            configUsuario.guardar();
            listener.alCambiarAjustes();
            reconstruir();
        } else if ("PANTALLA_COMPLETA".equals(id) && configUsuario != null) {
            configUsuario.setPantallaCompleta(!configUsuario.isPantallaCompleta());
            configUsuario.guardar();
            reconstruir();
        } else if (id.startsWith("SELEC_CUCHILLO_")) {
            try {
                int c = Integer.parseInt(id.substring("SELEC_CUCHILLO_".length()));
                boolean desbl = c <= maxCuchilloDesbloqueado || (sistemaCajas != null && sistemaCajas.isCuchilloDesbloqueado(c));
                if (c >= 0 && desbl) {
                    cuchilloSeleccionado = c;
                    listener.alCambiarCuchilloSeleccionado(cuchilloSeleccionado);
                    reconstruir();
                }
            } catch (NumberFormatException ignored) {
            }
        } else if ("ABRIR_CAJA_RULETA".equals(id)) {
            if (!ruletaActiva && sistemaCajas != null && sistemaCajas.getCajasDisponibles() > 0) {
                listener.alAbrirCajaRuleta();
            }
        } else if ("SENS_MENOS".equals(id) && configUsuario != null) {
            configUsuario.setSensibilidadRaton(configUsuario.getSensibilidadRaton() - 0.15f);
            configUsuario.guardar();
            listener.alCambiarAjustes();
            reconstruir();
        } else if ("SENS_MAS".equals(id) && configUsuario != null) {
            configUsuario.setSensibilidadRaton(configUsuario.getSensibilidadRaton() + 0.15f);
            configUsuario.guardar();
            listener.alCambiarAjustes();
            reconstruir();
        } else if ("MIRA_COLOR".equals(id) && configUsuario != null) {
            configUsuario.setColorMiraIdx((configUsuario.getColorMiraIdx() + 1) % ConfiguracionUsuario.COLORES_MIRA.length);
            configUsuario.guardar();
            listener.alCambiarAjustes();
            reconstruir();
        } else if ("MIRA_TAM_MENOS".equals(id) && configUsuario != null) {
            configUsuario.setTamanoMira(configUsuario.getTamanoMira() - 1f);
            configUsuario.guardar();
            listener.alCambiarAjustes();
            reconstruir();
        } else if ("MIRA_TAM_MAS".equals(id) && configUsuario != null) {
            configUsuario.setTamanoMira(configUsuario.getTamanoMira() + 1f);
            configUsuario.guardar();
            listener.alCambiarAjustes();
            reconstruir();
        } else if ("MIRA_GROSOR".equals(id) && configUsuario != null) {
            float g = configUsuario.getGrosorMira() + 1f;
            if (g > 4f) g = 1f;
            configUsuario.setGrosorMira(g);
            configUsuario.guardar();
            listener.alCambiarAjustes();
            reconstruir();
        } else if ("MIRA_HUECO_MENOS".equals(id) && configUsuario != null) {
            configUsuario.setHuecoMira(configUsuario.getHuecoMira() - 1f);
            configUsuario.guardar();
            listener.alCambiarAjustes();
            reconstruir();
        } else if ("MIRA_HUECO_MAS".equals(id) && configUsuario != null) {
            configUsuario.setHuecoMira(configUsuario.getHuecoMira() + 1f);
            configUsuario.guardar();
            listener.alCambiarAjustes();
            reconstruir();
        } else if ("MIRA_PUNTO".equals(id) && configUsuario != null) {
            configUsuario.setPuntoCentralMira(!configUsuario.isPuntoCentralMira());
            configUsuario.guardar();
            listener.alCambiarAjustes();
            reconstruir();
        } else if (id.startsWith("REBIND_")) {
            listener.alSolicitarRebindTecla(id.substring("REBIND_".length()));
        } else if ("CREAR_SALA".equals(id)) {
            listener.alCrearSalaLobby("Sala de Peke", mapaSeleccionado, modoSeleccionado, botsSeleccionados);
        } else if ("REFRESCAR_SALAS".equals(id)) {
            listener.alRefrescarSalasLobby();
        } else if ("SALIR_SALA".equals(id)) {
            cerrarDesplegables();
            listener.alSalirLobbyAInicio();
            volverAInicio();
        } else if ("CAMBIAR_EQUIPO_LOBBY".equals(id)) {
            listener.alCambiarEquipoLobby();
        } else if ("INICIAR_PARTIDA_LOBBY".equals(id)) {
            cerrarDesplegables();
            listener.alIniciarPartidaDesdeLobby();
        } else if ("TOGGLE_LOBBY_MAPA".equals(id)) {
            desplegableMapaLobbyAbierto = !desplegableMapaLobbyAbierto;
            desplegableModoLobbyAbierto = false;
            reconstruir();
        } else if ("TOGGLE_LOBBY_MODO".equals(id)) {
            desplegableModoLobbyAbierto = !desplegableModoLobbyAbierto;
            desplegableMapaLobbyAbierto = false;
            reconstruir();
        } else if (id.startsWith("LOBBY_SET_MAPA_")) {
            try {
                mapaSeleccionado = Integer.parseInt(id.substring("LOBBY_SET_MAPA_".length()));
                desplegableMapaLobbyAbierto = false;
                listener.alConfigurarLobby(mapaSeleccionado, modoSeleccionado, botsSeleccionados);
                reconstruir();
            } catch (NumberFormatException ignored) {
            }
        } else if (id.startsWith("LOBBY_SET_MODO_")) {
            try {
                modoSeleccionado = sanitizarModo(Integer.parseInt(id.substring("LOBBY_SET_MODO_".length())));
                desplegableModoLobbyAbierto = false;
                listener.alConfigurarLobby(mapaSeleccionado, modoSeleccionado, botsSeleccionados);
                reconstruir();
            } catch (NumberFormatException ignored) {
            }
        } else if (id.startsWith("LOBBY_SET_BOTS_")) {
            try {
                botsSeleccionados = Integer.parseInt(id.substring("LOBBY_SET_BOTS_".length()));
                listener.alConfigurarLobby(mapaSeleccionado, modoSeleccionado, botsSeleccionados);
                reconstruir();
            } catch (NumberFormatException ignored) {
            }
        } else if (id.startsWith("UNIR_SALA_")) {
            try {
                int idSala = Integer.parseInt(id.substring("UNIR_SALA_".length()));
                listener.alUnirseSalaLobby(idSala);
            } catch (NumberFormatException ignored) {
            }
        }
    }
}
