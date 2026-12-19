package com.mijuego;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;
import com.jme3.asset.AssetManager;
import com.jme3.light.AmbientLight;
import com.jme3.light.DirectionalLight;
import com.jme3.light.PointLight;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.renderer.ViewPort;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Mesh;
import com.jme3.scene.Node;
import com.jme3.scene.VertexBuffer;
import com.jme3.scene.shape.Sphere;
import com.jme3.shadow.DirectionalLightShadowRenderer;
import com.jme3.shadow.EdgeFilteringMode;
import com.jme3.util.BufferUtils;

public class MejorasGraficas {

    private DirectionalLight luzSol;
    private DirectionalLight luzRelleno;
    private AmbientLight luzAmbiente;
    private DirectionalLightShadowRenderer sombras;
    private AssetManager assetManagerRef;
    private Node nodoCielo;
    private Geometry cupulaCielo;
    private Geometry discoSol;
    private Geometry haloSol;
    private ViewPort viewPort;
    private Node rootNodeRef;
    private boolean inicializado = false;
    private boolean sombrasActivas = false;
    private boolean sombrasAdjuntadas = false;
    private boolean flashAdjuntado = false;

    // En GPUs integradas, limitar las luces puntuales reduce el coste de iluminacion por pixel.
    // Dos luces locales como maximo: permiten acentos de color en ambos lados
    // del escenario sin disparar el coste de iluminacion en GPUs integradas.
    private static final int MAX_LUCES_PUNTUALES_MAPA = 2;
    private final List<PointLight> lucesMapa = new ArrayList<PointLight>();
    private PointLight luzFlashDinamica;
    private float tiempoFlash = 0f;
    private float duracionFlashMax = 0.06f;
    private final ColorRGBA colorFlashBase = new ColorRGBA(1f, 0.72f, 0.30f, 1f);
    private final ColorRGBA colorFlashTmp = new ColorRGBA();
    private final Vector3f posFlashTmp = new Vector3f();
    private float intensidadFlashBase = 2.6f;

    public void inicializar(AssetManager assetManager, Node rootNode, ViewPort viewPort) {
        if (assetManager == null || rootNode == null || viewPort == null) {
            return;
        }
        this.assetManagerRef = assetManager;
        this.viewPort = viewPort;
        this.rootNodeRef = rootNode;

        if (!inicializado) {
            luzSol = new DirectionalLight();
            luzSol.setDirection(new Vector3f(-0.48f, -0.92f, -0.38f).normalizeLocal());
            luzSol.setColor(new ColorRGBA(1.0f, 0.95f, 0.88f, 1f).mult(1.36f));
            rootNode.addLight(luzSol);

            luzRelleno = new DirectionalLight();
            luzRelleno.setDirection(new Vector3f(0.45f, 0.55f, 0.42f).normalizeLocal());
            luzRelleno.setColor(new ColorRGBA(0.46f, 0.65f, 0.92f, 1f).mult(0.68f));
            rootNode.addLight(luzRelleno);

            luzAmbiente = new AmbientLight();
            luzAmbiente.setColor(new ColorRGBA(0.38f, 0.42f, 0.50f, 1f));
            rootNode.addLight(luzAmbiente);

            luzFlashDinamica = new PointLight();
            luzFlashDinamica.setRadius(14f);
            flashAdjuntado = false;

            rootNode.setShadowMode(sombrasActivas ? RenderQueue.ShadowMode.CastAndReceive : RenderQueue.ShadowMode.Off);
            if (sombrasActivas) {
                asegurarSombrasCreadas();
                if (sombras != null && !sombrasAdjuntadas) {
                    try {
                        viewPort.addProcessor(sombras);
                        sombrasAdjuntadas = true;
                    } catch (Exception ignored) {
                        sombrasAdjuntadas = false;
                    }
                }
            }

            inicializado = true;
        }

        reemplazarCupulaCielo(
                assetManager,
                rootNode,
                new ColorRGBA(0.14f, 0.38f, 0.72f, 1f),
                new ColorRGBA(0.68f, 0.78f, 0.88f, 1f),
                new ColorRGBA(1.0f, 0.94f, 0.78f, 1f)
        );
    }

