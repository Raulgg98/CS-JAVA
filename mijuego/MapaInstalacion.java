package com.mijuego;

import com.jme3.asset.AssetManager;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;

/**
 * Mapa Instalacion basado en CS2 Nuke (dos alturas reales sin superposicion):
 * - Nivel superior (y = 2.4): Sitio A con dos Silos de Reactor, Squeaky, Hut, Lobby y Heaven (y = 4.4)
 * - Nivel inferior (y = 0.0): Sub-Reactor B (NO), Outside Yard (Este) con Rojo, Silo, Garage y Secreto
 * - 3 rampas suaves conectan ambos niveles (Ramp Room A->B, T-Lobby, Main->Outside)
 */
public class MapaInstalacion extends MapaBase {

    private static final ColorRGBA COL_SUELO    = new ColorRGBA(0.20f, 0.22f, 0.26f, 1f);
    private static final ColorRGBA COL_PLANTA_A = new ColorRGBA(0.32f, 0.35f, 0.40f, 1f);
    private static final ColorRGBA COL_MURO     = new ColorRGBA(0.68f, 0.72f, 0.76f, 1f);
    private static final ColorRGBA COL_ZOCALO   = new ColorRGBA(0.20f, 0.24f, 0.28f, 1f);
    private static final ColorRGBA COL_AMARILLO = new ColorRGBA(0.86f, 0.64f, 0.14f, 1f);
    private static final ColorRGBA COL_SQUEAKY  = new ColorRGBA(0.16f, 0.48f, 0.80f, 1f);
    private static final ColorRGBA COL_ROJO     = new ColorRGBA(0.74f, 0.22f, 0.20f, 1f);
    private static final ColorRGBA COL_REACTOR  = new ColorRGBA(0.16f, 0.68f, 0.82f, 1f);
    private static final ColorRGBA COL_ACERO    = new ColorRGBA(0.34f, 0.40f, 0.46f, 1f);
    private static final float H = 6.2f;

    public MapaInstalacion() {
        super("MapaInstalacion");
    }

