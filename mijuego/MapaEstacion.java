package com.mijuego;

import com.jme3.asset.AssetManager;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;

/**
 * Mapa 5: Estacion Central (inspirado en CS2 Cache / Train):
 * - Nave central de carga con puente sniper elevado y dos rampas
 * - Almacen A con montacargas y contenedores apilados
 * - Sala de Generadores B con puertas dobles y cobertura industrial
 */
public class MapaEstacion extends MapaBase {

    private static final ColorRGBA COL_SUELO     = new ColorRGBA(0.22f, 0.24f, 0.27f, 1f);
    private static final ColorRGBA COL_ANDEN     = new ColorRGBA(0.32f, 0.34f, 0.37f, 1f);
    private static final ColorRGBA COL_MURO      = new ColorRGBA(0.50f, 0.52f, 0.56f, 1f);
    private static final ColorRGBA COL_ZOCALO    = new ColorRGBA(0.18f, 0.20f, 0.24f, 1f);
    private static final ColorRGBA COL_CORNISA   = new ColorRGBA(0.84f, 0.56f, 0.18f, 1f);
    private static final ColorRGBA COL_VAGON     = new ColorRGBA(0.22f, 0.44f, 0.62f, 1f);
    private static final ColorRGBA COL_VAGON_R   = new ColorRGBA(0.68f, 0.24f, 0.22f, 1f);
    private static final ColorRGBA COL_MADERA    = new ColorRGBA(0.58f, 0.38f, 0.18f, 1f);
    private static final ColorRGBA COL_PUENTE    = new ColorRGBA(0.34f, 0.38f, 0.44f, 1f);

    public MapaEstacion() {
        super("MapaEstacion");
    }

