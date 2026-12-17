package com.mijuego;

import java.util.ArrayList;
import java.util.List;
import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.material.Material;
import com.jme3.material.RenderState.BlendMode;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector2f;
import com.jme3.renderer.queue.RenderQueue.Bucket;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.shape.Quad;
import com.jme3.system.AppSettings;

public class LobbyPersonalizadaUI {

    public interface AccionesLobbyListener {
        void alCrearSalaLobby(String nombreSala, String nombreJugador, int idMapa, int modoJuego, int cantidadBots);
        void alUnirseSalaLobby(int idSala, String nombreJugador);
        void alActualizarListaSalas();
        void alCambiarEquipoLobby();
        void alActualizarConfigSala(int idMapa, int modoJuego, int cantidadBots);
        void alAbandonarSalaLobby();
        void alPulsarIniciarPartidaLobby();
        void alCerrarPantallaLobby();
    }

    private static class BotonUI {
        String id;
        float x, y, w, h;
        Geometry fondo;
        BitmapText texto;
        ColorRGBA colorNormal;
        ColorRGBA colorHover;
        boolean visible = true;

        BotonUI(String id, float x, float y, float w, float h, Geometry fondo, BitmapText texto, ColorRGBA normal, ColorRGBA hover) {
            this.id = id;
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.fondo = fondo;
            this.texto = texto;
            this.colorNormal = normal;
            this.colorHover = hover;
        }

        boolean contiene(float px, float py) {
            return visible && px >= x && px <= (x + w) && py >= y && py <= (y + h);
        }
    }

    private static final String[] NOMBRES_MAPAS = {"Instalacion (Tactico)", "Almacen Industrial", "Desierto Mirage"};
    private static final int[] OPCIONES_BOTS = {0, 4, 8};

    private final AssetManager assetManager;
    private final BitmapFont font;
    private final AppSettings settings;
    private final AccionesLobbyListener listener;
    private final Node nodoRaiz = new Node("LobbyPersonalizadaUI");
    private final List<BotonUI> botones = new ArrayList<BotonUI>();

    private boolean visible = false;
    private boolean dentroDeSala = false;
    private int miIdConexion = -1;
    private String miNombre = "Jugador";

    private int mapaSeleccionado = 0;
    private int modoSeleccionado = ConfiguracionPartida.MODO_BOMBA;
    private int indiceBots = 0;

    private int idSalaActual = -1;
    private String nombreSalaActual = "";
    private int idHostActual = -1;
    private int maxJugadoresSala = 10;
    private int[] idsJugadores = new int[0];
    private String[] nombresJugadores = new String[0];
    private int[] equiposJugadores = new int[0];

    private MsgListaSalas ultimaListaSalas;
    private String mensajeEstado = "Conectando al servidor online...";

    private BitmapText txtSubtitulo;
    private BitmapText txtMensajeEstado;
    private BitmapText txtCabeceraPanel;
    private final List<BitmapText> lineasContenido = new ArrayList<BitmapText>();

    private BotonUI btnCrearSala;
    private BotonUI btnRefrescar;
    private BotonUI btnMapa;
    private BotonUI btnModo;
    private BotonUI btnBots;
    private BotonUI btnCambiarEquipo;
    private BotonUI btnIniciarPartida;
    private BotonUI btnVolver;
    private final List<BotonUI> botonesUnirseSala = new ArrayList<BotonUI>();

    public LobbyPersonalizadaUI(AssetManager assetManager, BitmapFont font, Node guiNode, AppSettings settings, AccionesLobbyListener listener) {
        this.assetManager = assetManager;
        this.font = font;
        this.settings = settings;
        this.listener = listener;

        construirInterfaz();
        nodoRaiz.setCullHint(Spatial.CullHint.Always);
        guiNode.attachChild(nodoRaiz);
    }

    private Geometry crearPanel(String nombre, float x, float y, float w, float h, float z, ColorRGBA color) {
        Geometry geo = new Geometry(nombre, new Quad(w, h));
        Material mat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setColor("Color", color);
        mat.getAdditionalRenderState().setBlendMode(BlendMode.Alpha);
        geo.setMaterial(mat);
        geo.setQueueBucket(Bucket.Gui);
        geo.setLocalTranslation(x, y, z);
        nodoRaiz.attachChild(geo);
        return geo;
    }

    private BitmapText crearTexto(String contenido, float x, float y, float z, float escala, ColorRGBA color) {
        BitmapText txt = new BitmapText(font);
        txt.setText(contenido);
        txt.setSize(font.getCharSet().getRenderedSize() * escala);
        txt.setColor(color);
        txt.setLocalTranslation(x, y, z);
        nodoRaiz.attachChild(txt);
        return txt;
    }

