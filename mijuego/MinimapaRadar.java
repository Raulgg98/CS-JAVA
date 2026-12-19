package com.mijuego;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import com.jme3.asset.AssetManager;
import com.jme3.bounding.BoundingBox;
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

public class MinimapaRadar {

    public static class EntidadRadar {
        public final int id;
        public final boolean esEnemigo;
        public final Vector3f posicion = new Vector3f();
        public float tiempoRestante;

        public EntidadRadar(int id, boolean esEnemigo, Vector3f pos, float duracion) {
            this.id = id;
            this.esEnemigo = esEnemigo;
            if (pos != null) {
                this.posicion.set(pos);
            }
            this.tiempoRestante = Math.max(0.2f, duracion);
        }
    }

    private static final float TAMANO_RADAR = 176f;
    private static final float MARGEN = 18f;
    private static final float RADIO_MUNDO_VISIBLE = 54f;
    private static final float DURACION_AVISTAMIENTO = 3.2f;

    private final AssetManager assetManager;
    private final Node nodoRadar;
    private final Node nodoObstaculos;
    private final Node nodoPuntos;
    private final Geometry marcadorJugador;
    private final Geometry conoVision;
    private final BitmapText etiquetaRadar;

    private final List<float[]> obstaculos2D = new ArrayList<float[]>();
    private final Map<Integer, EntidadRadar> puntosActivos = new HashMap<Integer, EntidadRadar>();
    private float settingsHeightCache = 720f;

    public MinimapaRadar(AssetManager assetManager, BitmapFont guiFont, Node guiNode, float altoPantalla) {
        this.assetManager = assetManager;
        this.settingsHeightCache = Math.max(480f, altoPantalla);
        this.nodoRadar = new Node("MinimapaRadarCS");
        this.nodoObstaculos = new Node("ObstaculosRadar");
        this.nodoPuntos = new Node("PuntosRadar");

        float baseY = Math.max(MARGEN, this.settingsHeightCache - MARGEN - TAMANO_RADAR);

        nodoRadar.attachChild(DibujosTacticosUI.crearRect(
                assetManager, "RadarMarco", MARGEN - 2f, baseY - 2f, TAMANO_RADAR + 4f, TAMANO_RADAR + 4f,
                1.0f, new ColorRGBA(0.18f, 0.78f, 0.95f, 0.85f)));
        nodoRadar.attachChild(DibujosTacticosUI.crearRect(
                assetManager, "RadarFondo", MARGEN, baseY, TAMANO_RADAR, TAMANO_RADAR,
                1.2f, new ColorRGBA(0.03f, 0.06f, 0.10f, 0.86f)));

        float cx = MARGEN + TAMANO_RADAR * 0.5f;
        float cy = baseY + TAMANO_RADAR * 0.5f;

        nodoRadar.attachChild(DibujosTacticosUI.crearRect(
                assetManager, "RadarCruzH", MARGEN + 6f, cy - 0.5f, TAMANO_RADAR - 12f, 1f,
                1.4f, new ColorRGBA(0.22f, 0.65f, 0.82f, 0.22f)));
        nodoRadar.attachChild(DibujosTacticosUI.crearRect(
                assetManager, "RadarCruzV", cx - 0.5f, baseY + 6f, 1f, TAMANO_RADAR - 12f,
                1.4f, new ColorRGBA(0.22f, 0.65f, 0.82f, 0.22f)));

        nodoObstaculos.setLocalTranslation(0f, 0f, 1.6f);
        nodoPuntos.setLocalTranslation(0f, 0f, 2.2f);
        nodoRadar.attachChild(nodoObstaculos);
        nodoRadar.attachChild(nodoPuntos);

        conoVision = DibujosTacticosUI.crearRect(
                assetManager, "RadarRumbo", cx - 2f, cy, 4f, 22f,
                2.0f, new ColorRGBA(0.25f, 0.92f, 1.0f, 0.55f));
        nodoRadar.attachChild(conoVision);

        marcadorJugador = DibujosTacticosUI.crearRect(
                assetManager, "RadarJugador", cx - 4.5f, cy - 4.5f, 9f, 9f,
                2.5f, new ColorRGBA(0.25f, 0.96f, 0.55f, 1f));
        nodoRadar.attachChild(marcadorJugador);

        etiquetaRadar = new BitmapText(guiFont);
        etiquetaRadar.setSize(guiFont.getCharSet().getRenderedSize() * 0.72f);
        etiquetaRadar.setColor(new ColorRGBA(0.75f, 0.90f, 1.0f, 0.9f));
        etiquetaRadar.setText("RADAR TACTICO");
        etiquetaRadar.setLocalTranslation(MARGEN, baseY + TAMANO_RADAR + 16f, 2.5f);
        nodoRadar.attachChild(etiquetaRadar);

        guiNode.attachChild(nodoRadar);
    }