    @Override
    public void construir(AssetManager assetManager) {
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, "SueloEst",
                new Vector3f(0f, -0.5f, 0f), new Vector3f(62f, 0.5f, 62f), COL_SUELO, 0, 14f));
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, "AndenEstA",
                new Vector3f(-42f, 0.01f, -24f), new Vector3f(18f, 0.01f, 17f), COL_ANDEN, 0, 18f));
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, "AndenEstB",
                new Vector3f( 42f, 0.01f, -24f), new Vector3f(18f, 0.01f, 17f), COL_ANDEN, 0, 18f));

        // Perimetro
        muro(assetManager, "Est_PerN", new Vector3f(0f, 3.3f, -62f), new Vector3f(62f, 3.3f, 1f));
        muro(assetManager, "Est_PerS", new Vector3f(0f, 3.3f,  62f), new Vector3f(62f, 3.3f, 1f));
        muro(assetManager, "Est_PerE", new Vector3f( 62f, 3.3f, 0f), new Vector3f(1f, 3.3f, 62f));
        muro(assetManager, "Est_PerO", new Vector3f(-62f, 3.3f, 0f), new Vector3f(1f, 3.3f, 62f));

        // Muros Spawn
        muro(assetManager, "Est_CT_1", new Vector3f(-34f, 2.6f, -45f), new Vector3f(16f, 2.6f, 1.2f));
        muro(assetManager, "Est_CT_2", new Vector3f( 34f, 2.6f, -45f), new Vector3f(16f, 2.6f, 1.2f));
        muro(assetManager, "Est_T_1",  new Vector3f(-34f, 2.6f,  45f), new Vector3f(16f, 2.6f, 1.2f));
        muro(assetManager, "Est_T_2",  new Vector3f( 34f, 2.6f,  45f), new Vector3f(16f, 2.6f, 1.2f));

        // Divisiones de carriles + Puertas dobles en Mid
        muro(assetManager, "Est_SepA", new Vector3f(-22f, 2.6f, 6f), new Vector3f(1.2f, 2.6f, 24f));
        muro(assetManager, "Est_SepB", new Vector3f( 22f, 2.6f, 6f), new Vector3f(1.2f, 2.6f, 24f));
        crearPuertaDobleZ(assetManager, "Est_PuertasMid", 0f, 8f, 16f, 4.2f, COL_VAGON, COL_CORNISA);

        // Puente central elevado estilo Cache/Train (Heaven Mid)
        crearPasarelaElevada(assetManager, "Est_PuenteMid", new Vector3f(0f, 2.9f, -18f),
                new Vector3f(11f, 0.24f, 3.2f), COL_PUENTE, COL_CORNISA, true, true);
        crearRampaX(assetManager, "Est_RampaO", -18f, -19f, -11f, 2.9f, 2.4f, COL_CORNISA);
        crearRampaX(assetManager, "Est_RampaE", -18f,  19f,  11f, 2.9f, 2.4f, COL_CORNISA);

        // Vagones / Contenedores ferroviarios en A y B (estilo de_train)
        crearBloqueCobertura(assetManager, "Est_VagonA1", new Vector3f(-42f, 1.65f, -24f), new Vector3f(3.0f, 1.65f, 8.0f), COL_VAGON);
        crearGrupoCajasCS(assetManager, "Est_CajasA", new Vector3f(-52f, 0f, -16f), COL_MADERA, COL_VAGON);
        crearSacosArena(assetManager, "Est_SacosA", new Vector3f(-32f, 0f, -32f), 0.3f, COL_ANDEN);

        crearBloqueCobertura(assetManager, "Est_VagonB1", new Vector3f( 42f, 1.65f, -24f), new Vector3f(3.0f, 1.65f, 8.0f), COL_VAGON_R);
        crearGrupoCajasCS(assetManager, "Est_CajasB", new Vector3f( 52f, 0f, -16f), COL_MADERA, COL_VAGON_R);
        crearSacosArena(assetManager, "Est_SacosB", new Vector3f( 32f, 0f, -32f), -0.3f, COL_ANDEN);

        // Coberturas de carriles laterales y Mid
        crearBloqueCobertura(assetManager, "Est_MontacargasA", new Vector3f(-42f, 1.0f, 16f), new Vector3f(2.6f, 1.0f, 2.0f), COL_CORNISA);
        crearBloqueCobertura(assetManager, "Est_MontacargasB", new Vector3f( 42f, 1.0f, 16f), new Vector3f(2.6f, 1.0f, 2.0f), COL_CORNISA);
        crearCajaMadera(assetManager, "Est_CajaMidS", new Vector3f(-7f, 0f, 24f), new Vector3f(1.8f, 0.9f, 1.6f), COL_MADERA);
        crearCajaMadera(assetManager, "Est_CajaMidN", new Vector3f( 7f, 0f, -4f), new Vector3f(1.8f, 0.9f, 1.6f), COL_MADERA);

        // Props y faroles
        crearBarril(assetManager, "Est_Barril1", new Vector3f(-35f, 0f, -14f), COL_VAGON, COL_CORNISA);
        crearBarril(assetManager, "Est_Barril2", new Vector3f( 35f, 0f, -14f), COL_VAGON_R, COL_CORNISA);
        crearLuminariaPoste(assetManager, "Est_LuzMid", new Vector3f(0f, 0f, -6f), 5.0f, new ColorRGBA(0.88f, 0.94f, 1.0f, 1f));
        crearLuminariaPoste(assetManager, "Est_LuzA", new Vector3f(-56f, 0f, -36f), 4.8f, new ColorRGBA(1.0f, 0.74f, 0.34f, 1f));
        crearLuminariaPoste(assetManager, "Est_LuzB", new Vector3f( 56f, 0f, -36f), 4.8f, new ColorRGBA(0.32f, 0.88f, 1.0f, 1f));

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
        spawnsFFA.add(new Vector3f(  0f, 1.5f,  22f));
        spawnsFFA.add(new Vector3f(  0f, 1.5f,  -4f));
        spawnsFFA.add(new Vector3f(-34f, 1.5f, -24f));
        spawnsFFA.add(new Vector3f( 34f, 1.5f, -24f));

        decorarZonaSpawn(assetManager, "Est_CT", new Vector3f(0f, 0f, -54f), new ColorRGBA(0.15f, 0.78f, 1.0f, 1f));
        decorarZonaSpawn(assetManager, "Est_T",  new Vector3f(0f, 0f,  54f), new ColorRGBA(1.0f, 0.45f, 0.12f, 1f));

        centroZonaA = new Vector3f(-42f, 0f, -24f);
        centroZonaB = new Vector3f( 42f, 0f, -24f);
        decorarSitioBomba(assetManager, "Est_A", centroZonaA, new ColorRGBA(0.95f, 0.55f, 0.12f, 1f));
        decorarSitioBomba(assetManager, "Est_B", centroZonaB, new ColorRGBA(0.20f, 0.55f, 0.95f, 1f));

        registrarCallout("SPAWN CT", -25f, 25f, -62f, -45f);
        registrarCallout("SPAWN T", -25f, 25f, 45f, 62f);
        registrarCallout("ANDEN A", -60f, -24f, -42f, -8f);
        registrarCallout("ANDEN B", 24f, 60f, -42f, -8f);
        registrarCallout("PUENTE MID", -20f, 20f, -26f, 14f);

        int wpCT = agregarWaypoint(0f, 1.5f, -54f);
        int wpCT_O = agregarWaypoint(-16f, 1.5f, -45f);
        int wpCT_E = agregarWaypoint( 16f, 1.5f, -45f);
        int wpT = agregarWaypoint(0f, 1.5f, 54f);
        int wpT_O = agregarWaypoint(-16f, 1.5f, 45f);
        int wpT_E = agregarWaypoint( 16f, 1.5f, 45f);
        int wpMidS = agregarWaypoint(0f, 1.5f, 28f);
        int wpMidN = agregarWaypoint(0f, 1.5f, -28f);
        int wpAlaA_S = agregarWaypoint(-42f, 1.5f, 34f);
        int wpAlaA_N = agregarWaypoint(-42f, 1.5f, -2f);
        int wpAlaB_S = agregarWaypoint( 42f, 1.5f, 34f);
        int wpAlaB_N = agregarWaypoint( 42f, 1.5f, -2f);
        int wpSitioA = agregarWaypoint(-48f, 1.5f, -24f);
        int wpSitioB = agregarWaypoint( 48f, 1.5f, -24f);

        conectarWaypoints(wpCT, wpCT_O); conectarWaypoints(wpCT, wpCT_E);
        conectarWaypoints(wpCT_O, wpMidN); conectarWaypoints(wpCT_O, wpSitioA);
        conectarWaypoints(wpCT_E, wpMidN); conectarWaypoints(wpCT_E, wpSitioB);

        conectarWaypoints(wpT, wpT_O); conectarWaypoints(wpT, wpT_E);
        conectarWaypoints(wpT_O, wpMidS); conectarWaypoints(wpT_O, wpAlaA_S);
        conectarWaypoints(wpT_E, wpMidS); conectarWaypoints(wpT_E, wpAlaB_S);

        conectarWaypoints(wpMidS, wpMidN);
        conectarWaypoints(wpMidN, wpSitioA); conectarWaypoints(wpMidN, wpSitioB);
        conectarWaypoints(wpAlaA_S, wpAlaA_N); conectarWaypoints(wpAlaA_N, wpSitioA);
        conectarWaypoints(wpAlaB_S, wpAlaB_N); conectarWaypoints(wpAlaB_N, wpSitioB);

        puntosDefensaA.add(new Vector3f(-50f, 1.5f, -34f));
        puntosDefensaA.add(new Vector3f(-32f, 1.5f, -28f));
        puntosDefensaB.add(new Vector3f( 50f, 1.5f, -34f));
        puntosDefensaB.add(new Vector3f( 32f, 1.5f, -28f));
        puntosDefensaMid.add(new Vector3f(-8f, 1.5f, -26f));
        puntosDefensaMid.add(new Vector3f( 8f, 1.5f, -26f));
    }

    private void muro(AssetManager am, String nombre, Vector3f centro, Vector3f semiejes) {
        crearMuroConRelieve(am, nombre, centro, semiejes, COL_MURO, COL_ZOCALO, COL_CORNISA);
    }
}