    private void asegurarSombrasCreadas() {
        if (sombras != null || assetManagerRef == null || luzSol == null) {
            return;
        }
        try {
            sombras = new DirectionalLightShadowRenderer(assetManagerRef, 512, 1);
            sombras.setLight(luzSol);
            sombras.setShadowZExtend(48f);
            sombras.setShadowIntensity(0.46f);
            sombras.setEdgeFilteringMode(EdgeFilteringMode.Nearest);
        } catch (Exception ignored) {
            sombras = null;
            sombrasAdjuntadas = false;
        }
    }

    public void aplicarAtmosferaMapa(AssetManager assetManager, Node rootNode, int idMapa, Node nodoArma) {
        if (nodoArma != null) {
            nodoArma.setShadowMode(RenderQueue.ShadowMode.Off);
        }
        if (!inicializado && assetManager != null && rootNode != null && viewPort != null) {
            inicializar(assetManager, rootNode, viewPort);
        }

        limpiarLucesMapa();

        ColorRGBA cenit;
        ColorRGBA horizonte;
        ColorRGBA colorSol;
        ColorRGBA colorRelleno;
        ColorRGBA colorAmb;
        ColorRGBA colorDiscoSol;

        if (idMapa == 4) {
            // Estacion ferroviaria / cargo CS2 (Train + Cache): cielo industrial nitido y focos de anden
            cenit = new ColorRGBA(0.14f, 0.28f, 0.48f, 1f);
            horizonte = new ColorRGBA(0.60f, 0.68f, 0.76f, 1f);
            colorSol = new ColorRGBA(0.95f, 0.96f, 1.0f, 1f).mult(1.30f);
            colorRelleno = new ColorRGBA(0.44f, 0.60f, 0.80f, 1f).mult(0.68f);
            colorAmb = new ColorRGBA(0.38f, 0.42f, 0.48f, 1f);
            colorDiscoSol = new ColorRGBA(0.96f, 0.96f, 0.90f, 1f);
            if (luzSol != null) {
                luzSol.setDirection(new Vector3f(-0.42f, -0.84f, -0.35f).normalizeLocal());
            }
            agregarLuzPuntual(rootNode, new Vector3f(-42f, 7.2f, -18f), new ColorRGBA(1.0f, 0.76f, 0.36f, 1f).mult(1.40f), 30f);
            agregarLuzPuntual(rootNode, new Vector3f(42f, 7.2f, -18f), new ColorRGBA(0.45f, 0.86f, 1.0f, 1f).mult(1.40f), 30f);
            agregarLuzPuntual(rootNode, new Vector3f(0f, 8.0f, 0f), new ColorRGBA(0.92f, 0.94f, 1.0f, 1f).mult(1.25f), 34f);
            agregarLuzPuntual(rootNode, new Vector3f(0f, 6.8f, 38f), new ColorRGBA(1.0f, 0.82f, 0.54f, 1f).mult(1.15f), 26f);
        } else if (idMapa == 3) {
            // Ciudadela mediterranea (Inferno / Mirage): luz dorada de atardecer y sombras azuladas
            cenit = new ColorRGBA(0.16f, 0.36f, 0.68f, 1f);
            horizonte = new ColorRGBA(0.88f, 0.68f, 0.48f, 1f);
            colorSol = new ColorRGBA(1.0f, 0.86f, 0.64f, 1f).mult(1.42f);
            colorRelleno = new ColorRGBA(0.42f, 0.62f, 0.90f, 1f).mult(0.66f);
            colorAmb = new ColorRGBA(0.42f, 0.38f, 0.36f, 1f);
            colorDiscoSol = new ColorRGBA(1.0f, 0.90f, 0.68f, 1f);
            if (luzSol != null) {
                luzSol.setDirection(new Vector3f(-0.38f, -0.78f, -0.49f).normalizeLocal());
            }
            agregarLuzPuntual(rootNode, new Vector3f(-42f, 6.5f, -20f), new ColorRGBA(1.0f, 0.78f, 0.42f, 1f).mult(1.35f), 28f);
            agregarLuzPuntual(rootNode, new Vector3f(42f, 6.5f, -20f), new ColorRGBA(1.0f, 0.84f, 0.58f, 1f).mult(1.30f), 28f);
            agregarLuzPuntual(rootNode, new Vector3f(0f, 7.0f, 4f), new ColorRGBA(0.95f, 0.88f, 0.74f, 1f).mult(1.15f), 28f);
        } else if (idMapa == 2) {
            // Desierto soleado y calido
            cenit = new ColorRGBA(0.14f, 0.44f, 0.84f, 1f);
            horizonte = new ColorRGBA(0.93f, 0.80f, 0.58f, 1f);
            colorSol = new ColorRGBA(1.0f, 0.91f, 0.72f, 1f).mult(1.44f);
            colorRelleno = new ColorRGBA(0.50f, 0.70f, 0.96f, 1f).mult(0.64f);
            colorAmb = new ColorRGBA(0.46f, 0.42f, 0.36f, 1f);
            colorDiscoSol = new ColorRGBA(1.0f, 0.95f, 0.76f, 1f);
            if (luzSol != null) {
                luzSol.setDirection(new Vector3f(-0.34f, -0.84f, -0.42f).normalizeLocal());
            }
            agregarLuzPuntual(rootNode, new Vector3f(-42f, 6.5f, -26f), new ColorRGBA(1.0f, 0.82f, 0.52f, 1f).mult(1.25f), 28f);
            agregarLuzPuntual(rootNode, new Vector3f(42f, 6.5f, -22f), new ColorRGBA(1.0f, 0.84f, 0.58f, 1f).mult(1.25f), 28f);
            agregarLuzPuntual(rootNode, new Vector3f(0f, 7.0f, 0f), new ColorRGBA(1.0f, 0.86f, 0.65f, 1f).mult(1.10f), 26f);
        } else if (idMapa == 1) {
            // Almacen industrial con luminarias de sodio
            cenit = new ColorRGBA(0.14f, 0.24f, 0.38f, 1f);
            horizonte = new ColorRGBA(0.56f, 0.64f, 0.74f, 1f);
            colorSol = new ColorRGBA(0.94f, 0.96f, 1.0f, 1f).mult(1.26f);
            colorRelleno = new ColorRGBA(0.40f, 0.58f, 0.82f, 1f).mult(0.68f);
            colorAmb = new ColorRGBA(0.36f, 0.40f, 0.46f, 1f);
            colorDiscoSol = new ColorRGBA(0.96f, 0.92f, 0.84f, 1f);
            if (luzSol != null) {
                luzSol.setDirection(new Vector3f(-0.52f, -0.80f, -0.34f).normalizeLocal());
            }
            agregarLuzPuntual(rootNode, new Vector3f(-44f, 6.8f, -24f), new ColorRGBA(1.0f, 0.72f, 0.34f, 1f).mult(1.45f), 28f);
            agregarLuzPuntual(rootNode, new Vector3f(44f, 6.8f, -24f), new ColorRGBA(1.0f, 0.74f, 0.38f, 1f).mult(1.45f), 28f);
            agregarLuzPuntual(rootNode, new Vector3f(0f, 7.2f, 0f), new ColorRGBA(0.82f, 0.90f, 1.0f, 1f).mult(1.20f), 30f);
            agregarLuzPuntual(rootNode, new Vector3f(58f, 6.2f, -12f), new ColorRGBA(0.32f, 0.92f, 0.86f, 1f).mult(1.15f), 22f);
        } else {
            // Instalacion tactica: reactor cian + iluminacion fria de bunker
            cenit = new ColorRGBA(0.09f, 0.22f, 0.44f, 1f);
            horizonte = new ColorRGBA(0.46f, 0.62f, 0.78f, 1f);
            colorSol = new ColorRGBA(0.96f, 0.98f, 1.0f, 1f).mult(1.30f);
            colorRelleno = new ColorRGBA(0.28f, 0.62f, 0.88f, 1f).mult(0.70f);
            colorAmb = new ColorRGBA(0.36f, 0.42f, 0.52f, 1f);
            colorDiscoSol = new ColorRGBA(0.92f, 0.96f, 1.0f, 1f);
            if (luzSol != null) {
                luzSol.setDirection(new Vector3f(-0.46f, -0.88f, -0.36f).normalizeLocal());
            }
            agregarLuzPuntual(rootNode, new Vector3f(-41.5f, 6.5f, -24f), new ColorRGBA(1.0f, 0.65f, 0.25f, 1f).mult(1.40f), 26f);
            agregarLuzPuntual(rootNode, new Vector3f(42f, 6.2f, -24f), new ColorRGBA(0.18f, 0.86f, 1.0f, 1f).mult(1.65f), 28f);
            agregarLuzPuntual(rootNode, new Vector3f(0f, 6.8f, -22f), new ColorRGBA(0.78f, 0.88f, 1.0f, 1f).mult(1.15f), 26f);
            agregarLuzPuntual(rootNode, new Vector3f(0f, 6.8f, 22f), new ColorRGBA(0.88f, 0.82f, 0.72f, 1f).mult(1.10f), 26f);
        }

        if (luzSol != null) {
            luzSol.setColor(colorSol);
        }
        if (luzRelleno != null) {
            luzRelleno.setColor(colorRelleno);
        }
        if (luzAmbiente != null) {
            luzAmbiente.setColor(colorAmb);
        }
        if (viewPort != null) {
            viewPort.setBackgroundColor(horizonte);
        }
        if (assetManager != null && rootNode != null) {
            reemplazarCupulaCielo(assetManager, rootNode, cenit, horizonte, colorDiscoSol);
        }
    }