    @Override
    public void construir(AssetManager am) {
        // Nivel inferior completo (y = 0): Outside Yard, Secreto, T Spawn, CT Spawn, Sub-Reactor B
        crearSueloRect(am, "SueloInst_Inf", -58f, 58f, -54f, 54f, 0f, 1.0f, COL_SUELO, 0, 14f);

        // Plataforma superior real (y = 2.4): Lobby + Hut + Squeaky + Sitio A
        crearSueloRect(am, "UpperDeck_A", -38f, 14f, -22f, 28f, 2.4f, 2.4f, COL_PLANTA_A, 0, 18f);

        // Heaven catwalk elevado sobre Sitio A (y = 4.4)
        crearSueloRect(am, "Heaven_Deck", -10f, 12f, -22f, -16f, 4.4f, 0.45f, COL_ACERO, 2, 24f);
        crearRampaRectX(am, "Rampa_HeavenA", -21f, -17f, -20f, -10f, 2.4f, 4.4f, COL_AMARILLO, 2);

        // 3 Rampas suaves entre nivel 0 y nivel 2.4 (pendiente ~13.5 grados)
        crearRampaRectZ(am, "Rampa_AB",      -38f, -28f, -32f, -22f, 0f, 2.4f, COL_AMARILLO, 2);
        crearRampaRectZ(am, "Rampa_TLobby",  -26f, -16f,  38f,  28f, 0f, 2.4f, COL_ACERO, 2);
        crearRampaRectX(am, "Rampa_MainOut",  -6f,   4f,  24f,  14f, 0f, 2.4f, COL_AMARILLO, 2);

        // Barandillas de seguridad en bordes del deck superior (sin bloquear rampas)
        crearBloqueRect(am, "Bar_N1", -28f, -10f, -22f, -21.6f, 2.4f, 3.5f, COL_AMARILLO, 2);
        crearBloqueRect(am, "Bar_S1", -38f, -26f,  27.6f, 28f,  2.4f, 3.5f, COL_AMARILLO, 2);
        crearBloqueRect(am, "Bar_S2", -16f,  14f,  27.6f, 28f,  2.4f, 3.5f, COL_AMARILLO, 2);
        crearBloqueRect(am, "Bar_E1",  13.6f, 14f, -16f, -6f,   2.4f, 3.5f, COL_AMARILLO, 2);
        crearBloqueRect(am, "Bar_E2",  13.6f, 14f,   4f, 28f,   2.4f, 3.5f, COL_AMARILLO, 2);

        // Perimetro exterior
        muro(am, "Inst_PerN", -58f, 58f, -54f, -52f, H + 2f);
        muro(am, "Inst_PerS", -58f, 58f,  52f,  54f, H + 2f);
        muro(am, "Inst_PerO", -58f, -56f, -54f, 54f, H + 2f);
        muro(am, "Inst_PerE",  56f,  58f, -54f, 54f, H + 2f);

        // === LOBBY, SQUEAKY, HUT Y SITIO A (y = 2.4) ===
        crearMuroRect(am, "Lobby_SepO", -38f, -26f, 8f, 11f, 2.4f, 2.4f + 4.8f, COL_MURO, COL_ZOCALO, COL_SQUEAKY, 1);
        crearMuroRect(am, "Lobby_SepE", -16f,   4f, 8f, 11f, 2.4f, 2.4f + 4.8f, COL_MURO, COL_ZOCALO, COL_AMARILLO, 1);
        crearDintelRect(am, "Squeaky_Marco", -26f, -16f, 8.5f, 10.5f, 6.2f, 7.2f, COL_SQUEAKY);
        crearVentanaCristal(am, "Control_Cristal", new Vector3f(-6f, 4.9f, 9.5f), new Vector3f(4.0f, 1.1f, 0.14f));

        // Silos gemelos de reactor en Sitio A
        crearCilindroSolido(am, "SiloA_1", -16f, -6f, 2.4f, 3.6f, 1.6f, COL_ACERO, 5);
        crearCilindroSolido(am, "SiloA_2",  -4f, -6f, 2.4f, 3.6f, 1.6f, COL_ACERO, 5);

        // === SUB-REACTOR B (y = 0, Noroeste) ===
        crearCilindroSolido(am, "ReactorB_Nucleo", -14f, -42f, 0f, 4.8f, 2.2f, COL_REACTOR, 5);
        muro(am, "B_MuroSE", 14f, 17f, -36f, -30f, H);
        crearBloqueRect(am, "B_Consola", -36f, -28f, -48f, -44f, 0f, 1.25f, COL_ACERO, 2);

        // === OUTSIDE YARD (y = 0, Este): Rojo, Silo, Garage ===
        crearContenedor(am, "Out_Rojo", 38f, 46f, -12f, -4f, 0f, 2.6f, COL_ROJO);
        crearContenedor(am, "Out_Silo", 26f, 36f,  10f, 20f, 0f, 2.4f, COL_ACERO);
        crearRampaRectZ(am, "Rampa_SiloOut", 28f, 34f, 30f, 20f, 0f, 2.4f, COL_ACERO, 2);
        muro(am, "Garage_Pared", 36f, 56f, -28f, -24f, H);

        // Props y faroles
        crearBarril(am, "Inst_BarrilA", new Vector3f(-26f, 2.4f, -10f), COL_AMARILLO, COL_ZOCALO);
        crearBarril(am, "Inst_BarrilB", new Vector3f(  2f, 0f, -46f), COL_REACTOR, COL_ZOCALO);
        crearLuminariaPoste(am, "Inst_LuzA", new Vector3f(-34f, 2.4f, -16f), 4.4f, new ColorRGBA(1.0f, 0.80f, 0.38f, 1f));
        crearLuminariaPoste(am, "Inst_LuzB", new Vector3f(-38f, 0f, -38f), 4.8f, new ColorRGBA(0.28f, 0.88f, 1.0f, 1f));
        crearLuminariaPoste(am, "Inst_LuzOut", new Vector3f(48f, 0f, 12f), 5.0f, new ColorRGBA(0.90f, 0.94f, 1.0f, 1f));

        // Spawns (T SO <-> CT NE)
        spawnsTerroristas.add(new Vector3f(-42f, 1.5f, 42f));
        spawnsTerroristas.add(new Vector3f(-46f, 1.5f, 38f));
        spawnsTerroristas.add(new Vector3f(-38f, 1.5f, 38f));
        spawnsTerroristas.add(new Vector3f(-46f, 1.5f, 46f));
        spawnsTerroristas.add(new Vector3f(-38f, 1.5f, 46f));

        spawnsAntiTerroristas.add(new Vector3f(46f, 1.5f, -40f));
        spawnsAntiTerroristas.add(new Vector3f(50f, 1.5f, -36f));
        spawnsAntiTerroristas.add(new Vector3f(42f, 1.5f, -36f));
        spawnsAntiTerroristas.add(new Vector3f(50f, 1.5f, -44f));
        spawnsAntiTerroristas.add(new Vector3f(42f, 1.5f, -44f));

        spawnsFFA.add(new Vector3f(-21f, 3.9f,  20f));
        spawnsFFA.add(new Vector3f(-21f, 3.9f, -12f));
        spawnsFFA.add(new Vector3f(  9f, 3.9f,  -1f));
        spawnsFFA.add(new Vector3f( 31f, 1.5f,  -1f));
        spawnsFFA.add(new Vector3f( 48f, 1.5f,  12f));
        spawnsFFA.add(new Vector3f( 24f, 1.5f, -42f));
        spawnsFFA.add(new Vector3f(-33f, 1.5f, -36f));

        decorarZonaSpawn(am, "Inst_T",  new Vector3f(-42f, 0f,  42f), new ColorRGBA(1.0f, 0.45f, 0.12f, 1f));
        decorarZonaSpawn(am, "Inst_CT", new Vector3f( 46f, 0f, -40f), new ColorRGBA(0.15f, 0.78f, 1.0f, 1f));

        centroZonaA = new Vector3f(-12f, 2.4f, -12f);
        centroZonaB = new Vector3f(-14f, 0.0f, -42f);
        decorarSitioBomba(am, "Inst_A", centroZonaA, new ColorRGBA(0.95f, 0.55f, 0.12f, 1f));
        decorarSitioBomba(am, "Inst_B", centroZonaB, new ColorRGBA(0.20f, 0.55f, 0.95f, 1f));

        registrarCallout("HEAVEN A", -12f, 14f, -24f, -15f);
        registrarCallout("SQUEAKY", -28f, -14f, 4f, 14f);
        registrarCallout("SITIO A (SILOS)", -36f, 14f, -22f, 8f);
        registrarCallout("LOBBY", -38f, 14f, 10f, 28f);
        registrarCallout("RAMPA A-B", -42f, -24f, -36f, -18f);
        registrarCallout("SUB-REACTOR B", -48f, 14f, -52f, -32f);
        registrarCallout("SECRETO", 14f, 36f, -48f, -34f);
        registrarCallout("OUTSIDE (ROJO)", 16f, 56f, -24f, 48f);
        registrarCallout("SPAWN CT", 34f, 56f, -52f, -28f);
        registrarCallout("SPAWN T", -56f, -30f, 30f, 52f);

        // Waypoints despejados respetando ambas alturas (0 -> y=1.5, 2.4 -> y=3.9)
        int wT       = agregarWaypoint(-42f, 1.5f,  42f);
        int wTLobbyB = agregarWaypoint(-21f, 1.5f,  42f);
        int wLobbyIn = agregarWaypoint(-21f, 3.9f,  20f);
        int wSqueaky = agregarWaypoint(-21f, 3.9f,   8f);
        int wSitioA  = agregarWaypoint(-21f, 3.9f, -12f);
        int wAEast   = agregarWaypoint(  9f, 3.9f, -12f);
        int wMainIn  = agregarWaypoint(  9f, 3.9f,  -1f);
        int wOutMid  = agregarWaypoint( 31f, 1.5f,  -1f);
        int wOutEast = agregarWaypoint( 48f, 1.5f,  -1f);
        int wTOutS   = agregarWaypoint( 48f, 1.5f,  42f);
        int wCTOut   = agregarWaypoint( 31f, 1.5f, -26f);
        int wCT      = agregarWaypoint( 46f, 1.5f, -40f);
        int wSecreto = agregarWaypoint( 24f, 1.5f, -42f);
        int wBEast   = agregarWaypoint( -4f, 1.5f, -42f);
        int wBNorth  = agregarWaypoint(-14f, 1.5f, -48f);
        int wSitioB  = agregarWaypoint(-22f, 1.5f, -42f);
        int wRampTop = agregarWaypoint(-33f, 3.9f, -18f);
        int wRampBot = agregarWaypoint(-33f, 1.5f, -36f);

        conectarWaypoints(wT, wTLobbyB); conectarWaypoints(wTLobbyB, wLobbyIn);
        conectarWaypoints(wLobbyIn, wSqueaky); conectarWaypoints(wSqueaky, wSitioA);
        conectarWaypoints(wSitioA, wAEast); conectarWaypoints(wAEast, wMainIn);
        conectarWaypoints(wMainIn, wOutMid);
        conectarWaypoints(wT, wTOutS); conectarWaypoints(wTOutS, wOutEast);
        conectarWaypoints(wOutEast, wOutMid);
        conectarWaypoints(wOutMid, wCTOut); conectarWaypoints(wCTOut, wCT);
        conectarWaypoints(wCT, wSecreto); conectarWaypoints(wSecreto, wBEast);
        conectarWaypoints(wBEast, wBNorth); conectarWaypoints(wBNorth, wSitioB);
        conectarWaypoints(wSitioA, wRampTop); conectarWaypoints(wRampTop, wRampBot);
        conectarWaypoints(wRampBot, wSitioB);

        puntosDefensaA.add(new Vector3f(  0f, 5.9f, -19f));
        puntosDefensaA.add(new Vector3f(-28f, 3.9f,  -8f));
        puntosDefensaB.add(new Vector3f(-30f, 1.5f, -48f));
        puntosDefensaB.add(new Vector3f(  4f, 1.5f, -46f));
        puntosDefensaMid.add(new Vector3f(31f, 1.5f, -10f));
        puntosDefensaMid.add(new Vector3f( 9f, 3.9f,   0f));
    }

    private void muro(AssetManager am, String nombre, float x1, float x2, float z1, float z2, float yTop) {
        crearMuroRect(am, nombre, x1, x2, z1, z2, 0f, yTop, COL_MURO, COL_ZOCALO, COL_AMARILLO, 1);
    }
}