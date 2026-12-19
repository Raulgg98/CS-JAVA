package com.mijuego;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.system.AppSettings;

public class InterfazHUD {

    private static class EntradaKillfeed {
        final String texto;
        final ColorRGBA color;
        float tiempoRestante;

        EntradaKillfeed(String texto, ColorRGBA color, float tiempo) {
            this.texto = texto;
            this.color = color;
            this.tiempoRestante = tiempo;
        }
    }

    private static final float ANCHO_BARRA_BLINDAJE = 171f;
    private static final float ANCHO_BARRA_BOMBA = 308f;

    private final AssetManager assetManager;
    private final BitmapFont guiFont;
    private final Node guiNode;
    private final AppSettings settings;

    private final Node nodoRaizHUD;
    private final Node nodoMira;
    private final Geometry miraArriba, miraAbajo, miraIzquierda, miraDerecha, miraCentro;
    private final Node nodoMiraHolo;
    private final Geometry holoPunto;
    private final Geometry hitmarker1, hitmarker2;

    // Overlays de estado (Flash, Daño, Indicador direccional)
    private final Geometry overlayFlash;
    private final Geometry overlayDano;
    private final Node nodoIndicadorDano;
    private final Geometry flechaDanoIzq;
    private final Geometry flechaDanoDer;

    // Marcador Superior Táctico
    private final BitmapText txtMarcadorRonda;
    private final BitmapText txtTiempoRonda;
    private final BitmapText txtVivosT;
    private final BitmapText txtVivosCT;
    private final BitmapText txtDinero;
    private final BitmapText txtBajas;
    private final BitmapText txtEstadoBomba;
    private final BitmapText txtZonaMapa;

    // Módulo Inferior Izquierdo Compacto: Vida + Blindaje
    private final BitmapText txtVidaValor;
    private final BitmapText txtBlindajeValor;
    private final List<Geometry> segmentosVida = new ArrayList<Geometry>();
    private final Geometry barraBlindajeCompacta;
    private final Geometry barraSprintCompacta;
    private final BitmapText txtPostura;
    private final float hpPanelW;

    // Módulo Inferior Derecho: Arma + Silueta + Cargador Visual + Slots
    private final Node nodoIconoArmaActual;
    private int ultimoArmaIconoHUD = -99;
    private int ultimaGranadaIconoHUD = -99;
    private final BitmapText txtNombreArma;
    private final BitmapText txtMunicion;
    private final List<Geometry> balasVisuales = new ArrayList<Geometry>();
    private final Geometry[] fondosSlots = new Geometry[4];
    private final BitmapText[] textosSlots = new BitmapText[4];

    // Avisos, Banners y Progreso C4
    private final BitmapText txtAviso;
    private final BitmapText txtHintTienda;
    private final Node nodoBannerRonda;
    private final BitmapText txtBannerRonda;
    private final Node nodoBannerRacha;
    private final BitmapText txtRachaTitulo;
    private final BitmapText txtRachaSub;
    private final Node nodoProgresoBomba;
    private final Geometry barraProgresoBomba;
    private final BitmapText txtProgresoBomba;

    // Killfeed y Tabla de Puntuación
    private final List<EntradaKillfeed> listaKillfeed = new ArrayList<EntradaKillfeed>();
    private final BitmapText[] textosKillfeed = new BitmapText[5];
    private final Node nodoTablaPuntuacion;
    private final Node nodoContenidoTabla;

    // Animación de Victoria / Fin de Partida
    private final Node nodoVictoria;
    private final BitmapText txtVictoriaTitulo;
    private final BitmapText txtVictoriaSub;

    private float tiempoHitmarker = 0f;
    private float tiempoAviso = 0f;
    private float tiempoBannerRonda = 0f;
    private float tiempoBannerRacha = 0f;
    private float alphaFlash = 0f;
    private float alphaDano = 0f;
    private float alphaIndicadorDir = 0f;

    private static final ColorRGBA COL_PANEL = new ColorRGBA(0.025f, 0.040f, 0.068f, 0.92f);
    private static final ColorRGBA COL_BORDE = new ColorRGBA(0.18f, 0.34f, 0.48f, 0.96f);
    private static final ColorRGBA COL_CIAN = new ColorRGBA(0.18f, 0.82f, 1.00f, 1f);
    private static final ColorRGBA COL_NARANJA = new ColorRGBA(1.00f, 0.56f, 0.14f, 1f);
    private static final ColorRGBA COL_VERDE = new ColorRGBA(0.20f, 0.92f, 0.54f, 1f);
    private static final ColorRGBA COL_DORADO = new ColorRGBA(1.00f, 0.80f, 0.22f, 1f);
    private static final ColorRGBA COL_ROJO = new ColorRGBA(0.96f, 0.24f, 0.24f, 1f);