    private void agregarLuzPuntual(Node rootNode, Vector3f pos, ColorRGBA color, float radio) {
        if (rootNode == null || lucesMapa.size() >= MAX_LUCES_PUNTUALES_MAPA) {
            return;
        }
        PointLight pl = new PointLight();
        pl.setPosition(pos);
        pl.setColor(color);
        pl.setRadius(radio);
        rootNode.addLight(pl);
        lucesMapa.add(pl);
    }

    private void limpiarLucesMapa() {
        if (rootNodeRef != null) {
            for (PointLight pl : lucesMapa) {
                rootNodeRef.removeLight(pl);
            }
        }
        lucesMapa.clear();
    }

    public void activarFlashDisparo(Vector3f pos, ColorRGBA color) {
        if (luzFlashDinamica == null || pos == null) {
            return;
        }
        luzFlashDinamica.setPosition(pos);
        luzFlashDinamica.setRadius(11f);
        if (color != null) {
            colorFlashBase.set(color.r, color.g, color.b, color.a);
        } else {
            colorFlashBase.set(1.0f, 0.76f, 0.32f, 1f);
        }
        intensidadFlashBase = 2.4f;
        duracionFlashMax = 0.065f;
        tiempoFlash = duracionFlashMax;
        colorFlashTmp.set(
                colorFlashBase.r * intensidadFlashBase,
                colorFlashBase.g * intensidadFlashBase,
                colorFlashBase.b * intensidadFlashBase,
                1f
        );
        luzFlashDinamica.setColor(colorFlashTmp);
        if (rootNodeRef != null && !flashAdjuntado) {
            rootNodeRef.addLight(luzFlashDinamica);
            flashAdjuntado = true;
        }
    }

