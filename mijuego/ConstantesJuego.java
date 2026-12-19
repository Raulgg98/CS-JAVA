package com.mijuego;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.material.RenderState.BlendMode;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.shape.Box;
import com.jme3.scene.shape.Quad;
import java.util.HashMap;
import java.util.Map;

public final class ConstantesJuego {

    private static final Map<String, Material> CACHE_MATERIALES_BLOQUE = new HashMap<>();
    private static AssetManager ultimoAssetManagerMateriales;

    private ConstantesJuego() {}

    // Configuracion directa para el tunel de Portwarp (sin servidor.txt)
    public static final String IP_SERVIDOR = "06mtsv5g.free.tryportwarp.cc";
    public static final int PUERTO_SERVIDOR_LOCAL = 6143;
    public static final int PUERTO_SERVIDOR = 17347;
    public static final float TAMANO_MINIMAPA = 172f;
    public static final float MITAD_MAPA = 68f;

    public static final int INDICE_CUCHILLO = -1;
    public static final int INDICE_GRANADA = -2;

    // Bandos / Equipos
    public static final int EQUIPO_TERRORISTA = 0;
    public static final int EQUIPO_ANTITERRORISTA = 1;

    // Modo Bomba (Sitios A y B + tiempos C4)
    public static final Vector3f SITIO_A = new Vector3f(-42f, 0.05f, 0f);
    public static final Vector3f SITIO_B = new Vector3f(42f, 0.05f, 0f);
    public static final float RADIO_SITIO_BOMBA = 6.2f;
    public static final float TIEMPO_PLANTAR_C4 = 3.2f;
    public static final float TIEMPO_DESACTIVAR_C4 = 4.5f;
    public static final float TIEMPO_DETONACION_C4 = 35.0f;

    // Tipos de granadas tácticas
    public static final int GRANADA_FRAG = 0;
    public static final int GRANADA_FLASH = 1;
    public static final int GRANADA_HUMO = 2;
    public static final int GRANADA_MOLOTOV = 3;
    public static final String[] NOMBRES_GRANADAS = {"Fragmentaria", "Cegadora", "Humo", "Incendiaria"};
    public static final int[] PRECIOS_GRANADAS = {350, 250, 300, 450};

    public static final int PRECIO_BOTIQUIN = 400;
    public static final int PRECIO_BLINDAJE = 600;

    // Puntos de aparición seguros por bando
    public static final Vector3f[] SPAWNS_TERRORISTAS = {
        new Vector3f(-18f, 2.5f, 61.5f),
        new Vector3f(-10f, 2.5f, 63.0f),
        new Vector3f(-3f,  2.5f, 61.5f),
        new Vector3f(3f,   2.5f, 61.5f),
        new Vector3f(10f,  2.5f, 63.0f),
        new Vector3f(18f,  2.5f, 61.5f)
    };

    public static final Vector3f[] SPAWNS_ANTITERRORISTAS = {
        new Vector3f(-18f, 2.5f, -61.5f),
        new Vector3f(-10f, 2.5f, -63.0f),
        new Vector3f(-3f,  2.5f, -61.5f),
        new Vector3f(3f,   2.5f, -61.5f),
        new Vector3f(10f,  2.5f, -63.0f),
        new Vector3f(18f,  2.5f, -61.5f)
    };

    // Puntos distribuidos para Todos contra Todos (FFA)
    public static final Vector3f[] SPAWNS_FFA = {
        new Vector3f(-18f, 2.5f, 61.5f),
        new Vector3f(18f,  2.5f, -61.5f),
        new Vector3f(-42f, 2.5f, -22f),
        new Vector3f(-42f, 2.5f, 22f),
        new Vector3f(34f,  2.5f, -24f),
        new Vector3f(34f,  2.5f, 24f),
        new Vector3f(0f,   5.2f, -29f),
        new Vector3f(0f,   5.2f, 29f),
        new Vector3f(-22f, 2.5f, 0f),
        new Vector3f(22f,  2.5f, 0f)
    };

    public static Vector3f[] obtenerSpawnsEquipo(int equipo) {
        return (equipo == EQUIPO_TERRORISTA) ? SPAWNS_TERRORISTAS : SPAWNS_ANTITERRORISTAS;
    }

    public static Vector3f obtenerPuntoSpawnPorIndice(int equipo, int indice) {
        Vector3f[] puntos = obtenerSpawnsEquipo(equipo);
        return puntos[Math.abs(indice) % puntos.length].clone();
    }

