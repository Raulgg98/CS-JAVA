package com.mijuego;

import com.jme3.asset.AssetManager;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;

/**
 * Mapa Ciudadela basado en CS2 Anubis:
 * - CT Spawn al Norte, TT Spawn al Sur
 * - Canal central de agua real navegable (y = 0) rodeado por plazas elevadas (y = 1.0)
 * - Tres cruces: Puente Medio, Pasarela Oeste (B) y Puente A (Este) + rampas a Agua y Cuarto
 * - Sitio A (NE) con Cielito elevado (Heaven) y obelisco; Sitio B (O) con Ruinas, Columnas y Pilar
 */
public class MapaCiudadela extends MapaBase {

    private static final ColorRGBA COL_ARENA      = new ColorRGBA(0.78f, 0.68f, 0.50f, 1f);
    private static final ColorRGBA COL_LOSA       = new ColorRGBA(0.68f, 0.59f, 0.44f, 1f);
    private static final ColorRGBA COL_CANAL_PISO = new ColorRGBA(0.28f, 0.34f, 0.32f, 1f);
    private static final ColorRGBA COL_MURO       = new ColorRGBA(0.84f, 0.74f, 0.56f, 1f);
    private static final ColorRGBA COL_ZOCALO     = new ColorRGBA(0.46f, 0.38f, 0.28f, 1f);
    private static final ColorRGBA COL_TURQUESA   = new ColorRGBA(0.16f, 0.46f, 0.52f, 1f);
    private static final ColorRGBA COL_TERRACOTA  = new ColorRGBA(0.74f, 0.36f, 0.22f, 1f);
    private static final ColorRGBA COL_MADERA     = new ColorRGBA(0.56f, 0.36f, 0.18f, 1f);
    private static final float H = 7.0f;

    public MapaCiudadela() {
        super("MapaCiudadela");
    }