    public void activarFlashExplosion(Vector3f pos, ColorRGBA color) {
        if (luzFlashDinamica == null || pos == null) {
            return;
        }
        posFlashTmp.set(pos.x, pos.y + 1.2f, pos.z);
        luzFlashDinamica.setPosition(posFlashTmp);
        luzFlashDinamica.setRadius(32f);
        if (color != null) {
            colorFlashBase.set(color.r, color.g, color.b, color.a);
        } else {
            colorFlashBase.set(1.0f, 0.56f, 0.16f, 1f);
        }
        intensidadFlashBase = 4.2f;
        duracionFlashMax = 0.36f;
        tiempoFlash = duracionFlashMax;
        colorFlashTmp.set(
                colorFlashBase.r * intensidadFlashBase,
                colorFlashBase.g * intensidadFlashBase,
                colorFlashBase.b * intensidadFlashBase,
                1f
        );
        luzFlashDinamica.setColor(colorFlashTmp);
        if (rootNodeRef != null && !flashAdjuntado) {
            rootNodeRef.addLight(luzFlashDinamica);
            flashAdjuntado = true;
        }
    }

    public void actualizar(float tpf, Vector3f posCamara) {
        actualizarPosicionCielo(posCamara);
        if (luzFlashDinamica != null && tiempoFlash > 0f) {
            tiempoFlash = Math.max(0f, tiempoFlash - Math.max(0f, tpf));
            float factor = (duracionFlashMax > 0.001f) ? (tiempoFlash / duracionFlashMax) : 0f;
            if (factor <= 0f) {
                if (rootNodeRef != null && flashAdjuntado) {
                    rootNodeRef.removeLight(luzFlashDinamica);
                    flashAdjuntado = false;
                }
            } else {
                float k = intensidadFlashBase * factor;
                colorFlashTmp.set(colorFlashBase.r * k, colorFlashBase.g * k, colorFlashBase.b * k, 1f);
                luzFlashDinamica.setColor(colorFlashTmp);
            }
        }
    }

