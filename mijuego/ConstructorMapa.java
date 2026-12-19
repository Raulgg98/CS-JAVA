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
import com.jme3.scene.Mesh;
import com.jme3.scene.Node;
import com.jme3.scene.VertexBuffer;
import com.jme3.scene.shape.Box;
import com.jme3.util.BufferUtils;
import java.util.HashMap;
import java.util.Map;
import jme3tools.optimize.GeometryBatchFactory;

public final class ConstructorMapa {

    private ConstructorMapa() {}

    public static Node construirMapa(AssetManager assetManager, BulletAppState motorFisicas, Node mundoDisparable) {
        Node mapa = new Node("Mapa");
        Node nodoSolidos = new Node("MapaSolidos");
        Node nodoDecoracion = new Node("MapaDecoracion");
        mapa.attachChild(nodoSolidos);
        mapa.attachChild(nodoDecoracion);

        // 1. Suelo principal ampliado (136m x 136m) y muros perimetrales altos
        float mitad = ConstantesJuego.MITAD_MAPA; // 68m
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "SueloPrincipal", new Vector3f(0, -0.5f, 0), new Vector3f(mitad, 0.5f, mitad), new ColorRGBA(0.24f, 0.26f, 0.29f, 1f)));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "MuroNorte", new Vector3f(0, 4.5f, -mitad), new Vector3f(mitad, 5.0f, 0.7f), ColorRGBA.Gray));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "MuroSur", new Vector3f(0, 4.5f, mitad), new Vector3f(mitad, 5.0f, 0.7f), ColorRGBA.Gray));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "MuroEste", new Vector3f(mitad, 4.5f, 0), new Vector3f(0.7f, 5.0f, mitad), ColorRGBA.Gray));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "MuroOeste", new Vector3f(-mitad, 4.5f, 0), new Vector3f(0.7f, 5.0f, mitad), ColorRGBA.Gray));

        // 2. BÚNKER CENTRAL DE DOS PLANTAS
        ColorRGBA colBunker = new ColorRGBA(0.38f, 0.42f, 0.48f, 1f);
        ColorRGBA colParapeto = new ColorRGBA(0.2f, 0.65f, 0.75f, 1f);
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "BunkerPilarNO", new Vector3f(-6.0f, 1.9f, -6.0f), new Vector3f(1.0f, 1.9f, 1.0f), colBunker));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "BunkerPilarNE", new Vector3f(6.0f, 1.9f, -6.0f), new Vector3f(1.0f, 1.9f, 1.0f), colBunker));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "BunkerPilarSO", new Vector3f(-6.0f, 1.9f, 6.0f), new Vector3f(1.0f, 1.9f, 1.0f), colBunker));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "BunkerPilarSE", new Vector3f(6.0f, 1.9f, 6.0f), new Vector3f(1.0f, 1.9f, 1.0f), colBunker));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "BunkerPlataforma", new Vector3f(0f, 3.8f, 0f), new Vector3f(7.2f, 0.22f, 7.2f), colBunker));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "BunkerParapetoN1", new Vector3f(-4.2f, 4.5f, -7.0f), new Vector3f(2.6f, 0.5f, 0.22f), colParapeto));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "BunkerParapetoN2", new Vector3f(4.2f, 4.5f, -7.0f), new Vector3f(2.6f, 0.5f, 0.22f), colParapeto));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "BunkerParapetoS1", new Vector3f(-4.2f, 4.5f, 7.0f), new Vector3f(2.6f, 0.5f, 0.22f), colParapeto));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "BunkerParapetoS2", new Vector3f(4.2f, 4.5f, 7.0f), new Vector3f(2.6f, 0.5f, 0.22f), colParapeto));

        // 3. CONTENEDORES MARÍTIMOS Y COBERTURAS BAJAS (ideales para cubrirse agachado)
        ColorRGBA colContRojo = new ColorRGBA(0.72f, 0.22f, 0.20f, 1f);
        ColorRGBA colContAzul = new ColorRGBA(0.20f, 0.42f, 0.72f, 1f);
        ColorRGBA colContAmarillo = new ColorRGBA(0.82f, 0.62f, 0.18f, 1f);

        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "ContenedorNO", new Vector3f(-15f, 1.35f, -14f), new Vector3f(1.6f, 1.35f, 3.6f), colContRojo));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "ContenedorSE", new Vector3f(15f, 1.35f, 14f), new Vector3f(1.6f, 1.35f, 3.6f), colContAzul));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "ContenedorNE", new Vector3f(14f, 1.35f, -15f), new Vector3f(3.6f, 1.35f, 1.6f), colContAmarillo));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "ContenedorSO", new Vector3f(-14f, 1.35f, 15f), new Vector3f(3.6f, 1.35f, 1.6f), colContRojo));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "ContenedorAltoNO", new Vector3f(-15f, 4.05f, -14f), new Vector3f(1.5f, 1.35f, 3.3f), colContAzul));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "ContenedorAltoSE", new Vector3f(15f, 4.05f, 14f), new Vector3f(1.5f, 1.35f, 3.3f), colContAmarillo));

        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "BarricadaN", new Vector3f(0f, 0.85f, -17f), new Vector3f(4.0f, 0.85f, 0.75f), ColorRGBA.Orange));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "BarricadaS", new Vector3f(0f, 0.85f, 17f), new Vector3f(4.0f, 0.85f, 0.75f), ColorRGBA.Orange));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "BarricadaO", new Vector3f(-17f, 0.85f, 0f), new Vector3f(0.75f, 0.85f, 4.0f), ColorRGBA.Cyan));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "BarricadaE", new Vector3f(17f, 0.85f, 0f), new Vector3f(0.75f, 0.85f, 4.0f), ColorRGBA.Cyan));

        // 4. BALCONES NORTE Y SUR + PASARELAS AÉREAS
        ColorRGBA colPlataforma = new ColorRGBA(0.45f, 0.52f, 0.60f, 1f);
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "BalconNorte", new Vector3f(0f, 3.8f, -29f), new Vector3f(26f, 0.22f, 5.5f), colPlataforma));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "BalconSur", new Vector3f(0f, 3.8f, 29f), new Vector3f(26f, 0.22f, 5.5f), colPlataforma));

        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "PasarelaCentralN", new Vector3f(0f, 3.8f, -15.5f), new Vector3f(2.5f, 0.22f, 8.2f), colPlataforma));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "PasarelaCentralS", new Vector3f(0f, 3.8f, 15.5f), new Vector3f(2.5f, 0.22f, 8.2f), colPlataforma));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "PasarelaLateralO", new Vector3f(-23.5f, 3.8f, 0f), new Vector3f(2.3f, 0.22f, 23.5f), colPlataforma));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "PasarelaLateralE", new Vector3f(23.5f, 3.8f, 0f), new Vector3f(2.3f, 0.22f, 23.5f), colPlataforma));

        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "ParapetoBalconNI", new Vector3f(-14f, 4.5f, -23.7f), new Vector3f(9.0f, 0.5f, 0.22f), colParapeto));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "ParapetoBalconND", new Vector3f(14f, 4.5f, -23.7f), new Vector3f(9.0f, 0.5f, 0.22f), colParapeto));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "ParapetoBalconSI", new Vector3f(-14f, 4.5f, 23.7f), new Vector3f(9.0f, 0.5f, 0.22f), colParapeto));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "ParapetoBalconSD", new Vector3f(14f, 4.5f, 23.7f), new Vector3f(9.0f, 0.5f, 0.22f), colParapeto));

        // 5. ZONAS INTERMEDIAS NORTE Y SUR
        ColorRGBA colEdificio = new ColorRGBA(0.35f, 0.37f, 0.42f, 1f);
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "PabellonN_Oeste", new Vector3f(-18f, 2.2f, -44f), new Vector3f(5.5f, 2.2f, 4.0f), colEdificio));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "PabellonN_Este", new Vector3f(18f, 2.2f, -44f), new Vector3f(5.5f, 2.2f, 4.0f), colEdificio));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "ParapetoMedioN", new Vector3f(0f, 0.9f, -45f), new Vector3f(4.8f, 0.9f, 0.8f), colContAzul));

        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "PabellonS_Oeste", new Vector3f(-18f, 2.2f, 44f), new Vector3f(5.5f, 2.2f, 4.0f), colEdificio));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "PabellonS_Este", new Vector3f(18f, 2.2f, 44f), new Vector3f(5.5f, 2.2f, 4.0f), colEdificio));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "ParapetoMedioS", new Vector3f(0f, 0.9f, 45f), new Vector3f(4.8f, 0.9f, 0.8f), colContRojo));

        // 6. ALA OESTE AMPLIADA: COMPLEJO INDUSTRIAL Y SITIO DE BOMBA [A]
        ColorRGBA colAlmacen = new ColorRGBA(0.32f, 0.34f, 0.38f, 1f);
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "TechoAlmacen", new Vector3f(-43f, 5.6f, 0f), new Vector3f(13f, 0.3f, 30f), colAlmacen));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "MuroAlmacenN", new Vector3f(-30.5f, 2.7f, -20f), new Vector3f(0.45f, 2.7f, 7.0f), colAlmacen));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "MuroAlmacenC", new Vector3f(-30.5f, 2.7f, 0f), new Vector3f(0.45f, 2.7f, 6.0f), colAlmacen));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "MuroAlmacenS", new Vector3f(-30.5f, 2.7f, 20f), new Vector3f(0.45f, 2.7f, 7.0f), colAlmacen));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "Estanteria1", new Vector3f(-41f, 1.6f, -15f), new Vector3f(6.0f, 1.6f, 0.9f), colContAmarillo));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "Estanteria2", new Vector3f(-48f, 1.2f, 0f), new Vector3f(1.2f, 1.2f, 4.2f), colContRojo));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "Estanteria3", new Vector3f(-41f, 1.6f, 15f), new Vector3f(6.0f, 1.6f, 0.9f), colContAzul));

        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "ContenedorExtO1", new Vector3f(-60f, 1.5f, -24f), new Vector3f(2.2f, 1.5f, 5.5f), colContAzul));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "ContenedorExtO2", new Vector3f(-60f, 1.5f, 24f), new Vector3f(2.2f, 1.5f, 5.5f), colContRojo));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "BunkerOeste", new Vector3f(-58f, 1.3f, 0f), new Vector3f(2.5f, 1.3f, 4.0f), colBunker));

        // 7. ALA ESTE AMPLIADA: FORTALEZA DE FRANCOTIRADOR Y SITIO DE BOMBA [B]
        ColorRGBA colTorre = new ColorRGBA(0.42f, 0.38f, 0.34f, 1f);
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "TorreSniperPilar1", new Vector3f(37f, 3.2f, -5f), new Vector3f(0.9f, 3.2f, 0.9f), colTorre));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "TorreSniperPilar2", new Vector3f(47f, 3.2f, -5f), new Vector3f(0.9f, 3.2f, 0.9f), colTorre));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "TorreSniperPilar3", new Vector3f(37f, 3.2f, 5f), new Vector3f(0.9f, 3.2f, 0.9f), colTorre));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "TorreSniperPilar4", new Vector3f(47f, 3.2f, 5f), new Vector3f(0.9f, 3.2f, 0.9f), colTorre));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "TorreSniperPiso", new Vector3f(42f, 6.4f, 0f), new Vector3f(5.8f, 0.28f, 6.2f), colTorre));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "TorreParapetoO", new Vector3f(36.3f, 7.15f, 0f), new Vector3f(0.24f, 0.52f, 6.0f), colParapeto));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "TrincheraE1", new Vector3f(33f, 1.0f, -18f), new Vector3f(0.9f, 1.0f, 6.5f), colTorre));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "TrincheraE2", new Vector3f(33f, 1.0f, 18f), new Vector3f(0.9f, 1.0f, 6.5f), colTorre));

        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "BastionEsteN", new Vector3f(58f, 1.6f, -26f), new Vector3f(3.2f, 1.6f, 4.5f), colTorre));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "BastionEsteS", new Vector3f(58f, 1.6f, 26f), new Vector3f(3.2f, 1.6f, 4.5f), colTorre));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "MuroFlancoEste", new Vector3f(56f, 1.2f, 0f), new Vector3f(1.2f, 1.2f, 6.0f), colContAmarillo));

        // 8. RAMPAS MACIZAS (cuña única por rampa en lugar de 10 bloques escalonados)
        ColorRGBA colorRampa = new ColorRGBA(0.75f, 0.55f, 0.25f, 1f);
        ColorRGBA colorSoporteRampa = new ColorRGBA(0.36f, 0.34f, 0.31f, 1f);

        construirRampaSolidaZ(assetManager, nodoSolidos, "RampaNO", -17.5f, -13.0f, -23.5f, 3.8f, 2.3f, colorRampa, colorSoporteRampa);
        construirRampaSolidaZ(assetManager, nodoSolidos, "RampaNE",  17.5f, -13.0f, -23.5f, 3.8f, 2.3f, colorRampa, colorSoporteRampa);
        construirRampaSolidaZ(assetManager, nodoSolidos, "RampaSO", -17.5f,  13.0f,  23.5f, 3.8f, 2.3f, colorRampa, colorSoporteRampa);
        construirRampaSolidaZ(assetManager, nodoSolidos, "RampaSE",  17.5f,  13.0f,  23.5f, 3.8f, 2.3f, colorRampa, colorSoporteRampa);

        construirRampaSolidaZ(assetManager, nodoSolidos, "RampaExtN", 0f, -44.5f, -34.5f, 3.8f, 2.5f, colorRampa, colorSoporteRampa);
        construirRampaSolidaZ(assetManager, nodoSolidos, "RampaExtS", 0f,  44.5f,  34.5f, 3.8f, 2.5f, colorRampa, colorSoporteRampa);
        construirRampaSolidaZ(assetManager, nodoSolidos, "RampaTorreSniper", 42f, -21.2f, -6.2f, 6.4f, 2.2f, colorRampa, colorSoporteRampa);

        float anguloPuenteTorre = FastMath.atan2(2.6f, 10.4f);
        float largoPuenteTorre = FastMath.sqrt(10.4f * 10.4f + 2.6f * 2.6f);
        Geometry puenteTorre = ConstantesJuego.crearBloque(assetManager, "PuenteTorreSniper", new Vector3f(31f, 5.1f, 0f), new Vector3f(largoPuenteTorre * 0.5f + 0.3f, 0.22f, 1.9f), colorRampa);
        puenteTorre.setLocalRotation(new Quaternion().fromAngleAxis(anguloPuenteTorre, Vector3f.UNIT_Z));
        nodoSolidos.attachChild(puenteTorre);
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "PilarPuente1", new Vector3f(28.5f, 2.2f, 0f), new Vector3f(0.8f, 2.2f, 1.8f), colorSoporteRampa));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "PilarPuente2", new Vector3f(33.5f, 2.8f, 0f), new Vector3f(0.8f, 2.8f, 1.8f), colorSoporteRampa));

        // 9. ZONAS DE SPAWN Y SITIOS DE BOMBA [A] Y [B]
        Map<String, Material> cacheUnshaded = new HashMap<>();
        construirZonasSpawn(assetManager, nodoSolidos, nodoDecoracion, cacheUnshaded);
        construirSitiosBomba(assetManager, nodoDecoracion, cacheUnshaded);

        // Colisión únicamente con la geometría sólida (sin balizas ni líneas decorativas)
        CollisionShape formaMapa = CollisionShapeFactory.createMeshShape(nodoSolidos);
        RigidBodyControl fisicasMapa = new RigidBodyControl(formaMapa, 0);
        mapa.addControl(fisicasMapa);

        // Agrupar geometrías estáticas por material compartido tras crear la malla física
        GeometryBatchFactory.optimize(nodoSolidos);
        GeometryBatchFactory.optimize(nodoDecoracion);

        mundoDisparable.attachChild(mapa);
        motorFisicas.getPhysicsSpace().add(fisicasMapa);
        return mapa;
    }

    private static void construirRampaSolidaZ(AssetManager assetManager, Node nodoSolidos, String nombre,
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
        nodoSolidos.attachChild(superficie);

        nodoSolidos.attachChild(crearCunaRampa(
            assetManager,
            nombre,
            centroX,
            zInicioSuelo,
            zFinArriba,
            alturaFinal,
            mitadAnchoX,
            colorBase
        ));
    }

    private static Vector3f normalCara(Vector3f a, Vector3f b, Vector3f c) {
        return b.subtract(a).crossLocal(c.subtract(a)).normalizeLocal();
    }

    private static int escribirVertice(float[] pos, float[] norm, int off, Vector3f p, Vector3f n) {
        pos[off]     = p.x;
        pos[off + 1] = p.y;
        pos[off + 2] = p.z;
        norm[off]     = n.x;
        norm[off + 1] = n.y;
        norm[off + 2] = n.z;
        return off + 3;
    }

    private static Geometry crearCunaRampa(AssetManager assetManager, String nombre,
                                           float centroX, float zInicioSuelo, float zFinArriba,
                                           float alturaFinal, float mitadAnchoX,
                                           ColorRGBA colorBase) {
        float x0 = centroX - mitadAnchoX + 0.02f;
        float x1 = centroX + mitadAnchoX - 0.02f;
        float z0 = zInicioSuelo;
        float z1 = zFinArriba;
        float yTop = Math.max(0.18f, alturaFinal - 0.10f);

        Vector3f p0 = new Vector3f(x0, 0f, z0);
        Vector3f p1 = new Vector3f(x1, 0f, z0);
        Vector3f p2 = new Vector3f(x0, 0f, z1);
        Vector3f p3 = new Vector3f(x1, 0f, z1);
        Vector3f p4 = new Vector3f(x0, yTop, z1);
        Vector3f p5 = new Vector3f(x1, yTop, z1);

        // 5 caras planas con vértices independientes: 2 triángulos (6) + 3 quads (12) = 18 vértices
        float[] pos = new float[18 * 3];
        float[] norm = new float[18 * 3];
        float[] uv = new float[18 * 2];
        int[] idx = new int[8 * 3];
        int pOff = 0, v = 0, iOff = 0;

        Vector3f[][] tris = (z1 > z0)
                ? new Vector3f[][]{{p0, p2, p4}, {p1, p5, p3}}
                : new Vector3f[][]{{p0, p4, p2}, {p1, p3, p5}};

        Vector3f[][] quads = (z1 > z0)
                ? new Vector3f[][]{
                        {p2, p3, p5, p4}, // trasera +Z
                        {p0, p4, p5, p1}, // rampa inclinada
                        {p0, p1, p3, p2}  // base inferior
                  }
                : new Vector3f[][]{
                        {p2, p4, p5, p3}, // trasera -Z
                        {p0, p1, p5, p4}, // rampa inclinada
                        {p0, p2, p3, p1}  // base inferior
                  };

        for (Vector3f[] t : tris) {
            Vector3f n = normalCara(t[0], t[1], t[2]);
            int base = v;
            pOff = escribirVertice(pos, norm, pOff, t[0], n); v++;
            pOff = escribirVertice(pos, norm, pOff, t[1], n); v++;
            pOff = escribirVertice(pos, norm, pOff, t[2], n); v++;
            idx[iOff++] = base; idx[iOff++] = base + 1; idx[iOff++] = base + 2;
        }

        for (Vector3f[] q : quads) {
            Vector3f n = normalCara(q[0], q[1], q[2]);
            int base = v;
            pOff = escribirVertice(pos, norm, pOff, q[0], n); v++;
            pOff = escribirVertice(pos, norm, pOff, q[1], n); v++;
            pOff = escribirVertice(pos, norm, pOff, q[2], n); v++;
            pOff = escribirVertice(pos, norm, pOff, q[3], n); v++;
            idx[iOff++] = base; idx[iOff++] = base + 1; idx[iOff++] = base + 2;
            idx[iOff++] = base; idx[iOff++] = base + 2; idx[iOff++] = base + 3;
        }

        Mesh malla = new Mesh();
        malla.setBuffer(VertexBuffer.Type.Position, 3, BufferUtils.createFloatBuffer(pos));
        malla.setBuffer(VertexBuffer.Type.Normal, 3, BufferUtils.createFloatBuffer(norm));
        malla.setBuffer(VertexBuffer.Type.TexCoord, 2, BufferUtils.createFloatBuffer(uv));
        malla.setBuffer(VertexBuffer.Type.Index, 3, BufferUtils.createIntBuffer(idx));
        malla.updateBound();

        Geometry geo = new Geometry(nombre + "_Cuna", malla);
        geo.setMaterial(ConstantesJuego.obtenerMaterialBloque(assetManager, colorBase));
        return geo;
    }

    private static void construirZonasSpawn(AssetManager assetManager, Node nodoSolidos,
                                            Node nodoDecoracion, Map<String, Material> cacheUnshaded) {
        ColorRGBA colSueloT = new ColorRGBA(0.42f, 0.24f, 0.14f, 1f);
        ColorRGBA colMuroT = new ColorRGBA(0.62f, 0.32f, 0.16f, 1f);
        ColorRGBA colLuzT = new ColorRGBA(1.0f, 0.42f, 0.12f, 1f);

        nodoDecoracion.attachChild(ConstantesJuego.crearBloque(assetManager, "BaseT_Suelo", new Vector3f(0f, 0.02f, 62.0f), new Vector3f(24f, 0.02f, 5.2f), colSueloT));
        nodoDecoracion.attachChild(ConstantesJuego.crearBloque(assetManager, "BaseT_LineaFrente", new Vector3f(0f, 0.04f, 56.8f), new Vector3f(24f, 0.03f, 0.28f), colLuzT));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "BaseT_MuroIzq", new Vector3f(-14f, 1.35f, 56.6f), new Vector3f(5.5f, 1.35f, 0.5f), colMuroT));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "BaseT_MuroDer", new Vector3f(14f, 1.35f, 56.6f), new Vector3f(5.5f, 1.35f, 0.5f), colMuroT));
        nodoDecoracion.attachChild(crearBalizaLuminosa(assetManager, cacheUnshaded, "BalizaT_1", new Vector3f(-21.5f, 2.9f, 56.6f), new Vector3f(0.38f, 0.38f, 0.38f), colLuzT));
        nodoDecoracion.attachChild(crearBalizaLuminosa(assetManager, cacheUnshaded, "BalizaT_2", new Vector3f(21.5f, 2.9f, 56.6f), new Vector3f(0.38f, 0.38f, 0.38f), colLuzT));

        ColorRGBA colSueloCT = new ColorRGBA(0.14f, 0.25f, 0.40f, 1f);
        ColorRGBA colMuroCT = new ColorRGBA(0.18f, 0.36f, 0.58f, 1f);
        ColorRGBA colLuzCT = new ColorRGBA(0.15f, 0.78f, 1.0f, 1f);

        nodoDecoracion.attachChild(ConstantesJuego.crearBloque(assetManager, "BaseCT_Suelo", new Vector3f(0f, 0.02f, -62.0f), new Vector3f(24f, 0.02f, 5.2f), colSueloCT));
        nodoDecoracion.attachChild(ConstantesJuego.crearBloque(assetManager, "BaseCT_LineaFrente", new Vector3f(0f, 0.04f, -56.8f), new Vector3f(24f, 0.03f, 0.28f), colLuzCT));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "BaseCT_MuroIzq", new Vector3f(-14f, 1.35f, -56.6f), new Vector3f(5.5f, 1.35f, 0.5f), colMuroCT));
        nodoSolidos.attachChild(ConstantesJuego.crearBloque(assetManager, "BaseCT_MuroDer", new Vector3f(14f, 1.35f, -56.6f), new Vector3f(5.5f, 1.35f, 0.5f), colMuroCT));
        nodoDecoracion.attachChild(crearBalizaLuminosa(assetManager, cacheUnshaded, "BalizaCT_1", new Vector3f(-21.5f, 2.9f, -56.6f), new Vector3f(0.38f, 0.38f, 0.38f), colLuzCT));
        nodoDecoracion.attachChild(crearBalizaLuminosa(assetManager, cacheUnshaded, "BalizaCT_2", new Vector3f(21.5f, 2.9f, -56.6f), new Vector3f(0.38f, 0.38f, 0.38f), colLuzCT));
    }

    private static void construirSitiosBomba(AssetManager assetManager, Node nodoDecoracion,
                                             Map<String, Material> cacheUnshaded) {
        // --- SITIO A (Almacén Oeste: X = -42, Z = 0) ---
        ColorRGBA colZonaA = new ColorRGBA(0.95f, 0.65f, 0.12f, 1f);
        ColorRGBA colSueloA = new ColorRGBA(0.35f, 0.28f, 0.14f, 1f);
        Vector3f pA = ConstantesJuego.SITIO_A;
        nodoDecoracion.attachChild(ConstantesJuego.crearBloque(assetManager, "SitioA_Suelo", new Vector3f(pA.x, 0.02f, pA.z), new Vector3f(4.6f, 0.02f, 4.6f), colSueloA));
        nodoDecoracion.attachChild(crearBalizaLuminosa(assetManager, cacheUnshaded, "SitioA_BordeN", new Vector3f(pA.x, 0.04f, pA.z - 4.6f), new Vector3f(4.8f, 0.03f, 0.22f), colZonaA));
        nodoDecoracion.attachChild(crearBalizaLuminosa(assetManager, cacheUnshaded, "SitioA_BordeS", new Vector3f(pA.x, 0.04f, pA.z + 4.6f), new Vector3f(4.8f, 0.03f, 0.22f), colZonaA));
        nodoDecoracion.attachChild(crearBalizaLuminosa(assetManager, cacheUnshaded, "SitioA_BordeO", new Vector3f(pA.x - 4.6f, 0.04f, pA.z), new Vector3f(0.22f, 0.03f, 4.8f), colZonaA));
        nodoDecoracion.attachChild(crearBalizaLuminosa(assetManager, cacheUnshaded, "SitioA_BordeE", new Vector3f(pA.x + 4.6f, 0.04f, pA.z), new Vector3f(0.22f, 0.03f, 4.8f), colZonaA));
        nodoDecoracion.attachChild(crearBalizaLuminosa(assetManager, cacheUnshaded, "SitioA_Baliza", new Vector3f(pA.x, 4.5f, pA.z), new Vector3f(0.45f, 0.45f, 0.45f), colZonaA));

        // --- SITIO B (Fortaleza Este: X = +42, Z = 0) ---
        ColorRGBA colZonaB = new ColorRGBA(1.0f, 0.28f, 0.20f, 1f);
        ColorRGBA colSueloB = new ColorRGBA(0.38f, 0.16f, 0.16f, 1f);
        Vector3f pB = ConstantesJuego.SITIO_B;
        nodoDecoracion.attachChild(ConstantesJuego.crearBloque(assetManager, "SitioB_Suelo", new Vector3f(pB.x, 0.02f, pB.z), new Vector3f(4.2f, 0.02f, 4.2f), colSueloB));
        nodoDecoracion.attachChild(crearBalizaLuminosa(assetManager, cacheUnshaded, "SitioB_BordeN", new Vector3f(pB.x, 0.04f, pB.z - 4.2f), new Vector3f(4.4f, 0.03f, 0.22f), colZonaB));
        nodoDecoracion.attachChild(crearBalizaLuminosa(assetManager, cacheUnshaded, "SitioB_BordeS", new Vector3f(pB.x, 0.04f, pB.z + 4.2f), new Vector3f(4.4f, 0.03f, 0.22f), colZonaB));
        nodoDecoracion.attachChild(crearBalizaLuminosa(assetManager, cacheUnshaded, "SitioB_BordeO", new Vector3f(pB.x - 4.2f, 0.04f, pB.z), new Vector3f(0.22f, 0.03f, 4.4f), colZonaB));
        nodoDecoracion.attachChild(crearBalizaLuminosa(assetManager, cacheUnshaded, "SitioB_BordeE", new Vector3f(pB.x + 4.2f, 0.04f, pB.z), new Vector3f(0.22f, 0.03f, 4.4f), colZonaB));
        nodoDecoracion.attachChild(crearBalizaLuminosa(assetManager, cacheUnshaded, "SitioB_Baliza", new Vector3f(pB.x, 5.2f, pB.z), new Vector3f(0.45f, 0.45f, 0.45f), colZonaB));
    }

    private static Material obtenerMaterialUnshaded(AssetManager assetManager,
                                                    Map<String, Material> cache,
                                                    ColorRGBA color) {
        float r = (color.r == 0f) ? 0f : color.r;
        float g = (color.g == 0f) ? 0f : color.g;
        float b = (color.b == 0f) ? 0f : color.b;
        float a = (color.a == 0f) ? 0f : color.a;
        String clave = Float.floatToIntBits(r) + ":" + Float.floatToIntBits(g) + ":"
                + Float.floatToIntBits(b) + ":" + Float.floatToIntBits(a);
        Material mat = cache.get(clave);
        if (mat == null) {
            mat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
            mat.setColor("Color", color.clone());
            cache.put(clave, mat);
        }
        return mat;
    }

    private static Geometry crearBalizaLuminosa(AssetManager assetManager,
                                                Map<String, Material> cacheUnshaded,
                                                String nombre, Vector3f pos, Vector3f tam, ColorRGBA color) {
        Geometry geo = new Geometry(nombre, new Box(tam.x, tam.y, tam.z));
        geo.setMaterial(obtenerMaterialUnshaded(assetManager, cacheUnshaded, color));
        geo.setLocalTranslation(pos);
        return geo;
    }
}