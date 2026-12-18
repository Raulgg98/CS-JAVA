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

public class MenuPausaUI {

    public interface AccionesPausaListener {
        void alReanudarPartida();
        void alCambiarBandoDesdePausa();
        void alVolverMenuPrincipal();
        void alSalirDesdePausa();
    }

    private static final class BotonPausa {
        final String id;
        final float x, y, w, h;
        final Geometry fondo;
        final Geometry acento;
        final ColorRGBA colorNormal;
        final ColorRGBA colorHover;

        BotonPausa(String id, float x, float y, float w, float h,
                   Geometry fondo, Geometry acento, ColorRGBA cNorm, ColorRGBA cHov) {
            this.id = id;
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.fondo = fondo;
            this.acento = acento;
            this.colorNormal = cNorm;
            this.colorHover = cHov;
        }

        boolean contiene(Vector2f c) {
            return c != null && c.x >= x && c.x <= x + w && c.y >= y && c.y <= y + h;
        }
    }

    private static final ColorRGBA COL_CIAN = new ColorRGBA(0.18f, 0.82f, 1.00f, 1f);
    private static final ColorRGBA COL_DORADO = new ColorRGBA(1.00f, 0.80f, 0.22f, 1f);

    private final Node nodoRaiz;
    private final List<BotonPausa> botones = new ArrayList<BotonPausa>();
    private final AccionesPausaListener listener;
    private boolean abierto = false;

    public MenuPausaUI(AssetManager assetManager, BitmapFont guiFont, Node guiNode, AppSettings settings,
                       AccionesPausaListener listener) {
        this.listener = listener;
        this.nodoRaiz = new Node("MenuPausaUI");

        float w = settings != null ? settings.getWidth() : 1280f;
        float h = settings != null ? settings.getHeight() : 720f;
        float boxW = 430f;
        float boxH = 370f;
        float bx = (w - boxW) * 0.5f;
        float by = (h - boxH) * 0.5f;

        nodoRaiz.attachChild(DibujosTacticosUI.crearRect(assetManager, "OscurecerPausa", 0f, 0f, w, h, 0.5f, new ColorRGBA(0.02f, 0.03f, 0.05f, 0.65f)));
        nodoRaiz.attachChild(DibujosTacticosUI.crearRect(assetManager, "PanelPausa", bx, by, boxW, boxH, 1f, new ColorRGBA(0.05f, 0.08f, 0.14f, 0.96f)));
        DibujosTacticosUI.dibujarMarcoEsquinas(nodoRaiz, assetManager, bx, by, boxW, boxH, 1.5f, 18f, 2.5f, COL_CIAN);
        nodoRaiz.attachChild(DibujosTacticosUI.crearRect(assetManager, "LineaTituloPausa", bx + 28f, by + boxH - 68f, boxW - 56f, 2f, 1.5f, COL_DORADO));

        BitmapText titulo = new BitmapText(guiFont);
        titulo.setSize(guiFont.getCharSet().getRenderedSize() * 1.40f);
        titulo.setText("JUEGO EN PAUSA");
        titulo.setColor(ColorRGBA.White);
        titulo.setLocalTranslation(bx + (boxW - titulo.getLineWidth()) * 0.5f, by + boxH - 24f, 2f);
        nodoRaiz.attachChild(titulo);

        float btnW = boxW - 64f;
        float btnH = 48f;
        float btnX = bx + 32f;

        agregarBoton(assetManager, guiFont, "REANUDAR", btnX, by + boxH - 128f, btnW, btnH,
            "REANUDAR PARTIDA [ESC]", new ColorRGBA(0.14f, 0.56f, 0.28f, 1f), new ColorRGBA(0.20f, 0.74f, 0.38f, 1f));

        agregarBoton(assetManager, guiFont, "CAMBIAR_BANDO", btnX, by + boxH - 190f, btnW, btnH,
            "CAMBIAR DE BANDO [M]", new ColorRGBA(0.13f, 0.34f, 0.58f, 1f), new ColorRGBA(0.18f, 0.48f, 0.78f, 1f));

        agregarBoton(assetManager, guiFont, "MENU_PRINCIPAL", btnX, by + boxH - 252f, btnW, btnH,
            "VOLVER AL MENU PRINCIPAL", new ColorRGBA(0.68f, 0.36f, 0.10f, 1f), new ColorRGBA(0.88f, 0.48f, 0.14f, 1f));

        agregarBoton(assetManager, guiFont, "SALIR", btnX, by + boxH - 314f, btnW, btnH,
            "SALIR DEL JUEGO", new ColorRGBA(0.62f, 0.15f, 0.17f, 1f), new ColorRGBA(0.84f, 0.22f, 0.24f, 1f));

        nodoRaiz.setLocalTranslation(0f, 0f, 18f);
        nodoRaiz.setCullHint(Spatial.CullHint.Always);
        guiNode.attachChild(nodoRaiz);
    }

