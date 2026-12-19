package com.mijuego;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.system.AppSettings;

public class RadarYKillfeedHUD {

    public static class EntradaKillfeed {
        public final String atacante;
        public final String victima;
        public final String arma;
        public final boolean headshot;
        public final boolean atacanteEsCT;
        public float tiempoRestante;

        public EntradaKillfeed(String atacante, String victima, String arma, boolean headshot, boolean atacanteEsCT, float duracion) {
            this.atacante = atacante != null ? atacante : "Jugador";
            this.victima = victima != null ? victima : "Objetivo";
            this.arma = arma != null ? arma : "Arma";
            this.headshot = headshot;
            this.atacanteEsCT = atacanteEsCT;
            this.tiempoRestante = Math.max(1.0f, duracion);
        }
    }

    public static class HumoRadar {
        public final Vector3f posicion;
        public final float radio;
        public float tiempoRestante;

        public HumoRadar(Vector3f posicion, float radio, float tiempoRestante) {
            this.posicion = posicion != null ? posicion.clone() : new Vector3f();
            this.radio = Math.max(1f, radio);
            this.tiempoRestante = Math.max(0.1f, tiempoRestante);
        }
    }

    private final AssetManager assetManager;
    private final BitmapFont guiFont;
    private final Node guiNode;
    private final AppSettings settings;

    private final Node nodoRaiz;
    private final Node nodoMarcadoresRadar;
    private final Node nodoKillfeed;
    private final BitmapText txtRumbo;

    private final Vector3f sitioA = new Vector3f(-18f, 0f, -16f);
    private final Vector3f sitioB = new Vector3f(18f, 0f, 16f);
    private final List<HumoRadar> humosActivos = new ArrayList<HumoRadar>();
    private final List<EntradaKillfeed> killfeedEntradas = new ArrayList<EntradaKillfeed>();

    private static final float RADAR_X = 18f;
    private static final float RADAR_TAM = 176f;
    private static final float ESCALA_MUNDO_RADAR = 1.60f;
    private static final int MAX_KILLFEED = 5;

    public RadarYKillfeedHUD(AssetManager assetManager, BitmapFont guiFont, Node guiNode, AppSettings settings) {
        this.assetManager = assetManager;
        this.guiFont = guiFont;
        this.guiNode = guiNode;
        this.settings = settings;

        this.nodoRaiz = new Node("RadarYKillfeedHUD");
        this.nodoMarcadoresRadar = new Node("MarcadoresRadarTactico");
        this.nodoKillfeed = new Node("KillfeedTactico");

        float h = settings != null ? settings.getHeight() : 720f;
        float radarY = Math.max(18f, h - 18f - RADAR_TAM);

        this.nodoMarcadoresRadar.setLocalTranslation(RADAR_X + RADAR_TAM * 0.5f, radarY + RADAR_TAM * 0.5f, 3.2f);
        this.nodoRaiz.attachChild(nodoMarcadoresRadar);

        this.txtRumbo = new BitmapText(guiFont);
        this.txtRumbo.setSize(guiFont.getCharSet().getRenderedSize() * 0.72f);
        this.txtRumbo.setColor(new ColorRGBA(0.85f, 0.92f, 1.0f, 0.85f));
        this.txtRumbo.setLocalTranslation(RADAR_X + RADAR_TAM - 42f, radarY + RADAR_TAM + 16f, 3.4f);
        this.nodoRaiz.attachChild(txtRumbo);

        this.nodoKillfeed.setLocalTranslation(0f, 0f, 4.0f);
        this.nodoRaiz.attachChild(nodoKillfeed);

        guiNode.attachChild(nodoRaiz);
    }

    public void setVisible(boolean visible) {
        nodoRaiz.setCullHint(visible ? Spatial.CullHint.Inherit : Spatial.CullHint.Always);
    }

    public void configurarSitiosBomba(Vector3f a, Vector3f b) {
        if (a != null) {
            this.sitioA.set(a);
        }
        if (b != null) {
            this.sitioB.set(b);
        }
    }

    public void agregarHumoRadar(Vector3f pos, float radio, float duracion) {
        humosActivos.add(new HumoRadar(pos, radio, duracion));
    }

    public void agregarKillfeed(String atacante, String victima, String arma, boolean headshot, boolean atacanteEsCT) {
        killfeedEntradas.add(0, new EntradaKillfeed(atacante, victima, arma, headshot, atacanteEsCT, 5.5f));
        while (killfeedEntradas.size() > MAX_KILLFEED) {
            killfeedEntradas.remove(killfeedEntradas.size() - 1);
        }
        reconstruirKillfeedUI();
    }

    public void limpiar() {
        humosActivos.clear();
        killfeedEntradas.clear();
        nodoMarcadoresRadar.detachAllChildren();
        nodoKillfeed.detachAllChildren();
    }

