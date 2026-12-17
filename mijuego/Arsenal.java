package com.mijuego;

import com.jme3.asset.AssetManager;
import com.jme3.math.ColorRGBA;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;

public final class Arsenal {

    public static final String[] CATEGORIAS = {
        "Pistolas",
        "Nivel Medio",
        "Rifles de Asalto",
        "Francotiradores"
    };

    public static class Arma {
        public final String nombre;
        public final int precio;
        public final int categoria; // 0: Pistola, 1: Nivel Medio (SMG/Escopeta/Pesada), 2: Rifle, 3: Francotirador
        public final int cargador;
        public final float cadencia;
        public final float retroceso;
        public final int perdigones;
        public final float dispersion;
        public final int danoCabeza;
        public final int danoCuerpo;
        public final ColorRGBA colorTrazadora;
        public final float tiempoRecarga;
        public final boolean automatica;
        public final float fovZoom;

        public final int recompensaBaja;
        public final float penetracionBlindaje;
        public final float multiplicadorVelocidad;
        public final int equipoExclusivo; // 0 = Ambos, 1 = Terroristas, 2 = Antiterroristas

        public Arma(String nombre, int precio, int categoria, int cargador, float cadencia, float retroceso,
                    int perdigones, float dispersion, int danoCabeza, int danoCuerpo,
                    ColorRGBA colorTrazadora, float tiempoRecarga, boolean automatica, float fovZoom) {
            this(nombre, precio, categoria, cargador, cadencia, retroceso,
                 perdigones, dispersion, danoCabeza, danoCuerpo,
                 colorTrazadora, tiempoRecarga, automatica, fovZoom,
                 recompensaPorDefecto(categoria), 0.70f, 0.90f, 0);
        }

        public Arma(String nombre, int precio, int categoria, int cargador, float cadencia, float retroceso,
                    int perdigones, float dispersion, int danoCabeza, int danoCuerpo,
                    ColorRGBA colorTrazadora, float tiempoRecarga, boolean automatica, float fovZoom,
                    int recompensaBaja, float penetracionBlindaje, float multiplicadorVelocidad, int equipoExclusivo) {
            this.nombre = nombre;
            this.precio = Math.max(0, precio);
            this.categoria = categoria;
            this.cargador = Math.max(1, cargador);
            this.cadencia = Math.max(0.02f, cadencia);
            this.retroceso = Math.max(0f, retroceso);
            this.perdigones = Math.max(1, perdigones);
            this.dispersion = Math.max(0f, dispersion);
            this.danoCabeza = Math.max(1, danoCabeza);
            this.danoCuerpo = Math.max(1, danoCuerpo);
            this.colorTrazadora = colorTrazadora != null ? colorTrazadora : ColorRGBA.Yellow;
            this.tiempoRecarga = Math.max(0.2f, tiempoRecarga);
            this.automatica = automatica;
            this.fovZoom = fovZoom;
            this.recompensaBaja = recompensaBaja;
            this.penetracionBlindaje = Math.max(0f, Math.min(1f, penetracionBlindaje));
            this.multiplicadorVelocidad = Math.max(0.5f, Math.min(1.1f, multiplicadorVelocidad));
            this.equipoExclusivo = equipoExclusivo;
        }

        private static int recompensaPorDefecto(int cat) {
            if (cat == 1) return 600;
            if (cat == 3) return 100;
            return 300;
        }
    }