    public MinimapaRadar(AssetManager assetManager, BitmapFont guiFont, Node guiNode, AppSettings settings) {
        this(assetManager, guiFont, guiNode, settings != null ? settings.getHeight() : 720f);
    }

    public void setVisible(boolean visible) {
        nodoRadar.setCullHint(visible ? Spatial.CullHint.Inherit : Spatial.CullHint.Always);
    }

    public void cargarMapa(Node nodoMapa) {
        reconstruirObstaculosDesdeMapa(nodoMapa);
    }

    public void reconstruirObstaculosDesdeMapa(Node nodoMapa) {
        obstaculos2D.clear();
        nodoObstaculos.detachAllChildren();
        if (nodoMapa == null) {
            return;
        }
        recolectarObstaculosRecursivo(nodoMapa);
    }

    public void actualizarResolucion(float altoPantalla) {
        this.settingsHeightCache = Math.max(480f, altoPantalla);
        float baseY = Math.max(MARGEN, settingsHeightCache - MARGEN - TAMANO_RADAR);
        float cx = MARGEN + TAMANO_RADAR * 0.5f;
        float cy = baseY + TAMANO_RADAR * 0.5f;
        conoVision.setLocalTranslation(cx - 2f, cy, 2.0f);
        marcadorJugador.setLocalTranslation(cx - 4.5f, cy - 4.5f, 2.5f);
        etiquetaRadar.setLocalTranslation(MARGEN, baseY + TAMANO_RADAR + 16f, 2.5f);
    }

    private void recolectarObstaculosRecursivo(Spatial s) {
        if (s instanceof Geometry) {
            String nombre = s.getName() != null ? s.getName() : "";
            boolean esDecoracionOFloor = nombre.contains("Suelo") || nombre.contains("Piso")
                    || nombre.contains("Losa") || nombre.contains("Plaza")
                    || nombre.contains("Rampa") || nombre.endsWith("_Zoc")
                    || nombre.endsWith("_Cor") || nombre.endsWith("_Tapa")
                    || nombre.contains("_BN") || nombre.contains("_BS")
                    || nombre.contains("_BO") || nombre.contains("_BE")
                    || nombre.contains("_B1") || nombre.contains("_B2")
                    || nombre.contains("_Faro") || nombre.contains("Decor")
                    || nombre.contains("Lampara") || nombre.contains("Bombilla")
                    || nombre.contains("Dintel") || nombre.contains("Arco")
                    || nombre.contains("MarcaSitio");
            if (!esDecoracionOFloor && s.getWorldBound() instanceof BoundingBox) {
                BoundingBox bb = (BoundingBox) s.getWorldBound();
                if (bb.getYExtent() >= 0.45f && bb.getXExtent() < 45f && bb.getZExtent() < 45f) {
                    Vector3f c = bb.getCenter();
                    obstaculos2D.add(new float[]{
                        c.x - bb.getXExtent(),
                        c.z - bb.getZExtent(),
                        c.x + bb.getXExtent(),
                        c.z + bb.getZExtent()
                    });
                }
            }
        }
        if (s instanceof Node) {
            for (Spatial child : ((Node) s).getChildren()) {
                recolectarObstaculosRecursivo(child);
            }
        }
    }

    public void registrarAvistamiento(int idEntidad, boolean esEnemigo, Vector3f pos) {
        registrarAvistamiento(idEntidad, esEnemigo, pos, DURACION_AVISTAMIENTO);
    }

    public void registrarAvistamiento(int idEntidad, boolean esEnemigo, Vector3f pos, float duracion) {
        if (pos == null) {
            return;
        }
        EntidadRadar existente = puntosActivos.get(idEntidad);
        if (existente != null) {
            existente.posicion.set(pos);
            existente.tiempoRestante = Math.max(0.2f, duracion);
        } else {
            puntosActivos.put(idEntidad, new EntidadRadar(idEntidad, esEnemigo, pos, duracion));
        }
    }

    public void limpiarAvistamientos() {
        puntosActivos.clear();
        nodoPuntos.detachAllChildren();
    }