    @Override
    public void construir(AssetManager am) {
        // Fondo del canal (y = 0) + lamina de agua translucida (y = 0.18 en nodoDecor)
        crearSueloRect(am, "FondoCanal", -58f, 58f, -60f, 60f, 0f, 1.0f, COL_CANAL_PISO, 4, 12f);
        crearAguaRect(am, "AguaCanal", -56f, 56f, -8f, 12f, 0.18f);

        // Plazas elevadas Norte (CT + A) y Sur (TT + B) en y = 1.0
        crearSueloRect(am, "PlazaNorte", -58f, 58f, -60f, -8f, 1.0f, 1.0f, COL_ARENA, 4, 10f);
        crearSueloRect(am, "PlazaSur",   -58f, 58f,  12f, 60f, 1.0f, 1.0f, COL_ARENA, 4, 10f);

        // Puentes sobre el canal (y = 1.0)
        crearSueloRect(am, "Puente_Medio",   -7f,   7f, -8f, 12f, 1.0f, 0.5f, COL_LOSA, 4, 12f);
        crearSueloRect(am, "Pasarela_Oeste", -46f, -32f, -8f, 12f, 1.0f, 0.5f, COL_LOSA, 4, 12f);
        crearSueloRect(am, "Puente_A",        36f,  50f, -8f, 12f, 1.0f, 0.5f, COL_LOSA, 4, 12f);

        // Rampas suaves desde el agua (y = 0 -> y = 1.0, pendiente ~9.5 grados)
        crearRampaRectZ(am, "RampaCanal_ON", -24f, -14f, -2f, -8f, 0f, 1.0f, COL_LOSA, 4);
        crearRampaRectZ(am, "RampaCanal_OS", -24f, -14f,  6f, 12f, 0f, 1.0f, COL_LOSA, 4);
        crearRampaRectZ(am, "RampaCanal_EN",  18f,  28f, -2f, -8f, 0f, 1.0f, COL_LOSA, 4);
        crearRampaRectZ(am, "RampaCanal_ES",  18f,  28f,  6f, 12f, 0f, 1.0f, COL_LOSA, 4);

        // Cielito (Heaven) elevado en Sitio A (y = 3.2)
        crearSueloRect(am, "CielitoA_Deck", 22f, 34f, -44f, -34f, 3.2f, 0.45f, COL_LOSA, 4, 12f);
        crearRampaRectX(am, "Rampa_CielitoA", -43f, -35f, 12f, 22f, 1.0f, 3.2f, COL_MURO, 4);

        // Perimetro exterior + recortes silueta Anubis
        muro(am, "Anu_PerN", -58f, 58f, -60f, -58f, H + 2f);
        muro(am, "Anu_PerS", -58f, 58f,  58f,  60f, H + 2f);
        muro(am, "Anu_PerO", -58f, -56f, -60f, 60f, H + 2f);
        muro(am, "Anu_PerE",  56f,  58f, -60f, 60f, H + 2f);
        muro(am, "Cut_NO",   -56f, -34f, -58f, -32f, H);
        muro(am, "Cut_SE",    48f,  56f,  44f,  58f, H);

        // === MEDIO Y VENTANA ===
        muro(am, "Mid_ParedO",    -11f, -8f, -34f, -12f, H);
        muro(am, "Mid_ParedE",      8f, 11f, -34f, -12f, H);
        muro(am, "Mid_VentanaS_O", -11f, -8f, 12f, 26f, H);
        muro(am, "Mid_VentanaS_E",   8f, 11f, 12f, 26f, H);
        crearDintelRect(am, "Mid_ArcoPuente", -8f, 8f, -10f, -7f, 5.2f, H, COL_TURQUESA);
        crearToldo(am, "Mid_Toldo", -7f, 7f, -2f, 6f, 5.4f, COL_TERRACOTA);

        // === SITIO A (Noreste) ===
        muro(am, "A_ParedO", 18f, 21f, -34f, -20f, H);
        crearCilindroSolido(am, "A_Pilar", 36f, -30f, 1.0f, 5.5f, 1.5f, COL_MURO, 4);
        crearBloqueRect(am, "A_Default", 40f, 45f, -27f, -22f, 1.0f, 3.3f, COL_TURQUESA, 4);
        crearCajaMadera(am, "A_Ninja", new Vector3f(52f, 1.0f, -38f), new Vector3f(1.8f, 1.15f, 1.8f), COL_MADERA);
        crearSacosArena(am, "A_Cabecera", new Vector3f(28f, 1.0f, -20f), 0.35f, COL_ARENA);

        // === SITIO B (Oeste) ===
        muro(am, "B_ParedE", -26f, -23f, 22f, 36f, H);
        crearCilindroSolido(am, "B_Pilar", -39f, 26f, 1.0f, 5.6f, 1.6f, COL_MURO, 4);
        crearBloqueRect(am, "B_Default", -48f, -43f, 14f, 19f, 1.0f, 3.2f, COL_TERRACOTA, 4);
        crearGrupoCajasCS(am, "B_FondoCajas", new Vector3f(-51f, 1.0f, 48f), COL_MADERA, COL_TURQUESA);
        crearCilindroSolido(am, "Columna_Ruina1", -28f, 50f, 1.0f, 5.2f, 1.1f, COL_MURO, 4);
        crearCilindroSolido(am, "Columna_Ruina2", -46f, 50f, 1.0f, 5.2f, 1.1f, COL_MURO, 4);

        // Coberturas extra y faroles calidos
        crearCajaMadera(am, "Canal_Caja", new Vector3f(2f, 0f, -3f), new Vector3f(1.4f, 0.9f, 1.4f), COL_MADERA);
        crearBarril(am, "Anu_Barril1", new Vector3f(45f, 1.0f, -15f), COL_TERRACOTA, COL_MURO);
        crearBarril(am, "Anu_Barril2", new Vector3f(-46f, 1.0f, 24f), COL_TURQUESA, COL_MURO);
        crearLuminariaPoste(am, "Anu_LuzA", new Vector3f(50f, 1.0f, -24f), 4.6f, new ColorRGBA(1.0f, 0.80f, 0.42f, 1f));
        crearLuminariaPoste(am, "Anu_LuzB", new Vector3f(-50f, 1.0f, 20f), 4.6f, new ColorRGBA(0.32f, 0.88f, 0.94f, 1f));
        crearLuminariaPoste(am, "Anu_LuzPuente", new Vector3f(6f, 1.0f, 2f), 4.4f, new ColorRGBA(1.0f, 0.86f, 0.56f, 1f));

        // Spawns (CT Norte y = 2.5 <-> TT Sur y = 2.5)
        spawnsAntiTerroristas.add(new Vector3f(-10f, 2.5f, -48f));
        spawnsAntiTerroristas.add(new Vector3f(-16f, 2.5f, -48f));
        spawnsAntiTerroristas.add(new Vector3f( -4f, 2.5f, -48f));
        spawnsAntiTerroristas.add(new Vector3f(-13f, 2.5f, -52f));
        spawnsAntiTerroristas.add(new Vector3f( -7f, 2.5f, -52f));

        spawnsTerroristas.add(new Vector3f( -4f, 2.5f, 48f));
        spawnsTerroristas.add(new Vector3f(-10f, 2.5f, 48f));
        spawnsTerroristas.add(new Vector3f(  2f, 2.5f, 48f));
        spawnsTerroristas.add(new Vector3f( -7f, 2.5f, 52f));
        spawnsTerroristas.add(new Vector3f( -1f, 2.5f, 52f));

        spawnsFFA.add(new Vector3f(  0f, 2.5f,   2f));
        spawnsFFA.add(new Vector3f( 23f, 1.5f,   2f));
        spawnsFFA.add(new Vector3f(-19f, 1.5f,   2f));
        spawnsFFA.add(new Vector3f( 43f, 2.5f,   2f));
        spawnsFFA.add(new Vector3f(-39f, 2.5f,   2f));
        spawnsFFA.add(new Vector3f( 43f, 2.5f,  18f));
        spawnsFFA.add(new Vector3f(-39f, 2.5f, -16f));
        spawnsFFA.add(new Vector3f(  0f, 2.5f, -36f));

        decorarZonaSpawn(am, "Anu_CT", new Vector3f(-10f, 1.0f, -48f), new ColorRGBA(0.15f, 0.78f, 1.0f, 1f));
        decorarZonaSpawn(am, "Anu_TT", new Vector3f( -4f, 1.0f,  48f), new ColorRGBA(1.0f, 0.45f, 0.12f, 1f));

        centroZonaA = new Vector3f(38f, 1.0f, -24f);
        centroZonaB = new Vector3f(-39f, 1.0f, 20f);
        decorarSitioBomba(am, "Anu_A", centroZonaA, new ColorRGBA(0.95f, 0.55f, 0.12f, 1f));
        decorarSitioBomba(am, "Anu_B", centroZonaB, new ColorRGBA(0.20f, 0.55f, 0.95f, 1f));

        registrarCallout("CIELITO A", 20f, 36f, -46f, -32f);
        registrarCallout("SITIO A (PILAR)", 20f, 56f, -44f, -10f);
        registrarCallout("SITIO B (PILAR)", -56f, -24f, 12f, 36f);
        registrarCallout("COLUMNAS / FONDO B", -56f, -24f, 36f, 58f);
        registrarCallout("CANAL / AGUA", -32f, 36f, -8f, 12f);
        registrarCallout("PUENTE MEDIO", -8f, 8f, -8f, 12f);
        registrarCallout("CUARTO B", -26f, -12f, 12f, 26f);
        registrarCallout("TEMPLO", -44f, -12f, -32f, -8f);
        registrarCallout("MAIN A / PUENTE", 36f, 54f, -8f, 28f);
        registrarCallout("MEDIO", -10f, 10f, -36f, 36f);
        registrarCallout("SPAWN CT", -28f, 8f, -58f, -40f);
        registrarCallout("SPAWN TT", -24f, 12f, 40f, 58f);

        // Waypoints verificados (y = 2.5 en plazas/puentes, y = 1.5 en canal)
        int wCT       = agregarWaypoint(-10f, 2.5f, -48f);
        int wCTA      = agregarWaypoint( 16f, 2.5f, -48f);
        int wANorte   = agregarWaypoint( 48f, 2.5f, -48f);
        int wAEast    = agregarWaypoint( 48f, 2.5f, -16f);
        int wSitioA   = agregarWaypoint( 38f, 2.5f, -16f);
        int wMidN     = agregarWaypoint(  0f, 2.5f, -36f);
        int wPuenteM  = agregarWaypoint(  0f, 2.5f,   2f);
        int wMidS     = agregarWaypoint(  0f, 2.5f,  32f);
        int wTT       = agregarWaypoint( -4f, 2.5f,  48f);
        int wMidDoorE = agregarWaypoint( 14f, 2.5f,  32f);
        int wCanalES  = agregarWaypoint( 23f, 2.5f,  16f);
        int wCanalE   = agregarWaypoint( 23f, 1.5f,   2f);
        int wCanalEN  = agregarWaypoint( 23f, 2.5f, -16f);
        int wMidDoorO = agregarWaypoint(-14f, 2.5f,  32f);
        int wCanalOS  = agregarWaypoint(-19f, 2.5f,  16f);
        int wCanalO   = agregarWaypoint(-19f, 1.5f,   2f);
        int wCanalON  = agregarWaypoint(-19f, 2.5f, -16f);
        int wTemploO  = agregarWaypoint(-39f, 2.5f, -16f);
        int wBridgeB  = agregarWaypoint(-39f, 2.5f,   2f);
        int wSitioB   = agregarWaypoint(-39f, 2.5f,  16f);
        int wTBCol    = agregarWaypoint(-34f, 2.5f,  44f);
        int wBFondo   = agregarWaypoint(-48f, 2.5f,  36f);
        int wTAEast   = agregarWaypoint( 43f, 2.5f,  40f);
        int wAMainS   = agregarWaypoint( 43f, 2.5f,  18f);
        int wPuenteA  = agregarWaypoint( 43f, 2.5f,   2f);

        conectarWaypoints(wCT, wCTA); conectarWaypoints(wCTA, wANorte);
        conectarWaypoints(wANorte, wAEast); conectarWaypoints(wAEast, wSitioA);
        conectarWaypoints(wCT, wMidN); conectarWaypoints(wMidN, wPuenteM);
        conectarWaypoints(wPuenteM, wMidS); conectarWaypoints(wMidS, wTT);
        conectarWaypoints(wMidS, wMidDoorE); conectarWaypoints(wMidDoorE, wCanalES);
        conectarWaypoints(wCanalES, wCanalE); conectarWaypoints(wCanalE, wCanalEN);
        conectarWaypoints(wCanalEN, wSitioA);
        conectarWaypoints(wMidS, wMidDoorO); conectarWaypoints(wMidDoorO, wCanalOS);
        conectarWaypoints(wCanalOS, wCanalO); conectarWaypoints(wCanalO, wCanalON);
        conectarWaypoints(wCanalON, wTemploO); conectarWaypoints(wTemploO, wBridgeB);
        conectarWaypoints(wBridgeB, wSitioB);
        conectarWaypoints(wCanalOS, wSitioB);
        conectarWaypoints(wCT, wTemploO);
        conectarWaypoints(wTT, wTBCol); conectarWaypoints(wTBCol, wBFondo); conectarWaypoints(wBFondo, wSitioB);
        conectarWaypoints(wTT, wTAEast); conectarWaypoints(wTAEast, wAMainS);
        conectarWaypoints(wAMainS, wPuenteA); conectarWaypoints(wPuenteA, wAEast);

        puntosDefensaA.add(new Vector3f(48f, 2.5f, -34f));
        puntosDefensaA.add(new Vector3f(28f, 4.7f, -39f));
        puntosDefensaA.add(new Vector3f(28f, 2.5f, -14f));
        puntosDefensaB.add(new Vector3f(-48f, 2.5f, 28f));
        puntosDefensaB.add(new Vector3f(-28f, 2.5f, 16f));
        puntosDefensaMid.add(new Vector3f( 0f, 2.5f, -20f));
        puntosDefensaMid.add(new Vector3f( 0f, 2.5f,  20f));
    }

    private void muro(AssetManager am, String nombre, float x1, float x2, float z1, float z2, float yTop) {
        crearMuroRect(am, nombre, x1, x2, z1, z2, 0f, yTop, COL_MURO, COL_ZOCALO, COL_TURQUESA, 4);
    }
}