    public InterfazHUD(AssetManager assetManager, BitmapFont guiFont, Node guiNode, AppSettings settings) {
        this.assetManager = assetManager;
        this.guiFont = guiFont;
        this.guiNode = guiNode;
        this.settings = settings;

        float w = settings != null ? settings.getWidth() : 1280f;
        float h = settings != null ? settings.getHeight() : 720f;
        float cx = w * 0.5f;
        float cy = h * 0.5f;

        nodoRaizHUD = new Node("RaizHUDTactico");
        guiNode.attachChild(nodoRaizHUD);

        // Overlays de pantalla completa (Flash y Daño)
        overlayFlash = DibujosTacticosUI.crearRect(assetManager, "OverlayFlash", 0f, 0f, w, h, 18f, new ColorRGBA(1f, 1f, 1f, 0f));
        overlayDano = DibujosTacticosUI.crearRect(assetManager, "OverlayDano", 0f, 0f, w, h, 17f, new ColorRGBA(0.85f, 0.08f, 0.08f, 0f));
        nodoRaizHUD.attachChild(overlayFlash);
        nodoRaizHUD.attachChild(overlayDano);

        // Indicador direccional de impacto alrededor de la mira
        nodoIndicadorDano = new Node("IndicadorDanoDir");
        nodoIndicadorDano.setLocalTranslation(cx, cy, 14f);
        flechaDanoIzq = DibujosTacticosUI.crearPoligono(assetManager, "ArcoDanoIzq", new float[]{
            -26f, 70f,
            0f, 94f,
            0f, 80f
        }, 0f, new ColorRGBA(0.95f, 0.16f, 0.16f, 0f));
        flechaDanoDer = DibujosTacticosUI.crearPoligono(assetManager, "ArcoDanoDer", new float[]{
            0f, 94f,
            26f, 70f,
            0f, 80f
        }, 0f, new ColorRGBA(0.95f, 0.16f, 0.16f, 0f));
        nodoIndicadorDano.attachChild(flechaDanoIzq);
        nodoIndicadorDano.attachChild(flechaDanoDer);
        nodoRaizHUD.attachChild(nodoIndicadorDano);

        // Mira dinámica central
        nodoMira = new Node("MiraDinamica");
        ColorRGBA colMira = new ColorRGBA(0.20f, 1.0f, 0.45f, 0.95f);
        // IMPORTANTE: las piezas se construyen en coordenadas LOCALES respecto al
        // centro. Antes se creaban con coordenadas de pantalla y luego se volvian
        // a trasladar al centro en actualizarMiraDinamica(), desplazandolas fuera
        // de la pantalla (centroX + centroX / centroY + centroY).
        // Z=30 mantiene la reticula por encima de los overlays del HUD.
        miraCentro = DibujosTacticosUI.crearRect(assetManager, "MiraC", -1.5f, -1.5f, 3f, 3f, 30f, colMira);
        miraArriba = DibujosTacticosUI.crearRect(assetManager, "MiraU", -1f, 6f, 2f, 9f, 30f, colMira);
        miraAbajo = DibujosTacticosUI.crearRect(assetManager, "MiraD", -1f, -15f, 2f, 9f, 30f, colMira);
        miraIzquierda = DibujosTacticosUI.crearRect(assetManager, "MiraL", -15f, -1f, 9f, 2f, 30f, colMira);
        miraDerecha = DibujosTacticosUI.crearRect(assetManager, "MiraR", 6f, -1f, 9f, 2f, 30f, colMira);
        nodoMira.setLocalTranslation(cx, cy, 0f);
        nodoMira.attachChild(miraCentro);
        nodoMira.attachChild(miraArriba);
        nodoMira.attachChild(miraAbajo);
        nodoMira.attachChild(miraIzquierda);
        nodoMira.attachChild(miraDerecha);
        nodoRaizHUD.attachChild(nodoMira);

        // Reticula holografica CS2 para rifles con mira (AUG / SG 553)
        nodoMiraHolo = new Node("MiraHolografica");
        ColorRGBA colHolo = new ColorRGBA(0.25f, 1.0f, 0.55f, 0.96f);
        holoPunto = DibujosTacticosUI.crearRect(assetManager, "HoloDot", cx - 2f, cy - 2f, 4f, 4f, 11f, colHolo);
        nodoMiraHolo.attachChild(holoPunto);
        nodoMiraHolo.attachChild(DibujosTacticosUI.crearRect(assetManager, "HoloTickU", cx - 0.8f, cy + 7f, 1.6f, 6f, 11f, new ColorRGBA(0.85f, 0.96f, 1.0f, 0.75f)));
        nodoMiraHolo.attachChild(DibujosTacticosUI.crearRect(assetManager, "HoloTickD", cx - 0.8f, cy - 13f, 1.6f, 6f, 11f, new ColorRGBA(0.85f, 0.96f, 1.0f, 0.75f)));
        nodoMiraHolo.attachChild(DibujosTacticosUI.crearRect(assetManager, "HoloTickL", cx - 13f, cy - 0.8f, 6f, 1.6f, 11f, new ColorRGBA(0.85f, 0.96f, 1.0f, 0.75f)));
        nodoMiraHolo.attachChild(DibujosTacticosUI.crearRect(assetManager, "HoloTickR", cx + 7f, cy - 0.8f, 6f, 1.6f, 11f, new ColorRGBA(0.85f, 0.96f, 1.0f, 0.75f)));
        nodoMiraHolo.setCullHint(Spatial.CullHint.Always);
        nodoRaizHUD.attachChild(nodoMiraHolo);

        // Hitmarker en X
        hitmarker1 = DibujosTacticosUI.crearRect(assetManager, "HM1", -11f, -1f, 22f, 2f, 0f, ColorRGBA.White);
        hitmarker1.setLocalTranslation(cx, cy, 11f);
        hitmarker1.rotate(0f, 0f, FastMath.QUARTER_PI);
        hitmarker1.setCullHint(Spatial.CullHint.Always);

        hitmarker2 = DibujosTacticosUI.crearRect(assetManager, "HM2", -11f, -1f, 22f, 2f, 0f, ColorRGBA.White);
        hitmarker2.setLocalTranslation(cx, cy, 11f);
        hitmarker2.rotate(0f, 0f, -FastMath.QUARTER_PI);
        hitmarker2.setCullHint(Spatial.CullHint.Always);
        nodoRaizHUD.attachChild(hitmarker1);
        nodoRaizHUD.attachChild(hitmarker2);

        // =========================================================================
        // 1. MARCADOR SUPERIOR TÁCTICO (Ronda, Tiempo, Facciones, Dinero, Bajas)
        // =========================================================================
        float topW = 470f;
        float topH = 56f;
        float topX = cx - topW * 0.5f;
        float topY = h - topH - 12f;

        nodoRaizHUD.attachChild(DibujosTacticosUI.crearRect(assetManager, "TopBg", topX, topY, topW, topH, 1f, COL_PANEL.clone()));
        DibujosTacticosUI.dibujarMarcoEsquinas(nodoRaizHUD, assetManager, topX, topY, topW, topH, 2f, 12f, 2f, COL_BORDE.clone());

        nodoRaizHUD.attachChild(DibujosTacticosUI.dibujarEmblemaFaccion(assetManager, ConstantesJuego.EQUIPO_TERRORISTA, topX + 32f, topY + 28f, 34f, 2.5f));
        nodoRaizHUD.attachChild(DibujosTacticosUI.dibujarEmblemaFaccion(assetManager, ConstantesJuego.EQUIPO_ANTITERRORISTA, topX + topW - 32f, topY + 28f, 34f, 2.5f));

        txtVivosT = crearTexto("T: 5", topX + 58f, topY + 38f, 0.95f, COL_NARANJA.clone());
        txtVivosCT = crearTexto("CT: 5", topX + topW - 108f, topY + 38f, 0.95f, COL_CIAN.clone());

        txtTiempoRonda = crearTexto("01:45", cx, topY + 48f, 1.18f, ColorRGBA.White);
        centrarTextoHorizontal(txtTiempoRonda, cx);

        txtMarcadorRonda = crearTexto("RONDA 1  |  T 0 - 0 CT", cx, topY + 22f, 0.78f, COL_DORADO.clone());
        centrarTextoHorizontal(txtMarcadorRonda, cx);

        txtEstadoBomba = crearTexto("", cx, topY - 10f, 0.84f, COL_DORADO.clone());

        // Etiqueta tactica de Callout bajo el minimapa superior izquierdo
        txtZonaMapa = crearTexto("ZONA: DESCONOCIDA", 18f, h - 202f, 0.78f, COL_CIAN.clone());

        // Insignia de Dinero y Bajas arriba a la derecha
        float ecoW = 210f;
        float ecoH = 54f;
        float ecoX = w - ecoW - 18f;
        float ecoY = h - ecoH - 12f;
        nodoRaizHUD.attachChild(DibujosTacticosUI.crearRect(assetManager, "EcoBg", ecoX, ecoY, ecoW, ecoH, 1f, COL_PANEL.clone()));
        nodoRaizHUD.attachChild(DibujosTacticosUI.crearRect(assetManager, "EcoBar", ecoX, ecoY, 4f, ecoH, 2f, COL_VERDE.clone()));
        txtDinero = crearTexto("$ 1800", ecoX + 14f, ecoY + 46f, 1.15f, COL_VERDE.clone());
        txtBajas = crearTexto("BAJAS: 0", ecoX + 14f, ecoY + 21f, 0.82f, ColorRGBA.LightGray);

        // =========================================================================
        // 2. MÓDULO INFERIOR IZQUIERDO: VIDA Y BLINDAJE COMPACTOS
        // =========================================================================
        this.hpPanelW = 292f;
        float hpPanelH = 84f;
        float hpX = 20f;
        float hpY = 20f;

        nodoRaizHUD.attachChild(DibujosTacticosUI.crearRect(assetManager, "HpPanelBg", hpX, hpY, hpPanelW, hpPanelH, 1f, COL_PANEL.clone()));
        DibujosTacticosUI.dibujarMarcoEsquinas(nodoRaizHUD, assetManager, hpX, hpY, hpPanelW, hpPanelH, 2f, 14f, 2f, COL_CIAN.clone());

        nodoRaizHUD.attachChild(DibujosTacticosUI.dibujarCruzMedica(assetManager, hpX + 24f, hpY + 56f, 22f, 2.5f, COL_VERDE.clone()));
        txtVidaValor = crearTexto("100", hpX + 42f, hpY + 69f, 1.38f, ColorRGBA.White);

        float segStartX = hpX + 102f;
        float segW = 14f;
        float segGap = 3.5f;
        for (int i = 0; i < 10; i++) {
            Geometry seg = DibujosTacticosUI.crearRect(assetManager, "SegVida_" + i, segStartX + i * (segW + segGap), hpY + 49f, segW, 13f, 2.5f, COL_VERDE.clone());
            segmentosVida.add(seg);
            nodoRaizHUD.attachChild(seg);
        }

        nodoRaizHUD.attachChild(DibujosTacticosUI.dibujarEscudoTactico(assetManager, hpX + 24f, hpY + 24f, 22f, 2.5f, COL_CIAN.clone(), new ColorRGBA(0.08f, 0.22f, 0.34f, 1f)));
        txtBlindajeValor = crearTexto("0", hpX + 42f, hpY + 34f, 0.98f, COL_CIAN.clone());

        nodoRaizHUD.attachChild(DibujosTacticosUI.crearRect(assetManager, "TrackBlindaje", segStartX, hpY + 20f, ANCHO_BARRA_BLINDAJE, 8f, 2f, new ColorRGBA(0.12f, 0.16f, 0.24f, 0.95f)));
        barraBlindajeCompacta = DibujosTacticosUI.crearRect(assetManager, "FillBlindaje", 0f, 0f, 1f, 8f, 2.5f, COL_CIAN.clone());
        barraBlindajeCompacta.setLocalTranslation(segStartX, hpY + 20f, 0f);
        barraBlindajeCompacta.setLocalScale(0f, 1f, 1f);
        nodoRaizHUD.attachChild(barraBlindajeCompacta);

        txtPostura = crearTexto("DE PIE", hpX + 6f, hpY + hpPanelH + 18f, 0.72f, ColorRGBA.LightGray);
        nodoRaizHUD.attachChild(DibujosTacticosUI.crearRect(assetManager, "TrackStaminaMini", hpX, hpY + hpPanelH + 2f, hpPanelW, 3f, 1.8f, new ColorRGBA(0.10f, 0.14f, 0.20f, 0.85f)));
        barraSprintCompacta = DibujosTacticosUI.crearRect(assetManager, "FillStaminaMini", 0f, 0f, 1f, 3f, 2.2f, COL_CIAN.clone());
        barraSprintCompacta.setLocalTranslation(hpX, hpY + hpPanelH + 2f, 0f);
        barraSprintCompacta.setLocalScale(hpPanelW, 1f, 1f);
        nodoRaizHUD.attachChild(barraSprintCompacta);

        // =========================================================================
        // 3. MÓDULO INFERIOR DERECHO: SILUETA DE ARMA + BALAS VISUALES + SLOTS
        // =========================================================================
        float wpnPanelW = 340f;
        float wpnPanelH = 84f;
        float wpnX = w - wpnPanelW - 20f;
        float wpnY = 20f;

        nodoRaizHUD.attachChild(DibujosTacticosUI.crearRect(assetManager, "WpnPanelBg", wpnX, wpnY, wpnPanelW, wpnPanelH, 1f, COL_PANEL.clone()));
        DibujosTacticosUI.dibujarMarcoEsquinas(nodoRaizHUD, assetManager, wpnX, wpnY, wpnPanelW, wpnPanelH, 2f, 14f, 2f, COL_DORADO.clone());

        nodoIconoArmaActual = new Node("IconoArmaActualHUD");
        nodoRaizHUD.attachChild(nodoIconoArmaActual);

        txtNombreArma = crearTexto("PISTOLA TACTICA", wpnX + 14f, wpnY + 74f, 0.86f, COL_DORADO.clone());
        txtMunicion = crearTexto("15 / 45", wpnX + 14f, wpnY + 34f, 1.24f, ColorRGBA.White);

        for (int b = 0; b < 15; b++) {
            Geometry bala = DibujosTacticosUI.crearRect(assetManager, "BalaHud_" + b, wpnX + 14f + b * 8f, wpnY + 6f, 4.5f, 9f, 2.5f, COL_DORADO.clone());
            balasVisuales.add(bala);
            nodoRaizHUD.attachChild(bala);
        }

        float slotW = 81f;
        float slotH = 26f;
        float slotGap = 5f;
        float slotsStartX = wpnX;
        float slotsY = wpnY + wpnPanelH + 6f;

        String[] etiquetasDef = {"[1] PIST", "[2] PRIN", "[3] CUCH", "[4] GRAN"};
        for (int s = 0; s < 4; s++) {
            float sx = slotsStartX + s * (slotW + slotGap);
            Geometry bgS = DibujosTacticosUI.crearRect(assetManager, "SlotBg_" + s, sx, slotsY, slotW, slotH, 1.5f, COL_PANEL.clone());
            nodoRaizHUD.attachChild(bgS);
            fondosSlots[s] = bgS;

            BitmapText btS = crearTexto(etiquetasDef[s], sx + 6f, slotsY + 19f, 0.68f, ColorRGBA.LightGray);
            textosSlots[s] = btS;
        }

        // =========================================================================
        // 4. AVISOS, BANNERS, PROGRESO C4, KILLFEED Y TABLA DE PUNTUACIÓN
        // =========================================================================
        txtHintTienda = crearTexto("ZONA DE COMPRA: [B] ARMERIA  |  [F1] RECOMPRA  |  [F2] AUTO-COMPRA", cx, 152f, 0.78f, COL_VERDE.clone());
        centrarTextoHorizontal(txtHintTienda, cx);

        txtAviso = crearTexto("", cx, cy - 110f, 0.92f, ColorRGBA.White);

        nodoBannerRonda = new Node("BannerRonda");
        nodoBannerRonda.attachChild(DibujosTacticosUI.crearRect(assetManager, "BgBannerRonda", cx - 280f, h - 126f, 560f, 34f, 4f, new ColorRGBA(0.05f, 0.08f, 0.14f, 0.88f)));
        txtBannerRonda = crearTexto("", cx, h - 102f, 0.90f, COL_CIAN.clone());
        nodoBannerRonda.setCullHint(Spatial.CullHint.Always);
        nodoRaizHUD.attachChild(nodoBannerRonda);

        nodoBannerRacha = new Node("BannerRacha");
        nodoBannerRacha.attachChild(DibujosTacticosUI.crearRect(assetManager, "BgBannerRacha", cx - 180f, h - 185f, 360f, 48f, 5f, new ColorRGBA(0.07f, 0.09f, 0.15f, 0.90f)));
        txtRachaTitulo = crearTexto("", cx, h - 146f, 1.05f, COL_DORADO.clone());
        txtRachaSub = crearTexto("", cx, h - 168f, 0.78f, ColorRGBA.LightGray);
        nodoBannerRacha.setCullHint(Spatial.CullHint.Always);
        nodoRaizHUD.attachChild(nodoBannerRacha);

        nodoProgresoBomba = new Node("ProgresoBomba");
        nodoProgresoBomba.attachChild(DibujosTacticosUI.crearRect(assetManager, "BgProgC4", cx - 160f, cy - 72f, 320f, 34f, 6f, new ColorRGBA(0.06f, 0.08f, 0.12f, 0.92f)));
        barraProgresoBomba = DibujosTacticosUI.crearRect(assetManager, "FillProgC4", 0f, 0f, 1f, 10f, 6.5f, COL_NARANJA.clone());
        barraProgresoBomba.setLocalTranslation(cx - 154f, cy - 66f, 0f);
        barraProgresoBomba.setLocalScale(0f, 1f, 1f);
        txtProgresoBomba = crearTexto("PLANTANDO C4...", cx, cy - 42f, 0.80f, ColorRGBA.White);
        centrarTextoHorizontal(txtProgresoBomba, cx);
        nodoProgresoBomba.setCullHint(Spatial.CullHint.Always);
        nodoRaizHUD.attachChild(nodoProgresoBomba);

        for (int k = 0; k < textosKillfeed.length; k++) {
            textosKillfeed[k] = crearTexto("", w - 20f, ecoY - 14f - k * 20f, 0.76f, ColorRGBA.White);
        }

        nodoTablaPuntuacion = new Node("TablaPuntuacion");
        nodoContenidoTabla = new Node("ContenidoTabla");
        nodoTablaPuntuacion.attachChild(nodoContenidoTabla);
        nodoTablaPuntuacion.setCullHint(Spatial.CullHint.Always);
        nodoRaizHUD.attachChild(nodoTablaPuntuacion);

        nodoVictoria = new Node("AnimacionVictoria");
        nodoVictoria.attachChild(DibujosTacticosUI.crearRect(assetManager, "BgVic", 0f, cy - 85f, w, 170f, 20f, new ColorRGBA(0.04f, 0.06f, 0.11f, 0.92f)));
        nodoVictoria.attachChild(DibujosTacticosUI.crearRect(assetManager, "LineVicTop", 0f, cy + 83f, w, 3f, 21f, COL_DORADO.clone()));
        nodoVictoria.attachChild(DibujosTacticosUI.crearRect(assetManager, "LineVicBot", 0f, cy - 85f, w, 3f, 21f, COL_DORADO.clone()));
        nodoVictoria.attachChild(DibujosTacticosUI.crearRect(assetManager, "VicSideLeft", 0f, cy - 85f, 5f, 170f, 21.2f, COL_CIAN.clone()));
        nodoVictoria.attachChild(DibujosTacticosUI.crearRect(assetManager, "VicSideRight", w - 5f, cy - 85f, 5f, 170f, 21.2f, COL_CIAN.clone()));
        nodoVictoria.attachChild(DibujosTacticosUI.crearRect(assetManager, "VicCenterRule", w * 0.32f, cy - 30f, w * 0.36f, 1.5f, 21.1f, new ColorRGBA(0.32f, 0.42f, 0.54f, 0.78f)));
        DibujosTacticosUI.dibujarMarcoEsquinas(nodoVictoria, assetManager, 0f, cy - 85f, w, 170f, 21.3f, 22f, 2f, COL_DORADO.clone());
        txtVictoriaTitulo = new BitmapText(guiFont);
        txtVictoriaTitulo.setSize(guiFont.getCharSet().getRenderedSize() * 2.1f);
        txtVictoriaTitulo.setLocalTranslation(cx, cy + 52f, 22f);
        nodoVictoria.attachChild(txtVictoriaTitulo);

        txtVictoriaSub = new BitmapText(guiFont);
        txtVictoriaSub.setSize(guiFont.getCharSet().getRenderedSize() * 1.0f);
        txtVictoriaSub.setLocalTranslation(cx, cy - 12f, 22f);
        nodoVictoria.attachChild(txtVictoriaSub);
        nodoVictoria.setCullHint(Spatial.CullHint.Always);
        nodoRaizHUD.attachChild(nodoVictoria);

        actualizarIconoArmaHUD(0, ConstantesJuego.GRANADA_FRAG);
    }

