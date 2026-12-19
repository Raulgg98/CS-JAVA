package com.mijuego;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.shape.Box;
import com.jme3.scene.shape.Cylinder;
import com.jme3.scene.shape.Sphere;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class GestorEfectosYCadaveres {

    private static class ElementoTemporal {
        final Spatial spatial;
        final Vector3f velocidad;
        final Vector3f velocidadAngular;
        final boolean usaGravedad;
        final float alturaSuelo;
        float vidaRestante;
        final float vidaTotal;
        final Material materialTransparente;
        final ColorRGBA colorBase;
        final float escalaInicial;

        ElementoTemporal(Spatial spatial, Vector3f velocidad, Vector3f velocidadAngular,
                         boolean usaGravedad, float alturaSuelo, float vidaRestante) {
            this(spatial, velocidad, velocidadAngular, usaGravedad, alturaSuelo, vidaRestante, null, null, 1f);
        }

        ElementoTemporal(Spatial spatial, Vector3f velocidad, Vector3f velocidadAngular,
                         boolean usaGravedad, float alturaSuelo, float vidaRestante,
                         Material materialTransparente, ColorRGBA colorBase, float escalaInicial) {
            this.spatial = spatial;
            this.velocidad = velocidad;
            this.velocidadAngular = velocidadAngular;
            this.usaGravedad = usaGravedad;
            this.alturaSuelo = alturaSuelo;
            this.vidaRestante = vidaRestante;
            this.vidaTotal = vidaRestante;
            this.materialTransparente = materialTransparente;
            this.colorBase = colorBase != null ? colorBase.clone() : null;
            this.escalaInicial = escalaInicial;
        }
    }

    private final AssetManager assetManager;
    private final Node nodoEfectos;
    private final List<ElementoTemporal> activos = new ArrayList<ElementoTemporal>();
    private final Map<ColorRGBA, Material> cacheMaterialesUnshaded = new HashMap<ColorRGBA, Material>();

    private static final Sphere MALLA_SANGRE = new Sphere(10, 12, 0.044f);
    private static final Sphere MALLA_SANGRE_HS = new Sphere(10, 12, 0.062f);
    private static final Box MALLA_CHISPA = new Box(0.018f, 0.018f, 0.036f);
    private static final Cylinder MALLA_CASQUILLO = new Cylinder(12, 16, 0.0085f, 0.034f, true);
    private static final Cylinder MALLA_ARO_CASQUILLO = new Cylinder(12, 16, 0.0102f, 0.004f, true);
    private static final Cylinder MALLA_CEBADOR_CASQUILLO = new Cylinder(10, 12, 0.0058f, 0.0022f, true);
    private static final Cylinder MALLA_CHARCO_SANGRE = new Cylinder(12, 22, 0.22f, 0.005f, true);
    private static final Sphere MALLA_FLASH_IMPACTO = new Sphere(8, 10, 0.075f);
    private static final int MAX_EFECTOS_ACTIVOS = 120;

    public GestorEfectosYCadaveres(AssetManager assetManager, Node rootNode) {
        this.assetManager = assetManager;
        this.nodoEfectos = new Node("NodoEfectosYCadaveres");
        rootNode.attachChild(this.nodoEfectos);
    }

    private Material obtenerMaterialUnshaded(ColorRGBA color) {
        ColorRGBA clave = (color != null) ? color.clone() : ColorRGBA.White;
        Material mat = cacheMaterialesUnshaded.get(clave);
        if (mat == null) {
            mat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
            mat.setColor("Color", clave);
            cacheMaterialesUnshaded.put(clave, mat);
        }
        return mat;
    }

    private void registrarElementoTemporal(ElementoTemporal elemento) {
        // Limite estricto para que el spam de disparos no haga crecer la lista sin control.
        while (activos.size() >= MAX_EFECTOS_ACTIVOS) {
            ElementoTemporal antiguo = activos.remove(0);
            nodoEfectos.detachChild(antiguo.spatial);
        }
        activos.add(elemento);
    }

    private Material crearMaterialTransparente(ColorRGBA color) {
        Material material = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
        material.setColor("Color", color);
        material.getAdditionalRenderState().setBlendMode(RenderState.BlendMode.Alpha);
        material.getAdditionalRenderState().setDepthWrite(false);
        return material;
    }

    public void crearCadaverBot(Vector3f pos, Vector3f dirVista, int equipo, boolean esFFA, int idBot, boolean headshot) {
        if (pos == null) {
            return;
        }
        Node cadaver = new Node("Cadaver_" + idBot);
        ColorRGBA colUniforme = esFFA
                ? new ColorRGBA(0.72f, 0.22f, 0.78f, 1f)
                : (equipo == ConstantesJuego.EQUIPO_TERRORISTA
                        ? new ColorRGBA(0.84f, 0.36f, 0.14f, 1f)
                        : new ColorRGBA(0.16f, 0.46f, 0.82f, 1f));
        ColorRGBA colAcento = esFFA
                ? new ColorRGBA(0.92f, 0.55f, 0.96f, 1f)
                : (equipo == ConstantesJuego.EQUIPO_TERRORISTA
                        ? new ColorRGBA(0.96f, 0.58f, 0.24f, 1f)
                        : new ColorRGBA(0.32f, 0.68f, 0.96f, 1f));
        ColorRGBA colPantalon = colUniforme.mult(0.55f);
        ColorRGBA colPiel = headshot ? new ColorRGBA(0.55f, 0.07f, 0.07f, 1f) : new ColorRGBA(0.91f, 0.72f, 0.54f, 1f);
        ColorRGBA colBota = new ColorRGBA(0.12f, 0.13f, 0.15f, 1f);
        ColorRGBA colSangreOscura = new ColorRGBA(0.42f, 0.025f, 0.025f, 1f);
        ColorRGBA colSangreViva = new ColorRGBA(0.68f, 0.035f, 0.035f, 1f);

        float sueloY = Math.max(0.02f, pos.y - 0.85f);
        float multSangre = headshot ? 1.48f : 1.0f;

        // Charcos irregulares bajo torso/cabeza con ligera asimetría
        Geometry charcoPrincipal = new Geometry("CharcoSangrePrincipal", MALLA_CHARCO_SANGRE);
        charcoPrincipal.setMaterial(obtenerMaterialUnshaded(colSangreOscura));
        charcoPrincipal.setLocalTranslation(-0.04f, 0.006f, 0.26f);
        charcoPrincipal.setLocalScale(1.22f * multSangre, 1f, 1.42f * multSangre);
        charcoPrincipal.setLocalRotation(new Quaternion().fromAngleAxis(0.24f, Vector3f.UNIT_Y));
        cadaver.attachChild(charcoPrincipal);

        Geometry charcoSec = new Geometry("CharcoSangreSec", MALLA_CHARCO_SANGRE);
        charcoSec.setMaterial(obtenerMaterialUnshaded(colSangreViva));
        charcoSec.setLocalTranslation(0.16f, 0.008f, 0.46f);
        charcoSec.setLocalScale(0.62f * multSangre, 1f, 0.52f * multSangre);
        charcoSec.setLocalRotation(new Quaternion().fromAngleAxis(-0.35f, Vector3f.UNIT_Y));
        cadaver.attachChild(charcoSec);

        // Torso y chaleco ligeramente ladeados al caer
        Geometry torso = ConstantesJuego.crearBloque(assetManager, "TorsoCaido",
                new Vector3f(0.02f, 0.20f, 0.05f), new Vector3f(0.22f, 0.125f, 0.34f), colUniforme);
        torso.setLocalRotation(new Quaternion().fromAngles(0.04f, 0.06f, -0.09f));

        Geometry chaleco = ConstantesJuego.crearBloque(assetManager, "ChalecoCaido",
                new Vector3f(0.02f, 0.242f, 0.06f), new Vector3f(0.236f, 0.044f, 0.28f), colAcento);
        chaleco.setLocalRotation(new Quaternion().fromAngles(0.04f, 0.06f, -0.09f));

        Geometry mochila = ConstantesJuego.crearBloque(assetManager, "MochilaCaida",
                new Vector3f(0.01f, 0.272f, -0.02f), new Vector3f(0.16f, 0.062f, 0.19f), new ColorRGBA(0.18f, 0.22f, 0.26f, 1f));
        mochila.setLocalRotation(new Quaternion().fromAngles(0.03f, 0.05f, -0.08f));

        Geometry cabeza = ConstantesJuego.crearBloque(assetManager, "CabezaCaida",
                new Vector3f(0.05f, 0.165f, 0.52f), new Vector3f(0.125f, 0.125f, 0.128f), colPiel);
        cabeza.setLocalRotation(new Quaternion().fromAngles(0.12f, 0.28f, -0.22f));

        Geometry casco = ConstantesJuego.crearBloque(assetManager, "CascoCaido",
                new Vector3f(0.06f, 0.222f, 0.52f), new Vector3f(0.138f, 0.058f, 0.142f), new ColorRGBA(0.18f, 0.22f, 0.26f, 1f));
        casco.setLocalRotation(new Quaternion().fromAngles(0.12f, 0.28f, -0.22f));

        Geometry visor = ConstantesJuego.crearBloque(assetManager, "VisorCaido",
                new Vector3f(0.075f, 0.175f, 0.648f), new Vector3f(0.105f, 0.024f, 0.014f), colAcento);
        visor.setLocalRotation(new Quaternion().fromAngles(0.12f, 0.28f, -0.22f));

        // Brazos y arma caída en postura más orgánica
        Geometry brazoIzq = ConstantesJuego.crearBloque(assetManager, "BrazoIzqCaido",
                new Vector3f(-0.29f, 0.105f, 0.12f), new Vector3f(0.065f, 0.062f, 0.25f), colUniforme.mult(0.86f));
        brazoIzq.setLocalRotation(new Quaternion().fromAngles(0.05f, 0.26f, 0.12f));

        Geometry brazoDer = ConstantesJuego.crearBloque(assetManager, "BrazoDerCaido",
                new Vector3f(0.31f, 0.11f, 0.19f), new Vector3f(0.065f, 0.062f, 0.25f), colUniforme.mult(0.86f));
        brazoDer.setLocalRotation(new Quaternion().fromAngles(-0.04f, -0.34f, -0.10f));

        Geometry armaCaida = ConstantesJuego.crearBloque(assetManager, "ArmaCaida",
                new Vector3f(0.36f, 0.095f, 0.37f), new Vector3f(0.032f, 0.042f, 0.22f), new ColorRGBA(0.16f, 0.18f, 0.22f, 1f));
        armaCaida.setLocalRotation(new Quaternion().fromAngles(0.02f, -0.45f, -0.18f));

        // Piernas con ligera apertura natural y botas
        Geometry piernaIzq = ConstantesJuego.crearBloque(assetManager, "PiernaIzqCaida",
                new Vector3f(-0.14f, 0.092f, -0.45f), new Vector3f(0.082f, 0.082f, 0.34f), colPantalon);
        piernaIzq.setLocalRotation(new Quaternion().fromAngles(0f, -0.14f, 0.06f));

        Geometry piernaDer = ConstantesJuego.crearBloque(assetManager, "PiernaDerCaida",
                new Vector3f(0.17f, 0.092f, -0.46f), new Vector3f(0.082f, 0.082f, 0.34f), colPantalon);
        piernaDer.setLocalRotation(new Quaternion().fromAngles(0f, 0.22f, -0.05f));

        Geometry botaIzq = ConstantesJuego.crearBloque(assetManager, "BotaIzqCaida",
                new Vector3f(-0.16f, 0.09f, -0.82f), new Vector3f(0.082f, 0.072f, 0.095f), colBota);
        botaIzq.setLocalRotation(new Quaternion().fromAngles(0f, -0.22f, 0.15f));

        Geometry botaDer = ConstantesJuego.crearBloque(assetManager, "BotaDerCaida",
                new Vector3f(0.21f, 0.09f, -0.82f), new Vector3f(0.082f, 0.072f, 0.095f), colBota);
        botaDer.setLocalRotation(new Quaternion().fromAngles(0f, 0.32f, -0.18f));

        cadaver.attachChild(torso);
        cadaver.attachChild(chaleco);
        cadaver.attachChild(mochila);
        cadaver.attachChild(cabeza);
        cadaver.attachChild(casco);
        cadaver.attachChild(visor);
        cadaver.attachChild(brazoIzq);
        cadaver.attachChild(brazoDer);
        cadaver.attachChild(armaCaida);
        cadaver.attachChild(piernaIzq);
        cadaver.attachChild(piernaDer);
        cadaver.attachChild(botaIzq);
        cadaver.attachChild(botaDer);

        cadaver.setLocalTranslation(pos.x, sueloY, pos.z);

        if (dirVista != null && dirVista.lengthSquared() > 0.001f) {
            float yaw = FastMath.atan2(dirVista.x, dirVista.z);
            cadaver.setLocalRotation(new Quaternion().fromAngleAxis(yaw, Vector3f.UNIT_Y));
        }

        nodoEfectos.attachChild(cadaver);
        registrarElementoTemporal(new ElementoTemporal(cadaver, Vector3f.ZERO, Vector3f.ZERO, false, sueloY, 18.0f));
    }

    public void crearEfectoImpactoSangre(Vector3f puntoImpacto, Vector3f direccion, boolean headshot) {
        if (puntoImpacto == null) {
            return;
        }
        int cantidad = headshot ? 16 : 8;
        Material matSangre = obtenerMaterialUnshaded(headshot
                ? new ColorRGBA(0.84f, 0.04f, 0.04f, 1f)
                : new ColorRGBA(0.72f, 0.04f, 0.04f, 1f));

        Vector3f dirNorm = (direccion != null && direccion.lengthSquared() > 0.0001f)
                ? direccion.normalize()
                : null;

        for (int i = 0; i < cantidad; i++) {
            Geometry gota = new Geometry("Sangre", headshot ? MALLA_SANGRE_HS : MALLA_SANGRE);
            gota.setMaterial(matSangre);
            gota.setLocalTranslation(puntoImpacto);
            float escalaGota = 0.65f + FastMath.nextRandomFloat() * 0.75f;
            gota.setLocalScale(escalaGota);

            Vector3f vel = new Vector3f(
                    (FastMath.nextRandomFloat() - 0.5f) * 4.2f,
                    1.3f + FastMath.nextRandomFloat() * 2.8f,
                    (FastMath.nextRandomFloat() - 0.5f) * 4.2f
            );
            if (dirNorm != null) {
                vel.addLocal(dirNorm.mult(2.1f + FastMath.nextRandomFloat() * 1.1f));
            }
            nodoEfectos.attachChild(gota);
            registrarElementoTemporal(new ElementoTemporal(gota, vel, Vector3f.ZERO, true, 0.035f, 0.65f));
        }
    }

    public void crearEfectoImpactoSuperficie(Vector3f puntoImpacto, Vector3f normal, ColorRGBA colorTrazadora) {
        if (puntoImpacto == null) {
            return;
        }
        ColorRGBA col = (colorTrazadora != null) ? colorTrazadora : new ColorRGBA(1.0f, 0.84f, 0.30f, 1f);
        Material matChispa = obtenerMaterialUnshaded(col);
        Vector3f nNorm = (normal != null && normal.lengthSquared() > 0.0001f)
                ? normal.normalize()
                : Vector3f.UNIT_Y.clone();

        // Destello breve en el punto de contacto: mejora la lectura del impacto sin
        // mantener una luz dinámica costosa por cada bala.
        ColorRGBA colorFlash = new ColorRGBA(
                Math.min(1f, col.r * 0.78f + 0.22f),
                Math.min(1f, col.g * 0.78f + 0.18f),
                Math.min(1f, col.b * 0.78f + 0.10f), 0.78f);
        Geometry flash = new Geometry("FlashImpacto", MALLA_FLASH_IMPACTO);
        Material matFlash = crearMaterialTransparente(colorFlash);
        flash.setMaterial(matFlash);
        flash.setQueueBucket(RenderQueue.Bucket.Transparent);
        flash.setLocalTranslation(puntoImpacto.add(nNorm.mult(0.012f)));
        flash.setLocalScale(0.16f);
        nodoEfectos.attachChild(flash);
        registrarElementoTemporal(new ElementoTemporal(flash, Vector3f.ZERO, Vector3f.ZERO,
                false, 0f, 0.14f, matFlash, colorFlash, 0.16f));

        for (int i = 0; i < 7; i++) {
            Geometry chispa = new Geometry("Chispa", MALLA_CHISPA);
            chispa.setMaterial(matChispa);
            chispa.setLocalTranslation(puntoImpacto);
            float escalaChispa = 0.65f + FastMath.nextRandomFloat() * 0.85f;
            chispa.setLocalScale(1f, 1f, escalaChispa);

            Vector3f vel = new Vector3f(
                    (FastMath.nextRandomFloat() - 0.5f) * 4.8f,
                    1.5f + FastMath.nextRandomFloat() * 2.6f,
                    (FastMath.nextRandomFloat() - 0.5f) * 4.8f
            );
            if (nNorm != null) {
                vel.addLocal(nNorm.mult(2.5f + FastMath.nextRandomFloat() * 1.2f));
            }
            if (vel.lengthSquared() > 0.001f) {
                chispa.lookAt(puntoImpacto.add(vel), Vector3f.UNIT_Y);
            }
            Vector3f rotVel = new Vector3f(
                    (FastMath.nextRandomFloat() - 0.5f) * 14f,
                    (FastMath.nextRandomFloat() - 0.5f) * 14f,
                    (FastMath.nextRandomFloat() - 0.5f) * 14f
            );
            nodoEfectos.attachChild(chispa);
            registrarElementoTemporal(new ElementoTemporal(chispa, vel, rotVel, true, 0.025f, 0.36f));
        }
    }

    public void crearCasquilloExpulsado(Vector3f origen, Vector3f derechaCamara, Vector3f arribaCamara) {
        if (origen == null) {
            return;
        }
        Material matLaton = obtenerMaterialUnshaded(new ColorRGBA(0.92f, 0.76f, 0.24f, 1f));
        Material matAro = obtenerMaterialUnshaded(new ColorRGBA(0.70f, 0.49f, 0.13f, 1f));
        Material matCebador = obtenerMaterialUnshaded(new ColorRGBA(0.42f, 0.34f, 0.20f, 1f));

        // El casquillo es un conjunto rigido: cuerpo de laton, reborde y cebador.
        Node casquillo = new Node("Casquillo");
        Geometry cuerpo = new Geometry("CuerpoCasquillo", MALLA_CASQUILLO);
        cuerpo.setMaterial(matLaton);
        casquillo.attachChild(cuerpo);

        Geometry reborde = new Geometry("RebordeCasquillo", MALLA_ARO_CASQUILLO);
        reborde.setMaterial(matAro);
        reborde.setLocalTranslation(0f, -0.0145f, 0f);
        casquillo.attachChild(reborde);

        Geometry cebador = new Geometry("CebadorCasquillo", MALLA_CEBADOR_CASQUILLO);
        cebador.setMaterial(matCebador);
        cebador.setLocalTranslation(0f, -0.0174f, 0f);
        casquillo.attachChild(cebador);

        casquillo.setLocalTranslation(origen);
        casquillo.setLocalRotation(new Quaternion().fromAngles(
                FastMath.nextRandomFloat() * FastMath.TWO_PI,
                FastMath.nextRandomFloat() * FastMath.TWO_PI,
                FastMath.nextRandomFloat() * FastMath.TWO_PI
        ));

        Vector3f der = (derechaCamara != null && derechaCamara.lengthSquared() > 0.001f) ? derechaCamara.normalize() : Vector3f.UNIT_X;
        Vector3f arr = (arribaCamara != null && arribaCamara.lengthSquared() > 0.001f) ? arribaCamara.normalize() : Vector3f.UNIT_Y;

        Vector3f vel = der.mult(1.85f + FastMath.nextRandomFloat() * 0.95f)
                .addLocal(arr.mult(1.65f + FastMath.nextRandomFloat() * 0.75f))
                .addLocal((FastMath.nextRandomFloat() - 0.5f) * 0.85f, 0f, (FastMath.nextRandomFloat() - 0.5f) * 0.85f);

        Vector3f rotVel = new Vector3f(
                (FastMath.nextRandomFloat() < 0.5f ? -1f : 1f) * (20f + FastMath.nextRandomFloat() * 18f),
                (FastMath.nextRandomFloat() < 0.5f ? -1f : 1f) * (16f + FastMath.nextRandomFloat() * 16f),
                (FastMath.nextRandomFloat() < 0.5f ? -1f : 1f) * (22f + FastMath.nextRandomFloat() * 18f)
        );
        float suelo = Math.max(0.02f, origen.y - 1.35f);
        nodoEfectos.attachChild(casquillo);
        registrarElementoTemporal(new ElementoTemporal(casquillo, vel, rotVel, true, suelo, 1.35f));
    }

    public void actualizar(float tpf) {
        float dt = Math.min(tpf, 0.05f);
        Iterator<ElementoTemporal> it = activos.iterator();
        while (it.hasNext()) {
            ElementoTemporal el = it.next();
            el.vidaRestante -= dt;
            if (el.vidaRestante <= 0f) {
                nodoEfectos.detachChild(el.spatial);
                it.remove();
                continue;
            }
            if (el.materialTransparente != null && el.colorBase != null) {
                float progreso = Math.max(0f, Math.min(1f, el.vidaRestante / el.vidaTotal));
                ColorRGBA colorActual = el.colorBase.clone();
                colorActual.a = el.colorBase.a * progreso;
                el.materialTransparente.setColor("Color", colorActual);
                float escala = el.escalaInicial * (1.0f + (1.0f - progreso) * 2.2f);
                el.spatial.setLocalScale(escala);
            }
            if (el.usaGravedad) {
                el.velocidad.y -= 15.8f * dt;
                el.spatial.move(el.velocidad.mult(dt));
                Vector3f loc = el.spatial.getLocalTranslation();
                if (loc.y <= el.alturaSuelo) {
                    loc.y = el.alturaSuelo;
                    el.spatial.setLocalTranslation(loc);
                    el.velocidad.y = Math.abs(el.velocidad.y) * 0.26f;
                    el.velocidad.x *= 0.64f;
                    el.velocidad.z *= 0.64f;
                    el.velocidadAngular.multLocal(0.55f);
                }
            }
            if (el.velocidadAngular.lengthSquared() > 0.001f) {
                el.spatial.rotate(
                        el.velocidadAngular.x * dt,
                        el.velocidadAngular.y * dt,
                        el.velocidadAngular.z * dt
                );
            }
            if (!el.usaGravedad && el.vidaRestante < 2.5f) {
                float escala = Math.max(0.05f, el.vidaRestante / 2.5f);
                el.spatial.setLocalScale(escala, escala, escala);
            }
        }
    }

    public void limpiarTodo() {
        nodoEfectos.detachAllChildren();
        activos.clear();
    }
}
