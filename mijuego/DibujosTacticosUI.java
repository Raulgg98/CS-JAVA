package com.mijuego;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.scene.Geometry;
import com.jme3.scene.Mesh;
import com.jme3.scene.Node;
import com.jme3.scene.VertexBuffer;
import com.jme3.util.BufferUtils;

public class DibujosTacticosUI {

    private static Material crearMaterialPlano(AssetManager am, ColorRGBA color) {
        Material mat = new Material(am, "Common/MatDefs/Misc/Unshaded.j3md");
        mat.setColor("Color", color);
        mat.getAdditionalRenderState().setFaceCullMode(RenderState.FaceCullMode.Off);
        mat.getAdditionalRenderState().setBlendMode(RenderState.BlendMode.Alpha);
        return mat;
    }

    public static Geometry crearRect(AssetManager am, String nombre, float x, float y, float w, float h, float z, ColorRGBA color) {
        return crearPoligono(am, nombre, new float[]{
            x, y,
            x + w, y,
            x + w, y + h,
            x, y + h
        }, z, color);
    }

    public static Geometry crearPoligono(AssetManager am, String nombre, float[] xyPuntos, float z, ColorRGBA color) {
        int n = xyPuntos.length / 2;
        if (n < 3) {
            return new Geometry(nombre, new Mesh());
        }
        int numTriangulos = n - 2;
        float[] vertices = new float[numTriangulos * 9];
        int v = 0;
        for (int i = 1; i < n - 1; i++) {
            vertices[v++] = xyPuntos[0];
            vertices[v++] = xyPuntos[1];
            vertices[v++] = z;

            vertices[v++] = xyPuntos[i * 2];
            vertices[v++] = xyPuntos[i * 2 + 1];
            vertices[v++] = z;

            vertices[v++] = xyPuntos[(i + 1) * 2];
            vertices[v++] = xyPuntos[(i + 1) * 2 + 1];
            vertices[v++] = z;
        }

        Mesh mesh = new Mesh();
        mesh.setBuffer(VertexBuffer.Type.Position, 3, BufferUtils.createFloatBuffer(vertices));
        mesh.updateBound();

        Geometry geo = new Geometry(nombre, mesh);
        geo.setMaterial(crearMaterialPlano(am, color));
        return geo;
    }

    public static Geometry crearCirculo(AssetManager am, String nombre, float cx, float cy, float radio, int lados, float z, ColorRGBA color) {
        float[] pts = new float[lados * 2];
        for (int i = 0; i < lados; i++) {
            float ang = FastMath.TWO_PI * i / lados;
            pts[i * 2] = cx + FastMath.cos(ang) * radio;
            pts[i * 2 + 1] = cy + FastMath.sin(ang) * radio;
        }
        return crearPoligono(am, nombre, pts, z, color);
    }

    public static void dibujarMarcoEsquinas(Node padre, AssetManager am, float x, float y, float w, float h, float z, float largoEsquina, float grosor, ColorRGBA color) {
        padre.attachChild(crearRect(am, "EsqII_H", x, y, largoEsquina, grosor, z, color));
        padre.attachChild(crearRect(am, "EsqII_V", x, y, grosor, largoEsquina, z, color));
        padre.attachChild(crearRect(am, "EsqID_H", x + w - largoEsquina, y, largoEsquina, grosor, z, color));
        padre.attachChild(crearRect(am, "EsqID_V", x + w - grosor, y, grosor, largoEsquina, z, color));
        padre.attachChild(crearRect(am, "EsqSI_H", x, y + h - grosor, largoEsquina, grosor, z, color));
        padre.attachChild(crearRect(am, "EsqSI_V", x, y + h - largoEsquina, grosor, largoEsquina, z, color));
        padre.attachChild(crearRect(am, "EsqSD_H", x + w - largoEsquina, y + h - grosor, largoEsquina, grosor, z, color));
        padre.attachChild(crearRect(am, "EsqSD_V", x + w - grosor, y + h - largoEsquina, grosor, largoEsquina, z, color));
    }