    public void actualizar(float tpf, Vector3f posJugador, float yawRad) {
        if (posJugador == null) {
            return;
        }

        float baseY = Math.max(MARGEN, settingsHeightCache - MARGEN - TAMANO_RADAR);
        float cx = MARGEN + TAMANO_RADAR * 0.5f;
        float cy = baseY + TAMANO_RADAR * 0.5f;
        float radioPix = TAMANO_RADAR * 0.5f - 8f;

        conoVision.setLocalRotation(new Quaternion().fromAngleAxis(-yawRad, Vector3f.UNIT_Z));

        float cosY = FastMath.cos(yawRad);
        float sinY = FastMath.sin(yawRad);

        nodoObstaculos.detachAllChildren();
        int idxObs = 0;
        for (float[] b : obstaculos2D) {
            float obsCx = (b[0] + b[2]) * 0.5f;
            float obsCz = (b[1] + b[3]) * 0.5f;
            float dx = obsCx - posJugador.x;
            float dz = obsCz - posJugador.z;

            float rx = (dx * cosY - dz * sinY) / RADIO_MUNDO_VISIBLE * radioPix;
            float ry = -(dx * sinY + dz * cosY) / RADIO_MUNDO_VISIBLE * radioPix;

            if (Math.abs(rx) > radioPix + 12f || Math.abs(ry) > radioPix + 12f) {
                continue;
            }

            float wRect = Math.max(2f, (b[2] - b[0]) / (RADIO_MUNDO_VISIBLE * 2f) * TAMANO_RADAR);
            float hRect = Math.max(2f, (b[3] - b[1]) / (RADIO_MUNDO_VISIBLE * 2f) * TAMANO_RADAR);
            Geometry g = DibujosTacticosUI.crearRect(
                    assetManager, "ObsAct_" + (idxObs++),
                    cx + rx - wRect * 0.5f, cy + ry - hRect * 0.5f, wRect, hRect,
                    0f, new ColorRGBA(0.45f, 0.55f, 0.68f, 0.36f));
            nodoObstaculos.attachChild(g);
        }

        nodoPuntos.detachAllChildren();
        Iterator<Map.Entry<Integer, EntidadRadar>> it = puntosActivos.entrySet().iterator();
        int idxPt = 0;
        while (it.hasNext()) {
            EntidadRadar ent = it.next().getValue();
            ent.tiempoRestante -= Math.max(0f, tpf);
            if (ent.tiempoRestante <= 0f) {
                it.remove();
                continue;
            }

            float dx = ent.posicion.x - posJugador.x;
            float dz = ent.posicion.z - posJugador.z;
            float rx = (dx * cosY - dz * sinY) / RADIO_MUNDO_VISIBLE * radioPix;
            float ry = -(dx * sinY + dz * cosY) / RADIO_MUNDO_VISIBLE * radioPix;

            float dist2D = FastMath.sqrt(rx * rx + ry * ry);
            if (dist2D > radioPix && dist2D > 0.0001f) {
                float escala = radioPix / dist2D;
                rx *= escala;
                ry *= escala;
            }

            float alfa = Math.min(1f, ent.tiempoRestante / 1.0f);
            ColorRGBA col = ent.esEnemigo
                    ? new ColorRGBA(1.0f, 0.24f, 0.24f, alfa)
                    : new ColorRGBA(0.24f, 0.72f, 1.0f, alfa);

            float tam = ent.esEnemigo ? 7f : 6f;
            Geometry pt = DibujosTacticosUI.crearRect(
                    assetManager, "PtRadar_" + (idxPt++),
                    cx + rx - tam * 0.5f, cy + ry - tam * 0.5f, tam, tam,
                    0f, col);
            nodoPuntos.attachChild(pt);
        }
    }

    public void actualizar(float tpf, Vector3f posJugador, Vector3f dirMirada,
                           int equipoJugador, List<Bot> bots, Map<Integer, Node> otrosJugadores,
                           Vector3f posBomba, boolean esFFA) {
        if (bots != null) {
            for (Bot b : bots) {
                if (b != null && b.estaVivo()) {
                    boolean esEnemigo = esFFA || (b.getEquipo() != equipoJugador);
                    registrarAvistamiento(b.getId(), esEnemigo, b.getPosicion());
                }
            }
        }
        if (otrosJugadores != null) {
            for (Map.Entry<Integer, Node> entry : otrosJugadores.entrySet()) {
                if (entry.getValue() != null) {
                    registrarAvistamiento(10000 + entry.getKey(), true, entry.getValue().getWorldTranslation());
                }
            }
        }
        if (posBomba != null) {
            registrarAvistamiento(-99, true, posBomba, 0.25f);
        } else {
            puntosActivos.remove(-99);
        }

        float yaw = 0f;
        if (dirMirada != null && (dirMirada.x != 0f || dirMirada.z != 0f)) {
            yaw = FastMath.atan2(-dirMirada.x, -dirMirada.z);
        }
        actualizar(tpf, posJugador, yaw);
    }
}