    public static final Arma[] ARSENAL = {
        // --- PISTOLAS (categoria = 0) ---
        new Arma("Glock-18",       200,  0, 20, 0.15f,  0.028f, 1, 0.016f, 68,  25, ColorRGBA.Yellow, 1.4f, false, 38f, 300, 0.47f, 0.98f, ConstantesJuego.EQUIPO_TERRORISTA),
        new Arma("USP-S",          200,  0, 12, 0.17f,  0.024f, 1, 0.010f, 78,  30, ColorRGBA.Cyan,   1.5f, false, 38f, 300, 0.52f, 0.98f, ConstantesJuego.EQUIPO_ANTITERRORISTA),
        new Arma("P250",           300,  0, 13, 0.15f,  0.036f, 1, 0.013f, 88,  34, ColorRGBA.White,  1.5f, false, 37f, 300, 0.64f, 0.96f, 0),
        new Arma("Dual Berettas",  300,  0, 30, 0.12f,  0.034f, 1, 0.020f, 76,  32, ColorRGBA.Cyan,   2.1f, false, 37f, 300, 0.50f, 0.96f, 0),
        new Arma("Tec-9",          500,  0, 18, 0.12f,  0.042f, 1, 0.017f, 92,  33, ColorRGBA.Orange, 1.6f, false, 37f, 300, 0.62f, 0.96f, ConstantesJuego.EQUIPO_TERRORISTA),
        new Arma("Five-SeveN",     500,  0, 20, 0.14f,  0.035f, 1, 0.013f, 94,  34, ColorRGBA.Cyan,   1.6f, false, 37f, 300, 0.72f, 0.96f, ConstantesJuego.EQUIPO_ANTITERRORISTA),
        new Arma("CZ75-Auto",      500,  0, 12, 0.10f,  0.044f, 1, 0.019f, 84,  31, ColorRGBA.Yellow, 2.2f, true,  37f, 300, 0.70f, 0.96f, 0),
        new Arma("Desert Eagle",   700,  0, 7,  0.32f,  0.092f, 1, 0.012f, 145, 55, ColorRGBA.Orange, 1.8f, false, 36f, 300, 0.93f, 0.92f, 0),

        // --- NIVEL MEDIO: SUBFUSILES, ESCOPETAS Y PESADAS (categoria = 1) ---
        new Arma("MAC-10",         1050, 1, 30, 0.075f, 0.036f, 1, 0.026f, 64,  25, ColorRGBA.Orange, 1.8f, true,  35f, 600, 0.58f, 0.98f, ConstantesJuego.EQUIPO_TERRORISTA),
        new Arma("UMP-45",         1200, 1, 25, 0.090f, 0.042f, 1, 0.021f, 76,  30, ColorRGBA.Yellow, 1.9f, true,  35f, 600, 0.66f, 0.95f, 0),
        new Arma("MP9",            1250, 1, 30, 0.072f, 0.030f, 1, 0.020f, 60,  23, ColorRGBA.Cyan,   1.7f, true,  35f, 600, 0.60f, 0.98f, ConstantesJuego.EQUIPO_ANTITERRORISTA),
        new Arma("MP7",            1500, 1, 30, 0.082f, 0.028f, 1, 0.018f, 68,  26, ColorRGBA.Yellow, 1.8f, true,  35f, 600, 0.64f, 0.94f, 0),
        new Arma("MP5-SD",         1500, 1, 30, 0.085f, 0.024f, 1, 0.017f, 62,  24, ColorRGBA.Cyan,   1.9f, true,  35f, 600, 0.62f, 0.95f, 0),
        new Arma("PP-Bizon",       1400, 1, 64, 0.080f, 0.029f, 1, 0.020f, 58,  22, ColorRGBA.Orange, 2.2f, true,  35f, 600, 0.57f, 0.95f, 0),
        new Arma("Nova",           1050, 1, 8,  0.82f,  0.105f, 8, 0.082f, 44,  21, ColorRGBA.Orange, 2.2f, false, 39f, 900, 0.52f, 0.90f, 0),
        new Arma("MAG-7",          1300, 1, 5,  0.80f,  0.115f, 8, 0.078f, 52,  24, ColorRGBA.Cyan,   2.1f, false, 39f, 900, 0.75f, 0.89f, ConstantesJuego.EQUIPO_ANTITERRORISTA),
        new Arma("Sawed-Off",      1100, 1, 7,  0.82f,  0.120f, 8, 0.095f, 54,  25, ColorRGBA.Orange, 2.3f, false, 40f, 900, 0.75f, 0.88f, ConstantesJuego.EQUIPO_TERRORISTA),
        new Arma("XM1014",         2000, 1, 7,  0.30f,  0.095f, 6, 0.090f, 38,  18, ColorRGBA.Orange, 2.4f, true,  38f, 900, 0.65f, 0.88f, 0),
        new Arma("P90",            2350, 1, 50, 0.070f, 0.032f, 1, 0.022f, 62,  24, ColorRGBA.Cyan,   2.5f, true,  34f, 300, 0.72f, 0.93f, 0),
        new Arma("Negev",          1700, 1, 150,0.075f, 0.048f, 1, 0.024f, 74,  28, ColorRGBA.Yellow, 3.4f, true,  33f, 300, 0.75f, 0.82f, 0),

        // --- RIFLES DE ASALTO (categoria = 2) ---
        new Arma("Galil AR",       1800, 2, 35, 0.096f, 0.044f, 1, 0.017f, 96,  31, ColorRGBA.Orange, 2.1f, true,  34f, 300, 0.72f, 0.88f, ConstantesJuego.EQUIPO_TERRORISTA),
        new Arma("FAMAS",          2050, 2, 25, 0.090f, 0.038f, 1, 0.016f, 90,  29, ColorRGBA.Yellow, 2.0f, true,  34f, 300, 0.70f, 0.89f, ConstantesJuego.EQUIPO_ANTITERRORISTA),
        new Arma("AK-47",          2700, 2, 30, 0.102f, 0.056f, 1, 0.016f, 120, 37, ColorRGBA.Orange, 2.2f, true,  33f, 300, 0.78f, 0.87f, ConstantesJuego.EQUIPO_TERRORISTA),
        new Arma("M4A1-S",         2900, 2, 25, 0.092f, 0.039f, 1, 0.012f, 102, 33, ColorRGBA.Cyan,   2.1f, true,  32f, 300, 0.72f, 0.90f, ConstantesJuego.EQUIPO_ANTITERRORISTA),
        new Arma("M4A4",           3100, 2, 30, 0.090f, 0.042f, 1, 0.014f, 100, 32, ColorRGBA.Cyan,   2.1f, true,  33f, 300, 0.70f, 0.90f, ConstantesJuego.EQUIPO_ANTITERRORISTA),
        new Arma("SG 553",         3000, 2, 30, 0.100f, 0.046f, 1, 0.011f, 114, 35, ColorRGBA.Orange, 2.2f, true,  22f, 300, 0.85f, 0.86f, ConstantesJuego.EQUIPO_TERRORISTA),
        new Arma("AUG",            3300, 2, 30, 0.090f, 0.040f, 1, 0.011f, 108, 34, ColorRGBA.Cyan,   2.1f, true,  22f, 300, 0.90f, 0.88f, ConstantesJuego.EQUIPO_ANTITERRORISTA),

        // --- FRANCOTIRADORES (categoria = 3) ---
        new Arma("SSG 08",         1700, 3, 10, 1.02f,  0.075f, 1, 0.002f, 185, 78, ColorRGBA.Green,  2.2f, false, 16f, 300, 0.85f, 0.93f, 0),
        new Arma("AWP",            4750, 3, 5,  1.32f,  0.145f, 1, 0.001f, 265, 118,ColorRGBA.Red,    2.7f, false, 12f, 100, 0.98f, 0.82f, 0)
    };