    private BitmapText crearTexto(String texto, float x, float y, float escala, ColorRGBA color) {
        BitmapText bt = new BitmapText(guiFont);
        bt.setSize(guiFont.getCharSet().getRenderedSize() * escala);
        bt.setText(texto);
        bt.setColor(color);
        bt.setLocalTranslation(x, y, 4f);
        nodoRaizHUD.attachChild(bt);
        return bt;
    }

    private void centrarTextoHorizontal(BitmapText bt, float centroX) {
        Vector3f pos = bt.getLocalTranslation();
        bt.setLocalTranslation(centroX - bt.getLineWidth() * 0.5f, pos.y, pos.z);
    }

    // Nivel y progreso ocultos en HUD: solo se muestran en MenuPrincipalUI
    public void actualizarProgresion(SistemaProgresion progresion) {
        // Intencionalmente vacío: el nivel del jugador solo se muestra en el menú principal.
    }

    public void setVisible(boolean visible) {
        nodoRaizHUD.setCullHint(visible ? Spatial.CullHint.Inherit : Spatial.CullHint.Always);
    }

    public void actualizarVida(int vidaTotal) {
        int vidaClamped = Math.max(0, vidaTotal);
        int saludBase = Math.min(100, vidaClamped);
        int blindaje = Math.max(0, vidaClamped - 100);

        txtVidaValor.setText(String.valueOf(saludBase));
        ColorRGBA colVida = (saludBase > 55) ? COL_VERDE.clone()
                : (saludBase > 25 ? COL_DORADO.clone() : COL_ROJO.clone());
        txtVidaValor.setColor(colVida);

        int activos = (int) Math.ceil(saludBase / 10.0);
        for (int i = 0; i < segmentosVida.size(); i++) {
            Geometry seg = segmentosVida.get(i);
            if (i < activos) {
                seg.getMaterial().setColor("Color", colVida.clone());
            } else {
                seg.getMaterial().setColor("Color", new ColorRGBA(0.14f, 0.18f, 0.25f, 0.85f));
            }
        }

        txtBlindajeValor.setText(String.valueOf(blindaje));
        float ratioBlindaje = Math.min(1f, blindaje / 50f);
        barraBlindajeCompacta.setLocalScale(Math.max(0.001f, ratioBlindaje * ANCHO_BARRA_BLINDAJE), 1f, 1f);
        barraBlindajeCompacta.setCullHint(ratioBlindaje > 0.001f ? Spatial.CullHint.Inherit : Spatial.CullHint.Always);
    }