    public static Node dibujarCruzMedica(AssetManager am, float cx, float cy, float tam, float z, ColorRGBA color) {
        Node n = new Node("IconoCruzMedica");
        float brazo = tam * 0.34f;
        n.attachChild(crearRect(am, "CruzH", cx - tam * 0.5f, cy - brazo * 0.5f, tam, brazo, z, color));
        n.attachChild(crearRect(am, "CruzV", cx - brazo * 0.5f, cy - tam * 0.5f, brazo, tam, z, color));
        return n;
    }

    public static Node dibujarEscudoTactico(AssetManager am, float cx, float cy, float tam, float z, ColorRGBA colorBorde, ColorRGBA colorInterior) {
        Node n = new Node("IconoEscudo");
        float hw = tam * 0.46f;
        float hh = tam * 0.52f;
        n.attachChild(crearPoligono(am, "EscudoExt", new float[]{
            cx - hw, cy + hh * 0.65f,
            cx, cy + hh,
            cx + hw, cy + hh * 0.65f,
            cx + hw * 0.85f, cy - hh * 0.25f,
            cx, cy - hh,
            cx - hw * 0.85f, cy - hh * 0.25f
        }, z, colorBorde));

        float iw = hw * 0.72f;
        float ih = hh * 0.74f;
        n.attachChild(crearPoligono(am, "EscudoInt", new float[]{
            cx - iw, cy + ih * 0.62f,
            cx, cy + ih,
            cx + iw, cy + ih * 0.62f,
            cx + iw * 0.82f, cy - ih * 0.22f,
            cx, cy - ih,
            cx - iw * 0.82f, cy - ih * 0.22f
        }, z + 0.1f, colorInterior));
        return n;
    }

    public static Node dibujarBotiquin(AssetManager am, float cx, float cy, float tam, float z) {
        Node n = new Node("IconoBotiquin");
        float w = tam * 0.95f;
        float h = tam * 0.72f;
        n.attachChild(crearRect(am, "AsaBot", cx - w * 0.24f, cy + h * 0.45f, w * 0.48f, h * 0.22f, z, ColorRGBA.LightGray));
        n.attachChild(crearRect(am, "CajaBot", cx - w * 0.5f, cy - h * 0.5f, w, h, z + 0.1f, new ColorRGBA(0.92f, 0.95f, 0.98f, 1f)));
        n.attachChild(dibujarCruzMedica(am, cx, cy, h * 0.64f, z + 0.2f, new ColorRGBA(0.92f, 0.20f, 0.24f, 1f)));
        return n;
    }

    public static Node dibujarGranada(AssetManager am, int tipoGranada, float cx, float cy, float tam, float z) {
        Node n = new Node("IconoGranada_" + tipoGranada);
        ColorRGBA cuerpo;
        ColorRGBA acento;
        if (tipoGranada == ConstantesJuego.GRANADA_FRAG) {
            cuerpo = new ColorRGBA(0.28f, 0.46f, 0.26f, 1f);
            acento = new ColorRGBA(0.95f, 0.35f, 0.22f, 1f);
        } else if (tipoGranada == ConstantesJuego.GRANADA_FLASH) {
            cuerpo = new ColorRGBA(0.76f, 0.82f, 0.90f, 1f);
            acento = new ColorRGBA(0.25f, 0.85f, 1.0f, 1f);
        } else if (tipoGranada == ConstantesJuego.GRANADA_HUMO) {
            cuerpo = new ColorRGBA(0.45f, 0.50f, 0.56f, 1f);
            acento = new ColorRGBA(0.82f, 0.88f, 0.92f, 1f);
        } else {
            cuerpo = new ColorRGBA(0.75f, 0.32f, 0.12f, 1f);
            acento = new ColorRGBA(1.0f, 0.72f, 0.18f, 1f);
        }

        n.attachChild(crearRect(am, "CuelloGran", cx - tam * 0.14f, cy + tam * 0.24f, tam * 0.28f, tam * 0.16f, z, ColorRGBA.Gray));
        n.attachChild(crearCirculo(am, "AnillaGran", cx + tam * 0.22f, cy + tam * 0.34f, tam * 0.11f, 10, z, ColorRGBA.LightGray));

        if (tipoGranada == ConstantesJuego.GRANADA_FRAG) {
            n.attachChild(crearCirculo(am, "CuerpoFrag", cx, cy - tam * 0.04f, tam * 0.32f, 12, z + 0.1f, cuerpo));
            n.attachChild(crearRect(am, "FranjaFrag", cx - tam * 0.28f, cy - tam * 0.07f, tam * 0.56f, tam * 0.07f, z + 0.2f, acento));
        } else {
            n.attachChild(crearRect(am, "CilindroGran", cx - tam * 0.22f, cy - tam * 0.36f, tam * 0.44f, tam * 0.62f, z + 0.1f, cuerpo));
            n.attachChild(crearRect(am, "BandaGran", cx - tam * 0.22f, cy - tam * 0.10f, tam * 0.44f, tam * 0.14f, z + 0.2f, acento));
            if (tipoGranada == ConstantesJuego.GRANADA_MOLOTOV) {
                n.attachChild(crearPoligono(am, "LlamaGran", new float[]{
                    cx - tam * 0.14f, cy + tam * 0.38f,
                    cx, cy + tam * 0.62f,
                    cx + tam * 0.14f, cy + tam * 0.38f
                }, z + 0.2f, acento));
            }
        }
        return n;
    }

