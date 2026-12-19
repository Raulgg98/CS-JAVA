package com.mijuego;

import com.jme3.asset.AssetManager;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;

/**
 * Mapa Estacion basado en CS2 Train:
 * - CT Spawn al Noroeste, T Spawn al Sureste
 * - Patio A (NE): 3 trenes paralelos con railes, Ivy (Callejon), Heaven A elevado y Popdog
 * - Deposito B (SO): 2 trenes de carga paralelos, Z-Connector y Brown Halls
 */
public class MapaEstacion extends MapaBase {

    private static final ColorRGBA COL_ASFALTO   = new ColorRGBA(0.22f, 0.24f, 0.26f, 1f);
    private static final ColorRGBA COL_ANDEN     = new ColorRGBA(0.32f, 0.34f, 0.37f, 1f);
    private static final ColorRGBA COL_MURO      = new ColorRGBA(0.48f, 0.50f, 0.54f, 1f);
    private static final ColorRGBA COL_ZOCALO    = new ColorRGBA(0.18f, 0.20f, 0.22f, 1f);
    private static final ColorRGBA COL_CORNISA   = new ColorRGBA(0.84f, 0.56f, 0.18f, 1f);
    private static final ColorRGBA COL_TREN_VERDE= new ColorRGBA(0.22f, 0.42f, 0.30f, 1f);
    private static final ColorRGBA COL_TREN_ROJO = new ColorRGBA(0.68f, 0.22f, 0.20f, 1f);
    private static final ColorRGBA COL_TREN_AZUL = new ColorRGBA(0.20f, 0.40f, 0.62f, 1f);
    private static final ColorRGBA COL_TREN_OCRE = new ColorRGBA(0.76f, 0.54f, 0.18f, 1f);
    private static final ColorRGBA COL_MADERA    = new ColorRGBA(0.56f, 0.36f, 0.18f, 1f);
    private static final float H = 6.2f;

    public MapaEstacion() {
        super("MapaEstacion");
    }