    private Arsenal() {}

    public static Arma obtenerArma(int indiceArma) {
        if (indiceArma < 0 || indiceArma >= ARSENAL.length) return null;
        return ARSENAL[indiceArma];
    }

    public static int buscarIndicePorNombre(String... candidatos) {
        if (candidatos == null) return -1;
        for (String cand : candidatos) {
            if (cand == null) continue;
            String objetivo = cand.trim().toLowerCase();
            if (objetivo.isEmpty()) continue;
            for (int i = 0; i < ARSENAL.length; i++) {
                Arma a = ARSENAL[i];
                if (a != null && a.nombre != null && a.nombre.toLowerCase().contains(objetivo)) {
                    return i;
                }
            }
        }
        return -1;
    }

    public static boolean esEscopeta(int indiceArma) {
        Arma a = obtenerArma(indiceArma);
        return a != null && a.perdigones > 1;
    }

    public static boolean esFrancotirador(int indiceArma) {
        Arma a = obtenerArma(indiceArma);
        if (a == null) return false;
        String n = a.nombre.toLowerCase();
        return a.categoria == 3 || n.contains("awp") || n.contains("ssg 08") || n.contains("scout") || n.contains("sniper");
    }

    /**
     * Regla oficial CS2: solo los 2 francotiradores (SSG 08, AWP) y los rifles con mira (AUG, SG 553)
     * permiten apuntar / hacer zoom con clic derecho.
     */
    public static boolean permiteApuntar(int indiceArma) {
        Arma a = obtenerArma(indiceArma);
        if (a == null || a.nombre == null) return false;
        String n = a.nombre.toLowerCase();
        return esFrancotirador(indiceArma) || n.contains("aug") || n.contains("sg 553");
    }