    public static Node dibujarCuchillo(AssetManager am, float cx, float cy, float ancho, float z, ColorRGBA colorHoja) {
        Node n = new Node("IconoCuchillo");
        float hw = ancho * 0.48f;
        n.attachChild(crearPoligono(am, "MangoCuchillo", new float[]{
            cx - hw, cy - ancho * 0.12f,
            cx - hw * 0.18f, cy - ancho * 0.06f,
            cx - hw * 0.15f, cy + ancho * 0.08f,
            cx - hw * 0.95f, cy + ancho * 0.03f
        }, z, new ColorRGBA(0.18f, 0.20f, 0.24f, 1f)));
        n.attachChild(crearRect(am, "GuardaCuchillo", cx - hw * 0.20f, cy - ancho * 0.13f, ancho * 0.05f, ancho * 0.26f, z + 0.1f, ColorRGBA.Gray));
        n.attachChild(crearPoligono(am, "HojaCuchillo", new float[]{
            cx - hw * 0.15f, cy - ancho * 0.05f,
            cx + hw * 0.45f, cy - ancho * 0.02f,
            cx + hw, cy + ancho * 0.14f,
            cx + hw * 0.32f, cy + ancho * 0.11f,
            cx - hw * 0.15f, cy + ancho * 0.07f
        }, z + 0.1f, colorHoja));
        return n;
    }

    public static Node dibujarZeus(AssetManager am, float cx, float cy, float ancho, float z, ColorRGBA colorBase, ColorRGBA colorAcento) {
        Node n = new Node("IconoZeus");
        float zw = ancho * 0.62f;
        float zh = ancho * 0.34f;
        // Cabezal eléctrico frontal (puntas de taser)
        n.attachChild(crearRect(am, "CabezalZeus", cx + zw * 0.05f, cy + zh * 0.02f, zw * 0.42f, zh * 0.28f, z, colorAcento));
        n.attachChild(crearRect(am, "PuntaSupZeus", cx + zw * 0.42f, cy + zh * 0.18f, zw * 0.12f, zh * 0.08f, z + 0.1f, colorBase));
        n.attachChild(crearRect(am, "PuntaInfZeus", cx + zw * 0.42f, cy + zh * 0.04f, zw * 0.12f, zh * 0.08f, z + 0.1f, colorBase));
        // Cuerpo y mango
        n.attachChild(crearRect(am, "CuerpoZeus", cx - zw * 0.36f, cy - zh * 0.02f, zw * 0.45f, zh * 0.26f, z, colorBase));
        n.attachChild(crearPoligono(am, "MangoZeus", new float[]{
            cx - zw * 0.38f, cy - zh * 0.44f,
            cx - zw * 0.16f, cy - zh * 0.44f,
            cx - zw * 0.10f, cy,
            cx - zw * 0.32f, cy
        }, z, colorBase.mult(0.85f)));
        return n;
    }

