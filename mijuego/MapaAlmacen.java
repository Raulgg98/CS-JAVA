package com.mijuego;

import com.jme3.asset.AssetManager;
import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;

/**
 * Mapa Almacen basado en CS2 Cache:
 * - Base CT al Oeste, Base T al Este
 * - Sitio A (Norte): Puerta Azul, Garage/Graffiti, Toro (montacargas), Cabina, Camioneta, Calle/Pasarela
 * - Medio: Galpon de Medio, Caja Blanca, Cemento, Conector y Gotera
 * - Sitio B (Sur): Toxico/Patio, Cima elevada (Heaven), Entrada CT, Trinchera, Default y Triple
 */
public class MapaAlmacen extends MapaBase {

    private static final ColorRGBA COL_ASFALTO    = new ColorRGBA(0.24f, 0.26f, 0.27f, 1f);
    private static final ColorRGBA COL_HORMIGON   = new ColorRGBA(0.36f, 0.38f, 0.39f, 1f);
    private static final ColorRGBA COL_MURO       = new ColorRGBA(0.55f, 0.58f, 0.59f, 1f);
    private static final ColorRGBA COL_ZOCALO     = new ColorRGBA(0.22f, 0.25f, 0.26f, 1f);
    private static final ColorRGBA COL_CORNISA    = new ColorRGBA(0.70f, 0.72f, 0.74f, 1f);
    private static final ColorRGBA COL_AZUL_CACHE = new ColorRGBA(0.16f, 0.42f, 0.68f, 1f);
    private static final ColorRGBA COL_ROJO_CONT  = new ColorRGBA(0.68f, 0.22f, 0.20f, 1f);
    private static final ColorRGBA COL_VERDE_CONT = new ColorRGBA(0.24f, 0.44f, 0.32f, 1f);
    private static final ColorRGBA COL_OCRE_TORO  = new ColorRGBA(0.84f, 0.60f, 0.16f, 1f);
    private static final ColorRGBA COL_MADERA     = new ColorRGBA(0.58f, 0.38f, 0.20f, 1f);
    private static final ColorRGBA COL_BLANCO     = new ColorRGBA(0.82f, 0.84f, 0.82f, 1f);
    private static final float H = 6.0f;

    public MapaAlmacen() {
        super("MapaAlmacen");
    }

