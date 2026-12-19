package com.mijuego;

import com.jme3.asset.AssetManager;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;

/**
 * Mapa Desierto basado en CS2 Mirage:
 * - T Spawn al Este, CT Spawn al Suroeste (flujo diagonal real)
 * - Sitio A (Sur): Palacio elevado, Rampa, Tetris, Sandwich, Triple, Default, Firebox y Ticket
 * - Medio: Top Mid, Chair, Window elevado, Connector, Jungle y Catwalk -> Short
 * - Sitio B (NO): T Apps -> B Apartments -> Balcony, Van, Bench, Market (puerta + ventana)
 */
public class MapaDesierto extends MapaBase {

    private static final ColorRGBA COL_ARENA      = new ColorRGBA(0.76f, 0.65f, 0.47f, 1f);
    private static final ColorRGBA COL_EMPEDRADO  = new ColorRGBA(0.60f, 0.52f, 0.40f, 1f);
    private static final ColorRGBA COL_ARENISCA   = new ColorRGBA(0.84f, 0.73f, 0.55f, 1f);
    private static final ColorRGBA COL_PIEDRA     = new ColorRGBA(0.45f, 0.38f, 0.28f, 1f);
    private static final ColorRGBA COL_TERRACOTA  = new ColorRGBA(0.72f, 0.34f, 0.22f, 1f);
    private static final ColorRGBA COL_PALACIO    = new ColorRGBA(0.68f, 0.46f, 0.30f, 1f);
    private static final ColorRGBA COL_MADERA     = new ColorRGBA(0.56f, 0.36f, 0.18f, 1f);
    private static final ColorRGBA COL_METAL      = new ColorRGBA(0.24f, 0.36f, 0.46f, 1f);
    private static final ColorRGBA COL_VAN        = new ColorRGBA(0.18f, 0.42f, 0.64f, 1f);
    private static final float H = 6.2f;

    public MapaDesierto() {
        super("MapaDesierto");
    }