    public static Node dibujarSiluetaArma(AssetManager am, int idxArma, float cx, float cy, float ancho, float z, ColorRGBA colorBase, ColorRGBA colorAcento) {
        if (idxArma == ConstantesJuego.INDICE_CUCHILLO) {
            return dibujarCuchillo(am, cx, cy, ancho * 0.85f, z, colorAcento);
        }
        if (idxArma == ConstantesJuego.INDICE_GRANADA) {
            return dibujarGranada(am, ConstantesJuego.GRANADA_FRAG, cx, cy, ancho * 0.52f, z);
        }

        Node n = new Node("SiluetaArma_" + idxArma);
        int cat = 2;
        boolean esSniper = false;
        boolean esEscopeta = false;
        boolean esSMG = false;

        if (idxArma >= 0 && idxArma < Arsenal.ARSENAL.length && Arsenal.ARSENAL[idxArma] != null) {
            Arsenal.Arma a = Arsenal.ARSENAL[idxArma];
            cat = a.categoria;
            String nom = a.nombre != null ? a.nombre.toLowerCase() : "";
            esSniper = (cat == 3) || (a.fovZoom <= 28f)
                    || nom.contains("awp") || nom.contains("sniper")
                    || nom.contains("francotirador") || nom.contains("ssg")
                    || nom.contains("scout") || nom.contains("scar") || nom.contains("g3sg1");
            esEscopeta = (!esSniper) && (a.perdigones > 1
                    || nom.contains("escopeta") || nom.contains("shotgun")
                    || nom.contains("nova") || nom.contains("xm1014")
                    || nom.contains("mag-7") || nom.contains("sawed"));
            esSMG = (!esSniper && !esEscopeta) && (cat == 1
                    || nom.contains("mac-10") || nom.contains("mp9") || nom.contains("mp7")
                    || nom.contains("mp5") || nom.contains("ump") || nom.contains("p90")
                    || nom.contains("bizon") || nom.contains("negev") || nom.contains("subfusil"));
        }


        float hw = ancho * 0.46f;
        float h = ancho * 0.28f;

        if (cat == 0 && !esSniper && !esEscopeta && !esSMG) {
            float pw = ancho * 0.56f;
            float ph = ancho * 0.34f;
            n.attachChild(crearRect(am, "Corredera", cx - pw * 0.45f, cy + ph * 0.04f, pw * 0.86f, ph * 0.28f, z, colorBase));
            n.attachChild(crearRect(am, "DetallePist", cx - pw * 0.30f, cy + ph * 0.14f, pw * 0.50f, ph * 0.08f, z + 0.1f, colorAcento));
            n.attachChild(crearRect(am, "MiraPist", cx + pw * 0.32f, cy + ph * 0.32f, pw * 0.07f, ph * 0.09f, z, colorAcento));
            n.attachChild(crearPoligono(am, "EmpunaduraPist", new float[]{
                cx - pw * 0.44f, cy - ph * 0.46f,
                cx - pw * 0.20f, cy - ph * 0.46f,
                cx - pw * 0.10f, cy + ph * 0.05f,
                cx - pw * 0.36f, cy + ph * 0.05f
            }, z, colorBase.mult(0.82f)));
            n.attachChild(crearRect(am, "Guardamonte", cx - pw * 0.12f, cy - ph * 0.12f, pw * 0.22f, ph * 0.16f, z, colorBase.mult(0.75f)));
            return n;
        }

        if (esEscopeta) {
            n.attachChild(crearPoligono(am, "CulataEsc", new float[]{
                cx - hw, cy - h * 0.38f,
                cx - hw * 0.45f, cy - h * 0.12f,
                cx - hw * 0.45f, cy + h * 0.16f,
                cx - hw, cy + h * 0.04f
            }, z, colorBase.mult(0.78f)));
            n.attachChild(crearRect(am, "CuerpoEsc", cx - hw * 0.46f, cy - h * 0.12f, hw * 0.68f, h * 0.30f, z, colorBase));
            n.attachChild(crearRect(am, "CanonEsc", cx + hw * 0.22f, cy + h * 0.06f, hw * 0.74f, h * 0.10f, z, colorBase));
            n.attachChild(crearRect(am, "TuboEsc", cx + hw * 0.22f, cy - h * 0.07f, hw * 0.62f, h * 0.09f, z, colorAcento));
            n.attachChild(crearRect(am, "CorrederaEsc", cx + hw * 0.32f, cy - h * 0.12f, hw * 0.32f, h * 0.16f, z + 0.1f, colorAcento));
            return n;
        }

        if (esSMG) {
            float sw = ancho * 0.72f;
            float sh = ancho * 0.32f;
            n.attachChild(crearPoligono(am, "CulataSMG", new float[]{
                cx - sw * 0.48f, cy - sh * 0.28f,
                cx - sw * 0.26f, cy - sh * 0.08f,
                cx - sw * 0.26f, cy + sh * 0.18f,
                cx - sw * 0.48f, cy + sh * 0.14f
            }, z, colorBase.mult(0.80f)));
            n.attachChild(crearRect(am, "ReceptorSMG", cx - sw * 0.28f, cy - sh * 0.10f, sw * 0.56f, sh * 0.30f, z, colorBase));
            n.attachChild(crearRect(am, "AcentoSMG", cx - sw * 0.20f, cy + sh * 0.04f, sw * 0.40f, sh * 0.08f, z + 0.1f, colorAcento));
            n.attachChild(crearRect(am, "CanonSMG", cx + sw * 0.28f, cy, sw * 0.20f, sh * 0.12f, z, colorBase));
            n.attachChild(crearRect(am, "HoloSMG", cx - sw * 0.06f, cy + sh * 0.20f, sw * 0.16f, sh * 0.13f, z, colorAcento));
            n.attachChild(crearPoligono(am, "CargadorSMG", new float[]{
                cx + sw * 0.02f, cy - sh * 0.52f,
                cx + sw * 0.14f, cy - sh * 0.52f,
                cx + sw * 0.10f, cy - sh * 0.08f,
                cx - sw * 0.02f, cy - sh * 0.08f
            }, z, colorAcento));
            return n;
        }

        if (esSniper) {
            n.attachChild(crearPoligono(am, "CulataSniper", new float[]{
                cx - hw, cy - h * 0.34f,
                cx - hw * 0.44f, cy - h * 0.10f,
                cx - hw * 0.44f, cy + h * 0.16f,
                cx - hw, cy + h * 0.10f
            }, z, colorBase.mult(0.82f)));
            n.attachChild(crearRect(am, "CuerpoSniper", cx - hw * 0.45f, cy - h * 0.12f, hw * 0.72f, h * 0.26f, z, colorBase));
            n.attachChild(crearRect(am, "CanonSniper", cx + hw * 0.27f, cy + h * 0.02f, hw * 0.65f, h * 0.09f, z, colorBase));
            n.attachChild(crearRect(am, "FrenoBoca", cx + hw * 0.88f, cy - h * 0.01f, hw * 0.10f, h * 0.15f, z + 0.1f, colorAcento));
            n.attachChild(crearRect(am, "SoporteMira1", cx - hw * 0.24f, cy + h * 0.14f, hw * 0.06f, h * 0.14f, z, ColorRGBA.DarkGray));
            n.attachChild(crearRect(am, "SoporteMira2", cx + hw * 0.06f, cy + h * 0.14f, hw * 0.06f, h * 0.14f, z, ColorRGBA.DarkGray));
            n.attachChild(crearRect(am, "TuboMira", cx - hw * 0.34f, cy + h * 0.26f, hw * 0.56f, h * 0.16f, z + 0.1f, colorAcento));
            n.attachChild(crearRect(am, "CargadorSniper", cx - hw * 0.08f, cy - h * 0.34f, hw * 0.18f, h * 0.22f, z, colorBase.mult(0.75f)));
            return n;
        }

        // RIFLE DE ASALTO
        n.attachChild(crearPoligono(am, "CulataRifle", new float[]{
            cx - hw, cy - h * 0.34f,
            cx - hw * 0.46f, cy - h * 0.10f,
            cx - hw * 0.46f, cy + h * 0.16f,
            cx - hw, cy + h * 0.08f
        }, z, colorBase.mult(0.80f)));
        n.attachChild(crearRect(am, "ReceptorRifle", cx - hw * 0.46f, cy - h * 0.12f, hw * 0.68f, h * 0.28f, z, colorBase));
        n.attachChild(crearRect(am, "AcentoRifle", cx - hw * 0.34f, cy + h * 0.03f, hw * 0.52f, h * 0.08f, z + 0.1f, colorAcento));
        n.attachChild(crearRect(am, "Guardamanos", cx + hw * 0.22f, cy - h * 0.06f, hw * 0.42f, h * 0.20f, z, colorBase.mult(0.92f)));
        n.attachChild(crearRect(am, "CanonRifle", cx + hw * 0.64f, cy + h * 0.01f, hw * 0.30f, h * 0.09f, z, colorBase));
        n.attachChild(crearPoligono(am, "GripRifle", new float[]{
            cx - hw * 0.36f, cy - h * 0.42f,
            cx - hw * 0.22f, cy - h * 0.42f,
            cx - hw * 0.18f, cy - h * 0.12f,
            cx - hw * 0.30f, cy - h * 0.12f
        }, z, colorBase.mult(0.76f)));
        n.attachChild(crearPoligono(am, "CargadorRifle", new float[]{
            cx + hw * 0.06f, cy - h * 0.48f,
            cx + hw * 0.22f, cy - h * 0.44f,
            cx + hw * 0.14f, cy - h * 0.12f,
            cx - hw * 0.02f, cy - h * 0.12f
        }, z, colorAcento));
        return n;
    }