    @Override
    public void construir(AssetManager am) {
        crearSueloRect(am, "SueloEst", -62f, 62f, -54f, 54f, 0f, 1.0f, COL_ASFALTO, 0, 12f);
        adjuntarDecor(crearBloqueTexturizado(am, "DecorPatioA", new Vector3f(18f, 0.01f, -24f), new Vector3f(26f, 0.01f, 22f), COL_ANDEN, 0, 14f));
        adjuntarDecor(crearBloqueTexturizado(am, "DecorDepB", new Vector3f(-24f, 0.01f, 28f), new Vector3f(26f, 0.01f, 18f), COL_ANDEN, 0, 14f));

        // Railes decorativos en nodoDecor bajo cada via
        crearRailesX(am, "Via_A1", -4f, 38f, -36f, 0f);
        crearRailesX(am, "Via_A2", -4f, 40f, -23f, 0f);
        crearRailesX(am, "Via_A3", -4f, 38f, -12f, 0f);
        crearRailesX(am, "Via_B1", -44f, 2f,  20f, 0f);
        crearRailesX(am, "Via_B2", -44f, 2f,  36f, 0f);

        // Pasarela Heaven elevada sobre Patio A (con rampa suave desde CT)
        crearSueloRect(am, "HeavenA_Deck", -18f, -4f, -44f, -36f, 2.6f, 0.45f, COL_ANDEN, 2, 18f);
        crearRampaRectX(am, "Rampa_HeavenA", -43f, -37f, -28f, -18f, 0f, 2.6f, COL_CORNISA, 2);

        // Perimetro exterior
        muro(am, "Est_PerN", -62f, 62f, -54f, -52f, H + 2f);
        muro(am, "Est_PerS", -62f, 62f,  52f,  54f, H + 2f);
        muro(am, "Est_PerO", -62f, -60f, -54f, 54f, H + 2f);
        muro(am, "Est_PerE",  60f,  62f, -54f, 54f, H + 2f);

        // Division central: huecos CT-B ([-60,-44]), Z-Connector ([-12,-2]), Popdog ([-2,6]), T-Main ([36,50])
        muro(am, "Mid_DivO", -44f, -12f, -4f, 0f, H);
        muro(am, "Mid_DivE",   6f,  36f, -4f, 0f, H);
        muro(am, "Mid_TWall", 50f,  60f, -4f, 0f, H);
        crearDintelRect(am, "Dintel_ZCon", -12f, -2f, -4f, 0f, 4.4f, H, COL_CORNISA);
        crearDintelRect(am, "Dintel_Popdog", -2f, 6f, -4f, 0f, 4.4f, H, COL_CORNISA);

        // Vagones de Patio A (3 vias paralelas)
        crearVagonTren(am, "Tren_A_Verde", 6f, 24f, -38f, -34f, 0f, COL_TREN_VERDE, COL_CORNISA);
        crearVagonTren(am, "Tren_A_Rojo", 18f, 36f, -25f, -21f, 0f, COL_TREN_ROJO, COL_ANDEN);
        crearVagonTren(am, "Tren_A_Azul",  4f, 22f, -14f, -10f, 0f, COL_TREN_AZUL, COL_CORNISA);

        // Vagones de Deposito B (2 vias paralelas)
        crearVagonTren(am, "Tren_B_Ocre", -34f, -14f, 18f, 22f, 0f, COL_TREN_OCRE, COL_ZOCALO);
        crearVagonTren(am, "Tren_B_Rojo", -30f, -10f, 34f, 38f, 0f, COL_TREN_ROJO, COL_ANDEN);

        // Coberturas de apoyo
        crearCajaMadera(am, "Est_CajaIvy", new Vector3f(30f, 0f, -44f), new Vector3f(1.8f, 0.9f, 1.8f), COL_MADERA);
        crearBloqueRect(am, "Est_ElectricBox", 4f, 8f, -28f, -24f, 0f, 2.1f, COL_MURO, 2);
        crearSacosArena(am, "Est_SacosB", new Vector3f(-48f, 0f, 18f), 0.2f, COL_ANDEN);
        crearToldo(am, "Est_TechoB", -34f, -10f, 18f, 38f, 5.8f, COL_ZOCALO);

        // Props y faroles
        crearBarril(am, "Est_BarrilA", new Vector3f(16f, 0f, -30f), COL_TREN_ROJO, COL_CORNISA);
        crearBarril(am, "Est_BarrilB", new Vector3f(-36f, 0f, 42f), COL_TREN_AZUL, COL_CORNISA);
        crearLuminariaPoste(am, "Est_LuzA", new Vector3f(42f, 0f, -38f), 5.0f, new ColorRGBA(1.0f, 0.78f, 0.36f, 1f));
        crearLuminariaPoste(am, "Est_LuzB", new Vector3f(-48f, 0f, 38f), 5.0f, new ColorRGBA(0.32f, 0.86f, 1.0f, 1f));
        crearLuminariaPoste(am, "Est_LuzMid", new Vector3f(2f, 0f, -2f), 5.0f, new ColorRGBA(0.90f, 0.94f, 1.0f, 1f));

        // Spawns (CT NO <-> T SE)
        spawnsAntiTerroristas.add(new Vector3f(-50f, 1.5f, -36f));
        spawnsAntiTerroristas.add(new Vector3f(-54f, 1.5f, -32f));
        spawnsAntiTerroristas.add(new Vector3f(-46f, 1.5f, -32f));
        spawnsAntiTerroristas.add(new Vector3f(-54f, 1.5f, -40f));
        spawnsAntiTerroristas.add(new Vector3f(-46f, 1.5f, -40f));

        spawnsTerroristas.add(new Vector3f(50f, 1.5f, 34f));
        spawnsTerroristas.add(new Vector3f(54f, 1.5f, 30f));
        spawnsTerroristas.add(new Vector3f(46f, 1.5f, 30f));
        spawnsTerroristas.add(new Vector3f(54f, 1.5f, 38f));
        spawnsTerroristas.add(new Vector3f(46f, 1.5f, 38f));

        spawnsFFA.add(new Vector3f(-34f, 1.5f, -46f));
        spawnsFFA.add(new Vector3f( 44f, 1.5f, -23f));
        spawnsFFA.add(new Vector3f(  0f, 1.5f, -23f));
        spawnsFFA.add(new Vector3f(  2f, 1.5f,  -2f));
        spawnsFFA.add(new Vector3f( -7f, 1.5f,  12f));
        spawnsFFA.add(new Vector3f(-41f, 1.5f,  28f));
        spawnsFFA.add(new Vector3f(  6f, 1.5f,  44f));

        decorarZonaSpawn(am, "Est_CT", new Vector3f(-50f, 0f, -36f), new ColorRGBA(0.15f, 0.78f, 1.0f, 1f));
        decorarZonaSpawn(am, "Est_T",  new Vector3f( 50f, 0f,  34f), new ColorRGBA(1.0f, 0.45f, 0.12f, 1f));

        centroZonaA = new Vector3f(10f, 0f, -23f);
        centroZonaB = new Vector3f(-41f, 0f, 28f);
        decorarSitioBomba(am, "Est_A", centroZonaA, new ColorRGBA(0.95f, 0.55f, 0.12f, 1f));
        decorarSitioBomba(am, "Est_B", centroZonaB, new ColorRGBA(0.20f, 0.55f, 0.95f, 1f));

        registrarCallout("HEAVEN A", -20f, -2f, -46f, -34f);
        registrarCallout("IVY / CALLEJON", -36f, 48f, -52f, -38f);
        registrarCallout("PATIO A (TRENES)", -4f, 48f, -38f, -6f);
        registrarCallout("Z-CONNECTOR", -14f, -2f, -10f, 14f);
        registrarCallout("POPDOG", -2f, 8f, -10f, 12f);
        registrarCallout("DEPOSITO B", -52f, -2f, 14f, 40f);
        registrarCallout("BROWN HALLS", -48f, 44f, 40f, 52f);
        registrarCallout("SPAWN CT", -60f, -40f, -48f, -24f);
        registrarCallout("SPAWN T", 40f, 60f, 24f, 48f);

        // Waypoints despejados entre railes y trenes
        int wCT      = agregarWaypoint(-50f, 1.5f, -36f);
        int wCTIvy   = agregarWaypoint(-34f, 1.5f, -46f);
        int wIvyE    = agregarWaypoint( 40f, 1.5f, -46f);
        int wAMain   = agregarWaypoint( 44f, 1.5f, -23f);
        int wTA      = agregarWaypoint( 44f, 1.5f,   4f);
        int wT       = agregarWaypoint( 50f, 1.5f,  34f);
        int wAMid    = agregarWaypoint(  0f, 1.5f, -23f);
        int wSitioA  = agregarWaypoint( 10f, 1.5f, -23f);
        int wPopdog  = agregarWaypoint(  2f, 1.5f,  -2f);
        int wZCon    = agregarWaypoint( -7f, 1.5f,  -2f);
        int wBUpper  = agregarWaypoint(  2f, 1.5f,  12f);
        int wBEast   = agregarWaypoint( -6f, 1.5f,  28f);
        int wCTB     = agregarWaypoint(-50f, 1.5f,  28f);
        int wSitioB  = agregarWaypoint(-41f, 1.5f,  28f);
        int wBSouth  = agregarWaypoint(-41f, 1.5f,  44f);
        int wBrownH  = agregarWaypoint(  6f, 1.5f,  44f);

        conectarWaypoints(wCT, wCTIvy); conectarWaypoints(wCTIvy, wIvyE);
        conectarWaypoints(wIvyE, wAMain); conectarWaypoints(wAMain, wTA); conectarWaypoints(wTA, wT);
        conectarWaypoints(wAMain, wSitioA); conectarWaypoints(wAMid, wSitioA);
        conectarWaypoints(wCT, wAMid);
        conectarWaypoints(wAMid, wPopdog); conectarWaypoints(wPopdog, wBUpper);
        conectarWaypoints(wAMid, wZCon); conectarWaypoints(wZCon, wBUpper);
        conectarWaypoints(wBUpper, wBEast); conectarWaypoints(wBEast, wSitioB);
        conectarWaypoints(wCT, wCTB); conectarWaypoints(wCTB, wSitioB);
        conectarWaypoints(wSitioB, wBSouth); conectarWaypoints(wBSouth, wBrownH); conectarWaypoints(wBrownH, wT);

        puntosDefensaA.add(new Vector3f(-10f, 4.1f, -40f));
        puntosDefensaA.add(new Vector3f(  0f, 1.5f, -20f));
        puntosDefensaA.add(new Vector3f( 26f, 1.5f, -30f));
        puntosDefensaB.add(new Vector3f(-48f, 1.5f, 22f));
        puntosDefensaB.add(new Vector3f( -6f, 1.5f, 16f));
        puntosDefensaMid.add(new Vector3f(-7f, 1.5f, -2f));
        puntosDefensaMid.add(new Vector3f( 2f, 1.5f, -2f));
    }

    private void muro(AssetManager am, String nombre, float x1, float x2, float z1, float z2, float yTop) {
        crearMuroRect(am, nombre, x1, x2, z1, z2, 0f, yTop, COL_MURO, COL_ZOCALO, COL_CORNISA, 1);
    }
}