    public void actualizarPosicionCielo(Vector3f posCamara) {
        if (nodoCielo != null && posCamara != null) {
            nodoCielo.setLocalTranslation(posCamara);
        }
    }

    public void limpiar() {
        limpiarLucesMapa();
        tiempoFlash = 0f;
        if (rootNodeRef != null) {
            if (nodoCielo != null) {
                rootNodeRef.detachChild(nodoCielo);
                nodoCielo = null;
                cupulaCielo = null;
                discoSol = null;
                haloSol = null;
            }
            if (luzFlashDinamica != null && flashAdjuntado) {
                rootNodeRef.removeLight(luzFlashDinamica);
            }
            if (luzSol != null) {
                rootNodeRef.removeLight(luzSol);
            }
            if (luzRelleno != null) {
                rootNodeRef.removeLight(luzRelleno);
            }
            if (luzAmbiente != null) {
                rootNodeRef.removeLight(luzAmbiente);
            }
        }
        luzFlashDinamica = null;
        flashAdjuntado = false;
        if (viewPort != null && sombras != null) {
            try {
                if (sombrasAdjuntadas) {
                    viewPort.removeProcessor(sombras);
                }
            } catch (Exception ignored) {
            }
            sombras = null;
            sombrasAdjuntadas = false;
        }
        assetManagerRef = null;
        inicializado = false;
    }

    public void setSombrasActivas(boolean activas) {
        this.sombrasActivas = activas;
        if (rootNodeRef != null) {
            rootNodeRef.setShadowMode(activas ? RenderQueue.ShadowMode.CastAndReceive : RenderQueue.ShadowMode.Off);
        }
        if (viewPort == null) {
            return;
        }
        try {
            if (activas) {
                asegurarSombrasCreadas();
                if (sombras != null && !sombrasAdjuntadas) {
                    viewPort.addProcessor(sombras);
                    sombrasAdjuntadas = true;
                }
            } else if (sombras != null && sombrasAdjuntadas) {
                viewPort.removeProcessor(sombras);
                sombrasAdjuntadas = false;
            }
        } catch (Exception ignored) {
        }
    }

    public boolean isSombrasActivas() {
        return sombrasActivas;
    }

    private void reemplazarCupulaCielo(AssetManager assetManager, Node rootNode, ColorRGBA cenit, ColorRGBA horizonte, ColorRGBA colorDiscoSol) {
        if (nodoCielo != null) {
            nodoCielo.removeFromParent();
            nodoCielo = null;
        }
        nodoCielo = new Node("NodoCieloAtmosferico");
        cupulaCielo = crearCupulaCielo(assetManager, cenit, horizonte);
        if (cupulaCielo != null) {
            nodoCielo.attachChild(cupulaCielo);
        }

        Vector3f dirSol = (luzSol != null)
                ? luzSol.getDirection().negate().normalizeLocal()
                : new Vector3f(0.45f, 0.85f, 0.38f).normalizeLocal();

        try {
            Material matHalo = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
            matHalo.setColor("Color", new ColorRGBA(colorDiscoSol.r, colorDiscoSol.g, colorDiscoSol.b, 0.24f));
            matHalo.getAdditionalRenderState().setBlendMode(RenderState.BlendMode.Alpha);
            haloSol = new Geometry("HaloSolCielo", new Sphere(8, 10, 17f));
            haloSol.setMaterial(matHalo);
            haloSol.setLocalTranslation(dirSol.mult(228f));
            haloSol.setQueueBucket(RenderQueue.Bucket.Sky);
            haloSol.setShadowMode(RenderQueue.ShadowMode.Off);
            nodoCielo.attachChild(haloSol);

            Material matSol = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
            matSol.setColor("Color", colorDiscoSol);
            discoSol = new Geometry("DiscoSolCielo", new Sphere(8, 10, 8.2f));
            discoSol.setMaterial(matSol);
            discoSol.setLocalTranslation(dirSol.mult(225f));
            discoSol.setQueueBucket(RenderQueue.Bucket.Sky);
            discoSol.setShadowMode(RenderQueue.ShadowMode.Off);
            nodoCielo.attachChild(discoSol);
        } catch (Exception ignored) {
        }

        nodoCielo.setQueueBucket(RenderQueue.Bucket.Sky);
        nodoCielo.setShadowMode(RenderQueue.ShadowMode.Off);
        rootNode.attachChild(nodoCielo);
    }

