package com.mijuego;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import com.jme3.asset.AssetManager;
import com.jme3.bullet.BulletAppState;
import com.jme3.bullet.collision.shapes.SphereCollisionShape;
import com.jme3.bullet.control.RigidBodyControl;
import com.jme3.material.Material;
import com.jme3.material.RenderState.BlendMode;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.renderer.queue.RenderQueue.Bucket;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Box;
import com.jme3.scene.shape.Sphere;

public class GestorGranadas {

    public interface EventosCombateListener {
        void alDanarBot(Bot bot, int dano, String mensajeMuerte, int recompensa);
        void alDanarJugador(int dano, String mensajeAviso, ColorRGBA colorAviso);
        void alDanarJugadorRemoto(int idVictima, int dano);
        void alMostrarHitmarker(boolean critico);
        void alMostrarAviso(String mensaje, ColorRGBA color);
        void alAplicarFlashJugador(float intensidad);
        void alAplicarTemblorCamara(float intensidad);
    }

    private static class Trazadora {
        final Geometry geometria;
        float tiempoRestante;

        Trazadora(Geometry geometria, float duracion) {
            this.geometria = geometria;
            this.tiempoRestante = duracion;
        }
    }

    private static class GranadaActiva {
        final int tipo;
        final Geometry geometria;
        final RigidBodyControl fisica;
        float mechaRestante;
        float tiempoVuelo = 0f;
        float timerEstela = 0f;

        GranadaActiva(int tipo, Geometry geometria, RigidBodyControl fisica, float mechaRestante) {
            this.tipo = tipo;
            this.geometria = geometria;
            this.fisica = fisica;
            this.mechaRestante = mechaRestante;
        }
    }

    private static class EfectoVisualArea {
        final Node nodo;
        final Vector3f centro;
        final float radio;
        final boolean bloqueaVision;
        float tiempoRestante;
        final float duracionTotal;
        final List<Material> materiales = new ArrayList<Material>();
        final List<ColorRGBA> coloresBase = new ArrayList<ColorRGBA>();

        EfectoVisualArea(Node nodo, Vector3f centro, float radio, boolean bloqueaVision, float duracion) {
            this.nodo = nodo;
            this.centro = centro;
            this.radio = radio;
            this.bloqueaVision = bloqueaVision;
            this.tiempoRestante = duracion;
            this.duracionTotal = duracion;
        }
    }

    private static class ParticulaEfecto {
        final Geometry geo;
        final Material mat;
        final ColorRGBA colorBase;
        final Vector3f velocidad;
        final float gravedad;
        float tiempoRestante;
        final float duracionTotal;
        final float escalaIni;
        final float escalaFin;

        ParticulaEfecto(Geometry geo, Material mat, ColorRGBA colorBase, Vector3f velocidad,
                        float gravedad, float duracion, float escalaIni, float escalaFin) {
            this.geo = geo;
            this.mat = mat;
            this.colorBase = colorBase;
            this.velocidad = velocidad;
            this.gravedad = gravedad;
            this.tiempoRestante = duracion;
            this.duracionTotal = duracion;
            this.escalaIni = escalaIni;
            this.escalaFin = escalaFin;
        }
    }

    private static class ZonaFuego {
        final Node nodo;
        final List<Geometry> llamas = new ArrayList<Geometry>();
        final Vector3f centro;
        final float radio;
        float tiempoRestante;
        float timerDano = 0.2f;
        float timerChispas = 0f;
        float faseAnim = 0f;

        ZonaFuego(Node nodo, Vector3f centro, float radio, float duracion) {
            this.nodo = nodo;
            this.centro = centro;
            this.radio = radio;
            this.tiempoRestante = duracion;
        }
    }

    private final AssetManager assetManager;
    private final BulletAppState motorFisicas;
    private final Node rootNode;
    private final EventosCombateListener listener;

    private final List<Geometry> marcasImpacto = new ArrayList<Geometry>();
    private int indiceMarcaImpacto = 0;
    private final List<Trazadora> trazadorasActivas = new ArrayList<Trazadora>();