    @Override
    public void construir(AssetManager am) {
        // Suelo base y plazas
        crearSueloRect(am, "SueloDes", -60f, 60f, -56f, 56f, 0f, 1.0f, COL_ARENA, 0, 8f);
        adjuntarDecor(crearBloqueTexturizado(am, "DecorPlazaA", new Vector3f(-4f, 0.01f, 38f), new Vector3f(22f, 0.01f, 15f), COL_EMPEDRADO, 4, 10f));
        adjuntarDecor(crearBloqueTexturizado(am, "DecorPlazaB", new Vector3f(-39f, 0.01f, -26f), new Vector3f(17f, 0.01f, 13f), COL_EMPEDRADO, 4, 10f));
        adjuntarDecor(crearBloqueTexturizado(am, "DecorMid", new Vector3f(8f, 0.01f, -4f), new Vector3f(24f, 0.01f, 10f), COL_EMPEDRADO, 4, 10f));

        // Plataformas elevadas reales: B Apartments/Balcony, Window Nest, Palacio A
        crearSueloRect(am, "BApps_Deck", -42f, 4f, -52f, -40f, 2.4f, 0.5f, COL_PALACIO, 4, 12f);
        crearSueloRect(am, "Window_Deck", -22f, -10f, -10f, 4f, 2.2f, 0.5f, COL_PIEDRA, 4, 12f);
        crearSueloRect(am, "Palace_Deck", 18f, 46f, 30f, 50f, 2.4f, 0.5f, COL_PALACIO, 4, 12f);

        // Rampas suaves (<= 14 grados)
        crearRampaRectX(am, "Rampa_TApps", -51f, -43f, 14f, 4f, 0f, 2.4f, COL_ARENISCA, 4);
        crearRampaRectZ(am, "Rampa_BBalc", -42f, -36f, -30f, -40f, 0f, 2.4f, COL_ARENISCA, 4);
        crearRampaRectX(am, "Rampa_PalaceT", 35f, 45f, 56f, 46f, 0f, 2.4f, COL_PALACIO, 4);
        crearRampaRectZ(am, "Rampa_PalaceA", 18f, 25f, 20f, 30f, 0f, 2.4f, COL_PALACIO, 4);
        crearRampaRectX(am, "Rampa_WindowCT", -8f, 0f, -32f, -22f, 0f, 2.2f, COL_ARENISCA, 4);

        // Perimetro exterior + recortes para la silueta real de Mirage
        muro(am, "Des_PerN", -60f, 60f, -56f, -54f, H + 2f);
        muro(am, "Des_PerS", -60f, 60f,  54f,  56f, H + 2f);
        muro(am, "Des_PerO", -60f, -58f, -56f, 56f, H + 2f);
        muro(am, "Des_PerE",  58f,  60f, -56f, 56f, H + 2f);
        muro(am, "Cut_NO",   -58f, -46f, -54f, -40f, H);
        muro(am, "Cut_NE",    26f,  58f, -54f, -30f, H);
        muro(am, "Cut_SO",   -58f, -44f,  42f,  54f, H);

        // === B SITE, B APPS, BALCONY & MARKET (Noroeste) ===
        muro(am, "BApps_O", -44f, -42f, -54f, -40f, H);
        muro(am, "BApps_S", -32f,  16f, -40f, -38f, H);
        crearToldo(am, "BApps_Toldo", -42f, -34f, -44f, -40f, 5.4f, COL_TERRACOTA);

        // Pared sur de B -> Market (Puerta x=[-48,-41], Ventana x=[-34,-26])
        muro(am, "B_MuroS1", -58f, -48f, -14f, -12f, H);
        muro(am, "B_MuroS2", -41f, -34f, -14f, -12f, H);
        muro(am, "B_MuroS3", -26f, -22f, -14f, -12f, H);
        crearDintelRect(am, "B_DoorDintel", -48f, -41f, -14f, -12f, 4.2f, H, COL_TERRACOTA);
        crearBloqueRect(am, "B_VentanaAnte", -34f, -26f, -14f, -12f, 0f, 1.05f, COL_ARENISCA, 4);
        crearDintelRect(am, "B_VentanaDintel", -34f, -26f, -14f, -12f, 4.0f, H, COL_TERRACOTA);

        muro(am, "Market_E", -22f, -20f, -14f, -6f, H);
        muro(am, "Market_S", -58f, -48f,  10f, 12f, H);
        crearBloqueRect(am, "Market_Desk", -38f, -32f, -7f, -4f, 0f, 1.1f, COL_MADERA, 3);

        // Coberturas iconicas de B
        crearBloqueRect(am, "B_Default", -34f, -28f, -32f, -27f, 0f, 2.4f, COL_ARENISCA, 4);
        crearContenedor(am, "B_Van", -46f, -43f, -40f, -35f, 0f, 1.55f, COL_VAN);
        crearBloqueRect(am, "B_Bench", -57f, -53f, -25f, -19f, 0f, 1.2f, COL_PIEDRA, 4);
        crearCajaMadera(am, "B_CornerBox", new Vector3f(-24f, 0f, -35f), new Vector3f(1.8f, 1.15f, 1.8f), COL_MADERA);

        // === SHORT, CATWALK, MID, WINDOW, CONNECTOR & JUNGLE ===
        muro(am, "Short_Pilar", -22f, -20f, -38f, -26f, H);
        muro(am, "Mid_BloqueN", -10f,  16f, -20f, -16f, H);
        muro(am, "T_DividerMid", 26f,  30f, -26f, -12f, H);

        muro(am, "Window_N", -20f, -10f, -14f, -10f, H);
        muro(am, "Window_S", -20f, -10f,   4f,   8f, H);
        crearBloqueRect(am, "Window_Parapet", -11f, -9f, -10f, 4f, 2.2f, 3.25f, COL_ARENISCA, 4);
        crearDintelRect(am, "Window_Marco", -11f, -9f, -10f, 4f, 5.2f, H, COL_TERRACOTA);

        muro(am, "Jungle_MuroS", -30f, -20f, 12f, 16f, H);
        muro(am, "Connector_MuroO", -10f, -6f, 8f, 20f, H);
        muro(am, "Connector_MuroE",   2f,  6f, 8f, 20f, H);
        crearDintelRect(am, "Connector_Arco", -6f, 2f, 8f, 11f, 4.4f, H, COL_TERRACOTA);

        crearCajaMadera(am, "Mid_TopBox", new Vector3f(22f, 0f, 4f), new Vector3f(2.0f, 0.9f, 2.0f), COL_MADERA);
        crearBloqueRect(am, "Mid_Chair", 9f, 13f, 3f, 7f, 0f, 1.2f, COL_PIEDRA, 4);
        crearToldo(am, "Mid_Toldo", 18f, 28f, -10f, 0f, 5.2f, COL_VAN);

        // === SITIO A, RAMP, TETRIS, SANDWICH, PALACE & CT TICKET ===
        muro(am, "Palace_DivS", 28f, 46f, 26f, 28f, H);
        crearBloqueRect(am, "Palace_Pilar1", 18f, 20f, 39f, 41f, 2.4f, H, COL_ARENISCA, 4);
        crearBloqueRect(am, "Palace_Pilar2", 30f, 32f, 39f, 41f, 2.4f, H, COL_ARENISCA, 4);

        crearBloqueRect(am, "A_Triple", -16f, -11f, 33f, 38f, 0f, 2.5f, COL_ARENISCA, 4);
        crearGrupoCajasCS(am, "A_Default", new Vector3f(0f, 0f, 43f), COL_MADERA, COL_METAL);
        crearCajaMadera(am, "A_Firebox", new Vector3f(11f, 0f, 49.5f), new Vector3f(1.9f, 1.05f, 1.9f), COL_MADERA);
        crearBloqueRect(am, "A_Tetris", 17f, 22f, 8f, 12f, 0f, 1.55f, COL_TERRACOTA, 4);
        crearBloqueRect(am, "A_Sandwich", 11f, 14f, 16f, 20f, 0f, 1.45f, COL_ARENISCA, 4);
        crearBloqueRect(am, "A_Stairs", -14f, -9f, 21f, 25f, 0f, 1.3f, COL_PIEDRA, 4);

        crearBloqueRect(am, "CT_Ticket", -38f, -32f, 34f, 42f, 0f, 2.8f, COL_METAL, 5);
        muro(am, "CT_MuroA", -44f, -36f, 22f, 24f, H);
        crearSacosArena(am, "A_NinjaSacos", new Vector3f(5f, 0f, 47f), 0.35f, COL_ARENISCA);

        // Props y faroles
        crearBarril(am, "Des_Barril1", new Vector3f(26f, 0f, 23f), COL_TERRACOTA, COL_ARENISCA);
        crearBarril(am, "Des_Barril2", new Vector3f(-54f, 0f, -34f), COL_VAN, COL_ARENISCA);
        crearLuminariaPoste(am, "Des_LuzA", new Vector3f(-22f, 0f, 48f), 4.8f, new ColorRGBA(1.0f, 0.80f, 0.45f, 1f));
        crearLuminariaPoste(am, "Des_LuzB", new Vector3f(-54f, 0f, -18f), 4.8f, new ColorRGBA(1.0f, 0.80f, 0.45f, 1f));
        crearLuminariaPoste(am, "Des_LuzMid", new Vector3f(14f, 0f, -14f), 4.8f, new ColorRGBA(1.0f, 0.86f, 0.56f, 1f));

        // Spawns (CT SO <-> T E)
        spawnsAntiTerroristas.add(new Vector3f(-49f, 1.5f, 26f));
        spawnsAntiTerroristas.add(new Vector3f(-53f, 1.5f, 30f));
        spawnsAntiTerroristas.add(new Vector3f(-49f, 1.5f, 34f));
        spawnsAntiTerroristas.add(new Vector3f(-54f, 1.5f, 24f));
        spawnsAntiTerroristas.add(new Vector3f(-54f, 1.5f, 34f));

        spawnsTerroristas.add(new Vector3f(51f, 1.5f, -8f));
        spawnsTerroristas.add(new Vector3f(54f, 1.5f, -4f));
        spawnsTerroristas.add(new Vector3f(51f, 1.5f,  0f));
        spawnsTerroristas.add(new Vector3f(54f, 1.5f, -12f));
        spawnsTerroristas.add(new Vector3f(54f, 1.5f,  4f));

        spawnsFFA.add(new Vector3f(-44f, 1.5f, -2f));
        spawnsFFA.add(new Vector3f(-39f, 1.5f, -24f));
        spawnsFFA.add(new Vector3f(-16f, 1.5f, -28f));
        spawnsFFA.add(new Vector3f( 21f, 1.5f, -4f));
        spawnsFFA.add(new Vector3f( 26f, 1.5f, 16f));
        spawnsFFA.add(new Vector3f( 38f, 3.9f, 40f));
        spawnsFFA.add(new Vector3f( -2f, 1.5f, 14f));
        spawnsFFA.add(new Vector3f( -4f, 1.5f, 32f));
        spawnsFFA.add(new Vector3f(  0f, 3.9f, -47f));

        decorarZonaSpawn(am, "Des_CT", new Vector3f(-50f, 0f, 30f), new ColorRGBA(0.15f, 0.78f, 1.0f, 1f));
        decorarZonaSpawn(am, "Des_T",  new Vector3f( 52f, 0f, -4f), new ColorRGBA(1.0f, 0.45f, 0.12f, 1f));

        centroZonaA = new Vector3f(-6f, 0f, 38f);
        centroZonaB = new Vector3f(-38f, 0f, -24f);
        decorarSitioBomba(am, "Des_A", centroZonaA, new ColorRGBA(0.95f, 0.55f, 0.12f, 1f));
        decorarSitioBomba(am, "Des_B", centroZonaB, new ColorRGBA(0.20f, 0.55f, 0.95f, 1f));

        // Callouts especificos primero, generales despues
        registrarCallout("PALACIO A", 16f, 48f, 28f, 52f);
        registrarCallout("TICKET / CT", -44f, -28f, 24f, 48f);
        registrarCallout("TRIPLE / SITIO A", -20f, 16f, 26f, 54f);
        registrarCallout("RAMPA A / TETRIS", 12f, 48f, 8f, 26f);
        registrarCallout("WINDOW", -24f, -8f, -12f, 6f);
        registrarCallout("CONNECTOR", -10f, 6f, 6f, 22f);
        registrarCallout("JUNGLE", -28f, -10f, 8f, 24f);
        registrarCallout("B APPS / BALCON", -44f, 16f, -54f, -38f);
        registrarCallout("MARKET", -58f, -22f, -12f, 10f);
        registrarCallout("SITIO B (VAN)", -58f, -22f, -42f, -14f);
        registrarCallout("SHORT / CATWALK", -24f, 20f, -38f, -20f);
        registrarCallout("TOP MID", 18f, 46f, -12f, 8f);
        registrarCallout("MID", -10f, 18f, -16f, 8f);
        registrarCallout("SPAWN CT", -58f, -44f, 18f, 42f);
        registrarCallout("SPAWN T", 44f, 58f, -18f, 12f);

        // Grafo tactico de waypoints 100% despejado
        int wCT        = agregarWaypoint(-49f, 1.5f, 30f);
        int wCT_Exit   = agregarWaypoint(-35f, 1.5f, 29f);
        int wCT_A      = agregarWaypoint(-22f, 1.5f, 29f);
        int wSitioA    = agregarWaypoint( -4f, 1.5f, 32f);
        int wJun       = agregarWaypoint(-15f, 1.5f, 16f);
        int wCon       = agregarWaypoint( -2f, 1.5f, 14f);
        int wMidC      = agregarWaypoint( -2f, 1.5f, -4f);
        int wTAppsTurn = agregarWaypoint( 21f, 1.5f, -4f);
        int wTopMid    = agregarWaypoint( 36f, 1.5f, -4f);
        int wT         = agregarWaypoint( 51f, 1.5f, -4f);
        int wTAppsIn   = agregarWaypoint( 21f, 1.5f, -47f);
        int wBAppsE    = agregarWaypoint(  0f, 3.9f, -47f);
        int wBAppsBalc = agregarWaypoint(-39f, 3.9f, -45f);
        int wBBalcBot  = agregarWaypoint(-39f, 1.5f, -24f);
        int wSitioB    = agregarWaypoint(-34f, 1.5f, -21f);
        int wCatE      = agregarWaypoint( 21f, 1.5f, -28f);
        int wCatW      = agregarWaypoint(-16f, 1.5f, -28f);
        int wBShort    = agregarWaypoint(-24f, 1.5f, -21f);
        int wCTMkt     = agregarWaypoint(-42f, 1.5f, 16f);
        int wMkt       = agregarWaypoint(-44f, 1.5f, -2f);
        int wBDoor     = agregarWaypoint(-44.5f, 1.5f, -18f);
        int wTA        = agregarWaypoint( 51f, 1.5f, 16f);
        int wARamp     = agregarWaypoint( 26f, 1.5f, 16f);
        int wPalT      = agregarWaypoint( 52f, 1.5f, 40f);
        int wPalTop    = agregarWaypoint( 38f, 3.9f, 40f);
        int wPalExit   = agregarWaypoint( 21f, 3.9f, 32f);
        int wPalDrop   = agregarWaypoint( 21f, 1.5f, 16f);

        conectarWaypoints(wCT, wCT_Exit); conectarWaypoints(wCT_Exit, wCT_A);
        conectarWaypoints(wCT_A, wSitioA); conectarWaypoints(wCT_A, wJun);
        conectarWaypoints(wJun, wCon); conectarWaypoints(wCon, wSitioA);
        conectarWaypoints(wCon, wMidC);
        conectarWaypoints(wMidC, wTAppsTurn); conectarWaypoints(wTAppsTurn, wTopMid);
        conectarWaypoints(wTopMid, wT);
        conectarWaypoints(wTAppsTurn, wTAppsIn); conectarWaypoints(wTAppsIn, wBAppsE);
        conectarWaypoints(wBAppsE, wBAppsBalc); conectarWaypoints(wBAppsBalc, wBBalcBot);
        conectarWaypoints(wBBalcBot, wSitioB);
        conectarWaypoints(wTAppsTurn, wCatE); conectarWaypoints(wCatE, wCatW);
        conectarWaypoints(wCatW, wBShort); conectarWaypoints(wBShort, wSitioB);
        conectarWaypoints(wCT, wCTMkt); conectarWaypoints(wCTMkt, wMkt);
        conectarWaypoints(wMkt, wBDoor); conectarWaypoints(wBDoor, wBBalcBot);
        conectarWaypoints(wT, wTA); conectarWaypoints(wTA, wARamp);
        conectarWaypoints(wARamp, wSitioA);
        conectarWaypoints(wTA, wPalT); conectarWaypoints(wPalT, wPalTop);
        conectarWaypoints(wPalTop, wPalExit); conectarWaypoints(wPalExit, wPalDrop);
        conectarWaypoints(wPalDrop, wARamp);

        puntosDefensaA.add(new Vector3f(-22f, 1.5f, 44f));
        puntosDefensaA.add(new Vector3f(-16f, 1.5f, 28f));
        puntosDefensaA.add(new Vector3f(  5f, 1.5f, 42f));
        puntosDefensaB.add(new Vector3f(-50f, 1.5f, -28f));
        puntosDefensaB.add(new Vector3f(-28f, 1.5f, -24f));
        puntosDefensaB.add(new Vector3f(-44f, 1.5f, -8f));
        puntosDefensaMid.add(new Vector3f(-14f, 3.7f, -3f));
        puntosDefensaMid.add(new Vector3f( -2f, 1.5f, 14f));
    }

    private void muro(AssetManager am, String nombre, float x1, float x2, float z1, float z2, float yTop) {
        crearMuroRect(am, nombre, x1, x2, z1, z2, 0f, yTop, COL_ARENISCA, COL_PIEDRA, COL_TERRACOTA, 4);
    }
}