    private Geometry crearCupulaCielo(AssetManager assetManager, ColorRGBA colorCenit, ColorRGBA colorHorizonte) {
        try {
            Sphere esfera = new Sphere(12, 18, 260f);
            esfera.setTextureMode(Sphere.TextureMode.Projected);
            Mesh malla = esfera;

            int numVertices = malla.getVertexCount();
            FloatBuffer posBuffer = malla.getFloatBuffer(VertexBuffer.Type.Position);
            if (numVertices <= 0 || posBuffer == null) {
                return null;
            }
            float[] colores = new float[numVertices * 4];
            Vector3f dirSol = (luzSol != null)
                    ? luzSol.getDirection().negate().normalizeLocal()
                    : new Vector3f(0.45f, 0.85f, 0.38f).normalizeLocal();

            ColorRGBA c = new ColorRGBA();
            ColorRGBA tinteSol = new ColorRGBA(1f, 0.92f, 0.75f, 1f);
            Vector3f vn = new Vector3f();

            for (int i = 0; i < numVertices; i++) {
                float vx = posBuffer.get(i * 3);
                float vy = posBuffer.get(i * 3 + 1);
                float vz = posBuffer.get(i * 3 + 2);
                float factor = FastMath.clamp((vy + 24f) / 235f, 0f, 1f);
                c.interpolateLocal(colorHorizonte, colorCenit, FastMath.pow(factor, 0.85f));

                // Nubes procedurales suaves en bandas altas y resplandor solar en el horizonte
                vn.set(vx, vy, vz).normalizeLocal();
                float nube = FastMath.sin(vn.x * 5.2f + vn.z * 3.1f) * FastMath.cos(vn.z * 4.7f - vn.x * 2.4f);
                if (vy > 20f && nube > 0.28f) {
                    float pesoNube = FastMath.clamp((nube - 0.28f) * 0.22f, 0f, 0.16f);
                    c.interpolateLocal(ColorRGBA.White, pesoNube);
                }

                float brilloSol = Math.max(0f, vn.dot(dirSol));
                if (brilloSol > 0.65f) {
                    float halo = FastMath.pow((brilloSol - 0.65f) / 0.35f, 2.0f) * 0.32f;
                    c.interpolateLocal(tinteSol, halo);
                }

                colores[i * 4] = c.r;
                colores[i * 4 + 1] = c.g;
                colores[i * 4 + 2] = c.b;
                colores[i * 4 + 3] = 1f;
            }
            malla.setBuffer(VertexBuffer.Type.Color, 4, BufferUtils.createFloatBuffer(colores));

            Geometry geo = new Geometry("CupulaCielo", malla);
            Material mat = new Material(assetManager, "Common/MatDefs/Misc/Unshaded.j3md");
            mat.setBoolean("VertexColor", true);
            mat.getAdditionalRenderState().setFaceCullMode(RenderState.FaceCullMode.Front);
            geo.setMaterial(mat);
            geo.setQueueBucket(RenderQueue.Bucket.Sky);
            geo.setShadowMode(RenderQueue.ShadowMode.Off);
            return geo;
        } catch (Exception ignored) {
            return null;
        }
    }
}