    private final List<GranadaActiva> granadasEnVuelo = new ArrayList<GranadaActiva>();
    private final List<EfectoVisualArea> efectosAreaActivos = new ArrayList<EfectoVisualArea>();
    private final List<ParticulaEfecto> particulasActivas = new ArrayList<ParticulaEfecto>();
    private final List<ZonaFuego> zonasFuegoActivas = new ArrayList<ZonaFuego>();
    private final Map<Integer, Float> tiempoCegueraBots = new HashMap<Integer, Float>();
    private final Map<Integer, Geometry> arosAturdimientoBots = new HashMap<Integer, Geometry>();

    public GestorGranadas(AssetManager assetManager, BulletAppState motorFisicas, Node rootNode, EventosCombateListener listener) {
        this.assetManager = assetManager;
        this.motorFisicas = motorFisicas;
        this.rootNode = rootNode;
        this.listener = listener;

        for (int i = 0; i < 35; i++) {
            Sphere esfera = new Sphere(8, 8, 0.055f);
            Geometry marca = new Geometry("MarcaImpacto_" + i, esfera);
            Material mat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
            mat.setColor("Color", new ColorRGBA(0.15f, 0.15f, 0.15f, 1f));
            marca.setMaterial(mat);
            marcasImpacto.add(marca);
        }
    }

    public void registrarMarcaImpacto(Vector3f puntoImpacto) {
        Geometry marca = marcasImpacto.get(indiceMarcaImpacto);
        indiceMarcaImpacto = (indiceMarcaImpacto + 1) % marcasImpacto.size();
        marca.setLocalTranslation(puntoImpacto);
        rootNode.attachChild(marca);
    }

    public void crearTrazadora(Vector3f inicio, Vector3f fin, ColorRGBA color) {
        float distancia = inicio.distance(fin);
        if (distancia < 0.2f) {
            return;
        }
        Box mallaTrazadora = new Box(0.015f, 0.015f, distancia * 0.5f);
        Geometry geo = new Geometry("Trazadora", mallaTrazadora);
        Material mat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setColor("Color", color);
        geo.setMaterial(mat);

        geo.setLocalTranslation(inicio.add(fin).multLocal(0.5f));
        geo.lookAt(fin, Vector3f.UNIT_Y);

        rootNode.attachChild(geo);
        trazadorasActivas.add(new Trazadora(geo, 0.12f));
    }

    private void crearParticula(Vector3f pos, Vector3f vel, ColorRGBA color, float gravedad, float duracion, float escIni, float escFin) {
        Geometry geo = new Geometry("Particula", new Box(0.09f, 0.09f, 0.09f));
        Material mat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setColor("Color", color.clone());
        mat.getAdditionalRenderState().setBlendMode(BlendMode.Alpha);
        geo.setMaterial(mat);
        geo.setQueueBucket(Bucket.Transparent);
        geo.setLocalTranslation(pos);
        geo.setLocalScale(escIni);
        rootNode.attachChild(geo);
        particulasActivas.add(new ParticulaEfecto(geo, mat, color.clone(), vel, gravedad, duracion, escIni, escFin));
    }

    public void lanzarGranada(int tipo, Vector3f origenCamara, Vector3f dirCamara, boolean lanzamientoLargo) {
        Sphere malla = new Sphere(10, 10, 0.14f);
        Geometry geo = new Geometry("GranadaEnVuelo", malla);
        Material mat = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
        mat.setBoolean("UseMaterialColors", true);
        ColorRGBA col = (tipo == ConstantesJuego.GRANADA_FRAG) ? new ColorRGBA(0.25f, 0.45f, 0.20f, 1f)
                       : (tipo == ConstantesJuego.GRANADA_FLASH) ? ColorRGBA.White
                       : (tipo == ConstantesJuego.GRANADA_HUMO) ? ColorRGBA.Gray
                       : new ColorRGBA(0.95f, 0.30f, 0.05f, 1f);
        mat.setColor("Diffuse", col);
        mat.setColor("Ambient", col.mult(0.6f));
        geo.setMaterial(mat);

        Vector3f dir = dirCamara.normalize();
        Vector3f posSalida = origenCamara.add(dir.mult(0.95f)).add(0, -0.1f, 0);
        geo.setLocalTranslation(posSalida);
        rootNode.attachChild(geo);

        RigidBodyControl rb = new RigidBodyControl(new SphereCollisionShape(0.14f), 1.0f);
        rb.setRestitution(tipo == ConstantesJuego.GRANADA_MOLOTOV ? 0.15f : 0.45f);
        rb.setFriction(0.65f);
        rb.setDamping(0.15f, 0.25f);
        geo.addControl(rb);
        motorFisicas.getPhysicsSpace().add(rb);

        float fuerza = lanzamientoLargo ? 22f : 10.5f;
        float elevacion = lanzamientoLargo ? 4.2f : 1.5f;
        rb.setLinearVelocity(dir.mult(fuerza).add(0, elevacion, 0));

        float mecha = (tipo == ConstantesJuego.GRANADA_FRAG) ? 2.2f : (tipo == ConstantesJuego.GRANADA_MOLOTOV ? 1.8f : 1.6f);
        granadasEnVuelo.add(new GranadaActiva(tipo, geo, rb, mecha));
    }

