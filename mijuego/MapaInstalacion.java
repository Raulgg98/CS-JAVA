package com.mijuego;

import com.jme3.asset.AssetManager;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;

/**
 * Mapa Instalacion (estilo CS2 Nuke / Vertigo):
 * - Pasarela elevada "Heaven" con rampa mirando al Sitio A
 * - Sala de Control Central con ventanales de cristal tactico
 * - Puertas dobles metalicas ("Squeaky") hacia A y nucleo Reactor en B
 */
public class MapaInstalacion extends MapaBase {

    private static final ColorRGBA COL_SUELO    = new ColorRGBA(0.19f, 0.21f, 0.25f, 1f);
    private static final ColorRGBA COL_SALA     = new ColorRGBA(0.25f, 0.29f, 0.34f, 1f);
    private static final ColorRGBA COL_MURO     = new ColorRGBA(0.44f, 0.49f, 0.57f, 1f);
    private static final ColorRGBA COL_ZOCALO   = new ColorRGBA(0.16f, 0.19f, 0.24f, 1f);
    private static final ColorRGBA COL_CORNISA  = new ColorRGBA(0.66f, 0.75f, 0.84f, 1f);
    private static final ColorRGBA COL_DINTEL   = new ColorRGBA(0.30f, 0.35f, 0.42f, 1f);
    private static final ColorRGBA COL_BLINDAJE = new ColorRGBA(0.24f, 0.42f, 0.58f, 1f);
    private static final ColorRGBA COL_CARGA    = new ColorRGBA(0.76f, 0.52f, 0.16f, 1f);
    private static final ColorRGBA COL_REACTOR  = new ColorRGBA(0.16f, 0.64f, 0.78f, 1f);
    private static final ColorRGBA COL_MADERA   = new ColorRGBA(0.54f, 0.36f, 0.18f, 1f);

    public MapaInstalacion() {
        super("MapaInstalacion");
    }