    private BotonUI crearBoton(String id, String etiqueta, float x, float y, float w, float h, ColorRGBA normal, ColorRGBA hover, float escalaTexto) {
        Geometry fondo = crearPanel("Btn_" + id, x, y, w, h, 2f, normal);
        BitmapText txt = new BitmapText(font);
        txt.setText(etiqueta);
        txt.setSize(font.getCharSet().getRenderedSize() * escalaTexto);
        txt.setColor(ColorRGBA.White);
        float tx = x + Math.max(10f, (w - txt.getLineWidth()) * 0.5f);
        float ty = y + (h + txt.getLineHeight()) * 0.5f;
        txt.setLocalTranslation(tx, ty, 3f);
        nodoRaiz.attachChild(txt);

        BotonUI btn = new BotonUI(id, x, y, w, h, fondo, txt, normal, hover);
        botones.add(btn);
        return btn;
    }

    private void actualizarTextoBoton(BotonUI btn, String nuevoTexto) {
        btn.texto.setText(nuevoTexto);
        float tx = btn.x + Math.max(10f, (btn.w - btn.texto.getLineWidth()) * 0.5f);
        float ty = btn.y + (btn.h + btn.texto.getLineHeight()) * 0.5f;
        btn.texto.setLocalTranslation(tx, ty, 3f);
    }

    private void setBotonVisible(BotonUI btn, boolean vis) {
        btn.visible = vis;
        Spatial.CullHint hint = vis ? Spatial.CullHint.Inherit : Spatial.CullHint.Always;
        btn.fondo.setCullHint(hint);
        btn.texto.setCullHint(hint);
    }

