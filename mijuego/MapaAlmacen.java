package com.mijuego;

import com.jme3.asset.AssetManager;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;

public class MapaAlmacen extends MapaBase {

    private static final ColorRGBA COL_ASFALTO    = new ColorRGBA(0.20f, 0.22f, 0.25f, 1f);
    private static final ColorRGBA COL_HORMIGON   = new ColorRGBA(0.30f, 0.32f, 0.36f, 1f);
    private static final ColorRGBA COL_MURO       = new ColorRGBA(0.52f, 0.56f, 0.62f, 1f);
    private static final ColorRGBA COL_ZOCALO     = new ColorRGBA(0.22f, 0.24f, 0.28f, 1f);
    private static final ColorRGBA COL_CORNISA    = new ColorRGBA(0.70f, 0.74f, 0.80f, 1f);
    private static final ColorRGBA COL_CONT_ROJO  = new ColorRGBA(0.72f, 0.24f, 0.22f, 1f);
    private static final ColorRGBA COL_CONT_AZUL  = new ColorRGBA(0.22f, 0.44f, 0.72f, 1f);
    private static final ColorRGBA COL_CONT_OCRE  = new ColorRGBA(0.78f, 0.56f, 0.18f, 1f);
    private static final ColorRGBA COL_CONT_VERDE = new ColorRGBA(0.24f, 0.52f, 0.36f, 1f);
    private static final ColorRGBA COL_MADERA     = new ColorRGBA(0.64f, 0.42f, 0.21f, 1f);
    private static final ColorRGBA COL_PASARELA   = new ColorRGBA(0.18f, 0.60f, 0.58f, 1f);

    public MapaAlmacen() {
        super("MapaAlmacen");
    }