    @Override
    public void construir(AssetManager assetManager) {
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, "SueloInst",
                new Vector3f(0f, -0.5f, 0f), new Vector3f(60f, 0.5f, 60f), COL_SUELO, 0, 18f));
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, "PisoSitioA",
                new Vector3f(-41.5f, 0.01f, -24f), new Vector3f(17.5f, 0.01f, 14f), COL_SALA, 0, 22f));
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, "PisoSitioB",
                new Vector3f(41.5f, 0.01f, -24f), new Vector3f(17.5f, 0.01f, 14f), COL_SALA, 0, 22f));

        muro(assetManager, "PerN", new Vector3f(0f, 3.2f, -60f), new Vector3f(60f, 3.2f, 1f));
        muro(assetManager, "PerS", new Vector3f(0f, 3.2f,  60f), new Vector3f(60f, 3.2f, 1f));
        muro(assetManager, "PerE", new Vector3f( 60f, 3.2f, 0f), new Vector3f(1f, 3.2f, 60f));
        muro(assetManager, "PerO", new Vector3f(-60f, 3.2f, 0f), new Vector3f(1f, 3.2f, 60f));

        muro(assetManager, "CT_Sep1", new Vector3f(-45.5f, 2.5f, -44f), new Vector3f(13.5f, 2.5f, 1f));
        muro(assetManager, "CT_Sep2", new Vector3f(-14.0f, 2.5f, -44f), new Vector3f(10.0f, 2.5f, 1f));
        muro(assetManager, "CT_Sep3", new Vector3f( 14.0f, 2.5f, -44f), new Vector3f(10.0f, 2.5f, 1f));
        muro(assetManager, "CT_Sep4", new Vector3f( 45.5f, 2.5f, -44f), new Vector3f(13.5f, 2.5f, 1f));
        dintel(assetManager, "DintelCT_O", new Vector3f(-28f, 4.4f, -44f), new Vector3f(4.2f, 0.6f, 1.1f));
        dintel(assetManager, "DintelCT_C", new Vector3f(  0f, 4.4f, -44f), new Vector3f(4.2f, 0.6f, 1.1f));
        dintel(assetManager, "DintelCT_E", new Vector3f( 28f, 4.4f, -44f), new Vector3f(4.2f, 0.6f, 1.1f));

        muro(assetManager, "T_Sep1", new Vector3f(-41.5f, 2.5f, 44f), new Vector3f(17.5f, 2.5f, 1f));
        muro(assetManager, "T_Sep2", new Vector3f(-10.0f, 2.5f, 44f), new Vector3f( 6.0f, 2.5f, 1f));
        muro(assetManager, "T_Sep3", new Vector3f( 10.0f, 2.5f, 44f), new Vector3f( 6.0f, 2.5f, 1f));
        muro(assetManager, "T_Sep4", new Vector3f( 41.5f, 2.5f, 44f), new Vector3f(17.5f, 2.5f, 1f));
        dintel(assetManager, "DintelT_O", new Vector3f(-20f, 4.4f, 44f), new Vector3f(4.2f, 0.6f, 1.1f));
        dintel(assetManager, "DintelT_C", new Vector3f(  0f, 4.4f, 44f), new Vector3f(4.2f, 0.6f, 1.1f));
        dintel(assetManager, "DintelT_E", new Vector3f( 20f, 4.4f, 44f), new Vector3f(4.2f, 0.6f, 1.1f));

        muro(assetManager, "LobbyO_Pared1", new Vector3f(-39.5f, 2.5f, 26f), new Vector3f(12.5f, 2.5f, 1f));
        muro(assetManager, "LobbyO_Pared2", new Vector3f(-17.5f, 2.5f, 26f), new Vector3f( 2.5f, 2.5f, 1f));
        muro(assetManager, "PasilloA_Int",  new Vector3f(-51.0f, 2.5f, 8f),  new Vector3f(1.0f, 2.5f, 17f));
        muro(assetManager, "TunelA_Oeste",  new Vector3f(-28.0f, 2.5f, 8f),  new Vector3f(1.0f, 2.5f, 17f));
        muro(assetManager, "TunelA_Este",   new Vector3f(-19.0f, 2.5f, 8f),  new Vector3f(1.0f, 2.5f, 17f));
        dintel(assetManager, "DintelLargaA", new Vector3f(-55.5f, 4.4f, 26f), new Vector3f(3.6f, 0.6f, 1.1f));
        dintel(assetManager, "DintelTunelA", new Vector3f(-23.5f, 4.4f, 26f), new Vector3f(3.6f, 0.6f, 1.1f));

        muro(assetManager, "LobbyE_Pared1", new Vector3f( 39.5f, 2.5f, 26f), new Vector3f(12.5f, 2.5f, 1f));
        muro(assetManager, "LobbyE_Pared2", new Vector3f( 17.5f, 2.5f, 26f), new Vector3f( 2.5f, 2.5f, 1f));
        muro(assetManager, "PasilloB_Int",  new Vector3f( 51.0f, 2.5f, 8f),  new Vector3f(1.0f, 2.5f, 17f));
        muro(assetManager, "TunelB_Este",   new Vector3f( 28.0f, 2.5f, 8f),  new Vector3f(1.0f, 2.5f, 17f));
        muro(assetManager, "TunelB_Oeste",  new Vector3f( 19.0f, 2.5f, 8f),  new Vector3f(1.0f, 2.5f, 17f));
        dintel(assetManager, "DintelLargaB", new Vector3f( 55.5f, 4.4f, 26f), new Vector3f(3.6f, 0.6f, 1.1f));
        dintel(assetManager, "DintelTunelB", new Vector3f( 23.5f, 4.4f, 26f), new Vector3f(3.6f, 0.6f, 1.1f));

        // Sala de Control Central con cristales y puertas Squeaky en conectores
        muro(assetManager, "ControlCentral", new Vector3f(0f, 2.5f, 2f), new Vector3f(5.5f, 2.5f, 12f));
        crearVentanaCristal(assetManager, "Inst_VidrioO", new Vector3f(-5.8f, 2.8f, 2f), new Vector3f(0.15f, 1.2f, 5.5f));
        crearVentanaCristal(assetManager, "Inst_VidrioE", new Vector3f( 5.8f, 2.8f, 2f), new Vector3f(0.15f, 1.2f, 5.5f));

        muro(assetManager, "Mid_NorteO", new Vector3f(-19f, 2.5f, -32f), new Vector3f(1.0f, 2.5f, 11f));
        muro(assetManager, "Mid_NorteE", new Vector3f( 19f, 2.5f, -32f), new Vector3f(1.0f, 2.5f, 11f));
        dintel(assetManager, "DintelConA", new Vector3f(-19f, 4.4f, -15f), new Vector3f(1.1f, 0.6f, 6.2f));
        dintel(assetManager, "DintelConB", new Vector3f( 19f, 4.4f, -15f), new Vector3f(1.1f, 0.6f, 6.2f));

        // Pasarela elevada "Heaven" sobre Sitio A (estilo Nuke)
        crearPasarelaElevada(assetManager, "Inst_HeavenA", new Vector3f(-41.5f, 2.7f, -36.5f),
                new Vector3f(12.0f, 0.22f, 2.8f), COL_BLINDAJE, COL_CORNISA, false, true);
        crearRampaX(assetManager, "Inst_RampaHeaven", -36.5f, -22f, -29.5f, 2.7f, 2.4f, COL_CORNISA);

        // Puertas dobles en Tunel A (Squeaky)
        crearPuertaDobleZ(assetManager, "Inst_SqueakyA", -23.5f, -8.5f, 7.2f, 3.8f, COL_BLINDAJE, COL_DINTEL);

        // Coberturas y clusters de cajas CS2
        crearGrupoCajasCS(assetManager, "Inst_CajasA", new Vector3f(-41.5f, 0f, -24f), COL_MADERA, COL_BLINDAJE);
        crearBloqueCobertura(assetManager, "CobMid_O", new Vector3f(-12f, 0.85f, 22f), new Vector3f(2.2f, 0.85f, 1.5f), COL_BLINDAJE);
        crearBloqueCobertura(assetManager, "CobMid_E", new Vector3f( 12f, 0.85f, -24f), new Vector3f(2.2f, 0.85f, 1.5f), COL_BLINDAJE);
        crearBloqueCobertura(assetManager, "CobLobbyO", new Vector3f(-38f, 0.9f, 35f), new Vector3f(3.0f, 0.9f, 1.8f), COL_CARGA);
        crearBloqueCobertura(assetManager, "CobLobbyE", new Vector3f( 38f, 0.9f, 35f), new Vector3f(3.0f, 0.9f, 1.8f), COL_CARGA);

        crearBloqueCobertura(assetManager, "ServidorA1", new Vector3f(-48f, 1.2f, -26f), new Vector3f(1.6f, 1.2f, 3.2f), COL_BLINDAJE);
        crearBloqueCobertura(assetManager, "ServidorA2", new Vector3f(-32f, 1.2f, -18f), new Vector3f(1.6f, 1.2f, 3.2f), COL_BLINDAJE);
        crearBloqueCobertura(assetManager, "ReactorB1", new Vector3f(42f, 1.8f, -24f), new Vector3f(2.4f, 1.8f, 2.4f), COL_REACTOR);
        crearBloqueCobertura(assetManager, "ConsolaB1", new Vector3f(32f, 0.85f, -30f), new Vector3f(2.5f, 0.85f, 1.4f), COL_BLINDAJE);
        crearBloqueCobertura(assetManager, "CajaB_Esquina", new Vector3f(53f, 0.8f, -14f), new Vector3f(2.0f, 0.8f, 2.0f), COL_CARGA);

        // Props y luminarias
        crearBarril(assetManager, "Inst_Barril1", new Vector3f(-53f, 0f, -20f), COL_BLINDAJE, COL_CARGA);
        crearBarril(assetManager, "Inst_Barril2", new Vector3f( 49f, 0f, -31f), COL_BLINDAJE, COL_REACTOR);
        crearLuminariaPoste(assetManager, "Inst_LuzA", new Vector3f(-56f, 0f, -35f), 4.6f, new ColorRGBA(1.0f, 0.78f, 0.35f, 1f));
        crearLuminariaPoste(assetManager, "Inst_LuzB", new Vector3f( 56f, 0f, -35f), 4.6f, new ColorRGBA(0.32f, 0.88f, 1.0f, 1f));
        crearLuminariaPoste(assetManager, "Inst_LuzMidN", new Vector3f(0f, 0f, -29f), 4.6f, new ColorRGBA(0.82f, 0.92f, 1.0f, 1f));

        spawnsAntiTerroristas.add(new Vector3f( 0f, 1.5f, -52f));
        spawnsAntiTerroristas.add(new Vector3f(-5f, 1.5f, -52f));
        spawnsAntiTerroristas.add(new Vector3f( 5f, 1.5f, -52f));
        spawnsAntiTerroristas.add(new Vector3f(-3f, 1.5f, -55f));
        spawnsAntiTerroristas.add(new Vector3f( 3f, 1.5f, -55f));

        spawnsTerroristas.add(new Vector3f( 0f, 1.5f, 52f));
        spawnsTerroristas.add(new Vector3f(-5f, 1.5f, 52f));
        spawnsTerroristas.add(new Vector3f( 5f, 1.5f, 52f));
        spawnsTerroristas.add(new Vector3f(-3f, 1.5f, 55f));
        spawnsTerroristas.add(new Vector3f( 3f, 1.5f, 55f));

        spawnsFFA.add(new Vector3f(-55.5f, 1.5f,   8f));
        spawnsFFA.add(new Vector3f(-23.5f, 1.5f,   8f));
        spawnsFFA.add(new Vector3f( 55.5f, 1.5f,   8f));
        spawnsFFA.add(new Vector3f( 23.5f, 1.5f,   8f));
        spawnsFFA.add(new Vector3f(-11.0f, 1.5f,   2f));
        spawnsFFA.add(new Vector3f( 11.0f, 1.5f,   2f));

        decorarZonaSpawn(assetManager, "Inst_CT", new Vector3f(0f, 0f, -52f), new ColorRGBA(0.15f, 0.78f, 1.0f, 1f));
        decorarZonaSpawn(assetManager, "Inst_T",  new Vector3f(0f, 0f,  52f), new ColorRGBA(1.0f, 0.45f, 0.12f, 1f));

        centroZonaA = new Vector3f(-41.5f, 0f, -24f);
        centroZonaB = new Vector3f( 41.5f, 0f, -24f);
        decorarSitioBomba(assetManager, "Inst_A", centroZonaA, new ColorRGBA(0.95f, 0.55f, 0.12f, 1f));
        decorarSitioBomba(assetManager, "Inst_B", centroZonaB, new ColorRGBA(0.20f, 0.55f, 0.95f, 1f));

        registrarCallout("SPAWN CT", -25f, 25f, -60f, -45f);
        registrarCallout("SPAWN T", -25f, 25f, 45f, 60f);
        registrarCallout("HEAVEN A", -55f, -26f, -40f, -33f);
        registrarCallout("SQUEAKY A", -28f, -19f, -12f, 20f);
        registrarCallout("REACTOR B", 24f, 59f, -40f, -10f);
        registrarCallout("CONTROL CENTRAL", -16f, 16f, -16f, 18f);

        int wpCT = agregarWaypoint(0f, 1.5f, -52f);
        int wpCT_O = agregarWaypoint(-28f, 1.5f, -44f);
        int wpCT_C = agregarWaypoint(0f, 1.5f, -44f);
        int wpCT_E = agregarWaypoint(28f, 1.5f, -44f);
        int wpT = agregarWaypoint(0f, 1.5f, 52f);
        int wpT_O = agregarWaypoint(-20f, 1.5f, 44f);
        int wpT_C = agregarWaypoint(0f, 1.5f, 44f);
        int wpT_E = agregarWaypoint(20f, 1.5f, 44f);
        int wpLobO = agregarWaypoint(-34f, 1.5f, 34f);
        int wpLobE = agregarWaypoint(34f, 1.5f, 34f);
        int wpLargaA_S = agregarWaypoint(-55.5f, 1.5f, 26f);
        int wpLargaA_N = agregarWaypoint(-55.5f, 1.5f, -4f);
        int wpTunA_S = agregarWaypoint(-23.5f, 1.5f, 26f);
        int wpTunA_N = agregarWaypoint(-23.5f, 1.5f, -10f);
        int wpLargaB_S = agregarWaypoint(55.5f, 1.5f, 26f);
        int wpLargaB_N = agregarWaypoint(55.5f, 1.5f, -4f);
        int wpTunB_S = agregarWaypoint(23.5f, 1.5f, 26f);
        int wpTunB_N = agregarWaypoint(23.5f, 1.5f, -10f);
        int wpMidS = agregarWaypoint(0f, 1.5f, 28f);
        int wpMidO = agregarWaypoint(-12f, 1.5f, 2f);
        int wpMidE = agregarWaypoint(12f, 1.5f, 2f);
        int wpMidN = agregarWaypoint(0f, 1.5f, -24f);
        int wpConA = agregarWaypoint(-19f, 1.5f, -15f);
        int wpConB = agregarWaypoint(19f, 1.5f, -15f);
        int wpSitioA = agregarWaypoint(-41.5f, 1.5f, -24f);
        int wpSitioB = agregarWaypoint(41.5f, 1.5f, -24f);

        conectarWaypoints(wpCT, wpCT_O); conectarWaypoints(wpCT, wpCT_C); conectarWaypoints(wpCT, wpCT_E);
        conectarWaypoints(wpCT_C, wpMidN);
        conectarWaypoints(wpCT_O, wpSitioA); conectarWaypoints(wpCT_O, wpMidN);
        conectarWaypoints(wpCT_E, wpSitioB); conectarWaypoints(wpCT_E, wpMidN);
        conectarWaypoints(wpT, wpT_O); conectarWaypoints(wpT, wpT_C); conectarWaypoints(wpT, wpT_E);
        conectarWaypoints(wpT_C, wpMidS);
        conectarWaypoints(wpT_O, wpLobO); conectarWaypoints(wpT_O, wpTunA_S);
        conectarWaypoints(wpT_E, wpLobE); conectarWaypoints(wpT_E, wpTunB_S);
        conectarWaypoints(wpLobO, wpLargaA_S); conectarWaypoints(wpLobO, wpTunA_S);
        conectarWaypoints(wpLargaA_S, wpLargaA_N); conectarWaypoints(wpLargaA_N, wpSitioA);
        conectarWaypoints(wpTunA_S, wpTunA_N); conectarWaypoints(wpTunA_N, wpSitioA); conectarWaypoints(wpTunA_N, wpConA);
        conectarWaypoints(wpLobE, wpLargaB_S); conectarWaypoints(wpLobE, wpTunB_S);
        conectarWaypoints(wpLargaB_S, wpLargaB_N); conectarWaypoints(wpLargaB_N, wpSitioB);
        conectarWaypoints(wpTunB_S, wpTunB_N); conectarWaypoints(wpTunB_N, wpSitioB); conectarWaypoints(wpTunB_N, wpConB);
        conectarWaypoints(wpMidS, wpMidO); conectarWaypoints(wpMidS, wpMidE);
        conectarWaypoints(wpMidO, wpMidN); conectarWaypoints(wpMidE, wpMidN);
        conectarWaypoints(wpMidO, wpConA); conectarWaypoints(wpMidE, wpConB);
        conectarWaypoints(wpMidN, wpConA); conectarWaypoints(wpMidN, wpConB);
        conectarWaypoints(wpConA, wpSitioA); conectarWaypoints(wpConB, wpSitioB);

        puntosDefensaA.add(new Vector3f(-46f, 1.5f, -32f));
        puntosDefensaA.add(new Vector3f(-31f, 1.5f, -26f));
        puntosDefensaB.add(new Vector3f(48f, 1.5f, -32f));
        puntosDefensaB.add(new Vector3f(31f, 1.5f, -24f));
        puntosDefensaMid.add(new Vector3f(-10f, 1.5f, -24f));
        puntosDefensaMid.add(new Vector3f(10f, 1.5f, -24f));
    }

    private void muro(AssetManager am, String nombre, Vector3f centro, Vector3f semiejes) {
        crearMuroConRelieve(am, nombre, centro, semiejes, COL_MURO, COL_ZOCALO, COL_CORNISA);
    }

    private void dintel(AssetManager am, String nombre, Vector3f centro, Vector3f semiejes) {
        nodoMapa.attachChild(crearBloqueTexturizado(am, nombre, centro, semiejes, COL_DINTEL, 2, 26f));
    }
}
