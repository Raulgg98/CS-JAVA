package com.mijuego;

import com.jme3.asset.AssetManager;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;

/**
 * Mapa Desierto (estilo CS2 Mirage / Dust2):
 * - Mid con Puertas Dobles, Ventana Sniper elevada y Pasarela (Catwalk) hacia B/A
 * - Sitio A con Rampa A, Balcon de Palacio elevado, Tetris y Cajas Triple
 * - Sitio B con Apartamentos, Furgoneta/Cajas de salto y Ventana de Mercado
 */
public class MapaDesierto extends MapaBase {

    private static final ColorRGBA COL_ARENA      = new ColorRGBA(0.76f, 0.66f, 0.48f, 1f);
    private static final ColorRGBA COL_EMPEDRADO  = new ColorRGBA(0.62f, 0.54f, 0.42f, 1f);
    private static final ColorRGBA COL_ARENISCA   = new ColorRGBA(0.84f, 0.74f, 0.56f, 1f);
    private static final ColorRGBA COL_PIEDRA     = new ColorRGBA(0.46f, 0.39f, 0.28f, 1f);
    private static final ColorRGBA COL_TERRACOTA  = new ColorRGBA(0.74f, 0.34f, 0.22f, 1f);
    private static final ColorRGBA COL_MADERA     = new ColorRGBA(0.56f, 0.36f, 0.18f, 1f);
    private static final ColorRGBA COL_METAL      = new ColorRGBA(0.24f, 0.34f, 0.42f, 1f);
    private static final ColorRGBA COL_TOLDO      = new ColorRGBA(0.18f, 0.44f, 0.66f, 1f);

    public MapaDesierto() {
        super("MapaDesierto");
    }