    public void actualizarEnergiaSprint(float energia, boolean agotado, boolean corriendo, boolean agachado) {
        float ratio = Math.max(0f, Math.min(1f, energia / 100f));
        barraSprintCompacta.setLocalScale(Math.max(0.001f, ratio * hpPanelW), 1f, 1f);
        barraSprintCompacta.setCullHint(ratio > 0.001f ? Spatial.CullHint.Inherit : Spatial.CullHint.Always);
        barraSprintCompacta.getMaterial().setColor("Color", agotado ? COL_ROJO.clone() : COL_CIAN.clone());

        if (agachado) {
            txtPostura.setText("SIGILO (AGACHADO)");
            txtPostura.setColor(COL_CIAN.clone());
        } else if (corriendo) {
            txtPostura.setText("ESPRINTANDO");
            txtPostura.setColor(COL_DORADO.clone());
        } else {
            txtPostura.setText("DE PIE");
            txtPostura.setColor(ColorRGBA.LightGray);
        }
    }

    private void actualizarIconoArmaHUD(int armaActual, int granadaSel) {
        if (armaActual == ultimoArmaIconoHUD && granadaSel == ultimaGranadaIconoHUD) return;
        ultimoArmaIconoHUD = armaActual;
        ultimaGranadaIconoHUD = granadaSel;

        nodoIconoArmaActual.detachAllChildren();
        float w = settings != null ? settings.getWidth() : 1280f;
        float iconX = w - 82f;
        float iconY = 62f;

        Node dibujo;
        if (armaActual == ConstantesJuego.INDICE_GRANADA) {
            int gSafe = (granadaSel >= 0 && granadaSel < 4) ? granadaSel : ConstantesJuego.GRANADA_FRAG;
            dibujo = DibujosTacticosUI.dibujarGranada(assetManager, gSafe, iconX, iconY, 44f, 3f);
        } else if (armaActual == ConstantesJuego.INDICE_CUCHILLO) {
            dibujo = DibujosTacticosUI.dibujarCuchillo(assetManager, iconX, iconY, 84f, 3f, COL_CIAN.clone());
        } else {
            dibujo = DibujosTacticosUI.dibujarSiluetaArma(assetManager, armaActual, iconX, iconY, 108f, 3f, ColorRGBA.White, COL_DORADO.clone());
        }
        nodoIconoArmaActual.attachChild(dibujo);
    }