    public static Vector3f obtenerPuntoSpawnAleatorio(int equipo) {
        Vector3f[] puntos = obtenerSpawnsEquipo(equipo);
        Vector3f base = puntos[(int) (Math.random() * puntos.length)];
        float offsetX = (float) (Math.random() * 2.0 - 1.0);
        float offsetZ = (float) (Math.random() * 1.4 - 0.7);
        return base.add(offsetX, 0f, offsetZ);
    }

    public static Vector3f obtenerPuntoSpawnFFA() {
        Vector3f base = SPAWNS_FFA[(int) (Math.random() * SPAWNS_FFA.length)];
        float offsetX = (float) (Math.random() * 2.4 - 1.2);
        float offsetZ = (float) (Math.random() * 2.4 - 1.2);
        return base.add(offsetX, 0f, offsetZ);
    }

    public static boolean estaEnZonaSpawn(Vector3f pos, int equipo) {
        if (pos == null) {
            return false;
        }
        boolean dentroX = pos.x >= -24.5f && pos.x <= 24.5f;
        boolean dentroY = pos.y >= -1.0f && pos.y <= 5.5f;
        if (!dentroX || !dentroY) {
            return false;
        }
        if (equipo == EQUIPO_TERRORISTA) {
            return pos.z >= 56.5f && pos.z <= 67.8f;
        } else {
            return pos.z >= -67.8f && pos.z <= -56.5f;
        }
    }

    public static String obtenerSitioBombaEnPosicion(Vector3f pos) {
        if (pos == null || pos.y > 4.2f) {
            return null;
        }
        float distA = (float) Math.hypot(pos.x - SITIO_A.x, pos.z - SITIO_A.z);
        if (distA <= RADIO_SITIO_BOMBA) {
            return "A";
        }
        float distB = (float) Math.hypot(pos.x - SITIO_B.x, pos.z - SITIO_B.z);
        if (distB <= RADIO_SITIO_BOMBA) {
            return "B";
        }
        return null;
    }

    public static String nombreCortoEquipo(int equipo) {
        return (equipo == EQUIPO_TERRORISTA) ? "T" : "CT";
    }

    public static String nombreCompletoEquipo(int equipo) {
        return (equipo == EQUIPO_TERRORISTA) ? "TERRORISTAS" : "ANTITERRORISTAS";
    }

    private static String claveColor(ColorRGBA color) {
        float r = (color.r == 0f) ? 0f : color.r;
        float g = (color.g == 0f) ? 0f : color.g;
        float b = (color.b == 0f) ? 0f : color.b;
        float a = (color.a == 0f) ? 0f : color.a;
        return Float.floatToIntBits(r) + ":" + Float.floatToIntBits(g) + ":"
                + Float.floatToIntBits(b) + ":" + Float.floatToIntBits(a);
    }

    public static synchronized Material obtenerMaterialBloque(AssetManager assetManager, ColorRGBA color) {
        if (assetManager != ultimoAssetManagerMateriales) {
            CACHE_MATERIALES_BLOQUE.clear();
            ultimoAssetManagerMateriales = assetManager;
        }
        String clave = claveColor(color);
        Material mat = CACHE_MATERIALES_BLOQUE.get(clave);
        if (mat == null) {
            mat = new Material(assetManager, "Common/MatDefs/Light/Lighting.j3md");
            mat.setBoolean("UseMaterialColors", true);
            mat.setColor("Diffuse", color.clone());
            mat.setColor("Ambient", color.mult(0.45f));

            // Reflejo especular muy contenido para evitar el acabado plano
            // sin convertir las superficies en plastico brillante.
            mat.setColor("Specular", new ColorRGBA(0.14f, 0.14f, 0.14f, 1f));
            mat.setFloat("Shininess", 16f);

            CACHE_MATERIALES_BLOQUE.put(clave, mat);
        }
        return mat;
    }

    public static synchronized void limpiarCacheMaterialesBloque() {
        CACHE_MATERIALES_BLOQUE.clear();
        ultimoAssetManagerMateriales = null;
    }

    public static Geometry crearBloque(AssetManager assetManager, String nombre, Vector3f posicion, Vector3f tamano, ColorRGBA color) {
        Box caja = new Box(tamano.x, tamano.y, tamano.z);
        Geometry geo = new Geometry(nombre, caja);
        geo.setMaterial(obtenerMaterialBloque(assetManager, color));
        geo.setLocalTranslation(posicion);
        return geo;
    }

    public static Geometry crearCuadroHUD(AssetManager assetManager, String nombre, float x, float y, float ancho, float alto, ColorRGBA color) {
        Geometry geo = new Geometry(nombre, new Quad(ancho, alto));
        Material mat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setColor("Color", color);
        mat.getAdditionalRenderState().setBlendMode(BlendMode.Alpha);
        geo.setMaterial(mat);
        geo.setLocalTranslation(x, y, 0f);
        return geo;
    }
}