    private void construirInterfaz() {
        float w = settings.getWidth();
        float h = settings.getHeight();

        crearPanel("FondoLobby", 0f, 0f, w, h, 0f, new ColorRGBA(0.05f, 0.07f, 0.10f, 0.92f));

        float margenX = w * 0.08f;
        float anchoPanel = w * 0.84f;
        float altoPanel = h * 0.82f;
        float baseY = h * 0.09f;

        crearPanel("MarcoPrincipal", margenX, baseY, anchoPanel, altoPanel, 1f, new ColorRGBA(0.10f, 0.13f, 0.18f, 0.96f));
        crearPanel("BarraSuperior", margenX, baseY + altoPanel - 68f, anchoPanel, 68f, 1.5f, new ColorRGBA(0.14f, 0.18f, 0.25f, 1f));

        crearTexto("PARTIDA PERSONALIZADA  //  SALA MULTIJUGADOR", margenX + 24f, baseY + altoPanel - 16f, 3f, 1.15f, new ColorRGBA(1.0f, 0.68f, 0.15f, 1f));
        txtSubtitulo = crearTexto("Crea una lobby o unete a la sala de tus companeros de clase", margenX + 24f, baseY + altoPanel - 42f, 3f, 0.78f, ColorRGBA.LightGray);

        float colIzqX = margenX + 24f;
        float colIzqW = anchoPanel * 0.34f;
        float colTopY = baseY + altoPanel - 95f;

        crearPanel("PanelConfig", colIzqX, baseY + 82f, colIzqW, altoPanel - 175f, 1.4f, new ColorRGBA(0.08f, 0.10f, 0.14f, 0.95f));
        crearTexto("AJUSTES DE LA SALA", colIzqX + 16f, colTopY - 12f, 3f, 0.88f, ColorRGBA.Cyan);

        btnMapa = crearBoton("MAPA", "Mapa: Instalacion", colIzqX + 16f, colTopY - 82f, colIzqW - 32f, 44f,
                new ColorRGBA(0.18f, 0.24f, 0.33f, 1f), new ColorRGBA(0.26f, 0.35f, 0.48f, 1f), 0.78f);
        btnModo = crearBoton("MODO", "Modo: Bomba C4", colIzqX + 16f, colTopY - 138f, colIzqW - 32f, 44f,
                new ColorRGBA(0.18f, 0.24f, 0.33f, 1f), new ColorRGBA(0.26f, 0.35f, 0.48f, 1f), 0.78f);
        btnBots = crearBoton("BOTS", "Bots Relleno: 0 (Solo PvP)", colIzqX + 16f, colTopY - 194f, colIzqW - 32f, 44f,
                new ColorRGBA(0.18f, 0.24f, 0.33f, 1f), new ColorRGBA(0.26f, 0.35f, 0.48f, 1f), 0.78f);

        btnCrearSala = crearBoton("CREAR", "+ CREAR NUEVA LOBBY", colIzqX + 16f, baseY + 150f, colIzqW - 32f, 48f,
                new ColorRGBA(0.16f, 0.52f, 0.28f, 1f), new ColorRGBA(0.22f, 0.68f, 0.36f, 1f), 0.85f);
        btnRefrescar = crearBoton("REFRESCAR", "Actualizar Lista de Salas", colIzqX + 16f, baseY + 94f, colIzqW - 32f, 42f,
                new ColorRGBA(0.22f, 0.26f, 0.34f, 1f), new ColorRGBA(0.30f, 0.36f, 0.46f, 1f), 0.78f);

        btnCambiarEquipo = crearBoton("EQUIPO", "Cambiar Bando (T / CT)", colIzqX + 16f, baseY + 94f, colIzqW - 32f, 46f,
                new ColorRGBA(0.68f, 0.42f, 0.12f, 1f), new ColorRGBA(0.85f, 0.54f, 0.16f, 1f), 0.82f);

        float colDerX = colIzqX + colIzqW + 22f;
        float colDerW = anchoPanel - colIzqW - 70f;

        crearPanel("PanelLista", colDerX, baseY + 82f, colDerW, altoPanel - 175f, 1.4f, new ColorRGBA(0.08f, 0.10f, 0.14f, 0.95f));
        txtCabeceraPanel = crearTexto("SALAS DISPONIBLES EN EL SERVIDOR", colDerX + 18f, colTopY - 12f, 3f, 0.90f, ColorRGBA.Orange);

        for (int i = 0; i < 10; i++) {
            float filaY = colTopY - 52f - (i * 36f);
            BitmapText linea = crearTexto("", colDerX + 20f, filaY, 3f, 0.80f, ColorRGBA.White);
            lineasContenido.add(linea);

            if (i < 6) {
                BotonUI btnUnirse = crearBoton("UNIRSE_" + i, "UNIRSE", colDerX + colDerW - 135f, filaY - 24f, 115f, 30f,
                        new ColorRGBA(0.15f, 0.45f, 0.75f, 1f), new ColorRGBA(0.22f, 0.58f, 0.92f, 1f), 0.74f);
                botonesUnirseSala.add(btnUnirse);
            }
        }

        txtMensajeEstado = crearTexto(mensajeEstado, margenX + 24f, baseY + 46f, 3f, 0.80f, ColorRGBA.Yellow);

        btnVolver = crearBoton("VOLVER", "< VOLVER AL MENU", margenX + 24f, baseY + 16f, 220f, 46f,
                new ColorRGBA(0.48f, 0.18f, 0.18f, 1f), new ColorRGBA(0.66f, 0.24f, 0.24f, 1f), 0.82f);

        btnIniciarPartida = crearBoton("INICIAR", "INICIAR PARTIDA", margenX + anchoPanel - 284f, baseY + 16f, 260f, 50f,
                new ColorRGBA(0.14f, 0.62f, 0.26f, 1f), new ColorRGBA(0.20f, 0.78f, 0.34f, 1f), 0.95f);

        refrescarVista();
    }

    public void mostrar(int idConexion, String nombreJugador) {
        this.visible = true;
        this.dentroDeSala = false;
        this.miIdConexion = idConexion;
        this.miNombre = (nombreJugador != null && !nombreJugador.trim().isEmpty())
                ? nombreJugador.trim() : ("Jugador #" + Math.max(1, idConexion));
        nodoRaiz.setCullHint(Spatial.CullHint.Inherit);
        refrescarVista();
        listener.alActualizarListaSalas();
    }

    public void ocultar() {
        this.visible = false;
        nodoRaiz.setCullHint(Spatial.CullHint.Always);
    }

    public boolean estaVisible() {
        return visible;
    }

    public void setIdConexion(int idConexion) {
        this.miIdConexion = idConexion;
        if (miNombre.startsWith("Jugador #") && idConexion > 0) {
            miNombre = "Jugador #" + idConexion;
        }
        refrescarVista();
    }

    public void setMensajeEstado(String msg, ColorRGBA color) {
        this.mensajeEstado = msg;
        txtMensajeEstado.setText(msg);
        txtMensajeEstado.setColor(color);
    }

    public void actualizarListaSalas(MsgListaSalas lista) {
        this.ultimaListaSalas = lista;
        if (!dentroDeSala) {
            refrescarVista();
        }
    }