    private void agregarBoton(AssetManager assetManager, BitmapFont guiFont, String id,
                              float x, float y, float w, float h, String etiqueta, ColorRGBA cNorm, ColorRGBA cHov) {
        Geometry fondo = DibujosTacticosUI.crearRect(assetManager, "BtnPausa_" + id, x, y, w, h, 1.5f, cNorm);
        nodoRaiz.attachChild(fondo);

        Geometry acento = DibujosTacticosUI.crearRect(assetManager, "BtnPausaAcc_" + id, x, y, 4f, h, 1.8f, COL_CIAN);
        nodoRaiz.attachChild(acento);

        BitmapText bt = new BitmapText(guiFont);
        bt.setSize(guiFont.getCharSet().getRenderedSize() * 1.02f);
        bt.setText(etiqueta);
        bt.setColor(ColorRGBA.White);
        bt.setLocalTranslation(x + (w - bt.getLineWidth()) * 0.5f, y + (h + bt.getLineHeight()) * 0.5f, 2.2f);
        nodoRaiz.attachChild(bt);

        botones.add(new BotonPausa(id, x, y, w, h, fondo, acento, cNorm, cHov));
    }

    private void resetearColoresBotones() {
        for (BotonPausa b : botones) {
            b.fondo.getMaterial().setColor("Color", b.colorNormal);
            if (b.acento != null) {
                b.acento.getMaterial().setColor("Color", COL_CIAN);
            }
        }
    }

    public void abrir() {
        abierto = true;
        resetearColoresBotones();
        nodoRaiz.setCullHint(Spatial.CullHint.Inherit);
    }

    public void cerrar() {
        abierto = false;
        resetearColoresBotones();
        nodoRaiz.setCullHint(Spatial.CullHint.Always);
    }

    public boolean estaAbierto() {
        return abierto;
    }

    public void actualizarHover(Vector2f cursor) {
        if (!abierto || cursor == null) {
            return;
        }
        for (BotonPausa b : botones) {
            boolean encima = b.contiene(cursor);
            b.fondo.getMaterial().setColor("Color", encima ? b.colorHover : b.colorNormal);
            if (b.acento != null) {
                b.acento.getMaterial().setColor("Color", encima ? COL_DORADO : COL_CIAN);
            }
        }
    }

    public void procesarClic(Vector2f cursor) {
        if (!abierto || cursor == null || listener == null) {
            return;
        }
        for (BotonPausa b : botones) {
            if (!b.contiene(cursor)) {
                continue;
            }
            if ("REANUDAR".equals(b.id)) {
                listener.alReanudarPartida();
            } else if ("CAMBIAR_BANDO".equals(b.id)) {
                listener.alCambiarBandoDesdePausa();
            } else if ("MENU_PRINCIPAL".equals(b.id)) {
                listener.alVolverMenuPrincipal();
            } else if ("SALIR".equals(b.id)) {
                listener.alSalirDesdePausa();
            }
            return;
        }
    }
}