    public void actualizarTextoMunicion(int armaActual, int balas, int reserva, int granadaSeleccionada,
                                        int cantidadGranada, boolean recargando, String nombreCuchillo) {
        actualizarIconoArmaHUD(armaActual, granadaSeleccionada);

        if (armaActual == ConstantesJuego.INDICE_CUCHILLO) {
            String nomCuch = (nombreCuchillo != null) ? nombreCuchillo : "Cuchillo Tactico";
            txtNombreArma.setText(nomCuch.toUpperCase());
            txtMunicion.setText("CUERPO A CUERPO");
            txtMunicion.setColor(ColorRGBA.White);
            actualizarBalasVisuales(15, 15);
        } else if (armaActual == ConstantesJuego.INDICE_GRANADA) {
            int gIdx = (granadaSeleccionada >= 0 && granadaSeleccionada < ConstantesJuego.NOMBRES_GRANADAS.length)
                    ? granadaSeleccionada : 0;
            txtNombreArma.setText(ConstantesJuego.NOMBRES_GRANADAS[gIdx].toUpperCase());
            txtMunicion.setText("CANTIDAD: " + cantidadGranada);
            txtMunicion.setColor(ColorRGBA.White);
            actualizarBalasVisuales(cantidadGranada, 2);
        } else if (armaActual >= 0 && armaActual < Arsenal.ARSENAL.length) {
            Arsenal.Arma a = Arsenal.ARSENAL[armaActual];
            txtNombreArma.setText(a.nombre.toUpperCase());
            if (recargando) {
                txtMunicion.setText("RECARGANDO...");
                txtMunicion.setColor(COL_DORADO.clone());
            } else {
                txtMunicion.setText(balas + " / " + reserva);
                txtMunicion.setColor(balas <= Math.max(3, a.cargador / 5) ? COL_ROJO.clone() : ColorRGBA.White);
            }
            actualizarBalasVisuales(balas, a.cargador);
        }
    }

    private void actualizarBalasVisuales(int balas, int cargadorMax) {
        int visibles = (cargadorMax > 0) ? Math.round((balas / (float) cargadorMax) * 15f) : 0;
        visibles = Math.max(0, Math.min(15, visibles));
        for (int i = 0; i < balasVisuales.size(); i++) {
            Geometry g = balasVisuales.get(i);
            g.getMaterial().setColor("Color", i < visibles ? COL_DORADO.clone() : new ColorRGBA(0.16f, 0.20f, 0.28f, 0.75f));
        }
    }

    public void actualizarSlots(int armaActual, int slotPistola, int slotPrincipal,
                                int granadaSeleccionada, int totalGranadas, String nombreCuchillo) {
        String nomPist = (slotPistola >= 0 && slotPistola < Arsenal.ARSENAL.length) ? Arsenal.ARSENAL[slotPistola].nombre : "PIST";
        if (nomPist.length() > 7) nomPist = nomPist.substring(0, 7);

        String nomPrin = (slotPrincipal >= 0 && slotPrincipal < Arsenal.ARSENAL.length) ? Arsenal.ARSENAL[slotPrincipal].nombre : "VACIO";
        if (nomPrin.length() > 7) nomPrin = nomPrin.substring(0, 7);

        textosSlots[0].setText("[1] " + nomPist);
        textosSlots[1].setText("[2] " + nomPrin);
        textosSlots[2].setText("[3] CUCH");
        textosSlots[3].setText("[4] GR(" + totalGranadas + ")");

        int slotActivo = -1;
        if (armaActual == slotPistola) slotActivo = 0;
        else if (armaActual == slotPrincipal) slotActivo = 1;
        else if (armaActual == ConstantesJuego.INDICE_CUCHILLO) slotActivo = 2;
        else if (armaActual == ConstantesJuego.INDICE_GRANADA) slotActivo = 3;

        for (int s = 0; s < 4; s++) {
            boolean activo = (s == slotActivo);
            fondosSlots[s].getMaterial().setColor("Color", activo ? new ColorRGBA(0.16f, 0.36f, 0.52f, 0.94f) : COL_PANEL.clone());
            textosSlots[s].setColor(activo ? COL_DORADO.clone() : ColorRGBA.LightGray);
        }
    }