    @Override
    public void construir(AssetManager assetManager) {
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, "SueloAlm",
                new Vector3f(0f, -0.5f, 0f), new Vector3f(65f, 0.5f, 65f), COL_ASFALTO, 0, 14f));
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, "LosaAlmA",
                new Vector3f(-44f, 0.01f, -24f), new Vector3f(19f, 0.01f, 18f), COL_HORMIGON, 0, 18f));
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, "LosaAlmB",
                new Vector3f(44f, 0.01f, -24f), new Vector3f(19f, 0.01f, 18f), COL_HORMIGON, 0, 18f));

        muro(assetManager, "Alm_PerN", new Vector3f(0f, 3.0f, -65f), new Vector3f(65f, 3.0f, 1f));
        muro(assetManager, "Alm_PerS", new Vector3f(0f, 3.0f,  65f), new Vector3f(65f, 3.0f, 1f));
        muro(assetManager, "Alm_PerE", new Vector3f( 65f, 3.0f, 0f), new Vector3f(1f, 3.0f, 65f));
        muro(assetManager, "Alm_PerO", new Vector3f(-65f, 3.0f, 0f), new Vector3f(1f, 3.0f, 65f));

        muro(assetManager, "Alm_CT_Par", new Vector3f(0f, 2.5f, -45f), new Vector3f(26f, 2.5f, 1.2f));
        muro(assetManager, "Alm_T_Par",  new Vector3f(0f, 2.5f,  45f), new Vector3f(26f, 2.5f, 1.2f));

        muro(assetManager, "Alm_Oeste_Sep", new Vector3f(-23f, 2.5f, 4f), new Vector3f(1.2f, 2.5f, 30f));
        crearBloqueCobertura(assetManager, "ContO_1", new Vector3f(-46f, 1.6f, 24f),  new Vector3f(10f, 1.6f, 3.2f), COL_CONT_ROJO);
        crearBloqueCobertura(assetManager, "ContO_2", new Vector3f(-42f, 1.6f, 6f),   new Vector3f(3.2f, 1.6f, 9.0f), COL_CONT_AZUL);
        crearBloqueCobertura(assetManager, "ContO_3", new Vector3f(-53f, 1.6f, -4f),  new Vector3f(3.2f, 1.6f, 8.0f), COL_CONT_OCRE);

        muro(assetManager, "Alm_Este_Sep",  new Vector3f( 23f, 2.5f, 4f), new Vector3f(1.2f, 2.5f, 30f));
        crearBloqueCobertura(assetManager, "ContE_1", new Vector3f( 46f, 1.6f, 24f),  new Vector3f(10f, 1.6f, 3.2f), COL_CONT_VERDE);
        crearBloqueCobertura(assetManager, "ContE_2", new Vector3f( 38f, 1.6f, 6f),   new Vector3f(3.2f, 1.6f, 9.0f), COL_CONT_ROJO);

        crearPasarelaElevada(assetManager, "PasarelaAlmB", new Vector3f(59f, 3.2f, -12f),
                new Vector3f(5f, 0.25f, 24f), COL_PASARELA, COL_CORNISA, false, false);
        crearRampaZ(assetManager, "RampaAlmB", 59f, 24f, 12f, 3.2f, 3.5f, COL_CORNISA);
        crearPuertaDobleZ(assetManager, "Alm_PuertasMid", 0f, 0f, 12f, 4.0f, COL_CONT_AZUL, COL_CORNISA);

        muro(assetManager, "Oficina_NO", new Vector3f(-10f, 2.5f, -16f), new Vector3f(5f, 2.5f, 8f));
        muro(assetManager, "Oficina_NE", new Vector3f( 10f, 2.5f, -16f), new Vector3f(5f, 2.5f, 8f));
        muro(assetManager, "Oficina_SO", new Vector3f(-10f, 2.5f,  16f), new Vector3f(5f, 2.5f, 8f));
        muro(assetManager, "Oficina_SE", new Vector3f( 10f, 2.5f,  16f), new Vector3f(5f, 2.5f, 8f));
        crearBloqueCobertura(assetManager, "CajaMidAlm1", new Vector3f(0f, 0.9f, -28f), new Vector3f(2.5f, 0.9f, 1.8f), COL_MADERA);
        crearBloqueCobertura(assetManager, "CajaMidAlm2", new Vector3f(0f, 0.9f,  28f), new Vector3f(2.5f, 0.9f, 1.8f), COL_MADERA);

        crearGrupoCajasCS(assetManager, "Alm_CajasA", new Vector3f(-44f, 0f, -24f), COL_MADERA, COL_CONT_AZUL);
        crearBloqueCobertura(assetManager, "ContSitioA1", new Vector3f(-34f, 1.6f, -26f), new Vector3f(3.0f, 1.6f, 6.0f), COL_CONT_AZUL);
        crearCajaMadera(assetManager, "CajaSitioA1", new Vector3f(-53f, 0f, -20f), new Vector3f(2.4f, 0.95f, 2.4f), COL_MADERA);
        crearBloqueCobertura(assetManager, "CajaSitioA2", new Vector3f(-44f, 0.9f, -36f), new Vector3f(3.2f, 0.9f, 2.0f), COL_CONT_OCRE);
        crearSacosArena(assetManager, "Alm_SacosA", new Vector3f(-33f, 0f, -36f), 0.4f, COL_HORMIGON);

        crearGrupoCajasCS(assetManager, "Alm_CajasB", new Vector3f( 44f, 0f, -24f), COL_MADERA, COL_CONT_VERDE);
        crearBloqueCobertura(assetManager, "ContSitioB1", new Vector3f( 34f, 1.6f, -26f), new Vector3f(3.0f, 1.6f, 6.0f), COL_CONT_VERDE);
        crearCajaMadera(assetManager, "CajaSitioB1", new Vector3f( 50f, 0f, -16f), new Vector3f(2.4f, 0.95f, 2.4f), COL_MADERA);
        crearBloqueCobertura(assetManager, "CajaSitioB2", new Vector3f( 42f, 0.9f, -36f), new Vector3f(3.2f, 0.9f, 2.0f), COL_CONT_ROJO);
        crearSacosArena(assetManager, "Alm_SacosB", new Vector3f( 33f, 0f, -36f), -0.4f, COL_HORMIGON);

        spawnsAntiTerroristas.add(new Vector3f( 0f, 1.5f, -55f));
        spawnsAntiTerroristas.add(new Vector3f(-5f, 1.5f, -55f));
        spawnsAntiTerroristas.add(new Vector3f( 5f, 1.5f, -55f));
        spawnsAntiTerroristas.add(new Vector3f(-3f, 1.5f, -58f));
        spawnsAntiTerroristas.add(new Vector3f( 3f, 1.5f, -58f));

        spawnsTerroristas.add(new Vector3f( 0f, 1.5f, 55f));
        spawnsTerroristas.add(new Vector3f(-5f, 1.5f, 55f));
        spawnsTerroristas.add(new Vector3f( 5f, 1.5f, 55f));
        spawnsTerroristas.add(new Vector3f(-3f, 1.5f, 58f));
        spawnsTerroristas.add(new Vector3f( 3f, 1.5f, 58f));

        spawnsFFA.add(new Vector3f(-60f, 1.5f,   4f));
        spawnsFFA.add(new Vector3f(-31f, 1.5f,   6f));
        spawnsFFA.add(new Vector3f( 50f, 1.5f,   6f));
        spawnsFFA.add(new Vector3f( 30f, 1.5f,   6f));
        spawnsFFA.add(new Vector3f(  0f, 1.5f,   0f));
        spawnsFFA.add(new Vector3f(-18f, 1.5f,   0f));
        spawnsFFA.add(new Vector3f( 18f, 1.5f,   0f));
        spawnsFFA.add(new Vector3f(-23f, 1.5f, -34f));
        spawnsFFA.add(new Vector3f( 23f, 1.5f, -34f));

        decorarZonaSpawn(assetManager, "Alm_CT", new Vector3f(0f, 0f, -55f), new ColorRGBA(0.15f, 0.78f, 1.0f, 1f));
        decorarZonaSpawn(assetManager, "Alm_T",  new Vector3f(0f, 0f,  55f), new ColorRGBA(1.0f, 0.45f, 0.12f, 1f));

        centroZonaA = new Vector3f(-44f, 0f, -24f);
        centroZonaB = new Vector3f( 44f, 0f, -24f);
        decorarSitioBomba(assetManager, "Alm_A", centroZonaA, new ColorRGBA(0.95f, 0.55f, 0.12f, 1f));
        decorarSitioBomba(assetManager, "Alm_B", centroZonaB, new ColorRGBA(0.20f, 0.55f, 0.95f, 1f));

        registrarCallout("PASARELA B", 53f, 65f, -38f, 24f);
        registrarCallout("ZONA CARGA A", -63f, -25f, -42f, -6f);
        registrarCallout("ZONA CARGA B", 25f, 63f, -42f, -6f);
        registrarCallout("OFICINAS MID", -16f, 16f, -24f, 24f);

        // Props industriales y luminarias del almacen
        crearBarril(assetManager, "Alm_Barril1", new Vector3f(-56f, 0f, -28f), COL_CONT_ROJO, COL_CONT_OCRE);
        crearBarril(assetManager, "Alm_Barril2", new Vector3f( 55f, 0f, -28f), COL_CONT_VERDE, COL_CONT_OCRE);
        crearBarril(assetManager, "Alm_Barril3", new Vector3f(-3.5f, 0f, 0f), COL_CONT_AZUL, COL_CORNISA);
        crearBarril(assetManager, "Alm_Barril4", new Vector3f( 3.5f, 0f, 0f), COL_CONT_AZUL, COL_CORNISA);

        crearLuminariaPoste(assetManager, "Alm_LuzA", new Vector3f(-58f, 0f, -38f), 4.8f, new ColorRGBA(1.0f, 0.72f, 0.30f, 1f));
        crearLuminariaPoste(assetManager, "Alm_LuzB", new Vector3f( 58f, 0f, -38f), 4.8f, new ColorRGBA(1.0f, 0.72f, 0.30f, 1f));
        crearLuminariaPoste(assetManager, "Alm_LuzMid", new Vector3f( 0f, 0f, 0f), 5.0f, new ColorRGBA(0.84f, 0.92f, 1.0f, 1f));

        // Grafo tactico de waypoints
        int wpCT = agregarWaypoint(0f, 1.5f, -55f);       // 0
        int wpCT_O = agregarWaypoint(-34f, 1.5f, -45f);   // 1
        int wpCT_E = agregarWaypoint(34f, 1.5f, -45f);    // 2
        int wpT = agregarWaypoint(0f, 1.5f, 55f);         // 3
        int wpT_O = agregarWaypoint(-34f, 1.5f, 45f);     // 4
        int wpT_E = agregarWaypoint(34f, 1.5f, 45f);      // 5
        int wpMidS = agregarWaypoint(0f, 1.5f, 34f);      // 6
        int wpMidC = agregarWaypoint(0f, 1.5f, 0f);       // 7
        int wpMidN = agregarWaypoint(0f, 1.5f, -34f);     // 8
        int wpO_ExtS = agregarWaypoint(-59f, 1.5f, 34f);  // 9
        int wpO_ExtN = agregarWaypoint(-59f, 1.5f, -4f);  // 10
        int wpO_IntS = agregarWaypoint(-30f, 1.5f, 32f);  // 11
        int wpO_IntN = agregarWaypoint(-30f, 1.5f, -4f);  // 12
        int wpE_ExtS = agregarWaypoint(50f, 1.5f, 34f);   // 13
        int wpE_ExtN = agregarWaypoint(50f, 1.5f, -4f);   // 14
        int wpE_IntS = agregarWaypoint(30f, 1.5f, 32f);   // 15
        int wpE_IntN = agregarWaypoint(30f, 1.5f, -4f);   // 16
        int wpSitioA = agregarWaypoint(-44f, 1.5f, -24f); // 17
        int wpSitioB = agregarWaypoint(44f, 1.5f, -24f);  // 18

        conectarWaypoints(wpCT, wpCT_O); conectarWaypoints(wpCT, wpCT_E);
        conectarWaypoints(wpCT_O, wpMidN); conectarWaypoints(wpCT_O, wpSitioA);
        conectarWaypoints(wpCT_E, wpMidN); conectarWaypoints(wpCT_E, wpSitioB);

        conectarWaypoints(wpT, wpT_O); conectarWaypoints(wpT, wpT_E);
        conectarWaypoints(wpT_O, wpMidS); conectarWaypoints(wpT_O, wpO_IntS); conectarWaypoints(wpT_O, wpO_ExtS);
        conectarWaypoints(wpT_E, wpMidS); conectarWaypoints(wpT_E, wpE_IntS); conectarWaypoints(wpT_E, wpE_ExtS);

        conectarWaypoints(wpMidS, wpMidC); conectarWaypoints(wpMidC, wpMidN);
        conectarWaypoints(wpMidN, wpSitioA); conectarWaypoints(wpMidN, wpSitioB);
        conectarWaypoints(wpMidC, wpO_IntN); conectarWaypoints(wpMidC, wpE_IntN);

        conectarWaypoints(wpO_ExtS, wpO_ExtN); conectarWaypoints(wpO_ExtN, wpSitioA);
        conectarWaypoints(wpO_IntS, wpO_IntN); conectarWaypoints(wpO_IntN, wpSitioA);

        conectarWaypoints(wpE_ExtS, wpE_ExtN); conectarWaypoints(wpE_ExtN, wpSitioB);
        conectarWaypoints(wpE_IntS, wpE_IntN); conectarWaypoints(wpE_IntN, wpSitioB);

        puntosDefensaA.add(new Vector3f(-54f, 1.5f, -32f));
        puntosDefensaA.add(new Vector3f(-32f, 1.5f, -34f));
        puntosDefensaA.add(new Vector3f(-44f, 1.5f, -39f));
        puntosDefensaB.add(new Vector3f(52f, 1.5f, -32f));
        puntosDefensaB.add(new Vector3f(31f, 1.5f, -34f));
        puntosDefensaB.add(new Vector3f(44f, 1.5f, -39f));
        puntosDefensaMid.add(new Vector3f(-4f, 1.5f, -24f));
        puntosDefensaMid.add(new Vector3f(4f, 1.5f, -24f));
        puntosDefensaMid.add(new Vector3f(0f, 1.5f, -34f));
    }

    private void muro(AssetManager am, String nombre, Vector3f centro, Vector3f semiejes) {
        crearMuroConRelieve(am, nombre, centro, semiejes, COL_MURO, COL_ZOCALO, COL_CORNISA);
    }
}