    public void actualizar(float tpf, Vector3f posJugador, float yawRad) {
        float dt = Math.max(0f, tpf);

        Iterator<HumoRadar> itHumo = humosActivos.iterator();
        while (itHumo.hasNext()) {
            HumoRadar h = itHumo.next();
            h.tiempoRestante -= dt;
            if (h.tiempoRestante <= 0f) {
                itHumo.remove();
            }
        }

        boolean cambioKill = false;
        Iterator<EntradaKillfeed> itKill = killfeedEntradas.iterator();
        while (itKill.hasNext()) {
            EntradaKillfeed ek = itKill.next();
            ek.tiempoRestante -= dt;
            if (ek.tiempoRestante <= 0f) {
                itKill.remove();
                cambioKill = true;
            }
        }
        if (cambioKill) {
            reconstruirKillfeedUI();
        }

        if (txtRumbo != null) {
            int grados = ((Math.round((float) Math.toDegrees(-yawRad))) % 360 + 360) % 360;
            txtRumbo.setText(grados + "°");
        }

        actualizarMarcadoresRadar(posJugador, yawRad);
    }

    private void actualizarMarcadoresRadar(Vector3f posJugador, float yawRad) {
        nodoMarcadoresRadar.detachAllChildren();
        if (posJugador == null) {
            return;
        }

        float cosY = FastMath.cos(yawRad);
        float sinY = FastMath.sin(yawRad);
        float maxRadio = RADAR_TAM * 0.5f - 10f;

        for (int i = 0; i < humosActivos.size(); i++) {
            HumoRadar humo = humosActivos.get(i);
            float dx = humo.posicion.x - posJugador.x;
            float dz = humo.posicion.z - posJugador.z;
            float rx = (dx * cosY - dz * sinY) * ESCALA_MUNDO_RADAR;
            float ry = -(dx * sinY + dz * cosY) * ESCALA_MUNDO_RADAR;

            float tam = Math.max(10f, Math.min(34f, humo.radio * ESCALA_MUNDO_RADAR * 2f));
            if (Math.abs(rx) <= maxRadio + tam * 0.5f && Math.abs(ry) <= maxRadio + tam * 0.5f) {
                float alfa = Math.min(0.45f, humo.tiempoRestante * 0.08f);
                Geometry gHumo = DibujosTacticosUI.crearRect(
                        assetManager, "HumoR_" + i,
                        rx - tam * 0.5f, ry - tam * 0.5f, tam, tam,
                        0f, new ColorRGBA(0.75f, 0.78f, 0.84f, alfa));
                nodoMarcadoresRadar.attachChild(gHumo);
            }
        }

        dibujarSitioBomba("A", sitioA, posJugador, cosY, sinY, maxRadio, new ColorRGBA(1.0f, 0.82f, 0.20f, 0.95f));
        dibujarSitioBomba("B", sitioB, posJugador, cosY, sinY, maxRadio, new ColorRGBA(0.25f, 0.88f, 1.0f, 0.95f));
    }

    private void dibujarSitioBomba(String letra, Vector3f sitio, Vector3f posJugador,
                                  float cosY, float sinY, float maxRadio, ColorRGBA color) {
        float dx = sitio.x - posJugador.x;
        float dz = sitio.z - posJugador.z;
        float rx = (dx * cosY - dz * sinY) * ESCALA_MUNDO_RADAR;
        float ry = -(dx * sinY + dz * cosY) * ESCALA_MUNDO_RADAR;

        float dist = FastMath.sqrt(rx * rx + ry * ry);
        if (dist > maxRadio && dist > 0.001f) {
            rx = rx / dist * maxRadio;
            ry = ry / dist * maxRadio;
        }

        BitmapText bt = new BitmapText(guiFont);
        bt.setSize(guiFont.getCharSet().getRenderedSize() * 0.78f);
        bt.setText(letra);
        bt.setColor(color);
        bt.setLocalTranslation(rx - bt.getLineWidth() * 0.5f, ry + bt.getLineHeight() * 0.45f, 0.5f);
        nodoMarcadoresRadar.attachChild(bt);
    }

    private void reconstruirKillfeedUI() {
        nodoKillfeed.detachAllChildren();
        float w = settings != null ? settings.getWidth() : 1280f;
        float h = settings != null ? settings.getHeight() : 720f;
        float xDerecha = w - 24f;
        float yInicial = h - 34f;
        float saltoY = 26f;

        for (int i = 0; i < killfeedEntradas.size(); i++) {
            EntradaKillfeed ek = killfeedEntradas.get(i);
            String hsTag = ek.headshot ? " [HS]" : "";
            String texto = ek.atacante + " [" + ek.arma + "]" + hsTag + " -> " + ek.victima;

            BitmapText bt = new BitmapText(guiFont);
            bt.setSize(guiFont.getCharSet().getRenderedSize() * 0.82f);
            bt.setText(texto);
            bt.setColor(ek.atacanteEsCT ? new ColorRGBA(0.35f, 0.80f, 1.0f, 1f) : new ColorRGBA(1.0f, 0.62f, 0.22f, 1f));

            float boxW = bt.getLineWidth() + 18f;
            float boxH = 22f;
            float bx = xDerecha - boxW;
            float by = yInicial - i * saltoY - 14f;

            nodoKillfeed.attachChild(DibujosTacticosUI.crearRect(
                    assetManager, "KfBg_" + i, bx, by, boxW, boxH,
                    0f, new ColorRGBA(0.05f, 0.07f, 0.11f, 0.78f)));
            bt.setLocalTranslation(bx + 9f, by + boxH - 4f, 0.4f);
            nodoKillfeed.attachChild(bt);
        }
    }
}