    public void actualizarMarcador(int equipoJugador, int bajas, int dinero, int vivosT, int vivosCT,
                                   GestorRondas gestorRondas, int nivelGunGame) {
        txtVivosT.setText("T: " + vivosT);
        txtVivosCT.setText("CT: " + vivosCT);
        txtDinero.setText("$ " + dinero);
        txtBajas.setText("BAJAS: " + bajas);

        float cx = (settings != null ? settings.getWidth() : 1280f) * 0.5f;
        float tiempoRestante = (gestorRondas != null)
                ? gestorRondas.getTiempoRestante()
                : leerFloatRonda(gestorRondas, new String[]{"getTiempoRestante", "getTiempo"}, 0f);
        int numRonda = (gestorRondas != null)
                ? gestorRondas.getRondaActual()
                : leerIntRonda(gestorRondas, new String[]{"getNumeroRonda", "getRondaActual", "getRonda"}, 1);
        int ptsT = (gestorRondas != null)
                ? gestorRondas.getPuntosT()
                : leerIntRonda(gestorRondas, new String[]{"getPuntosTerroristas", "getRondasTerroristas", "getPuntosT"}, 0);
        int ptsCT = (gestorRondas != null)
                ? gestorRondas.getPuntosCT()
                : leerIntRonda(gestorRondas, new String[]{"getPuntosAntiterroristas", "getRondasAntiterroristas", "getPuntosCT"}, 0);

        int segs = Math.max(0, (int) Math.ceil(tiempoRestante));
        int min = segs / 60;
        int sec = segs % 60;
        txtTiempoRonda.setText(String.format("%02d:%02d", min, sec));

        ColorRGBA colTiempo = ColorRGBA.White;
        String fase = "COMBATE";
        if (gestorRondas != null) {
            fase = gestorRondas.getEtiquetaFase();
            if (gestorRondas.isBombaPlantada()) {
                colTiempo = COL_ROJO.clone();
            } else if (gestorRondas.esFaseCompra()) {
                colTiempo = COL_CIAN.clone();
            } else if (gestorRondas.esFinRonda()) {
                colTiempo = COL_DORADO.clone();
            } else if (segs <= 10) {
                colTiempo = COL_ROJO.clone();
            }
        }
        txtTiempoRonda.setColor(colTiempo);
        centrarTextoHorizontal(txtTiempoRonda, cx);

        if (gestorRondas != null && gestorRondas.getModoJuego() == ConfiguracionPartida.MODO_CARRERA_ARMAMENTO) {
            txtMarcadorRonda.setText("NIVEL " + (nivelGunGame + 1) + "/" + (Arsenal.ARSENAL.length + 1) + "  [" + fase + "]");
        } else {
            txtMarcadorRonda.setText("R" + numRonda + " [" + fase + "]  |  T " + ptsT + " - " + ptsCT + " CT");
        }
        centrarTextoHorizontal(txtMarcadorRonda, cx);
    }

    public void actualizarHintsTienda(boolean puedeComprar, boolean tieneTienda) {
        if (tieneTienda && puedeComprar) {
            txtHintTienda.setCullHint(Spatial.CullHint.Inherit);
        } else {
            txtHintTienda.setCullHint(Spatial.CullHint.Always);
        }
    }

    public void actualizarEstadoBomba(GestorRondas gestorRondas, boolean jugadorTieneC4, String sitioCercano, boolean esCT) {
        float cx = (settings != null ? settings.getWidth() : 1280f) * 0.5f;
        if (gestorRondas != null && gestorRondas.isBombaPlantada()) {
            txtEstadoBomba.setText(esCT ? "¡C4 PLANTADO! Mantén [E] para desactivar" : "¡C4 PLANTADO! Defiende el punto");
            txtEstadoBomba.setColor(new ColorRGBA(1f, 0.25f, 0.25f, 1f));
        } else if (jugadorTieneC4) {
            txtEstadoBomba.setText(sitioCercano != null
                ? "PUNTO " + sitioCercano + ": Mantén [E] para plantar C4"
                : "LLEVAS EL C4: Dirígete a Punto A o B");
            txtEstadoBomba.setColor(COL_NARANJA.clone());
        } else {
            txtEstadoBomba.setText("");
        }
        centrarTextoHorizontal(txtEstadoBomba, cx);
    }

    public void actualizarBarraProgresoBomba(boolean visible, String etiqueta, float ratio, ColorRGBA color) {
        nodoProgresoBomba.setCullHint(visible ? Spatial.CullHint.Inherit : Spatial.CullHint.Always);
        if (visible) {
            float cx = (settings != null ? settings.getWidth() : 1280f) * 0.5f;
            float r = Math.max(0f, Math.min(1f, ratio));
            txtProgresoBomba.setText(etiqueta != null ? etiqueta : "");
            centrarTextoHorizontal(txtProgresoBomba, cx);
            barraProgresoBomba.getMaterial().setColor("Color", color != null ? color : COL_NARANJA.clone());
            barraProgresoBomba.setLocalScale(Math.max(0.001f, r * ANCHO_BARRA_BOMBA), 1f, 1f);
            barraProgresoBomba.setCullHint(r > 0.001f ? Spatial.CullHint.Inherit : Spatial.CullHint.Always);
        }
    }

    public void mostrarAviso(String mensaje, ColorRGBA color) {
        txtAviso.setText(mensaje != null ? mensaje : "");
        txtAviso.setColor(color != null ? color : ColorRGBA.White);
        centrarTextoHorizontal(txtAviso, (settings != null ? settings.getWidth() : 1280f) * 0.5f);
        tiempoAviso = 2.6f;
    }

    public void mostrarBannerRonda(String mensaje, ColorRGBA color, float duracion) {
        txtBannerRonda.setText(mensaje != null ? mensaje : "");
        txtBannerRonda.setColor(color != null ? color : COL_CIAN.clone());
        centrarTextoHorizontal(txtBannerRonda, (settings != null ? settings.getWidth() : 1280f) * 0.5f);
        nodoBannerRonda.setCullHint(Spatial.CullHint.Inherit);
        tiempoBannerRonda = duracion;
    }

    public void mostrarBannerRacha(String titulo, String subtitulo, ColorRGBA color) {
        float cx = (settings != null ? settings.getWidth() : 1280f) * 0.5f;
        txtRachaTitulo.setText(titulo != null ? titulo : "");
        txtRachaTitulo.setColor(color != null ? color : COL_DORADO.clone());
        centrarTextoHorizontal(txtRachaTitulo, cx);

        txtRachaSub.setText(subtitulo != null ? subtitulo : "");
        centrarTextoHorizontal(txtRachaSub, cx);

        nodoBannerRacha.setCullHint(Spatial.CullHint.Inherit);
        tiempoBannerRacha = 2.6f;
    }

    public void mostrarHitmarker(boolean critico) {
        ColorRGBA c = critico ? new ColorRGBA(1f, 0.22f, 0.22f, 1f) : ColorRGBA.White;
        hitmarker1.getMaterial().setColor("Color", c);
        hitmarker2.getMaterial().setColor("Color", c);
        hitmarker1.setCullHint(Spatial.CullHint.Inherit);
        hitmarker2.setCullHint(Spatial.CullHint.Inherit);
        tiempoHitmarker = 0.14f;
    }

