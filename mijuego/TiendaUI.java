package com.mijuego;

import java.util.ArrayList;
import java.util.List;
import com.jme3.asset.AssetManager;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector2f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.system.AppSettings;

public class TiendaUI {

    public interface AccionesTiendaListener {
        void alSolicitarCerrarTienda();
        void alComprarOEquiparArma(int indiceArma);
        void alComprarGranada(int tipoGranada);
        void alComprarEquipamiento(boolean esBlindaje);
        void alSolicitarRecompraRapida();
        void alSolicitarAutoCompra();
    }

    public interface AccionesEquipoExtraListener {
        void alComprarZeus();
        void alComprarKitDefuse();
    }

    private static final class BotonTienda {
        final String id;
        final String tituloInfo;
        final int costeInfo;
        final int columna;
        final int indiceArmaHover;
        final int atajoNumerico;
        final float x, y, w, h;
        final Geometry fondo;
        final Geometry borde;
        final ColorRGBA colorNormal;
        final ColorRGBA colorHover;
        final ColorRGBA colorBordeNormal;
        final ColorRGBA colorBordeHover;

        BotonTienda(String id, String tituloInfo, int costeInfo, int columna, int indiceArmaHover, int atajoNumerico,
                    float x, float y, float w, float h,
                    Geometry fondo, Geometry borde,
                    ColorRGBA colorNormal, ColorRGBA colorHover,
                    ColorRGBA colorBordeNormal, ColorRGBA colorBordeHover) {
            this.id = id;
            this.tituloInfo = tituloInfo;
            this.costeInfo = costeInfo;
            this.columna = columna;
            this.indiceArmaHover = indiceArmaHover;
            this.atajoNumerico = atajoNumerico;
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.fondo = fondo;
            this.borde = borde;
            this.colorNormal = colorNormal;
            this.colorHover = colorHover;
            this.colorBordeNormal = colorBordeNormal;
            this.colorBordeHover = colorBordeHover;
        }

        boolean contiene(Vector2f cursor) {
            return cursor != null && cursor.x >= x && cursor.x <= x + w && cursor.y >= y && cursor.y <= y + h;
        }
    }

    private final AssetManager assetManager;
    private final BitmapFont guiFont;
    private final Node guiNode;
    private final AppSettings settings;
    private final AccionesTiendaListener listener;
    private AccionesEquipoExtraListener listenerExtra;

    private final Node nodoRaiz;
    private final Node nodoDinamico;
    private final List<BotonTienda> botones = new ArrayList<BotonTienda>();
    private BitmapText textoEstadoInferior;

    private boolean abierta = false;
    private int dineroActual = 0;
    private int armaEquipadaActual = 0;
    private int armaInspeccionadaHover = 0;
    private int columnaActivaAtajo = 4;
    private boolean[] armasCompradas = new boolean[Arsenal.ARSENAL.length];
    private int[] inventarioGranadas = new int[5];

    private int equipoJugador = ConstantesJuego.EQUIPO_ANTITERRORISTA;
    private int chalecoActual = 0;
    private boolean tieneCasco = false;
    private boolean tieneKitDefuse = false;
    private boolean tieneZeus = false;
    private int bonusDerrotaSiguiente = GestorRondas.RECOMPENSA_DERROTA_RONDA;

    private static final ColorRGBA COL_PANEL_BG = new ColorRGBA(0.025f, 0.038f, 0.060f, 0.97f);
    private static final ColorRGBA COL_HEADER_BG = new ColorRGBA(0.075f, 0.105f, 0.150f, 0.99f);
    private static final ColorRGBA COL_FOOTER_BG = new ColorRGBA(0.045f, 0.065f, 0.095f, 0.98f);
    private static final ColorRGBA COL_SLOT_DISPONIBLE = new ColorRGBA(0.11f, 0.13f, 0.17f, 0.92f);
    private static final ColorRGBA COL_SLOT_HOVER = new ColorRGBA(0.20f, 0.24f, 0.30f, 0.99f);
    private static final ColorRGBA COL_SLOT_EQUIPADA = new ColorRGBA(0.14f, 0.27f, 0.22f, 0.96f);
    private static final ColorRGBA COL_SLOT_BLOQUEADA = new ColorRGBA(0.08f, 0.09f, 0.11f, 0.78f);