    public static Node dibujarEmblemaFaccion(AssetManager am, int equipo, float cx, float cy, float tam, float z) {
        Node n = new Node("EmblemaFaccion_" + equipo);
        boolean esT = (equipo == ConstantesJuego.EQUIPO_TERRORISTA);
        ColorRGBA colPrincipal = esT ? new ColorRGBA(1.0f, 0.56f, 0.14f, 1f) : new ColorRGBA(0.18f, 0.80f, 1.0f, 1f);
        ColorRGBA colFondo = esT ? new ColorRGBA(0.24f, 0.12f, 0.05f, 0.95f) : new ColorRGBA(0.06f, 0.18f, 0.26f, 0.95f);

        n.attachChild(dibujarEscudoTactico(am, cx, cy, tam, z, colPrincipal, colFondo));

        if (esT) {
            float r = tam * 0.24f;
            n.attachChild(crearPoligono(am, "SimboloT", new float[]{
                cx, cy + r,
                cx + r * 0.85f, cy,
                cx, cy - r,
                cx - r * 0.85f, cy
            }, z + 0.2f, colPrincipal));
        } else {
            float w = tam * 0.28f;
            float h = tam * 0.16f;
            n.attachChild(crearPoligono(am, "AlaIzqCT", new float[]{
                cx - w, cy + h,
                cx - w * 0.15f, cy,
                cx - w * 0.75f, cy - h
            }, z + 0.2f, colPrincipal));
            n.attachChild(crearPoligono(am, "AlaDerCT", new float[]{
                cx + w, cy + h,
                cx + w * 0.15f, cy,
                cx + w * 0.75f, cy - h
            }, z + 0.2f, colPrincipal));
        }
        return n;
    }

