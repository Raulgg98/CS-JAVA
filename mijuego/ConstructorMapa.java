package com.mijuego;

import com.jme3.asset.AssetManager;
import com.jme3.bullet.BulletAppState;
import com.jme3.bullet.collision.shapes.CollisionShape;
import com.jme3.bullet.control.RigidBodyControl;
import com.jme3.bullet.util.CollisionShapeFactory;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Box;

public final class ConstructorMapa {

    private ConstructorMapa() {}

    public static Node construirMapa(AssetManager assetManager, BulletAppState motorFisicas, Node mundoDisparable) {
        Node mapa = new Node("Mapa");

        // 1. Suelo principal ampliado (136m x 136m) y muros perimetrales altos
        float mitad = ConstantesJuego.MITAD_MAPA; // 68m
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "SueloPrincipal", new Vector3f(0, -0.5f, 0), new Vector3f(mitad, 0.5f, mitad), new ColorRGBA(0.24f, 0.26f, 0.29f, 1f)));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "MuroNorte", new Vector3f(0, 4.5f, -mitad), new Vector3f(mitad, 5.0f, 0.7f), ColorRGBA.Gray));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "MuroSur", new Vector3f(0, 4.5f, mitad), new Vector3f(mitad, 5.0f, 0.7f), ColorRGBA.Gray));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "MuroEste", new Vector3f(mitad, 4.5f, 0), new Vector3f(0.7f, 5.0f, mitad), ColorRGBA.Gray));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "MuroOeste", new Vector3f(-mitad, 4.5f, 0), new Vector3f(0.7f, 5.0f, mitad), ColorRGBA.Gray));

        // 2. BÚNKER CENTRAL DE DOS PLANTAS
        ColorRGBA colBunker = new ColorRGBA(0.38f, 0.42f, 0.48f, 1f);
        ColorRGBA colParapeto = new ColorRGBA(0.2f, 0.65f, 0.75f, 1f);
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BunkerPilarNO", new Vector3f(-6.0f, 1.9f, -6.0f), new Vector3f(1.0f, 1.9f, 1.0f), colBunker));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BunkerPilarNE", new Vector3f(6.0f, 1.9f, -6.0f), new Vector3f(1.0f, 1.9f, 1.0f), colBunker));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BunkerPilarSO", new Vector3f(-6.0f, 1.9f, 6.0f), new Vector3f(1.0f, 1.9f, 1.0f), colBunker));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BunkerPilarSE", new Vector3f(6.0f, 1.9f, 6.0f), new Vector3f(1.0f, 1.9f, 1.0f), colBunker));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BunkerPlataforma", new Vector3f(0f, 3.8f, 0f), new Vector3f(7.2f, 0.22f, 7.2f), colBunker));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BunkerParapetoN1", new Vector3f(-4.2f, 4.5f, -7.0f), new Vector3f(2.6f, 0.5f, 0.22f), colParapeto));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BunkerParapetoN2", new Vector3f(4.2f, 4.5f, -7.0f), new Vector3f(2.6f, 0.5f, 0.22f), colParapeto));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BunkerParapetoS1", new Vector3f(-4.2f, 4.5f, 7.0f), new Vector3f(2.6f, 0.5f, 0.22f), colParapeto));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BunkerParapetoS2", new Vector3f(4.2f, 4.5f, 7.0f), new Vector3f(2.6f, 0.5f, 0.22f), colParapeto));

        // 3. CONTENEDORES MARÍTIMOS Y COBERTURAS BAJAS (ideales para cubrirse agachado)
        ColorRGBA colContRojo = new ColorRGBA(0.72f, 0.22f, 0.20f, 1f);
        ColorRGBA colContAzul = new ColorRGBA(0.20f, 0.42f, 0.72f, 1f);
        ColorRGBA colContAmarillo = new ColorRGBA(0.82f, 0.62f, 0.18f, 1f);

        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "ContenedorNO", new Vector3f(-15f, 1.35f, -14f), new Vector3f(1.6f, 1.35f, 3.6f), colContRojo));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "ContenedorSE", new Vector3f(15f, 1.35f, 14f), new Vector3f(1.6f, 1.35f, 3.6f), colContAzul));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "ContenedorNE", new Vector3f(14f, 1.35f, -15f), new Vector3f(3.6f, 1.35f, 1.6f), colContAmarillo));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "ContenedorSO", new Vector3f(-14f, 1.35f, 15f), new Vector3f(3.6f, 1.35f, 1.6f), colContRojo));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "ContenedorAltoNO", new Vector3f(-15f, 4.05f, -14f), new Vector3f(1.5f, 1.35f, 3.3f), colContAzul));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "ContenedorAltoSE", new Vector3f(15f, 4.05f, 14f), new Vector3f(1.5f, 1.35f, 3.3f), colContAmarillo));

        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BarricadaN", new Vector3f(0f, 0.85f, -17f), new Vector3f(4.0f, 0.85f, 0.75f), ColorRGBA.Orange));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BarricadaS", new Vector3f(0f, 0.85f, 17f), new Vector3f(4.0f, 0.85f, 0.75f), ColorRGBA.Orange));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BarricadaO", new Vector3f(-17f, 0.85f, 0f), new Vector3f(0.75f, 0.85f, 4.0f), ColorRGBA.Cyan));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BarricadaE", new Vector3f(17f, 0.85f, 0f), new Vector3f(0.75f, 0.85f, 4.0f), ColorRGBA.Cyan));

        // 4. BALCONES NORTE Y SUR + PASARELAS AÉREAS
        ColorRGBA colPlataforma = new ColorRGBA(0.45f, 0.52f, 0.60f, 1f);
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BalconNorte", new Vector3f(0f, 3.8f, -29f), new Vector3f(26f, 0.22f, 5.5f), colPlataforma));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BalconSur", new Vector3f(0f, 3.8f, 29f), new Vector3f(26f, 0.22f, 5.5f), colPlataforma));

        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "PasarelaCentralN", new Vector3f(0f, 3.8f, -15.5f), new Vector3f(2.5f, 0.22f, 8.2f), colPlataforma));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "PasarelaCentralS", new Vector3f(0f, 3.8f, 15.5f), new Vector3f(2.5f, 0.22f, 8.2f), colPlataforma));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "PasarelaLateralO", new Vector3f(-23.5f, 3.8f, 0f), new Vector3f(2.3f, 0.22f, 23.5f), colPlataforma));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "PasarelaLateralE", new Vector3f(23.5f, 3.8f, 0f), new Vector3f(2.3f, 0.22f, 23.5f), colPlataforma));

        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "ParapetoBalconNI", new Vector3f(-14f, 4.5f, -23.7f), new Vector3f(9.0f, 0.5f, 0.22f), colParapeto));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "ParapetoBalconND", new Vector3f(14f, 4.5f, -23.7f), new Vector3f(9.0f, 0.5f, 0.22f), colParapeto));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "ParapetoBalconSI", new Vector3f(-14f, 4.5f, 23.7f), new Vector3f(9.0f, 0.5f, 0.22f), colParapeto));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "ParapetoBalconSD", new Vector3f(14f, 4.5f, 23.7f), new Vector3f(9.0f, 0.5f, 0.22f), colParapeto));

        // 5. ZONAS INTERMEDIAS NORTE Y SUR
        ColorRGBA colEdificio = new ColorRGBA(0.35f, 0.37f, 0.42f, 1f);
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "PabellonN_Oeste", new Vector3f(-18f, 2.2f, -44f), new Vector3f(5.5f, 2.2f, 4.0f), colEdificio));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "PabellonN_Este", new Vector3f(18f, 2.2f, -44f), new Vector3f(5.5f, 2.2f, 4.0f), colEdificio));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "ParapetoMedioN", new Vector3f(0f, 0.9f, -45f), new Vector3f(4.8f, 0.9f, 0.8f), colContAzul));

        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "PabellonS_Oeste", new Vector3f(-18f, 2.2f, 44f), new Vector3f(5.5f, 2.2f, 4.0f), colEdificio));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "PabellonS_Este", new Vector3f(18f, 2.2f, 44f), new Vector3f(5.5f, 2.2f, 4.0f), colEdificio));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "ParapetoMedioS", new Vector3f(0f, 0.9f, 45f), new Vector3f(4.8f, 0.9f, 0.8f), colContRojo));

        // 6. ALA OESTE AMPLIADA: COMPLEJO INDUSTRIAL Y SITIO DE BOMBA [A]
        ColorRGBA colAlmacen = new ColorRGBA(0.32f, 0.34f, 0.38f, 1f);
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "TechoAlmacen", new Vector3f(-43f, 5.6f, 0f), new Vector3f(13f, 0.3f, 30f), colAlmacen));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "MuroAlmacenN", new Vector3f(-30.5f, 2.7f, -20f), new Vector3f(0.45f, 2.7f, 7.0f), colAlmacen));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "MuroAlmacenC", new Vector3f(-30.5f, 2.7f, 0f), new Vector3f(0.45f, 2.7f, 6.0f), colAlmacen));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "MuroAlmacenS", new Vector3f(-30.5f, 2.7f, 20f), new Vector3f(0.45f, 2.7f, 7.0f), colAlmacen));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "Estanteria1", new Vector3f(-41f, 1.6f, -15f), new Vector3f(6.0f, 1.6f, 0.9f), colContAmarillo));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "Estanteria2", new Vector3f(-48f, 1.2f, 0f), new Vector3f(1.2f, 1.2f, 4.2f), colContRojo));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "Estanteria3", new Vector3f(-41f, 1.6f, 15f), new Vector3f(6.0f, 1.6f, 0.9f), colContAzul));

        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "ContenedorExtO1", new Vector3f(-60f, 1.5f, -24f), new Vector3f(2.2f, 1.5f, 5.5f), colContAzul));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "ContenedorExtO2", new Vector3f(-60f, 1.5f, 24f), new Vector3f(2.2f, 1.5f, 5.5f), colContRojo));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BunkerOeste", new Vector3f(-58f, 1.3f, 0f), new Vector3f(2.5f, 1.3f, 4.0f), colBunker));

        // 7. ALA ESTE AMPLIADA: FORTALEZA DE FRANCOTIRADOR Y SITIO DE BOMBA [B]
        ColorRGBA colTorre = new ColorRGBA(0.42f, 0.38f, 0.34f, 1f);
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "TorreSniperPilar1", new Vector3f(37f, 3.2f, -5f), new Vector3f(0.9f, 3.2f, 0.9f), colTorre));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "TorreSniperPilar2", new Vector3f(47f, 3.2f, -5f), new Vector3f(0.9f, 3.2f, 0.9f), colTorre));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "TorreSniperPilar3", new Vector3f(37f, 3.2f, 5f), new Vector3f(0.9f, 3.2f, 0.9f), colTorre));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "TorreSniperPilar4", new Vector3f(47f, 3.2f, 5f), new Vector3f(0.9f, 3.2f, 0.9f), colTorre));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "TorreSniperPiso", new Vector3f(42f, 6.4f, 0f), new Vector3f(5.8f, 0.28f, 6.2f), colTorre));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "TorreParapetoO", new Vector3f(36.3f, 7.15f, 0f), new Vector3f(0.24f, 0.52f, 6.0f), colParapeto));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "TrincheraE1", new Vector3f(33f, 1.0f, -18f), new Vector3f(0.9f, 1.0f, 6.5f), colTorre));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "TrincheraE2", new Vector3f(33f, 1.0f, 18f), new Vector3f(0.9f, 1.0f, 6.5f), colTorre));

        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BastionEsteN", new Vector3f(58f, 1.6f, -26f), new Vector3f(3.2f, 1.6f, 4.5f), colTorre));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BastionEsteS", new Vector3f(58f, 1.6f, 26f), new Vector3f(3.2f, 1.6f, 4.5f), colTorre));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "MuroFlancoEste", new Vector3f(56f, 1.2f, 0f), new Vector3f(1.2f, 1.2f, 6.0f), colContAmarillo));

        // 8. RAMPAS MACIZAS CON LA PARTE INFERIOR TOTALMENTE TAPADA HASTA EL SUELO
        ColorRGBA colorRampa = new ColorRGBA(0.75f, 0.55f, 0.25f, 1f);
        ColorRGBA colorSoporteRampa = new ColorRGBA(0.36f, 0.34f, 0.31f, 1f);

        construirRampaSolidaZ(assetManager, mapa, "RampaNO", -17.5f, -13.0f, -23.5f, 3.8f, 2.3f, colorRampa, colorSoporteRampa);
        construirRampaSolidaZ(assetManager, mapa, "RampaNE",  17.5f, -13.0f, -23.5f, 3.8f, 2.3f, colorRampa, colorSoporteRampa);
        construirRampaSolidaZ(assetManager, mapa, "RampaSO", -17.5f,  13.0f,  23.5f, 3.8f, 2.3f, colorRampa, colorSoporteRampa);
        construirRampaSolidaZ(assetManager, mapa, "RampaSE",  17.5f,  13.0f,  23.5f, 3.8f, 2.3f, colorRampa, colorSoporteRampa);

        construirRampaSolidaZ(assetManager, mapa, "RampaExtN", 0f, -44.5f, -34.5f, 3.8f, 2.5f, colorRampa, colorSoporteRampa);
        construirRampaSolidaZ(assetManager, mapa, "RampaExtS", 0f,  44.5f,  34.5f, 3.8f, 2.5f, colorRampa, colorSoporteRampa);
        construirRampaSolidaZ(assetManager, mapa, "RampaTorreSniper", 42f, -21.2f, -6.2f, 6.4f, 2.2f, colorRampa, colorSoporteRampa);

        float anguloPuenteTorre = FastMath.atan2(2.6f, 10.4f);
        float largoPuenteTorre = FastMath.sqrt(10.4f * 10.4f + 2.6f * 2.6f);
        Geometry puenteTorre = ConstantesJuego.crearBloque(assetManager, "PuenteTorreSniper", new Vector3f(31f, 5.1f, 0f), new Vector3f(largoPuenteTorre * 0.5f + 0.3f, 0.22f, 1.9f), colorRampa);
        puenteTorre.setLocalRotation(new Quaternion().fromAngleAxis(anguloPuenteTorre, Vector3f.UNIT_Z));
        mapa.attachChild(puenteTorre);
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "PilarPuente1", new Vector3f(28.5f, 2.2f, 0f), new Vector3f(0.8f, 2.2f, 1.8f), colorSoporteRampa));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "PilarPuente2", new Vector3f(33.5f, 2.8f, 0f), new Vector3f(0.8f, 2.8f, 1.8f), colorSoporteRampa));

        // 9. ZONAS DE SPAWN Y SITIOS DE BOMBA [A] Y [B]
        construirZonasSpawn(assetManager, mapa);
        construirSitiosBomba(assetManager, mapa);

        CollisionShape formaMapa = CollisionShapeFactory.createMeshShape(mapa);
        RigidBodyControl fisicasMapa = new RigidBodyControl(formaMapa, 0);
        mapa.addControl(fisicasMapa);

        mundoDisparable.attachChild(mapa);
        motorFisicas.getPhysicsSpace().add(fisicasMapa);
        return mapa;
    }

    private static void construirRampaSolidaZ(AssetManager assetManager, Node mapa, String nombre,
                                              float centroX, float zInicioSuelo, float zFinArriba,
                                              float alturaFinal, float mitadAnchoX,
                                              ColorRGBA colorSuperficie, ColorRGBA colorBase) {
        float deltaZ = zFinArriba - zInicioSuelo;
        float longitudHorizontal = Math.abs(deltaZ);
        float centroZ = (zInicioSuelo + zFinArriba) * 0.5f;

        float angulo = FastMath.atan2(alturaFinal, longitudHorizontal);
        if (deltaZ > 0f) {
            angulo = -angulo;
        }

        float largoInclinado = FastMath.sqrt(longitudHorizontal * longitudHorizontal + alturaFinal * alturaFinal);
        Vector3f tamSuperficie = new Vector3f(mitadAnchoX, 0.22f, largoInclinado * 0.5f + 0.35f);

        Geometry superficie = ConstantesJuego.crearBloque(
            assetManager,
            nombre + "_Superficie",
            new Vector3f(centroX, alturaFinal * 0.5f, centroZ),
            tamSuperficie,
            colorSuperficie
        );
        superficie.setLocalRotation(new Quaternion().fromAngleAxis(angulo, Vector3f.UNIT_X));
        mapa.attachChild(superficie);

        int segmentos = 10;
        float pasoZ = deltaZ / segmentos;
        float mitadPasoZ = Math.abs(pasoZ) * 0.52f;

        for (int i = 0; i < segmentos; i++) {
            float t = (i + 0.5f) / segmentos;
            float zSeg = zInicioSuelo + deltaZ * t;
            float alturaSeg = Math.max(0.18f, alturaFinal * t - 0.12f);
            float mitadAlturaSeg = alturaSeg * 0.5f;

            mapa.attachChild(ConstantesJuego.crearBloque(
                assetManager,
                nombre + "_Base_" + i,
                new Vector3f(centroX, mitadAlturaSeg, zSeg),
                new Vector3f(mitadAnchoX - 0.02f, mitadAlturaSeg, mitadPasoZ),
                colorBase
            ));
        }
    }

    private static void construirZonasSpawn(AssetManager assetManager, Node mapa) {
        ColorRGBA colSueloT = new ColorRGBA(0.42f, 0.24f, 0.14f, 1f);
        ColorRGBA colMuroT = new ColorRGBA(0.62f, 0.32f, 0.16f, 1f);
        ColorRGBA colLuzT = new ColorRGBA(1.0f, 0.42f, 0.12f, 1f);

        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BaseT_Suelo", new Vector3f(0f, 0.02f, 62.0f), new Vector3f(24f, 0.02f, 5.2f), colSueloT));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BaseT_LineaFrente", new Vector3f(0f, 0.04f, 56.8f), new Vector3f(24f, 0.03f, 0.28f), colLuzT));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BaseT_MuroIzq", new Vector3f(-14f, 1.35f, 56.6f), new Vector3f(5.5f, 1.35f, 0.5f), colMuroT));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BaseT_MuroDer", new Vector3f(14f, 1.35f, 56.6f), new Vector3f(5.5f, 1.35f, 0.5f), colMuroT));
        mapa.attachChild(crearBalizaLuminosa(assetManager, "BalizaT_1", new Vector3f(-21.5f, 2.9f, 56.6f), new Vector3f(0.38f, 0.38f, 0.38f), colLuzT));
        mapa.attachChild(crearBalizaLuminosa(assetManager, "BalizaT_2", new Vector3f(21.5f, 2.9f, 56.6f), new Vector3f(0.38f, 0.38f, 0.38f), colLuzT));

        ColorRGBA colSueloCT = new ColorRGBA(0.14f, 0.25f, 0.40f, 1f);
        ColorRGBA colMuroCT = new ColorRGBA(0.18f, 0.36f, 0.58f, 1f);
        ColorRGBA colLuzCT = new ColorRGBA(0.15f, 0.78f, 1.0f, 1f);

        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BaseCT_Suelo", new Vector3f(0f, 0.02f, -62.0f), new Vector3f(24f, 0.02f, 5.2f), colSueloCT));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BaseCT_LineaFrente", new Vector3f(0f, 0.04f, -56.8f), new Vector3f(24f, 0.03f, 0.28f), colLuzCT));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BaseCT_MuroIzq", new Vector3f(-14f, 1.35f, -56.6f), new Vector3f(5.5f, 1.35f, 0.5f), colMuroCT));
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "BaseCT_MuroDer", new Vector3f(14f, 1.35f, -56.6f), new Vector3f(5.5f, 1.35f, 0.5f), colMuroCT));
        mapa.attachChild(crearBalizaLuminosa(assetManager, "BalizaCT_1", new Vector3f(-21.5f, 2.9f, -56.6f), new Vector3f(0.38f, 0.38f, 0.38f), colLuzCT));
        mapa.attachChild(crearBalizaLuminosa(assetManager, "BalizaCT_2", new Vector3f(21.5f, 2.9f, -56.6f), new Vector3f(0.38f, 0.38f, 0.38f), colLuzCT));
    }

    private static void construirSitiosBomba(AssetManager assetManager, Node mapa) {
        // --- SITIO A (Almacén Oeste: X = -42, Z = 0) ---
        ColorRGBA colZonaA = new ColorRGBA(0.95f, 0.65f, 0.12f, 1f);
        ColorRGBA colSueloA = new ColorRGBA(0.35f, 0.28f, 0.14f, 1f);
        Vector3f pA = ConstantesJuego.SITIO_A;
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "SitioA_Suelo", new Vector3f(pA.x, 0.02f, pA.z), new Vector3f(4.6f, 0.02f, 4.6f), colSueloA));
        mapa.attachChild(crearBalizaLuminosa(assetManager, "SitioA_BordeN", new Vector3f(pA.x, 0.04f, pA.z - 4.6f), new Vector3f(4.8f, 0.03f, 0.22f), colZonaA));
        mapa.attachChild(crearBalizaLuminosa(assetManager, "SitioA_BordeS", new Vector3f(pA.x, 0.04f, pA.z + 4.6f), new Vector3f(4.8f, 0.03f, 0.22f), colZonaA));
        mapa.attachChild(crearBalizaLuminosa(assetManager, "SitioA_BordeO", new Vector3f(pA.x - 4.6f, 0.04f, pA.z), new Vector3f(0.22f, 0.03f, 4.8f), colZonaA));
        mapa.attachChild(crearBalizaLuminosa(assetManager, "SitioA_BordeE", new Vector3f(pA.x + 4.6f, 0.04f, pA.z), new Vector3f(0.22f, 0.03f, 4.8f), colZonaA));
        mapa.attachChild(crearBalizaLuminosa(assetManager, "SitioA_Baliza", new Vector3f(pA.x, 4.5f, pA.z), new Vector3f(0.45f, 0.45f, 0.45f), colZonaA));

        // --- SITIO B (Fortaleza Este: X = +42, Z = 0) ---
        ColorRGBA colZonaB = new ColorRGBA(1.0f, 0.28f, 0.20f, 1f);
        ColorRGBA colSueloB = new ColorRGBA(0.38f, 0.16f, 0.16f, 1f);
        Vector3f pB = ConstantesJuego.SITIO_B;
        mapa.attachChild(ConstantesJuego.crearBloque(assetManager, "SitioB_Suelo", new Vector3f(pB.x, 0.02f, pB.z), new Vector3f(4.2f, 0.02f, 4.2f), colSueloB));
        mapa.attachChild(crearBalizaLuminosa(assetManager, "SitioB_BordeN", new Vector3f(pB.x, 0.04f, pB.z - 4.2f), new Vector3f(4.4f, 0.03f, 0.22f), colZonaB));
        mapa.attachChild(crearBalizaLuminosa(assetManager, "SitioB_BordeS", new Vector3f(pB.x, 0.04f, pB.z + 4.2f), new Vector3f(4.4f, 0.03f, 0.22f), colZonaB));
        mapa.attachChild(crearBalizaLuminosa(assetManager, "SitioB_BordeO", new Vector3f(pB.x - 4.2f, 0.04f, pB.z), new Vector3f(0.22f, 0.03f, 4.4f), colZonaB));
        mapa.attachChild(crearBalizaLuminosa(assetManager, "SitioB_BordeE", new Vector3f(pB.x + 4.2f, 0.04f, pB.z), new Vector3f(0.22f, 0.03f, 4.4f), colZonaB));
        mapa.attachChild(crearBalizaLuminosa(assetManager, "SitioB_Baliza", new Vector3f(pB.x, 5.2f, pB.z), new Vector3f(0.45f, 0.45f, 0.45f), colZonaB));
    }

    private static Geometry crearBalizaLuminosa(AssetManager assetManager, String nombre, Vector3f pos, Vector3f tam, ColorRGBA color) {
        Geometry geo = new Geometry(nombre, new Box(tam.x, tam.y, tam.z));
        Material mat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setColor("Color", color);
        geo.setMaterial(mat);
        geo.setLocalTranslation(pos);
        return geo;
    }
}