    private static final ColorRGBA COL_TEXTO_CLARO = new ColorRGBA(0.95f, 0.96f, 0.98f, 1f);
    private static final ColorRGBA COL_TEXTO_APAGADO = new ColorRGBA(0.45f, 0.48f, 0.52f, 0.85f);
    private static final ColorRGBA COL_PRECIO_OK = new ColorRGBA(0.97f, 0.83f, 0.35f, 1f);
    private static final ColorRGBA COL_PRECIO_NO = new ColorRGBA(0.88f, 0.36f, 0.36f, 0.95f);

    private static final ColorRGBA COL_ACENTO_CT = new ColorRGBA(0.42f, 0.78f, 0.98f, 1f);
    private static final ColorRGBA COL_ACENTO_T = new ColorRGBA(0.96f, 0.74f, 0.24f, 1f);
    private static final ColorRGBA COL_BORDE_NEUTRO = new ColorRGBA(0.26f, 0.29f, 0.34f, 0.74f);

    public TiendaUI(AssetManager assetManager, BitmapFont guiFont, Node guiNode,
                    AppSettings settings, AccionesTiendaListener listener) {
        this.assetManager = assetManager;
        this.guiFont = guiFont;
        this.guiNode = guiNode;
        this.settings = settings;
        this.listener = listener;
        if (listener instanceof AccionesEquipoExtraListener) {
            this.listenerExtra = (AccionesEquipoExtraListener) listener;
        }

        nodoRaiz = new Node("TiendaTacticaUI");
        nodoDinamico = new Node("TiendaContenido");
        nodoRaiz.attachChild(nodoDinamico);
        nodoRaiz.setCullHint(Spatial.CullHint.Always);
        guiNode.attachChild(nodoRaiz);
    }

    public void setAccionesEquipoExtraListener(AccionesEquipoExtraListener listenerExtra) {
        this.listenerExtra = listenerExtra;
    }

    public boolean estaAbierta() {
        return abierta;
    }

    public int getArmaInspeccionadaHover() {
        return armaInspeccionadaHover;
    }

    private boolean esTerrorista() {
        return equipoJugador == ConstantesJuego.EQUIPO_TERRORISTA;
    }

    private ColorRGBA colorAcentoBando() {
        return esTerrorista() ? COL_ACENTO_T : COL_ACENTO_CT;
    }

    public void actualizarContextoCS(int equipoJugador, int chalecoActual, boolean tieneCasco,
                                     boolean tieneKitDefuse, int bonusDerrotaSiguiente) {
        this.equipoJugador = equipoJugador;
        this.chalecoActual = Math.max(0, chalecoActual);
        this.tieneCasco = tieneCasco;
        this.tieneKitDefuse = tieneKitDefuse;
        this.bonusDerrotaSiguiente = Math.max(GestorRondas.RECOMPENSA_DERROTA_RONDA, bonusDerrotaSiguiente);
        if (abierta) {
            reconstruir();
        }
    }

    public void setTieneZeus(boolean tieneZeus) {
        this.tieneZeus = tieneZeus;
        if (abierta) {
            reconstruir();
        }
    }

    public void abrir(int dinero, int armaActual, boolean[] compradas, int[] granadas) {
        abierta = true;
        nodoRaiz.setCullHint(Spatial.CullHint.Inherit);
        if (armaActual >= 0 && armaActual < Arsenal.ARSENAL.length) {
            armaInspeccionadaHover = armaActual;
            Arsenal.Arma a = Arsenal.ARSENAL[armaActual];
            if (a != null) {
                if (a.categoria == 0) columnaActivaAtajo = 2;
                else if (a.categoria == 1) columnaActivaAtajo = 3;
                else columnaActivaAtajo = 4;
            }
        }
        actualizarEstado(dinero, armaActual, compradas, granadas);
    }