    public static Node dibujarMedallaRango(AssetManager am, int nivel, float cx, float cy, float tam, float z) {
        Node n = new Node("MedallaRango");
        ColorRGBA oro = new ColorRGBA(1.0f, 0.80f, 0.22f, 1f);
        ColorRGBA cian = new ColorRGBA(0.20f, 0.84f, 1.0f, 1f);
        ColorRGBA colorAcento = (nivel >= 10) ? cian : oro;

        n.attachChild(crearCirculo(am, "HexRangoExt", cx, cy, tam * 0.50f, 6, z, colorAcento));
        n.attachChild(crearCirculo(am, "HexRangoInt", cx, cy, tam * 0.41f, 6, z + 0.1f, new ColorRGBA(0.08f, 0.11f, 0.17f, 1f)));

        int galones = Math.min(3, Math.max(1, (nivel + 2) / 3));
        for (int g = 0; g < galones; g++) {
            float oy = cy - tam * 0.12f + g * (tam * 0.13f);
            float gw = tam * 0.24f;
            n.attachChild(crearPoligono(am, "Galon_" + g, new float[]{
                cx - gw, oy - tam * 0.05f,
                cx, oy + tam * 0.07f,
                cx + gw, oy - tam * 0.05f,
                cx, oy + tam * 0.01f
            }, z + 0.2f, colorAcento));
        }
        return n;
    }