    public void actualizarEstadoSala(MsgEstadoLobby estado) {
        if (estado.mensajeError != null && !estado.mensajeError.isEmpty()) {
            setMensajeEstado(estado.mensajeError, ColorRGBA.Red);
            return;
        }
        this.dentroDeSala = true;
        this.idSalaActual = estado.idSala;
        this.nombreSalaActual = estado.nombreSala;
        this.idHostActual = estado.idHost;
        this.mapaSeleccionado = estado.idMapa;
        this.modoSeleccionado = estado.modoJuego;
        this.maxJugadoresSala = estado.maxJugadores;
        this.idsJugadores = (estado.idsJugadores != null) ? estado.idsJugadores : new int[0];
        this.nombresJugadores = (estado.nombresJugadores != null) ? estado.nombresJugadores : new String[0];
        this.equiposJugadores = (estado.equiposJugadores != null) ? estado.equiposJugadores : new int[0];

        for (int i = 0; i < OPCIONES_BOTS.length; i++) {
            if (OPCIONES_BOTS[i] == estado.cantidadBots) {
                this.indiceBots = i;
                break;
            }
        }
        refrescarVista();
    }

    public int obtenerMiEquipoEnLobby() {
        for (int i = 0; i < idsJugadores.length; i++) {
            if (idsJugadores[i] == miIdConexion) {
                return equiposJugadores[i];
            }
        }
        return ConstantesJuego.EQUIPO_TERRORISTA;
    }

    private void refrescarVista() {
        actualizarTextoBoton(btnMapa, "Mapa: " + NOMBRES_MAPAS[mapaSeleccionado % NOMBRES_MAPAS.length]);
        String nombreModo = ConfiguracionPartida.NOMBRES_MODOS[modoSeleccionado % ConfiguracionPartida.NOMBRES_MODOS.length];
        actualizarTextoBoton(btnModo, "Modo: " + nombreModo);
        int bots = OPCIONES_BOTS[indiceBots];
        actualizarTextoBoton(btnBots, bots == 0 ? "Bots Relleno: 0 (Solo PvP)" : ("Bots Relleno: " + bots + " Bots"));

        for (BitmapText linea : lineasContenido) {
            linea.setText("");
        }
        for (BotonUI b : botonesUnirseSala) {
            setBotonVisible(b, false);
        }

        if (!dentroDeSala) {
            txtSubtitulo.setText("Crea una lobby o unete a la sala de tus companeros de clase");
            txtCabeceraPanel.setText("SALAS DISPONIBLES EN EL SERVIDOR");
            actualizarTextoBoton(btnVolver, "< VOLVER AL MENU");

            setBotonVisible(btnCrearSala, true);
            setBotonVisible(btnRefrescar, true);
            setBotonVisible(btnCambiarEquipo, false);
            setBotonVisible(btnIniciarPartida, false);

            if (ultimaListaSalas == null || ultimaListaSalas.idsSalas == null || ultimaListaSalas.idsSalas.length == 0) {
                lineasContenido.get(0).setText("No hay salas activas ahora mismo.");
                lineasContenido.get(0).setColor(ColorRGBA.LightGray);
                lineasContenido.get(1).setText("Pulsa '+ CREAR NUEVA LOBBY' a la izquierda para abrir una sala.");
                lineasContenido.get(1).setColor(ColorRGBA.Cyan);
            } else {
                int total = Math.min(ultimaListaSalas.idsSalas.length, botonesUnirseSala.size());
                for (int i = 0; i < total; i++) {
                    String mapaTxt = NOMBRES_MAPAS[ultimaListaSalas.mapasSalas[i] % NOMBRES_MAPAS.length];
                    String info = String.format("#%d  %s  |  %s  |  (%d/%d jug.)",
                            ultimaListaSalas.idsSalas[i],
                            ultimaListaSalas.nombresSalas[i],
                            mapaTxt,
                            ultimaListaSalas.jugadoresActuales[i],
                            ultimaListaSalas.jugadoresMaximos[i]);
                    lineasContenido.get(i).setText(info);
                    lineasContenido.get(i).setColor(ColorRGBA.White);
                    setBotonVisible(botonesUnirseSala.get(i), true);
                }
            }
        } else {
            boolean soyHost = (miIdConexion == idHostActual);
            txtSubtitulo.setText("Sala #" + idSalaActual + ": " + nombreSalaActual + (soyHost ? "  [ERES EL CREADOR]" : "  [INVITADO]"));
            txtCabeceraPanel.setText("JUGADORES EN LA LOBBY (" + idsJugadores.length + " / " + maxJugadoresSala + ")");
            actualizarTextoBoton(btnVolver, "< SALIR DE LA SALA");

            setBotonVisible(btnCrearSala, false);
            setBotonVisible(btnRefrescar, false);
            setBotonVisible(btnCambiarEquipo, true);
            setBotonVisible(btnIniciarPartida, soyHost);

            if (soyHost) {
                setMensajeEstado("Lobby lista. Cuando esten tus companeros, pulsa 'INICIAR PARTIDA'.", ColorRGBA.Green);
            } else {
                setMensajeEstado("Esperando a que el creador de la lobby pulse 'INICIAR PARTIDA'...", ColorRGBA.Cyan);
            }

            int total = Math.min(idsJugadores.length, lineasContenido.size());
            for (int i = 0; i < total; i++) {
                boolean esCreador = (idsJugadores[i] == idHostActual);
                boolean soyYo = (idsJugadores[i] == miIdConexion);
                String bando = (equiposJugadores[i] == ConstantesJuego.EQUIPO_TERRORISTA) ? "[TERRORISTA]" : "[ANTITERRORISTA]";
                String etiquetas = (esCreador ? " [ANFITRION]" : "") + (soyYo ? " (Tu)" : "");

                BitmapText linea = lineasContenido.get(i);
                linea.setText((i + 1) + ".  " + nombresJugadores[i] + "   " + bando + etiquetas);
                linea.setColor(equiposJugadores[i] == ConstantesJuego.EQUIPO_TERRORISTA ? ColorRGBA.Orange : ColorRGBA.Cyan);
            }
        }
    }

