package com.mijuego;

import com.jme3.asset.AssetManager;
import com.jme3.bullet.BulletAppState;
import com.jme3.bullet.collision.shapes.CollisionShape;
import com.jme3.bullet.control.RigidBodyControl;
import com.jme3.bullet.util.CollisionShapeFactory;
import com.jme3.material.Material;
import com.jme3.material.RenderState.BlendMode;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.renderer.queue.RenderQueue.Bucket;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.VertexBuffer;
import com.jme3.scene.VertexBuffer.Type;
import com.jme3.scene.shape.Box;
import com.jme3.scene.shape.Cylinder;
import com.jme3.texture.Image;
import com.jme3.texture.Texture2D;
import com.jme3.texture.image.ColorSpace;
import com.jme3.util.BufferUtils;
import com.jme3.util.TangentBinormalGenerator;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;

public abstract class MapaBase {

    public static final class ZonaCallout {
        public final String nombre;
        public final float minX, maxX, minZ, maxZ;

        public ZonaCallout(String nombre, float minX, float maxX, float minZ, float maxZ) {
            this.nombre = nombre;
            this.minX = minX;
            this.maxX = maxX;
            this.minZ = minZ;
            this.maxZ = maxZ;
        }

        public boolean contiene(Vector3f p) {
            return p != null && p.x >= minX && p.x <= maxX && p.z >= minZ && p.z <= maxZ;
        }
    }

    protected Node nodoMapa;
    protected Node nodoFisico;
    protected Node nodoDecor;
    protected RigidBodyControl fisicaMapa;
    protected List<Vector3f> spawnsTerroristas = new ArrayList<>();
    protected List<Vector3f> spawnsAntiTerroristas = new ArrayList<>();
    protected List<Vector3f> spawnsFFA = new ArrayList<>();
    protected Vector3f centroZonaA = new Vector3f(20f, 0f, -20f);
    protected Vector3f centroZonaB = new Vector3f(-20f, 0f, -20f);
    protected float radioZonaBomba = 9.5f;
    protected float radioZonaCompra = 18.0f;

    protected final List<Vector3f> waypointsTacticos = new ArrayList<>();
    protected final List<List<Integer>> adyacenciaWaypoints = new ArrayList<>();
    protected final List<Vector3f> puntosDefensaA = new ArrayList<>();
    protected final List<Vector3f> puntosDefensaB = new ArrayList<>();
    protected final List<Vector3f> puntosDefensaMid = new ArrayList<>();
    protected final List<ZonaCallout> zonasCallout = new ArrayList<>();

    // Cache de materiales por instancia de mapa (reduce draw-state switches y mejora FPS)
    private final Map<String, Material> cacheMateriales = new HashMap<>();
    private final Map<String, Material> cacheUnshaded = new HashMap<>();

    // Texturas procedurales compartidas y precargadas en hilo secundario
    private static volatile boolean precargaIniciada = false;
    private static Future<Texture2D[]> futuroTexturas;
    private static Texture2D texSuelo, texSueloNorm;
    private static Texture2D texMuro, texMuroNorm;
    private static Texture2D texCobertura, texCoberturaNorm;
    private static Texture2D texMadera, texMaderaNorm;
    private static Texture2D texPiedra, texPiedraNorm;
    private static Texture2D texChapa, texChapaNorm;

    public MapaBase(String nombre) {
        this.nodoMapa = new Node(nombre);
        this.nodoFisico = new Node(nombre + "_Fisico");
        this.nodoDecor = new Node(nombre + "_DecorGrupo");
        this.nodoMapa.attachChild(this.nodoFisico);
        this.nodoMapa.attachChild(this.nodoDecor);
        iniciarPrecargaAsincrona();
    }

    public static void iniciarPrecargaAsincrona() {
        if (precargaIniciada) return;
        precargaIniciada = true;
        futuroTexturas = MotorHilosCS.enviarCalculo(() -> {
            float[][] hSuelo = generarMapaAlturaStatic(256, 0.08f, 0);
            float[][] hMuro  = generarMapaAlturaStatic(256, 0.07f, 1);
            float[][] hCob   = generarMapaAlturaStatic(256, 0.07f, 2);
            float[][] hMad   = generarMapaAlturaStatic(256, 0.07f, 3);
            float[][] hPie   = generarMapaAlturaStatic(256, 0.09f, 4);
            float[][] hCha   = generarMapaAlturaStatic(256, 0.05f, 5);
            return new Texture2D[]{
                crearTexturaDifusaStatic(hSuelo, 256), crearNormalMapStatic(hSuelo, 256, 1.8f),
                crearTexturaDifusaStatic(hMuro,  256), crearNormalMapStatic(hMuro,  256, 2.4f),
                crearTexturaDifusaStatic(hCob,   256), crearNormalMapStatic(hCob,   256, 2.6f),
                crearTexturaDifusaStatic(hMad,   256), crearNormalMapStatic(hMad,   256, 2.3f),
                crearTexturaDifusaStatic(hPie,   256), crearNormalMapStatic(hPie,   256, 2.5f),
                crearTexturaDifusaStatic(hCha,   256), crearNormalMapStatic(hCha,   256, 2.8f)
            };
        });
    }

    public abstract void construir(AssetManager assetManager);

    protected void asegurarTexturas(AssetManager assetManager) {
        if (texSuelo != null) return;
        iniciarPrecargaAsincrona();
        try {
            Texture2D[] res = futuroTexturas.get();
            if (res != null && res.length >= 12) {
                texSuelo = res[0];     texSueloNorm = res[1];
                texMuro = res[2];      texMuroNorm = res[3];
                texCobertura = res[4]; texCoberturaNorm = res[5];
                texMadera = res[6];    texMaderaNorm = res[7];
                texPiedra = res[8];    texPiedraNorm = res[9];
                texChapa = res[10];    texChapaNorm = res[11];
            }
        } catch (Exception ignored) {
        }
    }