    public void abrir(int dinero, int armaActual, boolean[] compradas, int[] granadas,
                      int equipoJugador, int chalecoActual, boolean tieneCasco,
                      boolean tieneKitDefuse, int bonusDerrotaSiguiente) {
        this.equipoJugador = equipoJugador;
        this.chalecoActual = Math.max(0, chalecoActual);
        this.tieneCasco = tieneCasco;
        this.tieneKitDefuse = tieneKitDefuse;
        this.bonusDerrotaSiguiente = Math.max(GestorRondas.RECOMPENSA_DERROTA_RONDA, bonusDerrotaSiguiente);
        abrir(dinero, armaActual, compradas, granadas);
    }

    public void cerrar() {
        abierta = false;
        nodoRaiz.setCullHint(Spatial.CullHint.Always);
    }

    public void actualizarEstado(int dinero, int armaActual, boolean[] compradas, int[] granadas) {
        this.dineroActual = Math.max(0, dinero);
        this.armaEquipadaActual = armaActual;
        if (compradas != null) {
            System.arraycopy(compradas, 0, this.armasCompradas, 0, Math.min(compradas.length, this.armasCompradas.length));
        }
        if (granadas != null) {
            System.arraycopy(granadas, 0, this.inventarioGranadas, 0, Math.min(granadas.length, this.inventarioGranadas.length));
        }
        if (abierta) {
            reconstruir();
        }
    }

    private int[] slotsPistolasPorBando() {
        if (esTerrorista()) {
            return new int[]{
                Arsenal.buscarIndicePorNombre("glock-18", "glock"),
                Arsenal.buscarIndicePorNombre("p250"),
                Arsenal.buscarIndicePorNombre("dual berettas", "berettas"),
                Arsenal.buscarIndicePorNombre("tec-9"),
                Arsenal.buscarIndicePorNombre("desert eagle", "deagle")
            };
        }
        return new int[]{
            Arsenal.buscarIndicePorNombre("usp-s", "usp"),
            Arsenal.buscarIndicePorNombre("p250"),
            Arsenal.buscarIndicePorNombre("five-seven"),
            Arsenal.buscarIndicePorNombre("desert eagle", "deagle"),
            Arsenal.buscarIndicePorNombre("cz75-auto", "cz75")
        };
    }

    private int[] slotsNivelMedioPorBando() {
        if (esTerrorista()) {
            return new int[]{
                Arsenal.buscarIndicePorNombre("mac-10"),
                Arsenal.buscarIndicePorNombre("mp7"),
                Arsenal.buscarIndicePorNombre("ump-45", "ump"),
                Arsenal.buscarIndicePorNombre("nova"),
                Arsenal.buscarIndicePorNombre("p90")
            };
        }
        return new int[]{
            Arsenal.buscarIndicePorNombre("mp9"),
            Arsenal.buscarIndicePorNombre("nova"),
            Arsenal.buscarIndicePorNombre("xm1014"),
            Arsenal.buscarIndicePorNombre("ump-45", "ump"),
            Arsenal.buscarIndicePorNombre("p90")
        };
    }

    private int[] slotsRiflesPorBando() {
        if (esTerrorista()) {
            return new int[]{
                Arsenal.buscarIndicePorNombre("galil ar", "galil"),
                Arsenal.buscarIndicePorNombre("ak-47", "ak"),
                Arsenal.buscarIndicePorNombre("sg 553", "sg"),
                Arsenal.buscarIndicePorNombre("ssg 08", "scout"),
                Arsenal.buscarIndicePorNombre("awp")
            };
        }
        return new int[]{
            Arsenal.buscarIndicePorNombre("famas"),
            Arsenal.buscarIndicePorNombre("m4a1-s"),
            Arsenal.buscarIndicePorNombre("m4a4"),
            Arsenal.buscarIndicePorNombre("ssg 08", "scout"),
            Arsenal.buscarIndicePorNombre("awp")
        };
    }