    @Override
    public void construir(AssetManager assetManager) {
        // Suelos diferenciados
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, "SueloDes",
                new Vector3f(0f, -0.5f, 0f), new Vector3f(62f, 0.5f, 62f), COL_ARENA, 0, 8f));
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, "PlazaDesA",
                new Vector3f(-42f, 0.01f, -25f), new Vector3f(18f, 0.01f, 17f), COL_EMPEDRADO, 0, 12f));
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, "PlazaDesB",
                new Vector3f(42f, 0.01f, -24f), new Vector3f(18f, 0.01f, 17f), COL_EMPEDRADO, 0, 12f));
        nodoMapa.attachChild(crearBloqueTexturizado(assetManager, "SueloMidDes",
                new Vector3f(0f, 0.01f, 2f), new Vector3f(12f, 0.01f, 28f), COL_EMPEDRADO, 0, 12f));

        // Perimetro exterior
        muro(assetManager, "Des_PerN", new Vector3f(0f, 3.4f, -62f), new Vector3f(62f, 3.4f, 1f));
        muro(assetManager, "Des_PerS", new Vector3f(0f, 3.4f,  62f), new Vector3f(62f, 3.4f, 1f));
        muro(assetManager, "Des_PerE", new Vector3f( 62f, 3.4f, 0f), new Vector3f(1f, 3.4f, 62f));
        muro(assetManager, "Des_PerO", new Vector3f(-62f, 3.4f, 0f), new Vector3f(1f, 3.4f, 62f));

        // Muros de Spawn CT (Norte) y T (Sur)
        muro(assetManager, "Des_CT_MuroO", new Vector3f(-16f, 2.7f, -44f), new Vector3f(10f, 2.7f, 1.2f));
        muro(assetManager, "Des_CT_MuroE", new Vector3f( 24f, 2.7f, -44f), new Vector3f(12f, 2.7f, 1.2f));
        muro(assetManager, "Des_T_MuroO",  new Vector3f(-26f, 2.7f,  44f), new Vector3f(14f, 2.7f, 1.2f));
        muro(assetManager, "Des_T_MuroE",  new Vector3f( 22f, 2.7f,  44f), new Vector3f(10f, 2.7f, 1.2f));

        // Carril A (Oeste): Larga A + Palacio elevado
        muro(assetManager, "EdifOeste_Sur",   new Vector3f(-35f, 2.7f, 22f),  new Vector3f(13f, 2.7f, 10f));
        muro(assetManager, "EdifOeste_Mid",   new Vector3f(-24f, 2.7f, -4f),  new Vector3f(5f,  2.7f, 10f));
        muro(assetManager, "EdifOeste_Norte", new Vector3f(-49f, 2.7f, -1f),  new Vector3f(4f,  2.7f, 7f));
        arco(assetManager, "ArcoLargaA",      new Vector3f(-56f, 4.7f, 12f),  new Vector3f(4.2f, 0.7f, 1.2f));

        // Balcon elevado de Palacio (mirando a Sitio A)
        crearPasarelaElevada(assetManager, "Des_PalacioA", new Vector3f(-40f, 2.5f, -5f),
                new Vector3f(7.5f, 0.25f, 3.0f), COL_TERRACOTA, COL_PIEDRA, true, false);
        crearRampaZ(assetManager, "Des_RampaPalacio", -44f, 11f, -2f, 2.5f, 2.6f, COL_ARENISCA);

        // Carril B (Este): Apartamentos + Mercado
        muro(assetManager, "AptoB_ParedInt", new Vector3f(50f, 2.7f, 14f),  new Vector3f(1.2f, 2.7f, 18f));
        muro(assetManager, "EdifEste_Sur",   new Vector3f(31f, 2.7f, 22f),  new Vector3f(9f,   2.7f, 10f));
        muro(assetManager, "EdifEste_Norte", new Vector3f(24f, 2.7f, -5f),  new Vector3f(5f,   2.7f, 10f));
        arco(assetManager, "ArcoAptoB",      new Vector3f(55f, 4.7f, 32f),  new Vector3f(4.8f, 0.7f, 1.2f));

        // Mid: Puertas Dobles estilo Dust2 + Ventana Sniper CT (Jungle/Window)
        crearPuertaDobleZ(assetManager, "Des_PuertaMid", 0f, -22f, 14f, 4.2f, COL_METAL, COL_TERRACOTA);
        crearPasarelaElevada(assetManager, "Des_VentanaMidCT", new Vector3f(0f, 2.4f, -36f),
                new Vector3f(8.0f, 0.22f, 2.8f), COL_PIEDRA, COL_TERRACOTA, false, true);
        crearRampaX(assetManager, "Des_RampaVentana", -36f, 14f, 8f, 2.4f, 2.4f, COL_ARENISCA);
        crearBloqueCobertura(assetManager, "Des_TopMid", new Vector3f(0f, 0.9f, 16f), new Vector3f(3.0f, 0.9f, 1.8f), COL_TOLDO);

        // Coberturas tacticas y clusters de cajas CS2
        crearGrupoCajasCS(assetManager, "Des_TripleA", new Vector3f(-42f, 0f, -26f), COL_MADERA, COL_METAL);
        crearBloqueCobertura(assetManager, "Des_TetrisA", new Vector3f(-32f, 1.1f, -15f), new Vector3f(1.8f, 1.1f, 3.0f), COL_TERRACOTA);
        crearSacosArena(assetManager, "Des_SacosA", new Vector3f(-52f, 0f, -34f), 0.5f, COL_ARENISCA);

        crearGrupoCajasCS(assetManager, "Des_B_Pilar", new Vector3f(42f, 0f, -26f), COL_MADERA, COL_PIEDRA);
        crearBloqueCobertura(assetManager, "Des_FurgonetaB", new Vector3f(50f, 1.0f, -12f), new Vector3f(2.0f, 1.0f, 3.8f), COL_TOLDO);
        crearSacosArena(assetManager, "Des_SacosB", new Vector3f(34f, 0f, -34f), -0.4f, COL_ARENISCA);

        crearCajaMadera(assetManager, "Des_CajasCalleA", new Vector3f(-38f, 0f, 6f), new Vector3f(2.2f, 0.95f, 2.2f), COL_MADERA);
        crearCajaMadera(assetManager, "Des_CajasMidO",   new Vector3f(-9f, 0f, -6f), new Vector3f(1.8f, 0.90f, 1.6f), COL_MADERA);
        crearCajaMadera(assetManager, "Des_CajasMidE",   new Vector3f( 9f, 0f,  6f), new Vector3f(1.8f, 0.90f, 1.6f), COL_MADERA);

        // Props y faroles
        crearBarril(assetManager, "Des_Barril1", new Vector3f(-55f, 0f, -24f), COL_TERRACOTA, COL_ARENISCA);
        crearBarril(assetManager, "Des_Barril2", new Vector3f( 54f, 0f, -26f), COL_TOLDO, COL_ARENISCA);
        crearLuminariaPoste(assetManager, "Des_LuzA", new Vector3f(-56f, 0f, -38f), 4.8f, new ColorRGBA(1.0f, 0.80f, 0.45f, 1f));
        crearLuminariaPoste(assetManager, "Des_LuzB", new Vector3f( 56f, 0f, -36f), 4.8f, new ColorRGBA(1.0f, 0.80f, 0.45f, 1f));
        crearLuminariaPoste(assetManager, "Des_LuzMid", new Vector3f( 0f, 0f, 0f), 4.8f, new ColorRGBA(1.0f, 0.86f, 0.56f, 1f));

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

        spawnsFFA.add(new Vector3f(-55.0f, 1.5f,  12f));
        spawnsFFA.add(new Vector3f(-36.0f, 1.5f,  -4f));
        spawnsFFA.add(new Vector3f( 54.5f, 1.5f,  14f));
        spawnsFFA.add(new Vector3f( 38.0f, 1.5f,   4f));
        spawnsFFA.add(new Vector3f(  0.0f, 1.5f,   2f));
        spawnsFFA.add(new Vector3f(-16.0f, 1.5f, -22f));
        spawnsFFA.add(new Vector3f( 16.0f, 1.5f,  26f));

        decorarZonaSpawn(assetManager, "Des_CT", new Vector3f(0f, 0f, -54f), new ColorRGBA(0.15f, 0.78f, 1.0f, 1f));
        decorarZonaSpawn(assetManager, "Des_T",  new Vector3f(0f, 0f,  54f), new ColorRGBA(1.0f, 0.45f, 0.12f, 1f));

        centroZonaA = new Vector3f(-42f, 0f, -25f);
        centroZonaB = new Vector3f( 42f, 0f, -24f);
        decorarSitioBomba(assetManager, "Des_A", centroZonaA, new ColorRGBA(0.95f, 0.55f, 0.12f, 1f));
        decorarSitioBomba(assetManager, "Des_B", centroZonaB, new ColorRGBA(0.20f, 0.55f, 0.95f, 1f));

        // Callouts
        registrarCallout("SPAWN CT", -25f, 25f, -62f, -45f);
        registrarCallout("SPAWN T", -25f, 25f, 45f, 62f);
        registrarCallout("PUNTO A (TRIPLE)", -60f, -26f, -44f, -10f);
        registrarCallout("PUNTO B (MERCADO)", 26f, 60f, -44f, -10f);
        registrarCallout("PALACIO A", -50f, -32f, -10f, 10f);
        registrarCallout("APARTAMENTOS B", 42f, 60f, 0f, 34f);
        registrarCallout("PUERTAS MID", -14f, 14f, -38f, 22f);

        // Grafo tactico de waypoints
        int wpCT = agregarWaypoint(0f, 1.5f, -54f);
        int wpCT_O = agregarWaypoint(-32f, 1.5f, -44f);
        int wpCT_E = agregarWaypoint( 40f, 1.5f, -44f);
        int wpT = agregarWaypoint(0f, 1.5f, 54f);
        int wpT_O = agregarWaypoint(-44f, 1.5f, 44f);
        int wpT_E = agregarWaypoint( 38f, 1.5f, 44f);
        int wpLargaA_S = agregarWaypoint(-55f, 1.5f, 24f);
        int wpLargaA_N = agregarWaypoint(-55f, 1.5f, -4f);
        int wpMidS = agregarWaypoint(0f, 1.5f, 28f);
        int wpMidC = agregarWaypoint(0f, 1.5f, 2f);
        int wpMidN = agregarWaypoint(0f, 1.5f, -22f);
        int wpConA = agregarWaypoint(-16f, 1.5f, -20f);
        int wpConB = agregarWaypoint( 16f, 1.5f, -20f);
        int wpAptoB_S = agregarWaypoint(55f, 1.5f, 32f);
        int wpAptoB_N = agregarWaypoint(55f, 1.5f, 6f);
        int wpSitioA = agregarWaypoint(-42f, 1.5f, -25f);
        int wpSitioB = agregarWaypoint( 42f, 1.5f, -24f);

        conectarWaypoints(wpCT, wpCT_O); conectarWaypoints(wpCT, wpCT_E);
        conectarWaypoints(wpCT_O, wpSitioA); conectarWaypoints(wpCT_O, wpConA);
        conectarWaypoints(wpCT_E, wpSitioB); conectarWaypoints(wpCT_E, wpConB);

        conectarWaypoints(wpT, wpT_O); conectarWaypoints(wpT, wpT_E); conectarWaypoints(wpT, wpMidS);
        conectarWaypoints(wpT_O, wpLargaA_S);
        conectarWaypoints(wpLargaA_S, wpLargaA_N); conectarWaypoints(wpLargaA_N, wpSitioA);

        conectarWaypoints(wpT_E, wpAptoB_S); conectarWaypoints(wpT_E, wpMidS);
        conectarWaypoints(wpAptoB_S, wpAptoB_N); conectarWaypoints(wpAptoB_N, wpSitioB);

        conectarWaypoints(wpMidS, wpMidC); conectarWaypoints(wpMidC, wpMidN);
        conectarWaypoints(wpMidN, wpConA); conectarWaypoints(wpMidN, wpConB);
        conectarWaypoints(wpConA, wpSitioA); conectarWaypoints(wpConB, wpSitioB);

        puntosDefensaA.add(new Vector3f(-50f, 1.5f, -34f));
        puntosDefensaA.add(new Vector3f(-30f, 1.5f, -34f));
        puntosDefensaB.add(new Vector3f( 50f, 1.5f, -34f));
        puntosDefensaB.add(new Vector3f( 30f, 1.5f, -34f));
        puntosDefensaMid.add(new Vector3f(-6f, 1.5f, -26f));
        puntosDefensaMid.add(new Vector3f( 6f, 1.5f, -26f));
    }

    private void muro(AssetManager am, String nombre, Vector3f centro, Vector3f semiejes) {
        crearMuroConRelieve(am, nombre, centro, semiejes, COL_ARENISCA, COL_PIEDRA, COL_TERRACOTA);
    }

    private void arco(AssetManager am, String nombre, Vector3f centro, Vector3f semiejes) {
        nodoMapa.attachChild(crearBloqueTexturizado(am, nombre, centro, semiejes, COL_TERRACOTA, 2, 24f));
    }
}