    private static float[][] generarMapaAlturaStatic(int size, float variacion, int tipo) {
        float[][] h = new float[size][size];
        java.util.Random rng = new java.util.Random(101L + tipo * 137L);

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float ruido = (rng.nextFloat() - 0.5f) * 2f * variacion;
                float altura = 0.78f + ruido;

                if (tipo == 0) {
                    // Losas de pavimento / hormigon
                    int gx = x % 64;
                    int gy = y % 64;
                    if (gx <= 1 || gx >= 63 || gy <= 1 || gy >= 63) altura -= 0.24f;
                    else if (gx == 2 || gx == 62 || gy == 2 || gy == 62) altura -= 0.08f;
                    if ((x / 64 + y / 64) % 2 == 0) altura += 0.03f;
                } else if (tipo == 1) {
                    // Ladrillo / bloque de pared
                    int fila = y / 32;
                    int offset = (fila % 2 == 0) ? 0 : 32;
                    int gx = (x + offset) % 64;
                    int gy = y % 32;
                    if (gy <= 1 || gx <= 1) altura -= 0.26f;
                    else if (gy == 2 || gy == 31 || gx == 2 || gx == 63) altura -= 0.09f;
                } else if (tipo == 2) {
                    // Panel metalico reforzado
                    boolean marco = (x < 10 || x >= size - 10 || y < 10 || y >= size - 10);
                    boolean nervH = (y >= size / 2 - 4 && y <= size / 2 + 4);
                    if (marco) altura += 0.14f;
                    else if (nervH) altura += 0.09f;
                    if (x == 10 || x == size - 11 || y == 10 || y == size - 11) altura -= 0.18f;
                } else if (tipo == 3) {
                    // Caja de suministro de madera CS2
                    int tablon = y % 42;
                    float veta = FastMath.sin(x * 0.09f + (y / 42) * 1.3f) * 0.05f;
                    altura += veta;
                    if (tablon <= 1 || x < 10 || x >= size - 10 || y < 10 || y >= size - 10) altura -= 0.20f;
                    if (Math.abs(x - y) < 8 && x > 14 && x < size - 14) altura += 0.08f;
                } else if (tipo == 4) {
                    // Sillares grandes de piedra tallada / arenisca (Mirage / Anubis)
                    int fila = y / 64;
                    int offset = (fila % 2 == 0) ? 0 : 64;
                    int gx = (x + offset) % 128;
                    int gy = y % 64;
                    altura += FastMath.sin(x * 0.05f) * FastMath.cos(y * 0.07f) * 0.05f;
                    if (gy <= 2 || gx <= 2) altura -= 0.25f;
                    else if (gy <= 5 || gx <= 5) altura -= 0.08f;
                } else {
                    // Chapa acanalada industrial (contenedores / vagones / puertas)
                    float onda = FastMath.sin((x / 16.0f) * FastMath.TWO_PI);
                    altura = 0.72f + onda * 0.14f + ruido;
                    if (y < 8 || y >= size - 8) altura = 0.88f + ruido * 0.5f;
                }
                h[y][x] = FastMath.clamp(altura, 0.1f, 1.0f);
            }
        }
        return h;
    }

    private static Texture2D crearTexturaDifusaStatic(float[][] h, int size) {
        ByteBuffer data = BufferUtils.createByteBuffer(size * size * 4);
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int v = (int) FastMath.clamp(h[y][x] * 255f, 35f, 255f);
                data.put((byte) v).put((byte) v).put((byte) v).put((byte) 255);
            }
        }
        data.flip();
        Image img = new Image(Image.Format.RGBA8, size, size, data, ColorSpace.Linear);
        Texture2D tex = new Texture2D(img);
        tex.setWrap(Texture2D.WrapMode.Repeat);
        tex.setMagFilter(Texture2D.MagFilter.Bilinear);
        tex.setMinFilter(Texture2D.MinFilter.Trilinear);
        return tex;
    }

    private static Texture2D crearNormalMapStatic(float[][] h, int size, float fuerza) {
        ByteBuffer data = BufferUtils.createByteBuffer(size * size * 4);
        for (int y = 0; y < size; y++) {
            int ym = (y - 1 + size) % size;
            int yp = (y + 1) % size;
            for (int x = 0; x < size; x++) {
                int xm = (x - 1 + size) % size;
                int xp = (x + 1) % size;
                float dx = (h[y][xp] - h[y][xm]) * fuerza;
                float dy = (h[yp][x] - h[ym][x]) * fuerza;
                Vector3f n = new Vector3f(-dx, -dy, 1.0f).normalizeLocal();
                data.put((byte) FastMath.clamp((n.x * 0.5f + 0.5f) * 255f, 0f, 255f));
                data.put((byte) FastMath.clamp((n.y * 0.5f + 0.5f) * 255f, 0f, 255f));
                data.put((byte) FastMath.clamp((n.z * 0.5f + 0.5f) * 255f, 0f, 255f));
                data.put((byte) 255);
            }
        }
        data.flip();
        Image img = new Image(Image.Format.RGBA8, size, size, data, ColorSpace.Linear);
        Texture2D tex = new Texture2D(img);
        tex.setWrap(Texture2D.WrapMode.Repeat);
        tex.setMagFilter(Texture2D.MagFilter.Bilinear);
        tex.setMinFilter(Texture2D.MinFilter.Trilinear);
        return tex;
    }

    protected Material obtenerMaterialLighting(AssetManager assetManager, ColorRGBA color, int tipoTextura, float shininess) {
        asegurarTexturas(assetManager);
        float sh = Math.max(6f, shininess);
        String clave = tipoTextura + "|"
                + Math.round(color.r * 255f) + "_" + Math.round(color.g * 255f) + "_" + Math.round(color.b * 255f)
                + "|" + Math.round(sh);
        Material mat = cacheMateriales.get(clave);
        if (mat != null) return mat;

        mat = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
        mat.setBoolean("UseMaterialColors", true);
        mat.setColor("Diffuse", color);
        mat.setColor("Ambient", color.mult(0.52f));
        float spec = (tipoTextura == 2 || tipoTextura == 5) ? 0.34f : 0.14f;
        mat.setColor("Specular", ColorRGBA.White.mult(spec));
        mat.setFloat("Shininess", sh);

        Texture2D tex, norm;
        switch (tipoTextura) {
            case 0:  tex = texSuelo;     norm = texSueloNorm;     break;
            case 1:  tex = texMuro;      norm = texMuroNorm;      break;
            case 3:  tex = texMadera;    norm = texMaderaNorm;    break;
            case 4:  tex = texPiedra;    norm = texPiedraNorm;    break;
            case 5:  tex = texChapa;     norm = texChapaNorm;     break;
            default: tex = texCobertura; norm = texCoberturaNorm; break;
        }
        if (tex != null) mat.setTexture("DiffuseMap", tex);
        if (norm != null) mat.setTexture("NormalMap", norm);
        cacheMateriales.put(clave, mat);
        return mat;
    }

    protected Material obtenerMaterialUnshaded(AssetManager assetManager, ColorRGBA color) {
        String clave = Math.round(color.r * 255f) + "_" + Math.round(color.g * 255f)
                + "_" + Math.round(color.b * 255f) + "_" + Math.round(color.a * 255f);
        Material mat = cacheUnshaded.get(clave);
        if (mat != null) return mat;
        mat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setColor("Color", color);
        if (color.a < 0.99f) {
            mat.getAdditionalRenderState().setBlendMode(BlendMode.Alpha);
        }
        cacheUnshaded.put(clave, mat);
        return mat;
    }

    private void aplicarUVsMundo(Box caja, Vector3f posCentro, float metrosPorTile, boolean esCajaLocal) {
        if (!esCajaLocal) {
            VertexBuffer posBuf = caja.getBuffer(Type.Position);
            VertexBuffer normBuf = caja.getBuffer(Type.Normal);
            VertexBuffer uvBuf = caja.getBuffer(Type.TexCoord);
            if (posBuf != null && normBuf != null && uvBuf != null) {
                FloatBuffer p = (FloatBuffer) posBuf.getData();
                FloatBuffer n = (FloatBuffer) normBuf.getData();
                FloatBuffer uv = (FloatBuffer) uvBuf.getData();
                float inv = 1.0f / Math.max(1.0f, metrosPorTile);
                int verts = caja.getVertexCount();
                for (int i = 0; i < verts; i++) {
                    float px = p.get(i * 3) + posCentro.x;
                    float py = p.get(i * 3 + 1) + posCentro.y;
                    float pz = p.get(i * 3 + 2) + posCentro.z;
                    float nx = Math.abs(n.get(i * 3));
                    float ny = Math.abs(n.get(i * 3 + 1));
                    float nz = Math.abs(n.get(i * 3 + 2));
                    float u, v;
                    if (ny >= nx && ny >= nz) {
                        u = px * inv;
                        v = pz * inv;
                    } else if (nx >= nz) {
                        u = pz * inv;
                        v = py * inv;
                    } else {
                        u = px * inv;
                        v = py * inv;
                    }
                    uv.put(i * 2, u);
                    uv.put(i * 2 + 1, v);
                }
                uvBuf.setUpdateNeeded();
            }
        }
        try {
            TangentBinormalGenerator.generate(caja);
        } catch (Exception ignored) {
        }
    }

    protected Geometry crearBloqueTexturizado(AssetManager assetManager, String nombre, Vector3f posicion,
                                              Vector3f tamano, ColorRGBA color, int tipoTextura, float shininess) {
        Box caja = new Box(tamano.x, tamano.y, tamano.z);
        boolean local = (tipoTextura == 3);
        float metrosTile = (tipoTextura == 0) ? 5.5f : (tipoTextura == 4 ? 5.0f : (tipoTextura == 5 ? 3.5f : 4.2f));
        if (tamano.x > 0.005f && tamano.y > 0.005f && tamano.z > 0.005f) {
            aplicarUVsMundo(caja, posicion, metrosTile, local);
        }
        Geometry geo = new Geometry(nombre, caja);
        geo.setMaterial(obtenerMaterialLighting(assetManager, color, tipoTextura, shininess));
        geo.setLocalTranslation(posicion);
        return geo;
    }

    protected void adjuntarFisico(Geometry geo) {
        nodoFisico.attachChild(geo);
    }

    protected void adjuntarDecor(Geometry geo) {
        nodoDecor.attachChild(geo);
    }

    public void montarEnEscena(AssetManager assetManager, Node mundoDisparable, BulletAppState motorFisicas) {
        waypointsTacticos.clear();
        adyacenciaWaypoints.clear();
        puntosDefensaA.clear();
        puntosDefensaB.clear();
        puntosDefensaMid.clear();
        zonasCallout.clear();
        spawnsTerroristas.clear();
        spawnsAntiTerroristas.clear();
        spawnsFFA.clear();
        nodoFisico.detachAllChildren();
        nodoDecor.detachAllChildren();
        cacheMateriales.clear();
        cacheUnshaded.clear();

        construir(assetManager);

        CollisionShape formaColision = CollisionShapeFactory.createMeshShape(nodoFisico);
        fisicaMapa = new RigidBodyControl(formaColision, 0f);
        nodoMapa.addControl(fisicaMapa);

        mundoDisparable.attachChild(nodoMapa);
        motorFisicas.getPhysicsSpace().add(fisicaMapa);
    }

    public void desmontarDeEscena(Node mundoDisparable, BulletAppState motorFisicas) {
        if (fisicaMapa != null) {
            motorFisicas.getPhysicsSpace().remove(fisicaMapa);
        }
        mundoDisparable.detachChild(nodoMapa);
    }

    public Node getNodoMapa() {
        return nodoMapa;
    }

    protected void registrarCallout(String nombre, float minX, float maxX, float minZ, float maxZ) {
        zonasCallout.add(new ZonaCallout(nombre, Math.min(minX, maxX), Math.max(minX, maxX), Math.min(minZ, maxZ), Math.max(minZ, maxZ)));
    }

    public String obtenerNombreZona(Vector3f pos) {
        if (pos == null) return "";
        for (ZonaCallout z : zonasCallout) {
            if (z.contiene(pos)) return z.nombre;
        }
        if (distanciaHorizontal(pos, centroZonaA) <= radioZonaBomba + 3f) return "PUNTO A";
        if (distanciaHorizontal(pos, centroZonaB) <= radioZonaBomba + 3f) return "PUNTO B";
        return "ZONA MEDIA";
    }

    // ==================== WAYPOINTS TACTICOS PARA BOTS ====================

    protected int agregarWaypoint(float x, float y, float z) {
        int idx = waypointsTacticos.size();
        waypointsTacticos.add(new Vector3f(x, y, z));
        adyacenciaWaypoints.add(new ArrayList<Integer>());
        return idx;
    }

    protected void conectarWaypoints(int a, int b) {
        if (a < 0 || b < 0 || a >= waypointsTacticos.size() || b >= waypointsTacticos.size() || a == b) return;
        if (!adyacenciaWaypoints.get(a).contains(b)) adyacenciaWaypoints.get(a).add(b);
        if (!adyacenciaWaypoints.get(b).contains(a)) adyacenciaWaypoints.get(b).add(a);
    }

    public List<Vector3f> getWaypointsTacticos() { return waypointsTacticos; }

    public Vector3f obtenerPuntoDefensa(String zona, int indice) {
        List<Vector3f> lista = "A".equals(zona) ? puntosDefensaA : ("B".equals(zona) ? puntosDefensaB : puntosDefensaMid);
        if (lista.isEmpty()) {
            if ("A".equals(zona)) return centroZonaA.add(0f, 1.5f, 0f);
            if ("B".equals(zona)) return centroZonaB.add(0f, 1.5f, 0f);
            return new Vector3f(0f, 1.5f, 0f);
        }
        return lista.get(Math.abs(indice) % lista.size()).clone();
    }

    public List<Vector3f> calcularRutaWaypoints(Vector3f origen, Vector3f destino) {
        List<Vector3f> ruta = new ArrayList<>();
        if (destino == null) return ruta;
        if (origen == null || waypointsTacticos.isEmpty()) {
            ruta.add(destino.clone());
            return ruta;
        }

        int wpInicio = buscarWaypointMasCercano(origen);
        int wpFin = buscarWaypointMasCercano(destino);
        if (wpInicio < 0 || wpFin < 0 || wpInicio == wpFin) {
            ruta.add(destino.clone());
            return ruta;
        }

        int n = waypointsTacticos.size();
        int[] padre = new int[n];
        boolean[] visitado = new boolean[n];
        for (int i = 0; i < n; i++) padre[i] = -1;

        Queue<Integer> cola = new ArrayDeque<>();
        cola.add(wpInicio);
        visitado[wpInicio] = true;

        boolean encontrado = false;
        while (!cola.isEmpty()) {
            int actual = cola.poll();
            if (actual == wpFin) {
                encontrado = true;
                break;
            }
            for (int vec : adyacenciaWaypoints.get(actual)) {
                if (!visitado[vec]) {
                    visitado[vec] = true;
                    padre[vec] = actual;
                    cola.add(vec);
                }
            }
        }

        if (encontrado) {
            List<Vector3f> reversa = new ArrayList<>();
            int cur = wpFin;
            while (cur != -1) {
                reversa.add(waypointsTacticos.get(cur).clone());
                cur = padre[cur];
            }
            Collections.reverse(reversa);
            if (reversa.size() >= 2) {
                float d0 = distXZ(origen, reversa.get(0));
                float d1 = distXZ(origen, reversa.get(1));
                if (d1 < d0 + 2.5f) {
                    reversa.remove(0);
                }
            }
            ruta.addAll(reversa);
        }

        if (ruta.isEmpty() || distXZ(ruta.get(ruta.size() - 1), destino) > 2.2f) {
            ruta.add(destino.clone());
        }
        return ruta;
    }

    private int buscarWaypointMasCercano(Vector3f pos) {
        int mejor = -1;
        float mejorDist = Float.MAX_VALUE;
        for (int i = 0; i < waypointsTacticos.size(); i++) {
            float d = distXZ(pos, waypointsTacticos.get(i));
            if (d < mejorDist) {
                mejorDist = d;
                mejor = i;
            }
        }
        return mejor;
    }

    private float distXZ(Vector3f a, Vector3f b) {
        float dx = a.x - b.x;
        float dz = a.z - b.z;
        return (float) Math.sqrt(dx * dx + dz * dz);
    }

    // ==================== SPAWNS Y ZONAS ====================

    public Vector3f obtenerSpawnPorIndice(int equipo, int indice) {
        List<Vector3f> lista = (equipo == ConstantesJuego.EQUIPO_TERRORISTA)
                ? spawnsTerroristas : spawnsAntiTerroristas;
        if (lista.isEmpty()) return new Vector3f(0f, 2f, 0f);
        return lista.get(Math.abs(indice) % lista.size()).clone();
    }

    public Vector3f obtenerSpawnAleatorio(int equipo) {
        return obtenerSpawnPorIndice(equipo, ThreadLocalRandom.current().nextInt(100));
    }

    public Vector3f obtenerSpawnFFA() {
        if (spawnsFFA.isEmpty()) {
            return ThreadLocalRandom.current().nextBoolean()
                    ? obtenerSpawnAleatorio(ConstantesJuego.EQUIPO_TERRORISTA)
                    : obtenerSpawnAleatorio(ConstantesJuego.EQUIPO_ANTITERRORISTA);
        }
        return spawnsFFA.get(ThreadLocalRandom.current().nextInt(spawnsFFA.size())).clone();
    }

    public boolean estaEnZonaSpawn(Vector3f pos, int equipo) {
        List<Vector3f> lista = (equipo == ConstantesJuego.EQUIPO_TERRORISTA)
                ? spawnsTerroristas : spawnsAntiTerroristas;
        for (Vector3f sp : lista) {
            if (distanciaHorizontal(pos, sp) <= radioZonaCompra) {
                return true;
            }
        }
        return false;
    }

    public String obtenerSitioBombaEnPosicion(Vector3f pos) {
        if (distanciaHorizontal(pos, centroZonaA) <= radioZonaBomba) return "A";
        if (distanciaHorizontal(pos, centroZonaB) <= radioZonaBomba) return "B";
        return null;
    }

    private float distanciaHorizontal(Vector3f a, Vector3f b) {
        float dx = a.x - b.x;
        float dz = a.z - b.z;
        return (float) Math.sqrt(dx * dx + dz * dz);
    }

    // ==================== CONSTRUCTORES POR COORDENADAS EXACTAS ====================

    protected void crearSueloRect(AssetManager am, String nombre, float xMin, float xMax, float zMin, float zMax,
                                  float yTop, float espesor, ColorRGBA color, int tipoTex, float shininess) {
        float hx = Math.abs(xMax - xMin) * 0.5f;
        float hz = Math.abs(zMax - zMin) * 0.5f;
        float hy = Math.max(0.08f, espesor * 0.5f);
        Vector3f c = new Vector3f((xMin + xMax) * 0.5f, yTop - hy, (zMin + zMax) * 0.5f);
        adjuntarFisico(crearBloqueTexturizado(am, nombre, c, new Vector3f(hx, hy, hz), color, tipoTex, shininess));
    }

    protected void crearMuroRect(AssetManager am, String nombre, float xMin, float xMax, float zMin, float zMax,
                                 float yBase, float yTop, ColorRGBA colMuro, ColorRGBA colZoc, ColorRGBA colCor, int tipoTex) {
        float hx = Math.abs(xMax - xMin) * 0.5f;
        float hy = Math.abs(yTop - yBase) * 0.5f;
        float hz = Math.abs(zMax - zMin) * 0.5f;
        Vector3f c = new Vector3f((xMin + xMax) * 0.5f, (yBase + yTop) * 0.5f, (zMin + zMax) * 0.5f);
        adjuntarFisico(crearBloqueTexturizado(am, nombre, c, new Vector3f(hx, hy, hz), colMuro, tipoTex, 12f));

        // Zocalo y cornisa solo en muros grandes y siempre en nodoDecor (sin enganches ni costo fisico)
        if (Math.max(hx, hz) >= 2.0f && hy >= 1.8f) {
            if (colZoc != null) {
                adjuntarDecor(crearBloqueTexturizado(am, nombre + "_DecorZoc",
                        new Vector3f(c.x, yBase + 0.24f, c.z),
                        new Vector3f(hx + 0.06f, 0.24f, hz + 0.06f), colZoc, tipoTex, 10f));
            }
            if (colCor != null) {
                adjuntarDecor(crearBloqueTexturizado(am, nombre + "_DecorCor",
                        new Vector3f(c.x, yTop + 0.12f, c.z),
                        new Vector3f(hx + 0.10f, 0.12f, hz + 0.10f), colCor, 2, 22f));
            }
        }
    }

    protected void crearBloqueRect(AssetManager am, String nombre, float xMin, float xMax, float zMin, float zMax,
                                   float yBase, float yTop, ColorRGBA color, int tipoTex) {
        float hx = Math.abs(xMax - xMin) * 0.5f;
        float hy = Math.abs(yTop - yBase) * 0.5f;
        float hz = Math.abs(zMax - zMin) * 0.5f;
        Vector3f c = new Vector3f((xMin + xMax) * 0.5f, (yBase + yTop) * 0.5f, (zMin + zMax) * 0.5f);
        adjuntarFisico(crearBloqueTexturizado(am, nombre, c, new Vector3f(hx, hy, hz), color, tipoTex,
                tipoTex == 5 ? 26f : (tipoTex == 2 ? 24f : 14f)));
    }

    protected void crearRampaRectZ(AssetManager am, String nombre, float xMin, float xMax,
                                   float zSuelo, float zArriba, float ySuelo, float yArriba, ColorRGBA color, int tipoTex) {
        float deltaZ = zArriba - zSuelo;
        float deltaY = yArriba - ySuelo;
        float distZ = Math.abs(deltaZ);
        float largo = FastMath.sqrt(distZ * distZ + deltaY * deltaY);
        float angulo = FastMath.atan2(deltaY, distZ) * (deltaZ > 0f ? -1f : 1f);
        float halfY = 0.22f;
        float cy = (ySuelo + yArriba) * 0.5f - halfY * FastMath.cos(angulo);
        Vector3f c = new Vector3f((xMin + xMax) * 0.5f, cy, (zSuelo + zArriba) * 0.5f);
        Geometry sup = crearBloqueTexturizado(am, nombre + "_Rampa", c,
                new Vector3f(Math.abs(xMax - xMin) * 0.5f, halfY, largo * 0.5f + 0.30f), color, tipoTex, 18f);
        sup.setLocalRotation(new Quaternion().fromAngleAxis(angulo, Vector3f.UNIT_X));
        adjuntarFisico(sup);
    }

    protected void crearRampaRectX(AssetManager am, String nombre, float zMin, float zMax,
                                   float xSuelo, float xArriba, float ySuelo, float yArriba, ColorRGBA color, int tipoTex) {
        float deltaX = xArriba - xSuelo;
        float deltaY = yArriba - ySuelo;
        float distX = Math.abs(deltaX);
        float largo = FastMath.sqrt(distX * distX + deltaY * deltaY);
        float angulo = FastMath.atan2(deltaY, distX) * (deltaX > 0f ? 1f : -1f);
        float halfY = 0.22f;
        float cy = (ySuelo + yArriba) * 0.5f - halfY * FastMath.cos(angulo);
        Vector3f c = new Vector3f((xSuelo + xArriba) * 0.5f, cy, (zMin + zMax) * 0.5f);
        Geometry sup = crearBloqueTexturizado(am, nombre + "_Rampa", c,
                new Vector3f(largo * 0.5f + 0.30f, halfY, Math.abs(zMax - zMin) * 0.5f), color, tipoTex, 18f);
        sup.setLocalRotation(new Quaternion().fromAngleAxis(angulo, Vector3f.UNIT_Z));
        adjuntarFisico(sup);
    }

    protected void crearDintelRect(AssetManager am, String nombre, float xMin, float xMax, float zMin, float zMax,
                                   float yBase, float yTop, ColorRGBA color) {
        crearBloqueRect(am, nombre, xMin, xMax, zMin, zMax, yBase, yTop, color, 2);
    }

    protected void crearContenedor(AssetManager am, String nombre, float xMin, float xMax, float zMin, float zMax,
                                   float yBase, float yTop, ColorRGBA color) {
        crearBloqueRect(am, nombre, xMin, xMax, zMin, zMax, yBase, yTop, color, 5);
        float cx = (xMin + xMax) * 0.5f;
        float cz = (zMin + zMax) * 0.5f;
        float hx = Math.abs(xMax - xMin) * 0.5f;
        float hz = Math.abs(zMax - zMin) * 0.5f;
        adjuntarDecor(crearBloqueTexturizado(am, nombre + "_DecorBorde",
                new Vector3f(cx, yTop + 0.05f, cz), new Vector3f(hx + 0.04f, 0.05f, hz + 0.04f), color.mult(0.72f), 2, 26f));
    }

    protected void crearVagonTren(AssetManager am, String nombre, float xMin, float xMax, float zMin, float zMax,
                                  float yBase, ColorRGBA colCuerpo, ColorRGBA colFranja) {
        // Chasis inferior retraido + carroceria acanalada + techo
        crearBloqueRect(am, nombre + "_Chasis", xMin + 0.25f, xMax - 0.25f, zMin + 0.25f, zMax - 0.25f,
                yBase, yBase + 0.55f, new ColorRGBA(0.14f, 0.15f, 0.17f, 1f), 2);
        crearBloqueRect(am, nombre + "_Cuerpo", xMin, xMax, zMin, zMax,
                yBase + 0.55f, yBase + 3.25f, colCuerpo, 5);
        float cx = (xMin + xMax) * 0.5f;
        float cz = (zMin + zMax) * 0.5f;
        float hx = Math.abs(xMax - xMin) * 0.5f;
        float hz = Math.abs(zMax - zMin) * 0.5f;
        adjuntarDecor(crearBloqueTexturizado(am, nombre + "_DecorFranja",
                new Vector3f(cx, yBase + 1.55f, cz), new Vector3f(hx + 0.04f, 0.18f, hz + 0.04f), colFranja, 2, 24f));
        adjuntarDecor(crearBloqueTexturizado(am, nombre + "_DecorTecho",
                new Vector3f(cx, yBase + 3.35f, cz), new Vector3f(hx + 0.08f, 0.10f, hz + 0.08f), colCuerpo.mult(0.70f), 2, 22f));
    }

    protected void crearRailesX(AssetManager am, String nombre, float xMin, float xMax, float zCentro, float yNivel) {
        ColorRGBA acero = new ColorRGBA(0.32f, 0.30f, 0.28f, 1f);
        float cx = (xMin + xMax) * 0.5f;
        float hx = Math.abs(xMax - xMin) * 0.5f;
        adjuntarDecor(crearBloqueTexturizado(am, nombre + "_DecorR1",
                new Vector3f(cx, yNivel + 0.03f, zCentro - 1.1f), new Vector3f(hx, 0.03f, 0.09f), acero, 2, 30f));
        adjuntarDecor(crearBloqueTexturizado(am, nombre + "_DecorR2",
                new Vector3f(cx, yNivel + 0.03f, zCentro + 1.1f), new Vector3f(hx, 0.03f, 0.09f), acero, 2, 30f));
    }

    protected void crearAguaRect(AssetManager am, String nombre, float xMin, float xMax, float zMin, float zMax, float yNivel) {
        float hx = Math.abs(xMax - xMin) * 0.5f;
        float hz = Math.abs(zMax - zMin) * 0.5f;
        Geometry agua = new Geometry(nombre + "_DecorAgua", new Box(hx, 0.02f, hz));
        Material mat = obtenerMaterialUnshaded(am, new ColorRGBA(0.11f, 0.52f, 0.58f, 0.68f));
        agua.setMaterial(mat);
        agua.setQueueBucket(Bucket.Transparent);
        agua.setLocalTranslation((xMin + xMax) * 0.5f, yNivel, (zMin + zMax) * 0.5f);
        adjuntarDecor(agua);
    }

    protected void crearCilindroSolido(AssetManager am, String nombre, float cx, float cz, float yBase,
                                       float altura, float radio, ColorRGBA color, int tipoTex) {
        Cylinder cil = new Cylinder(2, 10, radio, altura, true);
        Geometry geo = new Geometry(nombre, cil);
        geo.setMaterial(obtenerMaterialLighting(am, color, tipoTex, 26f));
        geo.setLocalRotation(new Quaternion().fromAngleAxis(FastMath.HALF_PI, Vector3f.UNIT_X));
        geo.setLocalTranslation(cx, yBase + altura * 0.5f, cz);
        adjuntarFisico(geo);
    }

    protected void crearToldo(AssetManager am, String nombre, float xMin, float xMax, float zMin, float zMax,
                              float yAltura, ColorRGBA color) {
        float cx = (xMin + xMax) * 0.5f;
        float cz = (zMin + zMax) * 0.5f;
        float hx = Math.abs(xMax - xMin) * 0.5f;
        float hz = Math.abs(zMax - zMin) * 0.5f;
        adjuntarDecor(crearBloqueTexturizado(am, nombre + "_DecorToldo",
                new Vector3f(cx, yAltura, cz), new Vector3f(hx, 0.12f, hz), color, 2, 10f));
    }

    // ==================== HELPERS LEGACY COMPATIBLES ====================

    protected void crearMuroConRelieve(AssetManager assetManager, String nombre, Vector3f centro, Vector3f semiejes,
                                       ColorRGBA colMuro, ColorRGBA colZocalo, ColorRGBA colCornisa) {
        crearMuroRect(assetManager, nombre,
                centro.x - semiejes.x, centro.x + semiejes.x,
                centro.z - semiejes.z, centro.z + semiejes.z,
                centro.y - semiejes.y, centro.y + semiejes.y,
                colMuro, colZocalo, colCornisa, 1);
    }

    protected void crearBloqueCobertura(AssetManager assetManager, String nombre, Vector3f centro, Vector3f semiejes, ColorRGBA color) {
        adjuntarFisico(crearBloqueTexturizado(assetManager, nombre, centro, semiejes, color, 2, 24f));
        adjuntarDecor(crearBloqueTexturizado(assetManager, nombre + "_DecorTapa",
                new Vector3f(centro.x, centro.y + semiejes.y + 0.04f, centro.z),
                new Vector3f(semiejes.x + 0.04f, 0.04f, semiejes.z + 0.04f), color.mult(0.70f), 2, 30f));
    }

    protected void crearCajaMadera(AssetManager assetManager, String nombre, Vector3f posSuelo, Vector3f semiejes, ColorRGBA color) {
        Vector3f centro = new Vector3f(posSuelo.x, posSuelo.y + semiejes.y, posSuelo.z);
        adjuntarFisico(crearBloqueTexturizado(assetManager, nombre, centro, semiejes, color, 3, 14f));
    }

    protected void crearGrupoCajasCS(AssetManager assetManager, String nombre, Vector3f posSuelo, ColorRGBA colMadera, ColorRGBA colMetal) {
        crearCajaMadera(assetManager, nombre + "_Base", posSuelo, new Vector3f(1.35f, 1.05f, 1.35f), colMadera);
        crearCajaMadera(assetManager, nombre + "_Escalon", posSuelo.add(1.85f, 0f, 0.25f), new Vector3f(0.85f, 0.58f, 0.95f), colMadera.mult(0.88f));
        adjuntarFisico(crearBloqueTexturizado(assetManager, nombre + "_Sup",
                posSuelo.add(-0.20f, 2.75f, -0.10f), new Vector3f(0.85f, 0.65f, 0.85f), colMetal, 2, 24f));
    }

    protected void crearPuertaDobleZ(AssetManager assetManager, String nombre, float x, float z, float huecoTotalX,
                                     float altura, ColorRGBA colPuerta, ColorRGBA colMarco) {
        float hojaX = (huecoTotalX - 2.4f) * 0.25f;
        float sep = hojaX + 1.15f;
        crearBloqueRect(assetManager, nombre + "_HojaO", x - sep - hojaX, x - sep + hojaX, z - 0.22f, z + 0.22f, 0f, altura, colPuerta, 5);
        crearBloqueRect(assetManager, nombre + "_HojaE", x + sep - hojaX, x + sep + hojaX, z - 0.22f, z + 0.22f, 0f, altura, colPuerta, 5);
        crearDintelRect(assetManager, nombre + "_Dintel", x - huecoTotalX * 0.55f, x + huecoTotalX * 0.55f, z - 0.5f, z + 0.5f, altura, altura + 0.7f, colMarco);
    }

    protected void crearPasarelaElevada(AssetManager assetManager, String nombre, Vector3f centro, Vector3f semiejes,
                                        ColorRGBA colPiso, ColorRGBA colBarandilla, boolean barandillaNorte, boolean barandillaSur) {
        adjuntarFisico(crearBloqueTexturizado(assetManager, nombre + "_Piso", centro, semiejes, colPiso, 2, 24f));
        float topY = centro.y + semiejes.y;
        if (barandillaNorte) {
            adjuntarFisico(crearBloqueTexturizado(assetManager, nombre + "_BarN",
                    new Vector3f(centro.x, topY + 0.48f, centro.z - semiejes.z + 0.14f),
                    new Vector3f(semiejes.x, 0.48f, 0.12f), colBarandilla, 2, 26f));
        }
        if (barandillaSur) {
            adjuntarFisico(crearBloqueTexturizado(assetManager, nombre + "_BarS",
                    new Vector3f(centro.x, topY + 0.48f, centro.z + semiejes.z - 0.14f),
                    new Vector3f(semiejes.x, 0.48f, 0.12f), colBarandilla, 2, 26f));
        }
    }

    protected void crearVentanaCristal(AssetManager assetManager, String nombre, Vector3f centro, Vector3f semiejes) {
        Geometry vidrio = new Geometry(nombre + "_DecorVidrio", new Box(semiejes.x, semiejes.y, semiejes.z));
        vidrio.setMaterial(obtenerMaterialUnshaded(assetManager, new ColorRGBA(0.32f, 0.68f, 0.88f, 0.30f)));
        vidrio.setQueueBucket(Bucket.Transparent);
        vidrio.setLocalTranslation(centro);
        adjuntarDecor(vidrio);
    }

    protected void crearBarril(AssetManager assetManager, String nombre, Vector3f posSuelo, ColorRGBA colorCuerpo, ColorRGBA colorFranja) {
        Cylinder cil = new Cylinder(6, 10, 0.45f, 1.25f, true);
        Geometry barril = new Geometry(nombre, cil);
        barril.setMaterial(obtenerMaterialLighting(assetManager, colorCuerpo, 2, 30f));
        barril.setLocalRotation(new Quaternion().fromAngleAxis(FastMath.HALF_PI, Vector3f.UNIT_X));
        barril.setLocalTranslation(posSuelo.x, posSuelo.y + 0.625f, posSuelo.z);
        adjuntarFisico(barril);

        Cylinder aro = new Cylinder(2, 10, 0.47f, 0.18f, true);
        Geometry franja = new Geometry(nombre + "_Decor", aro);
        franja.setMaterial(obtenerMaterialLighting(assetManager, colorFranja, 2, 26f));
        franja.setLocalRotation(new Quaternion().fromAngleAxis(FastMath.HALF_PI, Vector3f.UNIT_X));
        franja.setLocalTranslation(posSuelo.x, posSuelo.y + 0.86f, posSuelo.z);
        adjuntarDecor(franja);
    }

    protected void crearSacosArena(AssetManager assetManager, String nombre, Vector3f posSuelo, float rotY, ColorRGBA color) {
        // 2 bloques escalonados con textura rugosa (antes 5 geos)
        Node grupo = new Node(nombre);
        grupo.attachChild(crearBloqueTexturizado(assetManager, nombre + "_Base",
                new Vector3f(0f, 0.25f, 0f), new Vector3f(1.25f, 0.25f, 0.36f), color, 4, 8f));
        grupo.attachChild(crearBloqueTexturizado(assetManager, nombre + "_Sup",
                new Vector3f(0f, 0.66f, 0f), new Vector3f(0.86f, 0.18f, 0.28f), color.mult(0.92f), 4, 8f));
        grupo.setLocalTranslation(posSuelo);
        grupo.setLocalRotation(new Quaternion().fromAngleAxis(rotY, Vector3f.UNIT_Y));
        nodoFisico.attachChild(grupo);
    }

    protected void crearLuminariaPoste(AssetManager assetManager, String nombre, Vector3f posBase, float altura, ColorRGBA colorLuz) {
        ColorRGBA metalOscuro = new ColorRGBA(0.16f, 0.19f, 0.23f, 1f);
        adjuntarDecor(crearBloqueTexturizado(assetManager, nombre + "_DecorPoste",
                new Vector3f(posBase.x, posBase.y + altura * 0.5f, posBase.z),
                new Vector3f(0.12f, altura * 0.5f, 0.12f), metalOscuro, 2, 28f));
        adjuntarDecor(crearBloqueTexturizado(assetManager, nombre + "_DecorCap",
                new Vector3f(posBase.x, posBase.y + altura + 0.08f, posBase.z),
                new Vector3f(0.42f, 0.08f, 0.42f), metalOscuro.mult(1.2f), 2, 32f));
        adjuntarDecor(crearBaliza(assetManager, nombre + "_Bombilla",
                new Vector3f(posBase.x, posBase.y + altura - 0.04f, posBase.z),
                new Vector3f(0.28f, 0.05f, 0.28f), colorLuz));
    }

    protected void crearRampaZ(AssetManager assetManager, String nombre, float x, float zSuelo, float zArriba,
                               float altura, float mitadAnchoX, ColorRGBA color) {
        crearRampaRectZ(assetManager, nombre, x - mitadAnchoX, x + mitadAnchoX, zSuelo, zArriba, 0f, altura, color, 2);
    }

    protected void crearRampaX(AssetManager assetManager, String nombre, float z, float xSuelo, float xArriba,
                               float altura, float mitadAnchoZ, ColorRGBA color) {
        crearRampaRectX(assetManager, nombre, z - mitadAnchoZ, z + mitadAnchoZ, xSuelo, xArriba, 0f, altura, color, 2);
    }

    protected void decorarZonaSpawn(AssetManager assetManager, String prefijo, Vector3f centro, ColorRGBA colorLuz) {
        float by = centro.y;
        adjuntarDecor(crearBaliza(assetManager, prefijo + "_DecorSuelo",
                new Vector3f(centro.x, by + 0.025f, centro.z), new Vector3f(8.5f, 0.015f, 5.0f),
                new ColorRGBA(colorLuz.r * 0.35f, colorLuz.g * 0.35f, colorLuz.b * 0.35f, 0.65f)));
        adjuntarDecor(crearBaliza(assetManager, prefijo + "_B1",
                new Vector3f(centro.x - 8.2f, by + 2.4f, centro.z), new Vector3f(0.26f, 0.26f, 0.26f), colorLuz));
        adjuntarDecor(crearBaliza(assetManager, prefijo + "_B2",
                new Vector3f(centro.x + 8.2f, by + 2.4f, centro.z), new Vector3f(0.26f, 0.26f, 0.26f), colorLuz));
    }

    protected void decorarSitioBomba(AssetManager assetManager, String prefijo, Vector3f centro, ColorRGBA color) {
        float r = 5.4f;
        float by = centro.y;
        adjuntarDecor(crearBaliza(assetManager, prefijo + "_DecorSuelo",
                new Vector3f(centro.x, by + 0.022f, centro.z), new Vector3f(r, 0.012f, r),
                new ColorRGBA(color.r * 0.32f, color.g * 0.32f, color.b * 0.32f, 0.58f)));
        adjuntarDecor(crearBaliza(assetManager, prefijo + "_BN", new Vector3f(centro.x, by + 0.04f, centro.z - r), new Vector3f(r + 0.18f, 0.02f, 0.18f), color));
        adjuntarDecor(crearBaliza(assetManager, prefijo + "_BS", new Vector3f(centro.x, by + 0.04f, centro.z + r), new Vector3f(r + 0.18f, 0.02f, 0.18f), color));
        adjuntarDecor(crearBaliza(assetManager, prefijo + "_BO", new Vector3f(centro.x - r, by + 0.04f, centro.z), new Vector3f(0.18f, 0.02f, r + 0.18f), color));
        adjuntarDecor(crearBaliza(assetManager, prefijo + "_BE", new Vector3f(centro.x + r, by + 0.04f, centro.z), new Vector3f(0.18f, 0.02f, r + 0.18f), color));
        adjuntarDecor(crearBaliza(assetManager, prefijo + "_Faro", new Vector3f(centro.x, by + 5.0f, centro.z), new Vector3f(0.32f, 0.32f, 0.32f), color));

        boolean esSitioA = prefijo != null && prefijo.endsWith("_A");
        if (esSitioA) {
            adjuntarDecor(crearBaliza(assetManager, prefijo + "_MarcaSitio1", new Vector3f(centro.x - 0.7f, by + 0.045f, centro.z), new Vector3f(0.22f, 0.012f, 1.4f), color));
            adjuntarDecor(crearBaliza(assetManager, prefijo + "_MarcaSitio2", new Vector3f(centro.x + 0.7f, by + 0.045f, centro.z), new Vector3f(0.22f, 0.012f, 1.4f), color));
            adjuntarDecor(crearBaliza(assetManager, prefijo + "_MarcaSitio3", new Vector3f(centro.x, by + 0.045f, centro.z - 1.25f), new Vector3f(0.85f, 0.012f, 0.22f), color));
            adjuntarDecor(crearBaliza(assetManager, prefijo + "_MarcaSitio4", new Vector3f(centro.x, by + 0.045f, centro.z + 0.1f), new Vector3f(0.75f, 0.012f, 0.20f), color));
        } else {
            adjuntarDecor(crearBaliza(assetManager, prefijo + "_MarcaSitio1", new Vector3f(centro.x - 0.7f, by + 0.045f, centro.z), new Vector3f(0.22f, 0.012f, 1.4f), color));
            adjuntarDecor(crearBaliza(assetManager, prefijo + "_MarcaSitio2", new Vector3f(centro.x + 0.65f, by + 0.045f, centro.z - 0.65f), new Vector3f(0.20f, 0.012f, 0.65f), color));
            adjuntarDecor(crearBaliza(assetManager, prefijo + "_MarcaSitio3", new Vector3f(centro.x + 0.65f, by + 0.045f, centro.z + 0.65f), new Vector3f(0.20f, 0.012f, 0.65f), color));
            adjuntarDecor(crearBaliza(assetManager, prefijo + "_MarcaSitio4", new Vector3f(centro.x, by + 0.045f, centro.z - 1.25f), new Vector3f(0.85f, 0.012f, 0.20f), color));
            adjuntarDecor(crearBaliza(assetManager, prefijo + "_MarcaSitio5", new Vector3f(centro.x, by + 0.045f, centro.z), new Vector3f(0.80f, 0.012f, 0.18f), color));
            adjuntarDecor(crearBaliza(assetManager, prefijo + "_MarcaSitio6", new Vector3f(centro.x, by + 0.045f, centro.z + 1.25f), new Vector3f(0.85f, 0.012f, 0.20f), color));
        }
    }

    protected Geometry crearBaliza(AssetManager assetManager, String nombre, Vector3f pos, Vector3f tam, ColorRGBA color) {
        Geometry geo = new Geometry(nombre, new Box(tam.x, tam.y, tam.z));
        geo.setMaterial(obtenerMaterialUnshaded(assetManager, color));
        if (color.a < 0.99f) {
            geo.setQueueBucket(Bucket.Transparent);
        }
        geo.setLocalTranslation(pos);
        return geo;
    }
}