    private void reconstruir() {
        nodoDinamico.detachAllChildren();
        botones.clear();
        textoEstadoInferior = null;

        float w = settings != null ? settings.getWidth() : 1280f;
        float h = settings != null ? settings.getHeight() : 720f;

        float panelW = Math.min(940f, w * 0.76f);
        float panelH = Math.min(525f, h * 0.74f);
        float px = (w - panelW) * 0.5f;
        float py = (h - panelH) * 0.5f;

        ColorRGBA acento = colorAcentoBando();
        String bandoLabel = esTerrorista() ? "TERRORISTS" : "COUNTER-TERRORISTS";

        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "ShopBg", px, py, panelW, panelH, 1f, COL_PANEL_BG));
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "ShopTeamRail", px, py, 4f, panelH, 1.4f, acento.clone()));
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "ShopTopAccent", px + 8f, py + panelH - 3f, panelW - 16f, 2f, 1.6f, acento.mult(0.82f)));
        DibujosTacticosUI.dibujarMarcoEsquinas(nodoDinamico, assetManager, px, py, panelW, panelH, 1.5f, 14f, 1.8f, acento);

        float topBarH = 34f;
        float topBarY = py + panelH - topBarH;
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "ShopTopBar", px, topBarY, panelW, topBarH, 1.2f, COL_HEADER_BG));

        agregarTexto("$" + dineroActual, px + 14f, topBarY + topBarH * 0.5f, 0.82f, COL_PRECIO_OK);
        agregarTexto("BUY MENU  |  " + bandoLabel + "  |  NEXT LOSS: $" + bonusDerrotaSiguiente,
                px + 105f, topBarY + topBarH * 0.5f, 0.68f, acento);

        float quickBtnW = 78f;
        float quickBtnH = 21f;
        float quickBtnY = topBarY + (topBarH - quickBtnH) * 0.5f;
        agregarBoton("QUICK_F1", "Rebuy Last Loadout", 0, 0, -1, -1, px + panelW - 256f, quickBtnY, quickBtnW, quickBtnH, "F1 REBUY",
            new ColorRGBA(0.15f, 0.18f, 0.22f, 0.94f), new ColorRGBA(0.24f, 0.30f, 0.36f, 1f), COL_BORDE_NEUTRO, acento);
        agregarBoton("QUICK_F2", "Auto-Buy Best Fit", 0, 0, -1, -1, px + panelW - 172f, quickBtnY, quickBtnW, quickBtnH, "F2 AUTO",
            new ColorRGBA(0.15f, 0.24f, 0.19f, 0.94f), new ColorRGBA(0.22f, 0.36f, 0.28f, 1f), COL_BORDE_NEUTRO, acento);
        agregarBoton("CERRAR", "Close Buy Menu", 0, 0, -1, -1, px + panelW - 88f, quickBtnY, 74f, quickBtnH, "ESC",
            new ColorRGBA(0.38f, 0.13f, 0.13f, 0.94f), new ColorRGBA(0.58f, 0.18f, 0.18f, 1f), COL_BORDE_NEUTRO, ColorRGBA.Red);

        float footerH = 24f;
        float footerY = py + 8f;
        nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "ShopFooter", px + 10f, footerY, panelW - 20f, footerH, 1.1f, COL_FOOTER_BG));
        textoEstadoInferior = agregarTexto("Click or press 1-5 to buy/equip  |  F1 Rebuy  |  F2 Auto  |  ESC Close",
                px + 18f, footerY + footerH * 0.5f, 0.60f, COL_TEXTO_CLARO);

        float gapX = 10f;
        float gapY = 6f;
        float padX = 14f;
        float innerW = panelW - padX * 2f - gapX * 4f;
        float colW = innerW / 5f;

        float colHeaderH = 24f;
        float colHeaderY = topBarY - colHeaderH - 6f;
        float gridTopY = colHeaderY - 6f;
        float gridBottomY = footerY + footerH + 8f;
        float gridH = gridTopY - gridBottomY;
        float slotH = (gridH - gapY * 4f) / 5f;

        String[] titulosCols = { "1  Equipment", "2  Pistols", "3  Mid-Tier", "4  Rifles", "5  Grenades" };
        for (int c = 0; c < 5; c++) {
            float cx = px + padX + c * (colW + gapX);
            boolean esColActiva = (c + 1) == columnaActivaAtajo;
            ColorRGBA hdrBg = esColActiva ? new ColorRGBA(0.15f, 0.19f, 0.25f, 0.97f) : new ColorRGBA(0.10f, 0.11f, 0.14f, 0.88f);
            nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "ColHdr_" + c, cx, colHeaderY, colW, colHeaderH, 1.3f, hdrBg));
            nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "ColHdrLine_" + c, cx, colHeaderY, colW, 1.5f, 1.4f,
                    esColActiva ? acento.clone() : new ColorRGBA(0.22f, 0.31f, 0.42f, 0.72f)));
            if (esColActiva) {
                nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "ColLine_" + c, cx, colHeaderY, colW, 2f, 1.4f, acento));
            }
            agregarTexto(titulosCols[c], cx + 7f, colHeaderY + colHeaderH * 0.5f, 0.68f, esColActiva ? acento : COL_TEXTO_CLARO);
        }

        float col1X = px + padX;
        float col2X = col1X + colW + gapX;
        float col3X = col2X + colW + gapX;
        float col4X = col3X + colW + gapX;
        float col5X = col4X + colW + gapX;

        dibujarColumnaEquipo(col1X, gridTopY, colW, slotH, gapY, acento);
        dibujarColumnaArmas(slotsPistolasPorBando(), 2, col2X, gridTopY, colW, slotH, gapY, "P", acento);
        dibujarColumnaArmas(slotsNivelMedioPorBando(), 3, col3X, gridTopY, colW, slotH, gapY, "M", acento);
        dibujarColumnaArmas(slotsRiflesPorBando(), 4, col4X, gridTopY, colW, slotH, gapY, "R", acento);
        dibujarColumnaGranadas(col5X, gridTopY, colW, slotH, gapY, acento);
    }

    private void dibujarColumnaEquipo(float x, float topY, float w, float slotH, float gapY, ColorRGBA acento) {
        int cantidadSlots = esTerrorista() ? 3 : 4;
        for (int s = 0; s < cantidadSlots; s++) {
            float y = topY - (s + 1) * slotH - s * gapY;
            String id;
            String nombreItem;
            String etiqueta;
            String precioStr;
            int precio;
            boolean activa;
            int atajo = s + 1;

            if (s == 0) {
                id = "EQUIP_KEVLAR";
                nombreItem = "Kevlar Vest";
                precio = 650;
                etiqueta = "1  Kevlar Vest";
                activa = chalecoActual > 0;
                precioStr = activa ? ("ARMOR " + chalecoActual) : ("$" + precio);
            } else if (s == 1) {
                id = "EQUIP_BLINDAJE";
                nombreItem = "Kevlar + Helmet";
                precio = ConstantesJuego.PRECIO_BLINDAJE;
                etiqueta = "2  Kevlar + Helmet";
                activa = tieneCasco;
                precioStr = activa ? "HELMET OK" : ("$" + precio);
            } else if (s == 2) {
                id = "EQUIP_ZEUS";
                nombreItem = "Zeus x27";
                precio = 200;
                etiqueta = "3  Zeus x27";
                activa = tieneZeus;
                precioStr = tieneZeus ? "EQUIPPED" : ("$" + precio);
            } else {
                id = "EQUIP_DEFUSE";
                nombreItem = "Defuse Kit";
                precio = 400;
                etiqueta = "4  Defuse Kit";
                activa = tieneKitDefuse;
                precioStr = tieneKitDefuse ? "EQUIPPED" : ("$" + precio);
            }

            boolean puedePagar = !activa && (dineroActual >= precio);
            ColorRGBA bgNormal = activa ? COL_SLOT_EQUIPADA : (puedePagar ? COL_SLOT_DISPONIBLE : COL_SLOT_BLOQUEADA);
            ColorRGBA bgHover = puedePagar ? COL_SLOT_HOVER : COL_SLOT_BLOQUEADA;

            agregarBoton(id, nombreItem, activa ? 0 : precio, 1, -1, atajo, x, y, w, slotH, "", bgNormal, bgHover, COL_BORDE_NEUTRO, acento);
            agregarTexto(etiqueta, x + 7f, y + slotH - 9f, 0.60f, (puedePagar || activa) ? COL_TEXTO_CLARO : COL_TEXTO_APAGADO);

            if (s < 2) {
                nodoDinamico.attachChild(DibujosTacticosUI.dibujarEscudoTactico(
                    assetManager, x + w * 0.5f, y + slotH * 0.48f, Math.min(18f, slotH * 0.30f), 1.8f,
                    (puedePagar || activa) ? acento : COL_TEXTO_APAGADO,
                    new ColorRGBA(0.10f, 0.14f, 0.18f, 0.65f)
                ));
            } else if (s == 2) {
                nodoDinamico.attachChild(DibujosTacticosUI.dibujarZeus(
                    assetManager, x + w * 0.5f, y + slotH * 0.52f, Math.min(36f, w * 0.30f), 1.7f,
                    (puedePagar || activa) ? acento : COL_TEXTO_APAGADO,
                    (puedePagar || activa) ? COL_TEXTO_CLARO : COL_TEXTO_APAGADO
                ));
            }

            agregarTextoDerecha(precioStr, x + w - 7f, y + 7f, 0.58f, activa ? acento : (puedePagar ? COL_PRECIO_OK : COL_PRECIO_NO));
        }
    }

    private void dibujarColumnaArmas(int[] indices, int colNum, float x, float topY, float w, float slotH, float gapY,
                                    String prefijo, ColorRGBA acento) {
        for (int s = 0; s < 5; s++) {
            float y = topY - (s + 1) * slotH - s * gapY;
            int idx = (s < indices.length) ? indices[s] : -1;

            if (idx < 0 || idx >= Arsenal.ARSENAL.length || Arsenal.ARSENAL[idx] == null) {
                nodoDinamico.attachChild(DibujosTacticosUI.crearRect(assetManager, "Empty_" + prefijo + "_" + s, x, y, w, slotH, 1.4f, COL_SLOT_BLOQUEADA));
                agregarTexto((s + 1) + "  ---", x + 7f, y + slotH - 9f, 0.60f, COL_TEXTO_APAGADO);
                continue;
            }

            Arsenal.Arma a = Arsenal.ARSENAL[idx];
            boolean comprada = idx < armasCompradas.length && armasCompradas[idx];
            boolean equipada = (armaEquipadaActual == idx);
            boolean puedePagar = comprada || (dineroActual >= a.precio);

            ColorRGBA bgNormal = equipada ? COL_SLOT_EQUIPADA : (puedePagar ? COL_SLOT_DISPONIBLE : COL_SLOT_BLOQUEADA);
            ColorRGBA bgHover = puedePagar ? COL_SLOT_HOVER : COL_SLOT_BLOQUEADA;

            agregarBoton("ARMA_" + idx, a.nombre, comprada ? 0 : a.precio, colNum, idx, s + 1, x, y, w, slotH, "", bgNormal, bgHover, COL_BORDE_NEUTRO, acento);

            ColorRGBA colTxt = (puedePagar || equipada) ? COL_TEXTO_CLARO : COL_TEXTO_APAGADO;
            agregarTexto((s + 1) + "  " + a.nombre, x + 7f, y + slotH - 9f, 0.60f, colTxt);

            ColorRGBA colSil = (puedePagar || equipada) ? acento : COL_TEXTO_APAGADO;
            nodoDinamico.attachChild(DibujosTacticosUI.dibujarSiluetaArma(
                assetManager, idx, x + w * 0.5f, y + slotH * 0.48f, Math.min(50f, w * 0.42f), 1.8f, colSil, colSil
            ));

            String precioTxt = equipada ? "EQUIPPED" : (comprada ? "OWNED" : ("$" + a.precio));
            ColorRGBA colPrecio = equipada ? acento : (puedePagar ? COL_PRECIO_OK : COL_PRECIO_NO);
            agregarTextoDerecha(precioTxt, x + w - 10f, y + 7f, 0.54f, colPrecio);
        }
    }

    private void dibujarColumnaGranadas(float x, float topY, float w, float slotH, float gapY, ColorRGBA acento) {
        String[] nombres = {
            "Flashbang",
            "Smoke Grenade",
            "HE Grenade",
            esTerrorista() ? "Molotov" : "Incendiary Grenade",
            "Decoy Grenade"
        };
        int[] precios = { 200, 300, 300, esTerrorista() ? 400 : 600, 50 };
        int[] maximos = { 2, 1, 1, 1, 1 };

        for (int g = 0; g < 5; g++) {
            float y = topY - (g + 1) * slotH - g * gapY;
            int cant = (g < inventarioGranadas.length) ? Math.max(0, inventarioGranadas[g]) : 0;
            int maxSlot = maximos[g];
            int precio = precios[g];
            boolean llena = cant >= maxSlot;
            boolean puedePagar = !llena && (dineroActual >= precio);

            ColorRGBA bgNormal = llena ? COL_SLOT_EQUIPADA : (puedePagar ? COL_SLOT_DISPONIBLE : COL_SLOT_BLOQUEADA);
            ColorRGBA bgHover = puedePagar ? COL_SLOT_HOVER : COL_SLOT_BLOQUEADA;

            agregarBoton("GRAN_" + g, nombres[g], llena ? 0 : precio, 5, -1, g + 1, x, y, w, slotH, "", bgNormal, bgHover, COL_BORDE_NEUTRO, acento);

            ColorRGBA colTxt = (puedePagar || llena) ? COL_TEXTO_CLARO : COL_TEXTO_APAGADO;
            agregarTexto((g + 1) + "  " + nombres[g], x + 7f, y + slotH - 9f, 0.58f, colTxt);

            nodoDinamico.attachChild(DibujosTacticosUI.dibujarGranada(
                assetManager, Math.min(3, g), x + w * 0.5f, y + slotH * 0.48f, Math.min(17f, slotH * 0.28f), 1.8f
            ));

            String precioTxt = llena ? ("MAX " + cant + "/" + maxSlot) : ("$" + precio);
            ColorRGBA colPrecio = llena ? acento : (puedePagar ? COL_PRECIO_OK : COL_PRECIO_NO);
            agregarTextoDerecha(precioTxt, x + w - 10f, y + 7f, 0.54f, colPrecio);
        }
    }

    private BitmapText agregarTexto(String texto, float x, float yCentro, float escala, ColorRGBA color) {
        BitmapText bt = new BitmapText(guiFont);
        bt.setSize(guiFont.getCharSet().getRenderedSize() * escala);
        bt.setText(texto);
        bt.setColor(color);
        float ty = yCentro + bt.getLineHeight() * 0.45f;
        bt.setLocalTranslation(x, ty, 3f);
        nodoDinamico.attachChild(bt);
        return bt;
    }

    private BitmapText agregarTextoDerecha(String texto, float xDerecha, float yBottom, float escala, ColorRGBA color) {
        BitmapText bt = new BitmapText(guiFont);
        bt.setSize(guiFont.getCharSet().getRenderedSize() * escala);
        bt.setText(texto);
        bt.setColor(color);
        float tx = xDerecha - bt.getLineWidth();
        float ty = yBottom + bt.getLineHeight() * 0.85f;
        bt.setLocalTranslation(tx, ty, 3f);
        nodoDinamico.attachChild(bt);
        return bt;
    }

    private void agregarBoton(String id, String tituloInfo, int costeInfo, int columna, int indiceArmaHover, int atajoNumerico,
                              float x, float y, float w, float h, String etiqueta,
                              ColorRGBA cNormal, ColorRGBA cHover,
                              ColorRGBA cBordeNormal, ColorRGBA cBordeHover) {
        Geometry fondo = DibujosTacticosUI.crearRect(assetManager, "BtnShop_" + id, x, y, w, h, 1.5f, cNormal);
        Geometry borde = DibujosTacticosUI.crearRect(assetManager, "BrdShop_" + id, x - 1f, y - 1f, w + 2f, h + 2f, 1.4f, cBordeNormal);
        nodoDinamico.attachChild(borde);
        nodoDinamico.attachChild(fondo);

        if (etiqueta != null && !etiqueta.isEmpty()) {
            BitmapText bt = new BitmapText(guiFont);
            bt.setSize(guiFont.getCharSet().getRenderedSize() * 0.60f);
            bt.setText(etiqueta);
            bt.setColor(ColorRGBA.White);
            float tx = x + (w - bt.getLineWidth()) * 0.5f;
            float ty = y + (h + bt.getLineHeight()) * 0.5f;
            bt.setLocalTranslation(tx, ty, 3.2f);
            nodoDinamico.attachChild(bt);
        }

        botones.add(new BotonTienda(id, tituloInfo, costeInfo, columna, indiceArmaHover, atajoNumerico, x, y, w, h,
                fondo, borde, cNormal, cHover, cBordeNormal, cBordeHover));
    }

    public void actualizarHover(Vector2f cursor) {
        if (!abierta || cursor == null) {
            return;
        }
        BotonTienda encimaActual = null;
        for (BotonTienda b : botones) {
            boolean encima = b.contiene(cursor);
            b.fondo.getMaterial().setColor("Color", encima ? b.colorHover : b.colorNormal);
            if (b.borde != null) {
                b.borde.getMaterial().setColor("Color", encima ? b.colorBordeHover : b.colorBordeNormal);
            }
            if (encima) {
                encimaActual = b;
                if (b.columna >= 1 && b.columna <= 5) {
                    columnaActivaAtajo = b.columna;
                }
                if (b.indiceArmaHover >= 0) {
                    armaInspeccionadaHover = b.indiceArmaHover;
                }
            }
        }
        if (textoEstadoInferior != null) {
            if (encimaActual != null && encimaActual.tituloInfo != null && !encimaActual.tituloInfo.isEmpty()) {
                if (encimaActual.costeInfo > 0) {
                    int restante = dineroActual - encimaActual.costeInfo;
                    if (restante >= 0) {
                        textoEstadoInferior.setText(encimaActual.tituloInfo + "  |  Cost: $" + encimaActual.costeInfo + "  |  Remaining: $" + restante);
                        textoEstadoInferior.setColor(COL_PRECIO_OK);
                    } else {
                        textoEstadoInferior.setText(encimaActual.tituloInfo + "  |  Cost: $" + encimaActual.costeInfo + "  |  Need $" + (-restante) + " more");
                        textoEstadoInferior.setColor(COL_PRECIO_NO);
                    }
                } else {
                    textoEstadoInferior.setText(encimaActual.tituloInfo + "  |  Ready");
                    textoEstadoInferior.setColor(colorAcentoBando());
                }
            } else {
                textoEstadoInferior.setText("Click or press 1-5 to buy/equip  |  F1 Rebuy  |  F2 Auto  |  ESC Close");
                textoEstadoInferior.setColor(COL_TEXTO_CLARO);
            }
        }
    }

    public boolean procesarTeclaNumerica(int numero) {
        if (!abierta) {
            return false;
        }
        for (BotonTienda b : botones) {
            if (b.columna == columnaActivaAtajo && b.atajoNumerico == numero) {
                ejecutarAccionBoton(b.id);
                return true;
            }
        }
        for (BotonTienda b : botones) {
            if (b.atajoNumerico == numero) {
                ejecutarAccionBoton(b.id);
                return true;
            }
        }
        return false;
    }

    public void procesarClic(Vector2f cursor) {
        if (!abierta || cursor == null) {
            return;
        }
        for (BotonTienda b : botones) {
            if (!b.contiene(cursor)) {
                continue;
            }
            ejecutarAccionBoton(b.id);
            return;
        }
    }

    private void ejecutarAccionBoton(String id) {
        if (listener == null) {
            return;
        }
        if ("CERRAR".equals(id)) {
            listener.alSolicitarCerrarTienda();
        } else if ("QUICK_F1".equals(id)) {
            listener.alSolicitarRecompraRapida();
        } else if ("QUICK_F2".equals(id)) {
            listener.alSolicitarAutoCompra();
        } else if (id.startsWith("ARMA_")) {
            int idx = Integer.parseInt(id.substring(5));
            listener.alComprarOEquiparArma(idx);
        } else if ("EQUIP_KEVLAR".equals(id)) {
            listener.alComprarEquipamiento(false);
        } else if ("EQUIP_BLINDAJE".equals(id)) {
            listener.alComprarEquipamiento(true);
        } else if ("EQUIP_ZEUS".equals(id)) {
            if (listenerExtra != null) {
                listenerExtra.alComprarZeus();
            } else {
                listener.alComprarOEquiparArma(0);
            }
        } else if ("EQUIP_DEFUSE".equals(id)) {
            if (listenerExtra != null) {
                listenerExtra.alComprarKitDefuse();
            } else {
                listener.alComprarEquipamiento(false);
            }
        } else if (id.startsWith("GRAN_")) {
            int tipo = Integer.parseInt(id.substring(5));
            listener.alComprarGranada(tipo);
        }
    }
}