    @Override
    public void construir(AssetManager am) {
        // Suelo principal y zonas de hormigon
        crearSueloRect(am, "SueloAlm", -60f, 60f, -54f, 54f, 0f, 1.0f, COL_ASFALTO, 0, 10f);
        adjuntarDecor(crearBloqueTexturizado(am, "DecorA", new Vector3f(-20f, 0.01f, -38f), new Vector3f(19f, 0.01f, 13f), COL_HORMIGON, 0, 12f));
        adjuntarDecor(crearBloqueTexturizado(am, "DecorB", new Vector3f(-16f, 0.01f, 38f), new Vector3f(19f, 0.01f, 13f), COL_HORMIGON, 0, 12f));

        // Cima (Heaven) elevada sobre Sitio B con rampa desde Entrada CT
        crearSueloRect(am, "CimaB_Deck", -46f, -34f, 18f, 26f, 2.6f, 0.45f, COL_CORNISA, 2, 18f);
        crearRampaRectX(am, "Rampa_CimaB", 19f, 25f, -56f, -46f, 0f, 2.6f, COL_HORMIGON, 2);

        // Perimetro exterior + recortes silueta Cache
        muro(am, "Alm_PerN", -60f, 60f, -54f, -52f, H + 2f);
        muro(am, "Alm_PerS", -60f, 60f,  52f,  54f, H + 2f);
        muro(am, "Alm_PerO", -60f, -58f, -54f, 54f, H + 2f);
        muro(am, "Alm_PerE",  58f,  60f, -54f, 54f, H + 2f);
        muro(am, "Cut_NO", -58f, -44f, -52f, -22f, H);
        muro(am, "Cut_SO", -58f, -44f,  34f,  52f, H);
        muro(am, "Cut_NE",  34f,  58f, -52f, -24f, H);
        muro(am, "Cut_SE",  34f,  58f,  24f,  52f, H);

        // Base CT / Conector
        muro(am, "CT_ParedN", -42f, -38f, -22f, -12f, H);
        muro(am, "CT_ParedS", -42f, -38f,   8f,  16f, H);

        // === SITIO A (Norte): Puerta Azul, Garage, Toro, Cabina, Camioneta ===
        muro(am, "A_ParedMid", -14f, 16f, -22f, -18f, H);
        muro(am, "Garage_Div",   4f,  8f, -34f, -22f, H);
        // Puerta Azul iconica (dos hojas con hueco central de 8m)
        crearContenedor(am, "PuertaAzul_N", 5f, 7f, -52f, -46f, 0f, 4.4f, COL_AZUL_CACHE);
        crearContenedor(am, "PuertaAzul_S", 5f, 7f, -37f, -33f, 0f, 4.4f, COL_AZUL_CACHE);
        crearDintelRect(am, "PuertaAzul_Dintel", 5f, 7f, -52f, -33f, 4.4f, H, COL_CORNISA);

        crearBloqueRect(am, "A_Default", -28f, -22f, -42f, -36f, 0f, 2.2f, COL_ROJO_CONT, 5);
        crearCajaMadera(am, "A_Triple", new Vector3f(-35.5f, 0f, -45.5f), new Vector3f(2.2f, 1.25f, 2.0f), COL_MADERA);
        crearContenedor(am, "A_Cabina", -36f, -29f, -31f, -26f, 0f, 2.3f, COL_VERDE_CONT);
        crearContenedor(am, "A_Camioneta", -42f, -37f, -20f, -15f, 0f, 1.55f, COL_AZUL_CACHE);
        crearBloqueRect(am, "A_Toro", -14f, -9f, -29f, -24f, 0f, 1.7f, COL_OCRE_TORO, 2);
        crearToldo(am, "Vestuario_Toldo", 18f, 32f, -48f, -34f, 5.2f, COL_VERDE_CONT);

        // === MEDIO: Galpon de Medio, Caja Blanca, Cemento, Gotera ===
        muro(am, "Mid_ParedS", -12f, 12f, 12f, 16f, H);
        crearContenedor(am, "Galpon_Centro", 16f, 22f, -6f, 6f, 0f, 3.6f, COL_MURO);
        crearToldo(am, "Tela_Toldo", 22f, 34f, -8f, 8f, 5.0f, COL_ROJO_CONT);
        crearBloqueRect(am, "Mid_CajaBlanca", -10f, -6f, -12f, -8f, 0f, 1.6f, COL_BLANCO, 2);
        crearSacosArena(am, "Mid_Cemento", new Vector3f(-2f, 0f, -2f), 0f, COL_HORMIGON);

        // === SITIO B (Sur): Toxico, Patio, Trinchera, Default, Triple ===
        muro(am, "Toxico_ParedN", 6f, 34f, 22f, 26f, H);
        crearBloqueRect(am, "B_Default", -20f, -14f, 35f, 41f, 0f, 2.2f, COL_VERDE_CONT, 5);
        crearGrupoCajasCS(am, "B_Triple", new Vector3f(-7.5f, 0f, 46.5f), COL_MADERA, COL_ROJO_CONT);
        crearBloqueRect(am, "B_Trinchera", -34f, -30f, 34f, 46f, 0f, 1.15f, COL_HORMIGON, 1);
        crearSacosArena(am, "Gotera_Sacos", new Vector3f(-8f, 0f, 20f), 0.25f, COL_HORMIGON);

        // Detalle arquitectonico industrial: nervaduras, paneles y ventilacion.
        // Son elementos decorativos sin colision para no alterar rutas ni coberturas.
        decorarFachadaIndustrial(am);

        // Barriles y luminarias
        crearBarril(am, "Alm_BarrilA", new Vector3f(-20f, 0f, -25f), COL_ROJO_CONT, COL_OCRE_TORO);
        crearBarril(am, "Alm_BarrilB", new Vector3f( 12f, 0f,  42f), COL_VERDE_CONT, COL_OCRE_TORO);
        crearLuminariaPoste(am, "Alm_LuzA", new Vector3f(-36f, 0f, -36f), 4.8f, new ColorRGBA(1.0f, 0.78f, 0.36f, 1f));
        crearLuminariaPoste(am, "Alm_LuzB", new Vector3f(  2f, 0f,  46f), 4.8f, new ColorRGBA(0.30f, 0.85f, 1.0f, 1f));
        crearLuminariaPoste(am, "Alm_LuzMid", new Vector3f(0f, 0f, -14f), 4.8f, new ColorRGBA(0.86f, 0.92f, 1.0f, 1f));

        // Spawns (CT Oeste <-> T Este)
        spawnsAntiTerroristas.add(new Vector3f(-51f, 1.5f, -4f));
        spawnsAntiTerroristas.add(new Vector3f(-51f, 1.5f,  2f));
        spawnsAntiTerroristas.add(new Vector3f(-51f, 1.5f,  8f));
        spawnsAntiTerroristas.add(new Vector3f(-55f, 1.5f, -1f));
        spawnsAntiTerroristas.add(new Vector3f(-55f, 1.5f,  5f));

        spawnsTerroristas.add(new Vector3f(48f, 1.5f, -6f));
        spawnsTerroristas.add(new Vector3f(48f, 1.5f,  0f));
        spawnsTerroristas.add(new Vector3f(48f, 1.5f,  6f));
        spawnsTerroristas.add(new Vector3f(52f, 1.5f, -3f));
        spawnsTerroristas.add(new Vector3f(52f, 1.5f,  3f));

        spawnsFFA.add(new Vector3f(-20f, 1.5f, -10f));
        spawnsFFA.add(new Vector3f( 28f, 1.5f, -40f));
        spawnsFFA.add(new Vector3f( 28f, 1.5f,  38f));
        spawnsFFA.add(new Vector3f(-16f, 1.5f,  20f));
        spawnsFFA.add(new Vector3f(  8f, 1.5f,   4f));
        spawnsFFA.add(new Vector3f(-32f, 1.5f,   0f));
        spawnsFFA.add(new Vector3f(-18f, 1.5f, -39f));
        spawnsFFA.add(new Vector3f(-10f, 1.5f,  30f));

        decorarZonaSpawn(am, "Alm_CT", new Vector3f(-51f, 0f, 2f), new ColorRGBA(0.15f, 0.78f, 1.0f, 1f));
        decorarZonaSpawn(am, "Alm_T",  new Vector3f( 49f, 0f, 0f), new ColorRGBA(1.0f, 0.45f, 0.12f, 1f));

        centroZonaA = new Vector3f(-18f, 0f, -39f);
        centroZonaB = new Vector3f(-10f, 0f,  32f);
        decorarSitioBomba(am, "Alm_A", centroZonaA, new ColorRGBA(0.95f, 0.55f, 0.12f, 1f));
        decorarSitioBomba(am, "Alm_B", centroZonaB, new ColorRGBA(0.20f, 0.55f, 0.95f, 1f));

        registrarCallout("PUERTA AZUL", 0f, 14f, -52f, -30f);
        registrarCallout("GARAGE / VESTUARIO", 14f, 34f, -52f, -24f);
        registrarCallout("TORO / SITIO A", -40f, 0f, -52f, -22f);
        registrarCallout("CALLE / PASARELA", -28f, -12f, -22f, -4f);
        registrarCallout("CIMA B", -52f, -32f, 16f, 28f);
        registrarCallout("TOXICO / PATIO", 4f, 34f, 26f, 52f);
        registrarCallout("GOTERA", -22f, 10f, 14f, 26f);
        registrarCallout("SITIO B (TRINCHERA)", -38f, 4f, 26f, 52f);
        registrarCallout("CONECTOR", -38f, -22f, -12f, 12f);
        registrarCallout("GALPON DE MEDIO", 14f, 34f, -12f, 12f);
        registrarCallout("MEDIO", -16f, 14f, -16f, 12f);
        registrarCallout("BASE CT", -58f, -40f, -16f, 16f);
        registrarCallout("BASE T", 36f, 58f, -16f, 16f);

        // Waypoints 100% despejados
        int wCT       = agregarWaypoint(-50f, 1.5f, 0f);
        int wCTCon    = agregarWaypoint(-32f, 1.5f, 0f);
        int wMidW     = agregarWaypoint(-16f, 1.5f, 4f);
        int wMidE     = agregarWaypoint(  8f, 1.5f, 4f);
        int wGalponN  = agregarWaypoint( 20f, 1.5f, -12f);
        int wGalponS  = agregarWaypoint( 20f, 1.5f, 12f);
        int wTMidE    = agregarWaypoint( 28f, 1.5f, 0f);
        int wTEntry   = agregarWaypoint( 40f, 1.5f, 0f);
        int wT        = agregarWaypoint( 50f, 1.5f, 0f);
        int wHighS    = agregarWaypoint(-20f, 1.5f, -10f);
        int wHighN    = agregarWaypoint(-20f, 1.5f, -32f);
        int wSitioA   = agregarWaypoint(-18f, 1.5f, -39f);
        int wGraffiti = agregarWaypoint( 28f, 1.5f, -41f);
        int wPuertaAz = agregarWaypoint(  0f, 1.5f, -41f);
        int wBCTLane  = agregarWaypoint(-28f, 1.5f, 30f);
        int wSitioB   = agregarWaypoint(-10f, 1.5f, 30f);
        int wGotera   = agregarWaypoint(-16f, 1.5f, 20f);
        int wBEast    = agregarWaypoint(  0f, 1.5f, 34f);
        int wToxicoIn = agregarWaypoint(  8f, 1.5f, 38f);
        int wToxicoE  = agregarWaypoint( 28f, 1.5f, 38f);

        conectarWaypoints(wCT, wCTCon);
        conectarWaypoints(wCTCon, wMidW); conectarWaypoints(wCTCon, wHighS); conectarWaypoints(wCTCon, wBCTLane);
        conectarWaypoints(wMidW, wMidE); conectarWaypoints(wMidW, wHighS); conectarWaypoints(wMidW, wGotera);
        conectarWaypoints(wMidE, wGalponN); conectarWaypoints(wMidE, wGalponS);
        conectarWaypoints(wGalponN, wTMidE); conectarWaypoints(wGalponS, wTMidE);
        conectarWaypoints(wTMidE, wTEntry); conectarWaypoints(wTEntry, wT);
        conectarWaypoints(wHighS, wHighN); conectarWaypoints(wHighN, wSitioA);
        conectarWaypoints(wTMidE, wGraffiti); conectarWaypoints(wGraffiti, wPuertaAz); conectarWaypoints(wPuertaAz, wSitioA);
        conectarWaypoints(wBCTLane, wSitioB); conectarWaypoints(wGotera, wBEast);
        conectarWaypoints(wBEast, wSitioB); conectarWaypoints(wBEast, wToxicoIn);
        conectarWaypoints(wToxicoIn, wToxicoE); conectarWaypoints(wToxicoE, wTMidE);

        puntosDefensaA.add(new Vector3f(-26f, 1.5f, -46f));
        puntosDefensaA.add(new Vector3f(-30f, 1.5f, -34f));
        puntosDefensaA.add(new Vector3f(-16f, 1.5f, -32f));
        puntosDefensaB.add(new Vector3f(-24f, 1.5f, 32f));
        puntosDefensaB.add(new Vector3f( -2f, 1.5f, 44f));
        puntosDefensaB.add(new Vector3f(-40f, 4.1f, 22f));
        puntosDefensaMid.add(new Vector3f(-14f, 1.5f, 4f));
        puntosDefensaMid.add(new Vector3f( 10f, 1.5f, 8f));
    }