    public void actualizarHover(Vector2f cursor) {
        if (!visible) return;
        for (BotonUI b : botones) {
            if (!b.visible) continue;
            boolean hover = b.contiene(cursor.x, cursor.y);
            b.fondo.getMaterial().setColor("Color", hover ? b.colorHover : b.colorNormal);
        }
    }

    public void procesarClic(Vector2f cursor) {
        if (!visible) return;
        for (BotonUI b : botones) {
            if (!b.contiene(cursor.x, cursor.y)) continue;

            if ("MAPA".equals(b.id)) {
                if (!dentroDeSala || miIdConexion == idHostActual) {
                    mapaSeleccionado = (mapaSeleccionado + 1) % NOMBRES_MAPAS.length;
                    refrescarVista();
                    if (dentroDeSala) {
                        listener.alActualizarConfigSala(mapaSeleccionado, modoSeleccionado, OPCIONES_BOTS[indiceBots]);
                    }
                }
            } else if ("MODO".equals(b.id)) {
                if (!dentroDeSala || miIdConexion == idHostActual) {
                    modoSeleccionado = (modoSeleccionado + 1) % ConfiguracionPartida.NOMBRES_MODOS.length;
                    refrescarVista();
                    if (dentroDeSala) {
                        listener.alActualizarConfigSala(mapaSeleccionado, modoSeleccionado, OPCIONES_BOTS[indiceBots]);
                    }
                }
            } else if ("BOTS".equals(b.id)) {
                if (!dentroDeSala || miIdConexion == idHostActual) {
                    indiceBots = (indiceBots + 1) % OPCIONES_BOTS.length;
                    refrescarVista();
                    if (dentroDeSala) {
                        listener.alActualizarConfigSala(mapaSeleccionado, modoSeleccionado, OPCIONES_BOTS[indiceBots]);
                    }
                }
            } else if ("CREAR".equals(b.id)) {
                listener.alCrearSalaLobby("Sala de " + miNombre, miNombre, mapaSeleccionado, modoSeleccionado, OPCIONES_BOTS[indiceBots]);
            } else if ("REFRESCAR".equals(b.id)) {
                listener.alActualizarListaSalas();
            } else if ("EQUIPO".equals(b.id)) {
                listener.alCambiarEquipoLobby();
            } else if ("INICIAR".equals(b.id)) {
                if (dentroDeSala && miIdConexion == idHostActual) {
                    listener.alPulsarIniciarPartidaLobby();
                }
            } else if ("VOLVER".equals(b.id)) {
                if (dentroDeSala) {
                    dentroDeSala = false;
                    listener.alAbandonarSalaLobby();
                    refrescarVista();
                } else {
                    listener.alCerrarPantallaLobby();
                }
            } else if (b.id.startsWith("UNIRSE_") && ultimaListaSalas != null && ultimaListaSalas.idsSalas != null) {
                int idx = Integer.parseInt(b.id.substring("UNIRSE_".length()));
                if (idx >= 0 && idx < ultimaListaSalas.idsSalas.length) {
                    listener.alUnirseSalaLobby(ultimaListaSalas.idsSalas[idx], miNombre);
                }
            }
            return;
        }
    }
}
