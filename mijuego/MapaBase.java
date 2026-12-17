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
import com.jme3.scene.shape.Box;
import com.jme3.scene.shape.Cylinder;
import com.jme3.texture.Image;
import com.jme3.texture.Texture2D;
import com.jme3.texture.image.ColorSpace;
import com.jme3.util.BufferUtils;
import java.nio.ByteBuffer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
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

    // Texturas compartidas y precargadas en hilos secundarios
    private static volatile boolean precargaIniciada = false;
    private static Future<Texture2D[]> futuroTexturas;
    private static Texture2D texSuelo;
    private static Texture2D texSueloNorm;
    private static Texture2D texMuro;
    private static Texture2D texMuroNorm;
    private static Texture2D texCobertura;
    private static Texture2D texCoberturaNorm;
    private static Texture2D texMadera;
    private static Texture2D texMaderaNorm;

    public MapaBase(String nombre) {
        this.nodoMapa = new Node(nombre);
        iniciarPrecargaAsincrona();
    }

    public static void iniciarPrecargaAsincrona() {
        if (precargaIniciada) return;
        precargaIniciada = true;
        futuroTexturas = MotorHilosCS.enviarCalculo(() -> {
            float[][] hSuelo = generarMapaAlturaStatic(256, 0.08f, 0);
            float[][] hMuro = generarMapaAlturaStatic(256, 0.07f, 1);
            float[][] hCob = generarMapaAlturaStatic(256, 0.08f, 2);
            float[][] hMad = generarMapaAlturaStatic(256, 0.07f, 3);
            return new Texture2D[]{
                crearTexturaDifusaStatic(hSuelo, 256), crearNormalMapStatic(hSuelo, 256, 1.9f),
                crearTexturaDifusaStatic(hMuro, 256), crearNormalMapStatic(hMuro, 256, 2.5f),
                crearTexturaDifusaStatic(hCob, 256), crearNormalMapStatic(hCob, 256, 2.8f),
                crearTexturaDifusaStatic(hMad, 256), crearNormalMapStatic(hMad, 256, 2.4f)
            };
        });
    }

    public abstract void construir(AssetManager assetManager);

    protected void asegurarTexturas(AssetManager assetManager) {
        if (texSuelo != null) return;
        iniciarPrecargaAsincrona();
        try {
            Texture2D[] res = futuroTexturas.get();
            if (res != null && res.length >= 8) {
                texSuelo = res[0];
                texSueloNorm = res[1];
                texMuro = res[2];
                texMuroNorm = res[3];
                texCobertura = res[4];
                texCoberturaNorm = res[5];
                texMadera = res[6];
                texMaderaNorm = res[7];
            }
        } catch (Exception ignored) {
        }
    }

    private static float[][] generarMapaAlturaStatic(int size, float variacion, int tipo) {
        float[][] h = new float[size][size];
        java.util.Random rng = new java.util.Random(tipo == 0 ? 101L : (tipo == 1 ? 202L : (tipo == 2 ? 303L : 404L)));

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float ruido = (rng.nextFloat() - 0.5f) * 2f * variacion;
                float altura = 0.78f + ruido;

                if (tipo == 0) {
                    int gx = x % 64;
                    int gy = y % 64;
                    boolean junta = (gx <= 1 || gx >= 63 || gy <= 1 || gy >= 63);
                    boolean bisel = (gx == 2 || gx == 62 || gy == 2 || gy == 62);
                    if (junta) altura -= 0.24f;
                    else if (bisel) altura -= 0.09f;
                    if ((x / 64 + y / 64) % 2 == 0) altura += 0.03f;
                } else if (tipo == 1) {
                    int fila = y / 32;
                    int offset = (fila % 2 == 0) ? 0 : 32;
                    int gx = (x + offset) % 64;
                    int gy = y % 32;
                    if (gy <= 1 || gx <= 1) altura -= 0.26f;
                    else if (gy == 2 || gy == 31 || gx == 2 || gx == 63) altura -= 0.10f;
                } else if (tipo == 2) {
                    boolean marco = (x < 10 || x >= size - 10 || y < 10 || y >= size - 10);
                    boolean nervaduraH = (y >= size / 2 - 5 && y <= size / 2 + 5);
                    boolean diagonal = Math.abs(x - y) < 6;
                    if (marco) altura += 0.14f;
                    else if (nervaduraH || diagonal) altura += 0.10f;
                    if (x == 10 || x == size - 11 || y == 10 || y == size - 11) altura -= 0.18f;
                } else {
                    // Tablones de madera de caja de suministro CS2
                    int tablon = y % 42;
                    float veta = FastMath.sin(x * 0.09f + (y / 42) * 1.3f) * 0.05f;
                    altura += veta;
                    if (tablon <= 1 || x < 8 || x >= size - 8 || y < 8 || y >= size - 8) {
                        altura -= 0.20f;
                    }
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
                int v = (int) FastMath.clamp(h[y][x] * 255f, 30f, 255f);
                data.put((byte) v);
                data.put((byte) v);
                data.put((byte) v);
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
                int r = (int) FastMath.clamp((n.x * 0.5f + 0.5f) * 255f, 0f, 255f);
                int g = (int) FastMath.clamp((n.y * 0.5f + 0.5f) * 255f, 0f, 255f);
                int b = (int) FastMath.clamp((n.z * 0.5f + 0.5f) * 255f, 0f, 255f);
                data.put((byte) r);
                data.put((byte) g);
                data.put((byte) b);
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

    protected Geometry crearBloqueTexturizado(AssetManager assetManager, String nombre, Vector3f posicion,
                                              Vector3f tamano, ColorRGBA color, int tipoTextura, float shininess) {
        asegurarTexturas(assetManager);
        Box caja = new Box(tamano.x, tamano.y, tamano.z);
        Geometry geo = new Geometry(nombre, caja);
        Material mat = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
        mat.setBoolean("UseMaterialColors", true);
        mat.setColor("Diffuse", color);
        mat.setColor("Ambient", color.mult(0.50f));
        mat.setColor("Specular", ColorRGBA.White.mult(tipoTextura == 2 ? 0.34f : 0.16f));
        mat.setFloat("Shininess", Math.max(6f, shininess));

        Texture2D tex = (tipoTextura == 0) ? texSuelo : (tipoTextura == 1 ? texMuro : (tipoTextura == 3 ? texMadera : texCobertura));
        Texture2D norm = (tipoTextura == 0) ? texSueloNorm : (tipoTextura == 1 ? texMuroNorm : (tipoTextura == 3 ? texMaderaNorm : texCoberturaNorm));
        if (tex != null) mat.setTexture("DiffuseMap", tex);
        if (norm != null) mat.setTexture("NormalMap", norm);
        geo.setMaterial(mat);
        geo.setLocalTranslation(posicion);
        return geo;
    }

    public void montarEnEscena(AssetManager assetManager, Node mundoDisparable, BulletAppState motorFisicas) {
        waypointsTacticos.clear();
        adyacenciaWaypoints.clear();
        puntosDefensaA.clear();
        puntosDefensaB.clear();
        puntosDefensaMid.clear();
        zonasCallout.clear();

        construir(assetManager);

        CollisionShape formaColision = CollisionShapeFactory.createMeshShape(nodoMapa);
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
        int idx = ThreadLocalRandom.current().nextInt(100);
        return obtenerSpawnPorIndice(equipo, idx);
    }

    public Vector3f obtenerSpawnFFA() {
        if (spawnsFFA.isEmpty()) {
            return ThreadLocalRandom.current().nextBoolean()
                    ? obtenerSpawnAleatorio(ConstantesJuego.EQUIPO_TERRORISTA)
                    : obtenerSpawnAleatorio(ConstantesJuego.EQUIPO_ANTITERRORISTA);
        }
        int idx = ThreadLocalRandom.current().nextInt(spawnsFFA.size());
        return spawnsFFA.get(idx).clone();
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

    // ==================== CONSTRUCCION DE ARQUITECTURA CS2 / VALORANT ====================

    protected void crearMuroConRelieve(AssetManager assetManager, String nombre, Vector3f centro, Vector3f semiejes,
                                       ColorRGBA colMuro, ColorRGBA colZocalo, ColorRGBA colCornisa) {
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, nombre, centro, semiejes, colMuro, 1, 14f));
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, nombre + "_Zoc",
                new Vector3f(centro.x, 0.25f, centro.z),
                new Vector3f(semiejes.x + 0.08f, 0.25f, semiejes.z + 0.08f), colZocalo, 1, 10f));
        float topY = centro.y + semiejes.y;
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, nombre + "_Cor",
                new Vector3f(centro.x, topY + 0.12f, centro.z),
                new Vector3f(semiejes.x + 0.12f, 0.12f, semiejes.z + 0.12f), colCornisa, 2, 24f));
    }

    protected void crearBloqueCobertura(AssetManager assetManager, String nombre, Vector3f centro, Vector3f semiejes, ColorRGBA color) {
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, nombre, centro, semiejes, color, 2, 26f));
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, nombre + "_Tapa",
                new Vector3f(centro.x, centro.y + semiejes.y + 0.04f, centro.z),
                new Vector3f(semiejes.x + 0.05f, 0.04f, semiejes.z + 0.05f), color.mult(0.68f), 2, 32f));
    }

    protected void crearCajaMadera(AssetManager assetManager, String nombre, Vector3f posSuelo, Vector3f semiejes, ColorRGBA color) {
        Vector3f centro = new Vector3f(posSuelo.x, posSuelo.y + semiejes.y, posSuelo.z);
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, nombre, centro, semiejes, color, 3, 14f));
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, nombre + "_Tapa",
                new Vector3f(centro.x, centro.y + semiejes.y + 0.03f, centro.z),
                new Vector3f(semiejes.x + 0.03f, 0.03f, semiejes.z + 0.03f), color.mult(0.76f), 3, 18f));
    }

    /**
     * Crea un cluster de cajas CS2 (caja baja + caja alta) para ofrecer cobertura y saltos tacticos.
     */
    protected void crearGrupoCajasCS(AssetManager assetManager, String nombre, Vector3f posSuelo, ColorRGBA colMadera, ColorRGBA colMetal) {
        crearCajaMadera(assetManager, nombre + "_Base", posSuelo, new Vector3f(1.35f, 1.05f, 1.35f), colMadera);
        crearCajaMadera(assetManager, nombre + "_Escalon", posSuelo.add(1.85f, 0f, 0.25f), new Vector3f(0.85f, 0.58f, 0.95f), colMadera.mult(0.88f));
        crearBloqueCobertura(assetManager, nombre + "_Sup", posSuelo.add(-0.25f, 2.10f, -0.15f), new Vector3f(0.85f, 0.65f, 0.85f), colMetal);
    }

    /**
     * Crea puertas dobles metalicas estilo Dust2 / Cache con estrecha rendija central.
     */
    protected void crearPuertaDobleZ(AssetManager assetManager, String nombre, float x, float z, float huecoTotalX,
                                     float altura, ColorRGBA colPuerta, ColorRGBA colMarco) {
        float hojaX = (huecoTotalX - 1.2f) * 0.25f;
        float sep = hojaX + 0.55f;
        crearBloqueCobertura(assetManager, nombre + "_HojaO", new Vector3f(x - sep, altura * 0.5f, z),
                new Vector3f(hojaX, altura * 0.5f, 0.25f), colPuerta);
        crearBloqueCobertura(assetManager, nombre + "_HojaE", new Vector3f(x + sep, altura * 0.5f, z),
                new Vector3f(hojaX, altura * 0.5f, 0.25f), colPuerta);
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, nombre + "_Dintel",
                new Vector3f(x, altura + 0.35f, z), new Vector3f(huecoTotalX * 0.55f, 0.35f, 0.5f), colMarco, 2, 24f));
    }

    /**
     * Crea pasarela elevada estilo Heaven / Palace con columnas y barandilla.
     */
    protected void crearPasarelaElevada(AssetManager assetManager, String nombre, Vector3f centro, Vector3f semiejes,
                                        ColorRGBA colPiso, ColorRGBA colBarandilla, boolean barandillaNorte, boolean barandillaSur) {
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, nombre + "_Piso", centro, semiejes, colPiso, 2, 26f));
        float topY = centro.y + semiejes.y;
        if (barandillaNorte) {
            nodoMapa.attachChild(crearBloqueTexturizado(assetManager, nombre + "_BarN",
                    new Vector3f(centro.x, topY + 0.45f, centro.z - semiejes.z + 0.12f),
                    new Vector3f(semiejes.x, 0.45f, 0.10f), colBarandilla, 2, 28f));
        }
        if (barandillaSur) {
            nodoMapa.attachChild(crearBloqueTexturizado(assetManager, nombre + "_BarS",
                    new Vector3f(centro.x, topY + 0.45f, centro.z + semiejes.z - 0.12f),
                    new Vector3f(semiejes.x, 0.45f, 0.10f), colBarandilla, 2, 28f));
        }
    }

    protected void crearVentanaCristal(AssetManager assetManager, String nombre, Vector3f centro, Vector3f semiejes) {
        Geometry vidrio = new Geometry(nombre + "_DecorVidrio", new Box(semiejes.x, semiejes.y, semiejes.z));
        Material mat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setColor("Color", new ColorRGBA(0.32f, 0.68f, 0.88f, 0.34f));
        mat.getAdditionalRenderState().setBlendMode(BlendMode.Alpha);
        vidrio.setMaterial(mat);
        vidrio.setQueueBucket(Bucket.Transparent);
        vidrio.setLocalTranslation(centro);
        nodoMapa.attachChild(vidrio);
    }

    protected void crearBarril(AssetManager assetManager, String nombre, Vector3f posSuelo, ColorRGBA colorCuerpo, ColorRGBA colorFranja) {
        Cylinder cil = new Cylinder(14, 16, 0.45f, 1.25f, true);
        Geometry barril = new Geometry(nombre, cil);
        Material mat = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
        mat.setBoolean("UseMaterialColors", true);
        mat.setColor("Diffuse", colorCuerpo);
        mat.setColor("Ambient", colorCuerpo.mult(0.45f));
        mat.setColor("Specular", ColorRGBA.White.mult(0.48f));
        mat.setFloat("Shininess", 34f);
        barril.setMaterial(mat);
        barril.setLocalRotation(new Quaternion().fromAngleAxis(FastMath.HALF_PI, Vector3f.UNIT_X));
        barril.setLocalTranslation(posSuelo.x, posSuelo.y + 0.625f, posSuelo.z);
        nodoMapa.attachChild(barril);

        Cylinder aro = new Cylinder(14, 16, 0.465f, 0.18f, true);
        Geometry franja = new Geometry(nombre + "_Decor", aro);
        Material matF = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
        matF.setBoolean("UseMaterialColors", true);
        matF.setColor("Diffuse", colorFranja);
        matF.setColor("Ambient", colorFranja.mult(0.50f));
        franja.setMaterial(matF);
        franja.setLocalRotation(new Quaternion().fromAngleAxis(FastMath.HALF_PI, Vector3f.UNIT_X));
        franja.setLocalTranslation(posSuelo.x, posSuelo.y + 0.86f, posSuelo.z);
        nodoMapa.attachChild(franja);
    }

    protected void crearSacosArena(AssetManager assetManager, String nombre, Vector3f posSuelo, float rotY, ColorRGBA color) {
        Node grupo = new Node(nombre);
        for (int fila = 0; fila < 2; fila++) {
            int count = (fila == 0) ? 3 : 2;
            for (int i = 0; i < count; i++) {
                float ox = (i - (count - 1) * 0.5f) * 0.82f;
                Geometry saco = crearBloqueTexturizado(assetManager, nombre + "_Saco_" + fila + "_" + i,
                        new Vector3f(ox, 0.22f + fila * 0.36f, 0f), new Vector3f(0.38f, 0.18f, 0.26f), color, 3, 10f);
                grupo.attachChild(saco);
            }
        }
        grupo.setLocalTranslation(posSuelo);
        grupo.setLocalRotation(new Quaternion().fromAngleAxis(rotY, Vector3f.UNIT_Y));
        nodoMapa.attachChild(grupo);
    }

    protected void crearLuminariaPoste(AssetManager assetManager, String nombre, Vector3f posBase, float altura, ColorRGBA colorLuz) {
        ColorRGBA metalOscuro = new ColorRGBA(0.16f, 0.19f, 0.23f, 1f);
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, nombre + "_DecorPoste",
                new Vector3f(posBase.x, posBase.y + altura * 0.5f, posBase.z),
                new Vector3f(0.12f, altura * 0.5f, 0.12f), metalOscuro, 1, 28f));
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, nombre + "_DecorCap",
                new Vector3f(posBase.x, posBase.y + altura + 0.08f, posBase.z),
                new Vector3f(0.42f, 0.08f, 0.42f), metalOscuro.mult(1.2f), 2, 32f));
        nodoMapa.attachChild(crearBaliza(assetManager, nombre + "_Bombilla",
                new Vector3f(posBase.x, posBase.y + altura - 0.04f, posBase.z),
                new Vector3f(0.28f, 0.05f, 0.28f), colorLuz));
    }

    protected void crearRampaZ(AssetManager assetManager, String nombre, float x, float zSuelo, float zArriba,
                               float altura, float mitadAnchoX, ColorRGBA color) {
        float deltaZ = zArriba - zSuelo;
        float dist = Math.abs(deltaZ);
        float angulo = FastMath.atan2(altura, dist) * (deltaZ > 0f ? -1f : 1f);
        float largo = FastMath.sqrt(dist * dist + altura * altura);

        Geometry sup = crearBloqueTexturizado(assetManager, nombre + "_Sup",
                new Vector3f(x, altura * 0.5f, (zSuelo + zArriba) * 0.5f),
                new Vector3f(mitadAnchoX, 0.18f, largo * 0.5f + 0.25f), color, 2, 28f);
        sup.setLocalRotation(new Quaternion().fromAngleAxis(angulo, Vector3f.UNIT_X));
        nodoMapa.attachChild(sup);
    }

    protected void crearRampaX(AssetManager assetManager, String nombre, float z, float xSuelo, float xArriba,
                               float altura, float mitadAnchoZ, ColorRGBA color) {
        float deltaX = xArriba - xSuelo;
        float dist = Math.abs(deltaX);
        float angulo = FastMath.atan2(altura, dist) * (deltaX > 0f ? 1f : -1f);
        float largo = FastMath.sqrt(dist * dist + altura * altura);

        Geometry sup = crearBloqueTexturizado(assetManager, nombre + "_Sup",
                new Vector3f((xSuelo + xArriba) * 0.5f, altura * 0.5f, z),
                new Vector3f(largo * 0.5f + 0.25f, 0.18f, mitadAnchoZ), color, 2, 28f);
        sup.setLocalRotation(new Quaternion().fromAngleAxis(angulo, Vector3f.UNIT_Z));
        nodoMapa.attachChild(sup);
    }

    protected void decorarZonaSpawn(AssetManager assetManager, String prefijo, Vector3f centro, ColorRGBA colorLuz) {
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, prefijo + "_Suelo",
                new Vector3f(centro.x, 0.02f, centro.z), new Vector3f(10.0f, 0.02f, 5.5f), colorLuz.mult(0.35f), 0, 16f));
        nodoMapa.attachChild(crearBaliza(assetManager, prefijo + "_B1",
                new Vector3f(centro.x - 9.5f, 2.2f, centro.z), new Vector3f(0.28f, 0.28f, 0.28f), colorLuz));
        nodoMapa.attachChild(crearBaliza(assetManager, prefijo + "_B2",
                new Vector3f(centro.x + 9.5f, 2.2f, centro.z), new Vector3f(0.28f, 0.28f, 0.28f), colorLuz));
    }

    protected void decorarSitioBomba(AssetManager assetManager, String prefijo, Vector3f centro, ColorRGBA color) {
        float r = 5.2f;
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, prefijo + "_Suelo",
                new Vector3f(centro.x, 0.02f, centro.z), new Vector3f(r, 0.02f, r), color.mult(0.34f), 0, 20f));
        nodoMapa.attachChild(crearBaliza(assetManager, prefijo + "_BN", new Vector3f(centro.x, 0.04f, centro.z - r), new Vector3f(r + 0.2f, 0.03f, 0.2f), color));
        nodoMapa.attachChild(crearBaliza(assetManager, prefijo + "_BS", new Vector3f(centro.x, 0.04f, centro.z + r), new Vector3f(r + 0.2f, 0.03f, 0.2f), color));
        nodoMapa.attachChild(crearBaliza(assetManager, prefijo + "_BO", new Vector3f(centro.x - r, 0.04f, centro.z), new Vector3f(0.2f, 0.03f, r + 0.2f), color));
        nodoMapa.attachChild(crearBaliza(assetManager, prefijo + "_BE", new Vector3f(centro.x + r, 0.04f, centro.z), new Vector3f(0.2f, 0.03f, r + 0.2f), color));
        nodoMapa.attachChild(crearBaliza(assetManager, prefijo + "_Faro", new Vector3f(centro.x, 4.6f, centro.z), new Vector3f(0.34f, 0.34f, 0.34f), color));

        boolean esSitioA = prefijo != null && prefijo.endsWith("_A");
        if (esSitioA) {
            nodoMapa.attachChild(crearBaliza(assetManager, prefijo + "_MarcaSitio1", new Vector3f(centro.x - 0.7f, 0.045f, centro.z), new Vector3f(0.22f, 0.015f, 1.4f), color));
            nodoMapa.attachChild(crearBaliza(assetManager, prefijo + "_MarcaSitio2", new Vector3f(centro.x + 0.7f, 0.045f, centro.z), new Vector3f(0.22f, 0.015f, 1.4f), color));
            nodoMapa.attachChild(crearBaliza(assetManager, prefijo + "_MarcaSitio3", new Vector3f(centro.x, 0.045f, centro.z - 1.25f), new Vector3f(0.85f, 0.015f, 0.22f), color));
            nodoMapa.attachChild(crearBaliza(assetManager, prefijo + "_MarcaSitio4", new Vector3f(centro.x, 0.045f, centro.z + 0.1f), new Vector3f(0.75f, 0.015f, 0.20f), color));
        } else {
            nodoMapa.attachChild(crearBaliza(assetManager, prefijo + "_MarcaSitio1", new Vector3f(centro.x - 0.7f, 0.045f, centro.z), new Vector3f(0.22f, 0.015f, 1.4f), color));
            nodoMapa.attachChild(crearBaliza(assetManager, prefijo + "_MarcaSitio2", new Vector3f(centro.x + 0.65f, 0.045f, centro.z - 0.65f), new Vector3f(0.20f, 0.015f, 0.65f), color));
            nodoMapa.attachChild(crearBaliza(assetManager, prefijo + "_MarcaSitio3", new Vector3f(centro.x + 0.65f, 0.045f, centro.z + 0.65f), new Vector3f(0.20f, 0.015f, 0.65f), color));
            nodoMapa.attachChild(crearBaliza(assetManager, prefijo + "_MarcaSitio4", new Vector3f(centro.x, 0.045f, centro.z - 1.25f), new Vector3f(0.85f, 0.015f, 0.20f), color));
            nodoMapa.attachChild(crearBaliza(assetManager, prefijo + "_MarcaSitio5", new Vector3f(centro.x, 0.045f, centro.z), new Vector3f(0.80f, 0.015f, 0.18f), color));
            nodoMapa.attachChild(crearBaliza(assetManager, prefijo + "_MarcaSitio6", new Vector3f(centro.x, 0.045f, centro.z + 1.25f), new Vector3f(0.85f, 0.015f, 0.20f), color));
        }
    }

    protected Geometry crearBaliza(AssetManager assetManager, String nombre, Vector3f pos, Vector3f tam, ColorRGBA color) {
        Geometry geo = new Geometry(nombre, new Box(tam.x, tam.y, tam.z));
        Material mat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setColor("Color", color);
        geo.setMaterial(mat);
        geo.setLocalTranslation(pos);
        return geo;
    }
}