    public void activarOverlayFlash(float intensidad) {
        alphaFlash = Math.min(1f, Math.max(alphaFlash, intensidad));
    }

    public void activarOverlayDano(float intensidad) {
        alphaDano = Math.min(0.65f, Math.max(alphaDano, intensidad));
    }

    public void mostrarIndicadorDanoDireccional(float anguloRad) {
        alphaIndicadorDir = 0.90f;
        Quaternion q = new Quaternion();
        q.fromAngleAxis(anguloRad, Vector3f.UNIT_Z);
        nodoIndicadorDano.setLocalRotation(q);
    }

    private float tamanoMiraCfg = 9.0f;
    private float grosorMiraCfg = 2.0f;
    private float huecoMiraCfg = 5.0f;
    private boolean puntoCentralMiraCfg = true;

    public void aplicarConfiguracionMira(ConfiguracionUsuario cfg) {
        if (cfg == null) return;
        tamanoMiraCfg = cfg.getTamanoMira();
        grosorMiraCfg = cfg.getGrosorMira();
        huecoMiraCfg = cfg.getHuecoMira();
        puntoCentralMiraCfg = cfg.isPuntoCentralMira();
        ColorRGBA c = cfg.getColorMira();
        if (miraCentro != null) {
            miraCentro.getMaterial().setColor("Color", c);
            miraCentro.setCullHint(puntoCentralMiraCfg ? Spatial.CullHint.Inherit : Spatial.CullHint.Always);
            miraCentro.setLocalScale(grosorMiraCfg / 3f, grosorMiraCfg / 3f, 1f);
        }
        if (miraArriba != null) {
            miraArriba.getMaterial().setColor("Color", c);
            miraArriba.setLocalScale(grosorMiraCfg / 2f, tamanoMiraCfg / 9f, 1f);
        }
        if (miraAbajo != null) {
            miraAbajo.getMaterial().setColor("Color", c);
            miraAbajo.setLocalScale(grosorMiraCfg / 2f, tamanoMiraCfg / 9f, 1f);
        }
        if (miraIzquierda != null) {
            miraIzquierda.getMaterial().setColor("Color", c);
            miraIzquierda.setLocalScale(tamanoMiraCfg / 9f, grosorMiraCfg / 2f, 1f);
        }
        if (miraDerecha != null) {
            miraDerecha.getMaterial().setColor("Color", c);
            miraDerecha.setLocalScale(tamanoMiraCfg / 9f, grosorMiraCfg / 2f, 1f);
        }
    }

    public void setModoMiraHolo(boolean visible, ColorRGBA color) {
        if (nodoMiraHolo == null) return;
        nodoMiraHolo.setCullHint(visible ? Spatial.CullHint.Inherit : Spatial.CullHint.Always);
        if (visible && color != null && holoPunto != null) {
            holoPunto.getMaterial().setColor("Color", color);
        }
    }

    public void actualizarZonaMapa(String nombreZona) {
        if (txtZonaMapa == null) return;
        String texto = (nombreZona != null && !nombreZona.trim().isEmpty()) ? nombreZona : "ZONA TACTICA";
        txtZonaMapa.setText(texto.toUpperCase());
    }

    public void actualizarMiraDinamica(float dispersion, boolean ocultarMira) {
        if (ocultarMira) {
            nodoMira.setCullHint(Spatial.CullHint.Always);
            return;
        }
        nodoMira.setCullHint(Spatial.CullHint.Inherit);
        float cx = (settings != null ? settings.getWidth() : 1280f) * 0.5f;
        float cy = (settings != null ? settings.getHeight() : 720f) * 0.5f;
        float sep = huecoMiraCfg + Math.min(34f, dispersion * 165f);
        float halfG = grosorMiraCfg * 0.5f;

        // El nodo padre se coloca en el centro de la pantalla; las piezas solo
        // reciben offsets locales. No sumar aqui cx/cy: eso ocultaba la mira.
        nodoMira.setLocalTranslation(cx, cy, 0f);
        miraCentro.setLocalTranslation(-halfG, -halfG, 0f);
        miraArriba.setLocalTranslation(-halfG, sep, 0f);
        miraAbajo.setLocalTranslation(-halfG, -sep - tamanoMiraCfg, 0f);
        miraIzquierda.setLocalTranslation(-sep - tamanoMiraCfg, -halfG, 0f);
        miraDerecha.setLocalTranslation(sep, -halfG, 0f);
    }

    public void registrarBajaKillfeed(String atacante, int eqAtacante, String victima, int eqVictima, String arma, boolean hs) {
        String tagHS = hs ? " [HS]" : "";
        String linea = atacante + "  [" + arma + tagHS + "]  " + victima;
        ColorRGBA col = (eqAtacante == ConstantesJuego.EQUIPO_TERRORISTA) ? COL_NARANJA.clone() : COL_CIAN.clone();
        listaKillfeed.add(0, new EntradaKillfeed(linea, col, 4.5f));
        if (listaKillfeed.size() > textosKillfeed.length) {
            listaKillfeed.remove(listaKillfeed.size() - 1);
        }
    }

    public void mostrarAnimacionVictoria(boolean victoria, String titulo, String subtitulo, float duracion) {
        float cx = (settings != null ? settings.getWidth() : 1280f) * 0.5f;
        txtVictoriaTitulo.setText(titulo != null ? titulo : "");
        txtVictoriaTitulo.setColor(victoria ? COL_DORADO.clone() : new ColorRGBA(0.95f, 0.28f, 0.28f, 1f));
        centrarTextoHorizontal(txtVictoriaTitulo, cx);

        txtVictoriaSub.setText(subtitulo != null ? subtitulo : "");
        centrarTextoHorizontal(txtVictoriaSub, cx);

        nodoVictoria.setCullHint(Spatial.CullHint.Inherit);
    }

    public void ocultarAnimacionVictoria() {
        nodoVictoria.setCullHint(Spatial.CullHint.Always);
    }

