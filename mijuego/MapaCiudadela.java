package com.mijuego;

import com.jme3.asset.AssetManager;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;

/**
 * Mapa 4: Ciudadela (inspirado en Ascent / Overpass de CS2 y Valorant).
 * Cuenta con plaza central abierta con monolito, pasarela elevada con rampas,
 * callejon de A y mercado de B.
 */
public class MapaCiudadela extends MapaBase {

    private static final ColorRGBA COL_PIEDRA     = new ColorRGBA(0.32f, 0.34f, 0.38f, 1f);
    private static final ColorRGBA COL_PLAZA      = new ColorRGBA(0.46f, 0.44f, 0.40f, 1f);
    private static final ColorRGBA COL_MURO       = new ColorRGBA(0.62f, 0.56f, 0.48f, 1f);
    private static final ColorRGBA COL_ZOCALO     = new ColorRGBA(0.24f, 0.24f, 0.28f, 1f);
    private static final ColorRGBA COL_CORNISA    = new ColorRGBA(0.78f, 0.42f, 0.24f, 1f);
    private static final ColorRGBA COL_MADERA     = new ColorRGBA(0.54f, 0.34f, 0.16f, 1f);
    private static final ColorRGBA COL_ACERO      = new ColorRGBA(0.24f, 0.40f, 0.56f, 1f);
    private static final ColorRGBA COL_PUENTE     = new ColorRGBA(0.38f, 0.46f, 0.54f, 1f);

    public MapaCiudadela() {
        super("MapaCiudadela");
    }