    public static Node dibujarOperadorTacticoHero(AssetManager am, float cx, float cy, float alto, float z, int equipo) {
        Node n = new Node("OperadorTacticoHero");
        boolean esT = (equipo == ConstantesJuego.EQUIPO_TERRORISTA);
        ColorRGBA colorEquipo = esT ? new ColorRGBA(1.0f, 0.55f, 0.14f, 1f) : new ColorRGBA(0.18f, 0.82f, 1.0f, 1f);
        ColorRGBA armadura = new ColorRGBA(0.13f, 0.17f, 0.24f, 0.96f);
        ColorRGBA armaduraClara = new ColorRGBA(0.22f, 0.28f, 0.38f, 0.98f);

        float s = alto;
        n.attachChild(crearCirculo(am, "RadarFondo1", cx, cy, s * 0.48f, 6, z, new ColorRGBA(colorEquipo.r, colorEquipo.g, colorEquipo.b, 0.10f)));
        n.attachChild(crearCirculo(am, "RadarFondo2", cx, cy, s * 0.35f, 6, z + 0.05f, new ColorRGBA(0.06f, 0.09f, 0.14f, 0.92f)));

        n.attachChild(crearPoligono(am, "TorsoOp", new float[]{
            cx - s * 0.26f, cy - s * 0.36f,
            cx + s * 0.26f, cy - s * 0.36f,
            cx + s * 0.32f, cy + s * 0.05f,
            cx + s * 0.16f, cy + s * 0.16f,
            cx - s * 0.16f, cy + s * 0.16f,
            cx - s * 0.32f, cy + s * 0.05f
        }, z + 0.1f, armadura));

        n.attachChild(crearPoligono(am, "ChalecoOp", new float[]{
            cx - s * 0.16f, cy - s * 0.28f,
            cx + s * 0.16f, cy - s * 0.28f,
            cx + s * 0.19f, cy + s * 0.08f,
            cx - s * 0.19f, cy + s * 0.08f
        }, z + 0.2f, armaduraClara));

        n.attachChild(crearRect(am, "LuzPecho", cx - s * 0.11f, cy - s * 0.02f, s * 0.22f, s * 0.035f, z + 0.3f, colorEquipo));

        n.attachChild(crearPoligono(am, "CascoOp", new float[]{
            cx - s * 0.12f, cy + s * 0.17f,
            cx + s * 0.12f, cy + s * 0.17f,
            cx + s * 0.14f, cy + s * 0.33f,
            cx + s * 0.06f, cy + s * 0.40f,
            cx - s * 0.06f, cy + s * 0.40f,
            cx - s * 0.14f, cy + s * 0.33f
        }, z + 0.2f, armaduraClara));

        n.attachChild(crearPoligono(am, "VisorOp", new float[]{
            cx - s * 0.10f, cy + s * 0.24f,
            cx + s * 0.10f, cy + s * 0.24f,
            cx + s * 0.08f, cy + s * 0.30f,
            cx - s * 0.08f, cy + s * 0.30f
        }, z + 0.3f, colorEquipo));

        Node rifle = dibujarSiluetaArma(am, 6 < Arsenal.ARSENAL.length ? 6 : 0, cx + s * 0.02f, cy - s * 0.12f, s * 0.72f, z + 0.4f,
            new ColorRGBA(0.88f, 0.92f, 0.98f, 1f), colorEquipo);
        n.attachChild(rifle);

        return n;
    }
}