    public void actualizarTablaPuntuacion(boolean mostrar, GestorRondas gestorRondas, int equipoJugador,
                                          boolean jugadorVivo, boolean jugadorTieneC4, int bajas, int muertes,
                                          int dinero, int nivelGunGame, List<Bot> bots) {
        if (!mostrar) {
            nodoTablaPuntuacion.setCullHint(Spatial.CullHint.Always);
            return;
        }
        nodoTablaPuntuacion.setCullHint(Spatial.CullHint.Inherit);
        nodoContenidoTabla.detachAllChildren();

        float w = settings != null ? settings.getWidth() : 1280f;
        float h = settings != null ? settings.getHeight() : 720f;
        float tw = 640f;
        float th = 390f;
        float tx = (w - tw) * 0.5f;
        float ty = (h - th) * 0.5f;

        nodoContenidoTabla.attachChild(DibujosTacticosUI.crearRect(assetManager, "TabBg", tx, ty, tw, th, 15f, new ColorRGBA(0.025f, 0.040f, 0.068f, 0.97f)));
        nodoContenidoTabla.attachChild(DibujosTacticosUI.crearRect(assetManager, "TabHeader", tx + 2f, ty + th - 42f, tw - 4f, 40f, 15.5f, new ColorRGBA(0.09f, 0.14f, 0.21f, 0.98f)));
        nodoContenidoTabla.attachChild(DibujosTacticosUI.crearRect(assetManager, "TabHeaderAccent", tx + 2f, ty + th - 44f, tw - 4f, 2f, 16f, COL_CIAN.clone()));
        DibujosTacticosUI.dibujarMarcoEsquinas(nodoContenidoTabla, assetManager, tx, ty, tw, th, 16f, 18f, 2.5f, COL_DORADO.clone());

        int numRonda = leerIntRonda(gestorRondas, new String[]{"getNumeroRonda", "getRondaActual", "getRonda"}, 1);
        BitmapText tit = new BitmapText(guiFont);
        tit.setSize(guiFont.getCharSet().getRenderedSize() * 1.15f);
        tit.setText("MARCADOR DE PARTIDA  -  RONDA " + numRonda);
        tit.setColor(COL_DORADO.clone());
        tit.setLocalTranslation(tx + 20f, ty + th - 14f, 17f);
        nodoContenidoTabla.attachChild(tit);

        float yRow = ty + th - 56f;
        agregarFilaTabla("NOMBRE", "EQUIPO", "K / D", "DINERO", "ESTADO", tx + 20f, yRow + 18f, COL_DORADO.clone());
        yRow -= 12f;
        String estadoJug = jugadorVivo ? (jugadorTieneC4 ? "VIVO [C4]" : "VIVO") : "ELIMINADO";
        agregarFilaTabla("TU (JUGADOR)", ConstantesJuego.nombreCompletoEquipo(equipoJugador), bajas + " / " + muertes, "$" + dinero, estadoJug,
            tx + 20f, yRow, COL_VERDE.clone());
        yRow -= 24f;

        if (bots != null) {
            for (Bot b : bots) {
                if (yRow < ty + 24f) break;
                String eqNom = ConstantesJuego.nombreCompletoEquipo(b.getEquipo());
                String est = b.estaVivo() ? (b.tieneC4() ? "VIVO [C4]" : "VIVO") : "ELIMINADO";
                String ecoStr = (b.getEquipo() == equipoJugador) ? ("$" + b.getDineroBot()) : "-";
                ColorRGBA col = (b.getEquipo() == ConstantesJuego.EQUIPO_TERRORISTA) ? COL_NARANJA.clone() : COL_CIAN.clone();
                agregarFilaTabla("Bot #" + b.getId(), eqNom, b.getBajas() + " / " + b.getMuertes(), ecoStr, est, tx + 20f, yRow, col);
                yRow -= 22f;
            }
        }
    }

    private void agregarFilaTabla(String nombre, String equipo, String kda, String eco, String estado, float x, float y, ColorRGBA col) {
        BitmapText bt = new BitmapText(guiFont);
        bt.setSize(guiFont.getCharSet().getRenderedSize() * 0.80f);
        bt.setText(String.format("%-16s | %-16s | %-10s | %-7s | %s", nombre, equipo, kda, eco, estado));
        bt.setColor(col);
        bt.setLocalTranslation(x, y, 17f);
        nodoContenidoTabla.attachChild(bt);
    }

    public void actualizar(float tpf, Vector3f posJugador, Vector3f dirCam, List<Bot> bots,
                           Map<Integer, Node> otrosJugadores, Vector3f posBomba, boolean esFFA) {
        if (tiempoHitmarker > 0f) {
            tiempoHitmarker -= tpf;
            if (tiempoHitmarker <= 0f) {
                hitmarker1.setCullHint(Spatial.CullHint.Always);
                hitmarker2.setCullHint(Spatial.CullHint.Always);
            }
        }
        if (tiempoAviso > 0f) {
            tiempoAviso -= tpf;
            if (tiempoAviso <= 0f) txtAviso.setText("");
        }
        if (tiempoBannerRonda > 0f) {
            tiempoBannerRonda -= tpf;
            if (tiempoBannerRonda <= 0f) nodoBannerRonda.setCullHint(Spatial.CullHint.Always);
        }
        if (tiempoBannerRacha > 0f) {
            tiempoBannerRacha -= tpf;
            if (tiempoBannerRacha <= 0f) nodoBannerRacha.setCullHint(Spatial.CullHint.Always);
        }
        if (alphaFlash > 0f) {
            alphaFlash = Math.max(0f, alphaFlash - tpf * 0.65f);
            overlayFlash.getMaterial().setColor("Color", new ColorRGBA(1f, 1f, 1f, alphaFlash));
        }
        if (alphaDano > 0f) {
            alphaDano = Math.max(0f, alphaDano - tpf * 1.1f);
            overlayDano.getMaterial().setColor("Color", new ColorRGBA(0.85f, 0.08f, 0.08f, alphaDano));
        }
        if (alphaIndicadorDir > 0f) {
            alphaIndicadorDir = Math.max(0f, alphaIndicadorDir - tpf * 1.3f);
            ColorRGBA cDir = new ColorRGBA(0.95f, 0.16f, 0.16f, alphaIndicadorDir);
            flechaDanoIzq.getMaterial().setColor("Color", cDir);
            flechaDanoDer.getMaterial().setColor("Color", cDir.clone());
        }

        for (int i = listaKillfeed.size() - 1; i >= 0; i--) {
            EntradaKillfeed e = listaKillfeed.get(i);
            e.tiempoRestante -= tpf;
            if (e.tiempoRestante <= 0f) listaKillfeed.remove(i);
        }

        float bordeDerecho = (settings != null ? settings.getWidth() : 1280f) - 20f;
        for (int i = 0; i < textosKillfeed.length; i++) {
            if (i < listaKillfeed.size()) {
                textosKillfeed[i].setText(listaKillfeed.get(i).texto);
                textosKillfeed[i].setColor(listaKillfeed.get(i).color);
                Vector3f posKf = textosKillfeed[i].getLocalTranslation();
                textosKillfeed[i].setLocalTranslation(bordeDerecho - textosKillfeed[i].getLineWidth(), posKf.y, posKf.z);
            } else {
                textosKillfeed[i].setText("");
            }
        }
    }

    private int leerIntRonda(Object obj, String[] metodos, int def) {
        if (obj == null) return def;
        for (String m : metodos) {
            try {
                Method method = obj.getClass().getMethod(m);
                Object res = method.invoke(obj);
                if (res instanceof Number) return ((Number) res).intValue();
            } catch (Exception ignored) { }
        }
        return def;
    }

    private float leerFloatRonda(Object obj, String[] metodos, float def) {
        if (obj == null) return def;
        for (String m : metodos) {
            try {
                Method method = obj.getClass().getMethod(m);
                Object res = method.invoke(obj);
                if (res instanceof Number) return ((Number) res).floatValue();
            } catch (Exception ignored) { }
        }
        return def;
    }
}