    @Override
    public void construir(AssetManager assetManager) {
        // Suelo principal y losas de sitios A/B y Plaza Mid
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, "SueloCiu",
                new Vector3f(0f, -0.5f, 0f), new Vector3f(62f, 0.5f, 62f), COL_PIEDRA, 0, 14f));
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, "PlazaMidCiu",
                new Vector3f(0f, 0.01f, 0f), new Vector3f(14f, 0.01f, 18f), COL_PLAZA, 0, 18f));
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, "PisoCiuA",
                new Vector3f(-42f, 0.01f, -24f), new Vector3f(17f, 0.01f, 16f), COL_PLAZA, 0, 20f));
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, "PisoCiuB",
                new Vector3f(42f, 0.01f, -24f), new Vector3f(17f, 0.01f, 16f), COL_PLAZA, 0, 20f));

        // Perimetro exterior
        muro(assetManager, "Ciu_PerN", new Vector3f(0f, 3.2f, -62f), new Vector3f(62f, 3.2f, 1f));
        muro(assetManager, "Ciu_PerS", new Vector3f(0f, 3.2f,  62f), new Vector3f(62f, 3.2f, 1f));
        muro(assetManager, "Ciu_PerE", new Vector3f( 62f, 3.2f, 0f), new Vector3f(1f, 3.2f, 62f));
        muro(assetManager, "Ciu_PerO", new Vector3f(-62f, 3.2f, 0f), new Vector3f(1f, 3.2f, 62f));

        // Separadores de Spawn CT (Norte) y T (Sur)
        muro(assetManager, "Ciu_CT_1", new Vector3f(-36f, 2.6f, -45f), new Vector3f(16f, 2.6f, 1.2f));
        muro(assetManager, "Ciu_CT_2", new Vector3f( 36f, 2.6f, -45f), new Vector3f(16f, 2.6f, 1.2f));
        muro(assetManager, "Ciu_T_1",  new Vector3f(-36f, 2.6f,  45f), new Vector3f(16f, 2.6f, 1.2f));
        muro(assetManager, "Ciu_T_2",  new Vector3f( 36f, 2.6f,  45f), new Vector3f(16f, 2.6f, 1.2f));

        // Edificios laterales de A (Oeste) y B (Este)
        muro(assetManager, "Ciu_EdifA1", new Vector3f(-24f, 2.6f, 10f),  new Vector3f(2.2f, 2.6f, 22f));
        muro(assetManager, "Ciu_EdifA2", new Vector3f(-52f, 2.6f, 12f),  new Vector3f(4.0f, 2.6f, 14f));
        muro(assetManager, "Ciu_EdifB1", new Vector3f( 24f, 2.6f, 10f),  new Vector3f(2.2f, 2.6f, 22f));
        muro(assetManager, "Ciu_EdifB2", new Vector3f( 52f, 2.6f, 12f),  new Vector3f(4.0f, 2.6f, 14f));

        // Pasarela elevada central (estilo Overpass/Ascent) con rampas y barandillas
        crearPasarelaElevada(assetManager, "Ciu_PuenteMid", new Vector3f(0f, 2.8f, -14f),
                new Vector3f(12f, 0.25f, 3.5f), COL_PUENTE, COL_CORNISA, true, true);
        crearRampaX(assetManager, "Ciu_RampaO", -14f, -20f, -12f, 2.8f, 3.0f, COL_CORNISA);
        crearRampaX(assetManager, "Ciu_RampaE", -14f,  20f,  12f, 2.8f, 3.0f, COL_CORNISA);
        crearPuertaDobleZ(assetManager, "Ciu_PuertaMid", 0f, -32f, 14f, 4.2f, COL_ACERO, COL_CORNISA);

        // Monolito y coberturas de Plaza Mid
        crearBloqueCobertura(assetManager, "Ciu_Monolito", new Vector3f(0f, 1.8f, 4f), new Vector3f(2.4f, 1.8f, 2.4f), COL_ACERO);
        crearCajaMadera(assetManager, "Ciu_CajaMid1", new Vector3f(-8f, 0f, 18f), new Vector3f(2.0f, 0.95f, 1.6f), COL_MADERA);
        crearCajaMadera(assetManager, "Ciu_CajaMid2", new Vector3f( 8f, 0f, 18f), new Vector3f(2.0f, 0.95f, 1.6f), COL_MADERA);
        crearSacosArena(assetManager, "Ciu_SacosMid", new Vector3f(0f, 0f, 24f), 0f, COL_MURO);

        // Coberturas Sitio A + Heaven
        crearPasarelaElevada(assetManager, "Ciu_HeavenA", new Vector3f(-42f, 2.6f, -37f),
                new Vector3f(10f, 0.22f, 2.6f), COL_PUENTE, COL_CORNISA, false, true);
        crearRampaX(assetManager, "Ciu_RampaHeavenA", -37f, -24f, -32f, 2.6f, 2.4f, COL_CORNISA);
        crearGrupoCajasCS(assetManager, "Ciu_CajasA", new Vector3f(-42f, 0f, -24f), COL_MADERA, COL_ACERO);
        crearBloqueCobertura(assetManager, "Ciu_CobA1", new Vector3f(-33f, 1.2f, -22f), new Vector3f(2.0f, 1.2f, 2.8f), COL_ACERO);
        crearCajaMadera(assetManager, "Ciu_CobA3", new Vector3f(-51f, 0f, -14f), new Vector3f(2.2f, 0.95f, 2.2f), COL_MADERA);

        // Coberturas Sitio B + Sacos Banana
        crearGrupoCajasCS(assetManager, "Ciu_CajasB", new Vector3f( 42f, 0f, -24f), COL_MADERA, COL_ACERO);
        crearBloqueCobertura(assetManager, "Ciu_CobB1", new Vector3f( 33f, 1.2f, -22f), new Vector3f(2.0f, 1.2f, 2.8f), COL_ACERO);
        crearCajaMadera(assetManager, "Ciu_CobB3", new Vector3f( 51f, 0f, -14f), new Vector3f(2.2f, 0.95f, 2.2f), COL_MADERA);
        crearSacosArena(assetManager, "Ciu_SacosB", new Vector3f( 38f, 0f, 14f), 0.2f, COL_MURO);

        // Props y luminarias
        crearBarril(assetManager, "Ciu_Barril1", new Vector3f(-31f, 0f, -18f), COL_ACERO, COL_CORNISA);
        crearBarril(assetManager, "Ciu_Barril2", new Vector3f( 31f, 0f, -18f), COL_ACERO, COL_CORNISA);
        crearLuminariaPoste(assetManager, "Ciu_LuzMid", new Vector3f(0f, 0f, 14f), 4.6f, new ColorRGBA(1.0f, 0.84f, 0.56f, 1f));
        crearLuminariaPoste(assetManager, "Ciu_LuzA", new Vector3f(-56f, 0f, -36f), 4.6f, new ColorRGBA(1.0f, 0.72f, 0.34f, 1f));
        crearLuminariaPoste(assetManager, "Ciu_LuzB", new Vector3f( 56f, 0f, -36f), 4.6f, new ColorRGBA(0.32f, 0.88f, 1.0f, 1f));

        // Spawns
        spawnsAntiTerroristas.add(new Vector3f( 0f, 1.5f, -54f));
        spawnsAntiTerroristas.add(new Vector3f(-6f, 1.5f, -54f));
        spawnsAntiTerroristas.add(new Vector3f( 6f, 1.5f, -54f));
        spawnsAntiTerroristas.add(new Vector3f(-3f, 1.5f, -57f));
        spawnsAntiTerroristas.add(new Vector3f( 3f, 1.5f, -57f));

        spawnsTerroristas.add(new Vector3f( 0f, 1.5f, 54f));
        spawnsTerroristas.add(new Vector3f(-6f, 1.5f, 54f));
        spawnsTerroristas.add(new Vector3f( 6f, 1.5f, 54f));
        spawnsTerroristas.add(new Vector3f(-3f, 1.5f, 57f));
        spawnsTerroristas.add(new Vector3f( 3f, 1.5f, 57f));

        spawnsFFA.add(new Vector3f(-42f, 1.5f,  20f));
        spawnsFFA.add(new Vector3f( 42f, 1.5f,  20f));
        spawnsFFA.add(new Vector3f(-12f, 1.5f,   0f));
        spawnsFFA.add(new Vector3f( 12f, 1.5f,   0f));
        spawnsFFA.add(new Vector3f(  0f, 1.5f, -32f));
        spawnsFFA.add(new Vector3f(  0f, 1.5f,  32f));

        decorarZonaSpawn(assetManager, "Ciu_CT", new Vector3f(0f, 0f, -54f), new ColorRGBA(0.15f, 0.78f, 1.0f, 1f));
        decorarZonaSpawn(assetManager, "Ciu_T",  new Vector3f(0f, 0f,  54f), new ColorRGBA(1.0f, 0.45f, 0.12f, 1f));

        centroZonaA = new Vector3f(-42f, 0f, -24f);
        centroZonaB = new Vector3f( 42f, 0f, -24f);
        decorarSitioBomba(assetManager, "Ciu_A", centroZonaA, new ColorRGBA(0.95f, 0.55f, 0.12f, 1f));
        decorarSitioBomba(assetManager, "Ciu_B", centroZonaB, new ColorRGBA(0.20f, 0.55f, 0.95f, 1f));

        registrarCallout("PLAZA MID", -18f, 18f, -22f, 28f);
        registrarCallout("HEAVEN A", -54f, -28f, -41f, -33f);
        registrarCallout("MERCADO B", 25f, 59f, -41f, -8f);

        // Grafo tactico de waypoints
        int wpCT = agregarWaypoint(0f, 1.5f, -54f);
        int wpCT_O = agregarWaypoint(-16f, 1.5f, -45f);
        int wpCT_E = agregarWaypoint( 16f, 1.5f, -45f);
        int wpT = agregarWaypoint(0f, 1.5f, 54f);
        int wpT_O = agregarWaypoint(-16f, 1.5f, 45f);
        int wpT_E = agregarWaypoint( 16f, 1.5f, 45f);
        int wpMidS = agregarWaypoint(0f, 1.5f, 24f);
        int wpMidN = agregarWaypoint(0f, 1.5f, -28f);
        int wpCalleA_S = agregarWaypoint(-38f, 1.5f, 32f);
        int wpCalleA_N = agregarWaypoint(-38f, 1.5f, -4f);
        int wpCalleB_S = agregarWaypoint( 38f, 1.5f, 32f);
        int wpCalleB_N = agregarWaypoint( 38f, 1.5f, -4f);
        int wpSitioA = agregarWaypoint(-42f, 1.5f, -24f);
        int wpSitioB = agregarWaypoint( 42f, 1.5f, -24f);

        conectarWaypoints(wpCT, wpCT_O); conectarWaypoints(wpCT, wpCT_E);
        conectarWaypoints(wpCT_O, wpMidN); conectarWaypoints(wpCT_O, wpSitioA);
        conectarWaypoints(wpCT_E, wpMidN); conectarWaypoints(wpCT_E, wpSitioB);

        conectarWaypoints(wpT, wpT_O); conectarWaypoints(wpT, wpT_E);
        conectarWaypoints(wpT_O, wpMidS); conectarWaypoints(wpT_O, wpCalleA_S);
        conectarWaypoints(wpT_E, wpMidS); conectarWaypoints(wpT_E, wpCalleB_S);

        conectarWaypoints(wpMidS, wpMidN);
        conectarWaypoints(wpMidN, wpSitioA); conectarWaypoints(wpMidN, wpSitioB);

        conectarWaypoints(wpCalleA_S, wpCalleA_N); conectarWaypoints(wpCalleA_N, wpSitioA);
        conectarWaypoints(wpCalleB_S, wpCalleB_N); conectarWaypoints(wpCalleB_N, wpSitioB);

        puntosDefensaA.add(new Vector3f(-48f, 1.5f, -36f));
        puntosDefensaA.add(new Vector3f(-32f, 1.5f, -28f));
        puntosDefensaB.add(new Vector3f( 48f, 1.5f, -36f));
        puntosDefensaB.add(new Vector3f( 32f, 1.5f, -28f));
        puntosDefensaMid.add(new Vector3f(-8f, 1.5f, -22f));
        puntosDefensaMid.add(new Vector3f( 8f, 1.5f, -22f));
    }

    private void muro(AssetManager am, String nombre, Vector3f centro, Vector3f semiejes) {
        crearMuroConRelieve(am, nombre, centro, semiejes, COL_MURO, COL_ZOCALO, COL_CORNISA);
    }
}