    /**
     * Añade lectura visual de nave industrial a la fachada este de Cache.
     * Todas las piezas se alojan en nodoDecor: no modifican colisiones,
     * navegacion, lineas de tiro ni dimensiones del mapa.
     */
    private void decorarFachadaIndustrial(AssetManager am) {
        ColorRGBA acero = new ColorRGBA(0.13f, 0.17f, 0.21f, 1f);
        ColorRGBA aceroClaro = new ColorRGBA(0.31f, 0.37f, 0.41f, 1f);
        ColorRGBA sombra = new ColorRGBA(0.055f, 0.075f, 0.09f, 1f);

        // Nervaduras verticales sobre la cara interior del muro este.
        float[] posicionesZ = {-45f, -32f, -19f, -6f, 7f, 20f, 33f, 46f};
        for (int i = 0; i < posicionesZ.length; i++) {
            float z = posicionesZ[i];
            adjuntarDecor(crearBloqueTexturizado(am, "Alm_Fachada_Nervadura_" + i,
                    new Vector3f(57.96f, 3.05f, z),
                    new Vector3f(0.055f, 2.85f, 0.16f), acero, 5, 28f));
            // Cabezas de fijacion discretas: rompen la repeticion de paneles planos.
            adjuntarDecor(crearBaliza(am, "Alm_Fachada_Fijacion_" + i,
                    new Vector3f(57.90f, 5.72f, z),
                    new Vector3f(0.025f, 0.045f, 0.045f), aceroClaro));
        }

        // Tres cajas de ventilacion con marco y lamas horizontales.
        float[] centrosVentilacion = {-30f, 0f, 30f};
        for (int i = 0; i < centrosVentilacion.length; i++) {
            float z = centrosVentilacion[i];
            adjuntarDecor(crearBloqueTexturizado(am, "Alm_Vent_" + i + "_Hueco",
                    new Vector3f(57.91f, 4.25f, z),
                    new Vector3f(0.035f, 0.62f, 1.18f), sombra, 2, 8f));

            // Marco superior e inferior.
            adjuntarDecor(crearBloqueTexturizado(am, "Alm_Vent_" + i + "_MarcoSup",
                    new Vector3f(57.86f, 4.91f, z),
                    new Vector3f(0.075f, 0.075f, 1.30f), aceroClaro, 5, 24f));
            adjuntarDecor(crearBloqueTexturizado(am, "Alm_Vent_" + i + "_MarcoInf",
                    new Vector3f(57.86f, 3.59f, z),
                    new Vector3f(0.075f, 0.075f, 1.30f), aceroClaro, 5, 24f));

            for (int lama = 0; lama < 5; lama++) {
                float y = 3.82f + lama * 0.20f;
                adjuntarDecor(crearBloqueTexturizado(am, "Alm_Vent_" + i + "_Lama_" + lama,
                        new Vector3f(57.82f, y, z),
                        new Vector3f(0.045f, 0.035f, 1.08f), acero, 5, 20f));
            }
        }

        // Zocalo metalico continuo que remata la base de la fachada.
        adjuntarDecor(crearBloqueTexturizado(am, "Alm_Fachada_ZocaloMetal",
                new Vector3f(57.94f, 0.34f, 0f),
                new Vector3f(0.07f, 0.30f, 51.4f), acero, 5, 22f));

        // Banda de identificacion industrial en altura, sin texto ni recursos externos.
        adjuntarDecor(crearBloqueTexturizado(am, "Alm_Fachada_Banda",
                new Vector3f(57.94f, 5.92f, 0f),
                new Vector3f(0.07f, 0.10f, 51.4f), COL_CORNISA, 2, 18f));
    }

    private void muro(AssetManager am, String nombre, float x1, float x2, float z1, float z2, float yTop) {
        crearMuroRect(am, nombre, x1, x2, z1, z2, 0f, yTop, COL_MURO, COL_ZOCALO, COL_CORNISA, 1);
    }
}