    private void detonarGranada(GranadaActiva g, Vector3f posCamara, Vector3f dirCamara,
                                List<Bot> listaBots, Map<Integer, Node> otrosJugadores) {
        Vector3f pos = g.geometria.getWorldTranslation().clone();
        motorFisicas.getPhysicsSpace().remove(g.fisica);
        rootNode.detachChild(g.geometria);

        if (g.tipo == ConstantesJuego.GRANADA_FRAG) {
            Node nodoExp = new Node("ExplosionFrag");
            nodoExp.setLocalTranslation(pos);

            Geometry geoNucleo = new Geometry("NucleoExp", new Sphere(14, 14, 2.8f));
            Material matNucleo = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
            ColorRGBA colNucleo = new ColorRGBA(1f, 0.95f, 0.65f, 0.92f);
            matNucleo.setColor("Color", colNucleo);
            matNucleo.getAdditionalRenderState().setBlendMode(BlendMode.Alpha);
            geoNucleo.setMaterial(matNucleo);
            geoNucleo.setQueueBucket(Bucket.Transparent);

            Geometry geoFuego = new Geometry("EsferaExp", new Sphere(16, 16, 5.2f));
            Material matFuego = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
            ColorRGBA colFuego = new ColorRGBA(1f, 0.38f, 0.04f, 0.76f);
            matFuego.setColor("Color", colFuego);
            matFuego.getAdditionalRenderState().setBlendMode(BlendMode.Alpha);
            geoFuego.setMaterial(matFuego);
            geoFuego.setQueueBucket(Bucket.Transparent);

            Geometry anilloOnda = new Geometry("OndaChoque", new Box(6.5f, 0.08f, 6.5f));
            Material matOnda = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
            ColorRGBA colOnda = new ColorRGBA(1f, 0.65f, 0.2f, 0.55f);
            matOnda.setColor("Color", colOnda);
            matOnda.getAdditionalRenderState().setBlendMode(BlendMode.Alpha);
            anilloOnda.setMaterial(matOnda);
            anilloOnda.setQueueBucket(Bucket.Transparent);

            nodoExp.attachChild(geoFuego);
            nodoExp.attachChild(geoNucleo);
            nodoExp.attachChild(anilloOnda);
            rootNode.attachChild(nodoExp);

            EfectoVisualArea ef = new EfectoVisualArea(nodoExp, pos, 5.2f, false, 0.55f);
            ef.materiales.add(matNucleo); ef.coloresBase.add(colNucleo);
            ef.materiales.add(matFuego);  ef.coloresBase.add(colFuego);
            ef.materiales.add(matOnda);   ef.coloresBase.add(colOnda);
            efectosAreaActivos.add(ef);

            for (int i = 0; i < 22; i++) {
                float ang = (float) (Math.random() * FastMath.TWO_PI);
                float velH = 5f + (float) Math.random() * 11f;
                float velV = 4f + (float) Math.random() * 9f;
                Vector3f vel = new Vector3f(FastMath.cos(ang) * velH, velV, FastMath.sin(ang) * velH);
                ColorRGBA colChispa = (i % 2 == 0) ? new ColorRGBA(1f, 0.7f, 0.1f, 1f) : new ColorRGBA(0.3f, 0.3f, 0.3f, 0.9f);
                crearParticula(pos.add(0, 0.3f, 0), vel, colChispa, 22f, 0.65f, 1.3f, 0.2f);
            }

            float distJugador = posCamara.distance(pos);
            if (distJugador < 16f) {
                listener.alAplicarTemblorCamara((1f - distJugador / 16f) * 0.32f);
            }

            float radioFrag = 9.5f;
            boolean impactoAlguno = false;
            for (Bot bot : listaBots) {
                if (!bot.estaVivo()) continue;
                float dist = bot.getPosicion().distance(pos);
                if (dist <= radioFrag) {
                    int dano = Math.round(150f * (1f - (dist / radioFrag) * 0.75f));
                    impactoAlguno = true;
                    listener.alDanarBot(bot, dano, "¡Baja con Granada Fragmentaria! +$300", 300);
                }
            }
            if (impactoAlguno) {
                listener.alMostrarHitmarker(true);
            }

            for (Map.Entry<Integer, Node> entry : otrosJugadores.entrySet()) {
                float dist = entry.getValue().getLocalTranslation().distance(pos);
                if (dist <= radioFrag) {
                    int dano = Math.round(150f * (1f - (dist / radioFrag) * 0.75f));
                    listener.alDanarJugadorRemoto(entry.getKey(), dano);
                }
            }

        } else if (g.tipo == ConstantesJuego.GRANADA_FLASH) {
            Node nodoFlash = new Node("ExplosionFlash");
            nodoFlash.setLocalTranslation(pos);

            Geometry geoFlash = new Geometry("EsferaFlash", new Sphere(14, 14, 4.2f));
            Material matFlash = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
            ColorRGBA colFlash = new ColorRGBA(1f, 1f, 0.96f, 0.95f);
            matFlash.setColor("Color", colFlash);
            matFlash.getAdditionalRenderState().setBlendMode(BlendMode.Alpha);
            geoFlash.setMaterial(matFlash);
            geoFlash.setQueueBucket(Bucket.Transparent);

            Geometry haloAzul = new Geometry("HaloFlash", new Sphere(12, 12, 5.4f));
            Material matHalo = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
            ColorRGBA colHalo = new ColorRGBA(0.55f, 0.85f, 1f, 0.55f);
            matHalo.setColor("Color", colHalo);
            matHalo.getAdditionalRenderState().setBlendMode(BlendMode.Alpha);
            haloAzul.setMaterial(matHalo);
            haloAzul.setQueueBucket(Bucket.Transparent);

            nodoFlash.attachChild(haloAzul);
            nodoFlash.attachChild(geoFlash);
            rootNode.attachChild(nodoFlash);

            EfectoVisualArea ef = new EfectoVisualArea(nodoFlash, pos, 4.2f, false, 0.38f);
            ef.materiales.add(matFlash); ef.coloresBase.add(colFlash);
            ef.materiales.add(matHalo);  ef.coloresBase.add(colHalo);
            efectosAreaActivos.add(ef);

            for (int i = 0; i < 14; i++) {
                float ang = (float) (Math.random() * FastMath.TWO_PI);
                Vector3f vel = new Vector3f(FastMath.cos(ang) * 9f, 2f + (float) Math.random() * 6f, FastMath.sin(ang) * 9f);
                crearParticula(pos, vel, new ColorRGBA(0.85f, 0.95f, 1f, 1f), 4f, 0.35f, 1.0f, 0.1f);
            }

            int botsCegados = 0;
            for (Bot bot : listaBots) {
                if (bot.estaVivo() && bot.getPosicion().distance(pos) <= 14.5f) {
                    tiempoCegueraBots.put(bot.getId(), 4.2f);
                    botsCegados++;
                }
            }
            if (botsCegados > 0) {
                listener.alMostrarHitmarker(false);
                listener.alMostrarAviso("¡" + botsCegados + " enemigo(s) cegado(s) durante 4.2s!", ColorRGBA.Cyan);
            }

            Vector3f haciaFlash = pos.subtract(posCamara);
            float distJugador = haciaFlash.length();
            if (distJugador < 14f && distJugador > 0.01f) {
                float alineacion = dirCamara.normalize().dot(haciaFlash.normalize());
                if (alineacion > 0.30f) {
                    listener.alAplicarFlashJugador(Math.min(1.15f, alineacion * (1.2f - distJugador / 15f)));
                }
            }

        } else if (g.tipo == ConstantesJuego.GRANADA_HUMO) {
            Node nodoHumo = new Node("NubeHumo");
            Vector3f centroHumo = pos.add(0, 1.5f, 0);
            nodoHumo.setLocalTranslation(centroHumo);

            EfectoVisualArea ef = new EfectoVisualArea(nodoHumo, centroHumo, 5.8f, true, 15.0f);

            Vector3f[] offsets = {
                new Vector3f(0f, 0.6f, 0f),
                new Vector3f(2.3f, 0.1f, 1.4f),
                new Vector3f(-2.3f, 0.2f, -1.3f),
                new Vector3f(1.5f, 0.3f, -2.2f),
                new Vector3f(-1.6f, 0.4f, 2.2f),
                new Vector3f(0.2f, 2.0f, 0.3f),
                new Vector3f(2.6f, -0.3f, -0.5f),
                new Vector3f(-2.5f, -0.2f, 0.7f)
            };
            float[] radios = {3.5f, 2.8f, 2.8f, 2.7f, 2.7f, 2.6f, 2.4f, 2.4f};

            for (int i = 0; i < offsets.length; i++) {
                float tono = 0.72f + (i % 3) * 0.06f;
                ColorRGBA colGlobo = new ColorRGBA(tono, tono + 0.03f, tono + 0.07f, 0.86f);
                Material matGlobo = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
                matGlobo.setColor("Color", colGlobo);
                matGlobo.getAdditionalRenderState().setBlendMode(BlendMode.Alpha);

                Geometry gNube = new Geometry("GloboHumo_" + i, new Sphere(12, 12, radios[i]));
                gNube.setMaterial(matGlobo);
                gNube.setQueueBucket(Bucket.Transparent);
                gNube.setLocalTranslation(offsets[i]);
                nodoHumo.attachChild(gNube);

                ef.materiales.add(matGlobo);
                ef.coloresBase.add(colGlobo);
            }

            nodoHumo.setLocalScale(0.25f);
            rootNode.attachChild(nodoHumo);
            efectosAreaActivos.add(ef);
            listener.alMostrarAviso("Cortina de humo desplegada", ColorRGBA.LightGray);

        } else if (g.tipo == ConstantesJuego.GRANADA_MOLOTOV) {
            Node nodoFuego = new Node("ZonaIncendiaria");
            Vector3f centroFuego = new Vector3f(pos.x, Math.max(0.05f, pos.y), pos.z);
            nodoFuego.setLocalTranslation(centroFuego);

            ZonaFuego zonaFuego = new ZonaFuego(nodoFuego, centroFuego, 5.2f, 7.5f);

            Geometry baseBrasas = new Geometry("BaseBrasas", new Box(4.6f, 0.05f, 4.6f));
            Material matBrasas = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
            matBrasas.setColor("Color", new ColorRGBA(0.95f, 0.22f, 0.02f, 0.72f));
            matBrasas.getAdditionalRenderState().setBlendMode(BlendMode.Alpha);
            baseBrasas.setMaterial(matBrasas);
            baseBrasas.setQueueBucket(Bucket.Transparent);
            nodoFuego.attachChild(baseBrasas);

            for (int i = 0; i < 14; i++) {
                float ang = (FastMath.TWO_PI / 14f) * i + (float) Math.random() * 0.3f;
                float dist = (i == 0) ? 0f : (1.1f + (float) Math.random() * 3.2f);
                float alturaLlama = 0.65f + (float) Math.random() * 0.65f;

                Geometry llama = new Geometry("Llama_" + i, new Box(0.45f, alturaLlama, 0.45f));
                Material matLlama = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
                ColorRGBA colLlama = (i % 3 == 0)
                    ? new ColorRGBA(1.0f, 0.82f, 0.12f, 0.85f)
                    : new ColorRGBA(1.0f, 0.36f, 0.04f, 0.82f);
                matLlama.setColor("Color", colLlama);
                matLlama.getAdditionalRenderState().setBlendMode(BlendMode.Alpha);
                llama.setMaterial(matLlama);
                llama.setQueueBucket(Bucket.Transparent);
                llama.setLocalTranslation(FastMath.cos(ang) * dist, alturaLlama, FastMath.sin(ang) * dist);

                nodoFuego.attachChild(llama);
                zonaFuego.llamas.add(llama);
            }

            rootNode.attachChild(nodoFuego);
            zonasFuegoActivas.add(zonaFuego);
            listener.alMostrarAviso("¡Zona incendiada! (7.5s de fuego continuo)", ColorRGBA.Orange);
        }
    }
 // Añade este atributo en GestorGranadas:
    private Node nodoMapaOclusion = null;