    public static int obtenerRecompensaBaja(int indiceArma) {
        Arma a = obtenerArma(indiceArma);
        return (a != null) ? a.recompensaBaja : 300;
    }

    public static boolean esArmaDeEquipo(int indiceArma, int equipo) {
        if (indiceArma < 0 || indiceArma >= ARSENAL.length) return false;
        Arma arma = ARSENAL[indiceArma];
        if (arma == null) return false;

        if (arma.nombre != null && (arma.nombre.equalsIgnoreCase("Dual Berettas")
                || arma.nombre.toLowerCase().contains("doble")
                || arma.nombre.toLowerCase().contains("beretta"))) {
            return true;
        }

        return arma.equipoExclusivo == 0 || arma.equipoExclusivo == equipo;
    }

    public static String obtenerEtiquetaFaccion(int indiceArma) {
        Arma a = obtenerArma(indiceArma);
        if (a == null) return "T / CT";
        int req = a.equipoExclusivo;
        if (req == ConstantesJuego.EQUIPO_TERRORISTA) return "SOLO T";
        if (req == ConstantesJuego.EQUIPO_ANTITERRORISTA) return "SOLO CT";
        return "T / CT";
    }

    public static ColorRGBA obtenerColorPrincipalSkin(int indiceSkin) {
        switch (indiceSkin) {
            case 1: return new ColorRGBA(0.85f, 0.25f, 0.72f, 1f);
            case 2: return new ColorRGBA(0.95f, 0.95f, 0.97f, 1f);
            case 3: return new ColorRGBA(0.12f, 0.12f, 0.14f, 1f);
            case 4: return new ColorRGBA(0.12f, 0.78f, 0.88f, 1f);
            case 5: return new ColorRGBA(0.92f, 0.93f, 0.96f, 1f);
            case 6: return new ColorRGBA(0.92f, 0.74f, 0.18f, 1f);
            default: return new ColorRGBA(0.22f, 0.24f, 0.27f, 1f);
        }
    }

    public static ColorRGBA obtenerColorSecundarioSkin(int indiceSkin) {
        switch (indiceSkin) {
            case 1: return new ColorRGBA(1.00f, 0.68f, 0.15f, 1f);
            case 2: return new ColorRGBA(0.98f, 0.45f, 0.08f, 1f);
            case 3: return new ColorRGBA(0.90f, 0.12f, 0.15f, 1f);
            case 4: return new ColorRGBA(0.92f, 0.18f, 0.65f, 1f);
            case 5: return new ColorRGBA(0.10f, 0.11f, 0.13f, 1f);
            case 6: return new ColorRGBA(0.55f, 0.40f, 0.08f, 1f);
            default: return new ColorRGBA(0.14f, 0.15f, 0.17f, 1f);
        }
    }

    public static void construirModeloPrimeraPersona(AssetManager assetManager, Node nodoArma, Geometry fogonazoArma,
                                                     int armaActual, int granadaSeleccionada) {
        construirModeloPrimeraPersona(assetManager, nodoArma, fogonazoArma, armaActual, granadaSeleccionada, 0, 0);
    }

    public static void construirModeloPrimeraPersona(AssetManager assetManager, Node nodoArma, Geometry fogonazoArma,
                                                     int armaActual, int granadaSeleccionada,
                                                     int tipoCuchillo, int indiceSkin) {
        ModelosDetallados.construirPrimeraPersona(
                assetManager, nodoArma, fogonazoArma,
                armaActual, granadaSeleccionada, tipoCuchillo, indiceSkin
        );
    }
}