    public void setMapaOclusion(Node mapa) {
        this.nodoMapaOclusion = mapa;
    }

    private boolean tieneLineaDirectaExplosion(Vector3f origenExplosion, Vector3f puntoObjetivo) {
        if (nodoMapaOclusion == null) {
            return true;
        }
        Vector3f inicio = origenExplosion.add(0f, 0.25f, 0f);
        Vector3f delta = puntoObjetivo.subtract(inicio);
        float dist = delta.length();
        if (dist < 0.25f) {
            return true;
        }
        com.jme3.math.Ray rayo = new com.jme3.math.Ray(inicio, delta.normalizeLocal());
        com.jme3.collision.CollisionResults resultados = new com.jme3.collision.CollisionResults();
        nodoMapaOclusion.collideWith(rayo, resultados);
        return resultados.size() == 0 || resultados.getClosestCollision().getDistance() >= dist - 0.35f;
    }
    
    public boolean lineaBloqueadaPorHumo(Vector3f puntoA, Vector3f puntoB) {
        for (EfectoVisualArea ef : efectosAreaActivos) {
            if (!ef.bloqueaVision) continue;
            if (puntoA.distance(ef.centro) <= ef.radio || puntoB.distance(ef.centro) <= ef.radio) {
                return true;
            }
            Vector3f ab = puntoB.subtract(puntoA);
            float lenSq = ab.lengthSquared();
            if (lenSq > 0.0001f) {
                float t = FastMath.clamp(ef.centro.subtract(puntoA).dot(ab) / lenSq, 0f, 1f);
                Vector3f masCercano = puntoA.add(ab.mult(t));
                if (masCercano.distance(ef.centro) <= ef.radio) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean actualizarCegueraBot(float tpf, Bot bot) {
        int idBot = bot.getId();
        float ceguera = tiempoCegueraBots.getOrDefault(idBot, 0f);
        if (ceguera > 0f) {
            ceguera -= tpf;
            tiempoCegueraBots.put(idBot, ceguera);
            Geometry aro = arosAturdimientoBots.get(idBot);
            if (aro == null) {
                aro = new Geometry("AroAturdido_" + idBot, new Sphere(8, 8, 0.25f));
                Material matAro = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
                matAro.setColor("Color", new ColorRGBA(1f, 0.95f, 0.2f, 0.85f));
                matAro.getAdditionalRenderState().setBlendMode(BlendMode.Alpha);
                aro.setMaterial(matAro);
                aro.setQueueBucket(Bucket.Transparent);
                arosAturdimientoBots.put(idBot, aro);
            }
            if (aro.getParent() == null) {
                rootNode.attachChild(aro);
            }
            aro.setLocalTranslation(bot.getPosicion().add(0, 1.35f, 0));
            return true;
        } else {
            Geometry aro = arosAturdimientoBots.get(idBot);
            if (aro != null && aro.getParent() != null) {
                rootNode.detachChild(aro);
            }
            return false;
        }
    }

    public void limpiarBot(int idBot) {
        tiempoCegueraBots.remove(idBot);
        Geometry aro = arosAturdimientoBots.remove(idBot);
        if (aro != null) {
            rootNode.detachChild(aro);
        }
    }

    public void limpiarTodoRonda() {
        for (GranadaActiva g : granadasEnVuelo) {
            motorFisicas.getPhysicsSpace().remove(g.fisica);
            rootNode.detachChild(g.geometria);
        }
        granadasEnVuelo.clear();

        for (EfectoVisualArea ef : efectosAreaActivos) {
            rootNode.detachChild(ef.nodo);
        }
        efectosAreaActivos.clear();

        for (ZonaFuego fuego : zonasFuegoActivas) {
            rootNode.detachChild(fuego.nodo);
        }
        zonasFuegoActivas.clear();

        for (ParticulaEfecto p : particulasActivas) {
            rootNode.detachChild(p.geo);
        }
        particulasActivas.clear();

        for (Trazadora t : trazadorasActivas) {
            rootNode.detachChild(t.geometria);
        }
        trazadorasActivas.clear();

        tiempoCegueraBots.clear();
        for (Geometry aro : arosAturdimientoBots.values()) {
            rootNode.detachChild(aro);
        }
        arosAturdimientoBots.clear();
    }

    public void actualizar(float tpf, Vector3f posJugador, Vector3f posCamara, Vector3f dirCamara,
                           boolean jugadorVivo, List<Bot> listaBots, Map<Integer, Node> otrosJugadores) {
        // 1. Granadas en vuelo
        Iterator<GranadaActiva> itGranadas = granadasEnVuelo.iterator();
        while (itGranadas.hasNext()) {
            GranadaActiva g = itGranadas.next();
            g.tiempoVuelo += tpf;
            g.mechaRestante -= tpf;
            g.timerEstela += tpf;

            if (g.timerEstela >= 0.035f) {
                g.timerEstela = 0f;
                ColorRGBA colEstela = (g.tipo == ConstantesJuego.GRANADA_MOLOTOV)
                    ? new ColorRGBA(1f, 0.45f, 0.05f, 0.85f)
                    : new ColorRGBA(0.85f, 0.85f, 0.85f, 0.45f);
                crearParticula(g.geometria.getWorldTranslation().clone(), Vector3f.ZERO, colEstela, 0f, 0.25f, 0.6f, 0.05f);
            }

            boolean impactoIncendiaria = (g.tipo == ConstantesJuego.GRANADA_MOLOTOV && g.tiempoVuelo > 0.35f
                && g.fisica.getLinearVelocity().length() < 3.2f);

            if (g.mechaRestante <= 0f || impactoIncendiaria) {
                detonarGranada(g, posCamara, dirCamara, listaBots, otrosJugadores);
                itGranadas.remove();
            }
        }

        // 2. Explosiones, flash y humo
        Iterator<EfectoVisualArea> itEfectos = efectosAreaActivos.iterator();
        while (itEfectos.hasNext()) {
            EfectoVisualArea ef = itEfectos.next();
            ef.tiempoRestante -= tpf;
            if (ef.tiempoRestante <= 0f) {
                rootNode.detachChild(ef.nodo);
                itEfectos.remove();
            } else if (!ef.bloqueaVision) {
                float progreso = 1f - (ef.tiempoRestante / ef.duracionTotal);
                ef.nodo.setLocalScale(0.45f + 0.95f * progreso);
                for (int i = 0; i < ef.materiales.size(); i++) {
                    ColorRGBA base = ef.coloresBase.get(i);
                    ef.materiales.get(i).setColor("Color", new ColorRGBA(base.r, base.g, base.b, base.a * (1f - progreso)));
                }
            } else {
                float transcurrido = ef.duracionTotal - ef.tiempoRestante;
                float factorExpansion = Math.min(1f, 0.25f + (transcurrido / 0.9f) * 0.75f);
                ef.nodo.setLocalScale(factorExpansion);
                ef.nodo.rotate(0f, tpf * 0.14f, 0f);

                if (ef.tiempoRestante < 2.5f) {
                    float fade = ef.tiempoRestante / 2.5f;
                    for (int i = 0; i < ef.materiales.size(); i++) {
                        ColorRGBA base = ef.coloresBase.get(i);
                        ef.materiales.get(i).setColor("Color", new ColorRGBA(base.r, base.g, base.b, base.a * fade));
                    }
                }
            }
        }

        // 3. Zonas incendiarias
        Iterator<ZonaFuego> itFuego = zonasFuegoActivas.iterator();
        while (itFuego.hasNext()) {
            ZonaFuego fuego = itFuego.next();
            fuego.tiempoRestante -= tpf;
            fuego.faseAnim += tpf * 14f;
            fuego.timerChispas += tpf;
            fuego.timerDano -= tpf;

            boolean apagadoPorHumo = false;
            for (EfectoVisualArea ef : efectosAreaActivos) {
                if (ef.bloqueaVision && ef.centro.distance(fuego.centro) <= ef.radio + 2.5f) {
                    apagadoPorHumo = true;
                    break;
                }
            }

            if (fuego.tiempoRestante <= 0f || apagadoPorHumo) {
                rootNode.detachChild(fuego.nodo);
                itFuego.remove();
                if (apagadoPorHumo) {
                    listener.alMostrarAviso("El humo ha extinguido el fuego", ColorRGBA.Cyan);
                }
                continue;
            }

            for (int i = 0; i < fuego.llamas.size(); i++) {
                Geometry llama = fuego.llamas.get(i);
                float escalaY = 0.75f + 0.45f * FastMath.sin(fuego.faseAnim + i * 1.3f);
                llama.setLocalScale(1f, escalaY, 1f);
            }

            if (fuego.timerChispas >= 0.08f) {
                fuego.timerChispas = 0f;
                float rx = ((float) Math.random() - 0.5f) * fuego.radio * 1.4f;
                float rz = ((float) Math.random() - 0.5f) * fuego.radio * 1.4f;
                Vector3f posChispa = fuego.centro.add(rx, 0.4f, rz);
                crearParticula(posChispa, new Vector3f(0f, 3.2f, 0f), new ColorRGBA(1f, 0.75f, 0.15f, 0.95f), -1.5f, 0.55f, 0.7f, 0.1f);
            }

            if (fuego.timerDano <= 0f) {
                fuego.timerDano = 0.35f;
                boolean quemoEnemigo = false;

                for (Bot bot : listaBots) {
                    if (bot.estaVivo() && bot.getPosicion().distance(fuego.centro) <= fuego.radio) {
                        quemoEnemigo = true;
                        listener.alDanarBot(bot, 16, "¡Enemigo eliminado por fuego! +$300", 300);
                    }
                }
                if (quemoEnemigo) {
                    listener.alMostrarHitmarker(false);
                }

                if (jugadorVivo && posJugador.distance(fuego.centro) <= fuego.radio) {
                    listener.alDanarJugador(12, "¡TE ESTAS QUEMANDO! (-12)", ColorRGBA.Orange);
                }

                for (Map.Entry<Integer, Node> entry : otrosJugadores.entrySet()) {
                    if (entry.getValue().getLocalTranslation().distance(fuego.centro) <= fuego.radio) {
                        listener.alDanarJugadorRemoto(entry.getKey(), 16);
                    }
                }
            }
        }

        // 4. Partículas dinámicas
        Iterator<ParticulaEfecto> itPart = particulasActivas.iterator();
        while (itPart.hasNext()) {
            ParticulaEfecto p = itPart.next();
            p.tiempoRestante -= tpf;
            if (p.tiempoRestante <= 0f) {
                rootNode.detachChild(p.geo);
                itPart.remove();
            } else {
                p.velocidad.y -= p.gravedad * tpf;
                p.geo.move(p.velocidad.mult(tpf));
                float prog = 1f - (p.tiempoRestante / p.duracionTotal);
                p.geo.setLocalScale(FastMath.interpolateLinear(prog, p.escalaIni, p.escalaFin));
                p.mat.setColor("Color", new ColorRGBA(p.colorBase.r, p.colorBase.g, p.colorBase.b, p.colorBase.a * (1f - prog)));
            }
        }

        // 5. Trazadoras de bala
        Iterator<Trazadora> itTraz = trazadorasActivas.iterator();
        while (itTraz.hasNext()) {
            Trazadora t = itTraz.next();
            t.tiempoRestante -= tpf;
            if (t.tiempoRestante <= 0f) {
                rootNode.detachChild(t.geometria);
                itTraz.remove();
            }
        }
    }
}