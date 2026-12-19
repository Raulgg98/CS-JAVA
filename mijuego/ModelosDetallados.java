package com.mijuego;

import com.jme3.asset.AssetManager;
import com.jme3.material.Material;
import com.jme3.material.RenderState;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector2f;
import com.jme3.math.Vector3f;
import com.jme3.renderer.queue.RenderQueue;
import com.jme3.scene.Geometry;
import com.jme3.scene.Mesh;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;
import com.jme3.scene.VertexBuffer;
import com.jme3.scene.shape.Box;
import com.jme3.scene.shape.Cylinder;
import com.jme3.scene.shape.Sphere;
import com.jme3.texture.Image;
import com.jme3.texture.Texture2D;
import com.jme3.texture.plugins.AWTLoader;
import com.jme3.util.BufferUtils;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public final class ModelosDetallados {

    private static final class PaletaSkin {
        final ColorRGBA primario;
        final ColorRGBA acento;
        final ColorRGBA detalleBrillante;
        final float shininess;

        PaletaSkin(ColorRGBA primario, ColorRGBA acento, ColorRGBA detalleBrillante, float shininess) {
            this.primario = primario;
            this.acento = acento;
            this.detalleBrillante = detalleBrillante;
            this.shininess = shininess;
        }
    }

    private static final class ClaveMaterial {
        final String tipo;
        final int r, g, b, s;

        ClaveMaterial(String tipo, ColorRGBA color, float shininess) {
            this.tipo = tipo;
            this.r = Math.round(FastMath.clamp(color.r, 0f, 1f) * 255f);
            this.g = Math.round(FastMath.clamp(color.g, 0f, 1f) * 255f);
            this.b = Math.round(FastMath.clamp(color.b, 0f, 1f) * 255f);
            this.s = Math.round(shininess);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ClaveMaterial)) return false;
            ClaveMaterial other = (ClaveMaterial) o;
            return r == other.r && g == other.g && b == other.b && s == other.s && tipo.equals(other.tipo);
        }

        @Override
        public int hashCode() {
            int res = tipo.hashCode();
            res = 31 * res + r;
            res = 31 * res + g;
            res = 31 * res + b;
            res = 31 * res + s;
            return res;
        }
    }

    private static final Map<ClaveMaterial, Material> CACHE_MATERIALES = new HashMap<ClaveMaterial, Material>();
    private static Texture2D TEX_METAL = null;
    private static Texture2D TEX_POLIMERO = null;
    private static Texture2D TEX_MADERA = null;
    private static Texture2D TEX_TELA = null;
    private static boolean texturasCargadas = false;

    // Cylinder en jME3 se crea alineado en Z; girarlo 90° en X lo deja en Y (vertical).
    private static final Quaternion ROT_EJE_Y = new Quaternion().fromAngleAxis(FastMath.HALF_PI, Vector3f.UNIT_X);

    private ModelosDetallados() {
    }

    private static void prepararTexturas(AssetManager am) {
        if (texturasCargadas || am == null) {
            return;
        }
        texturasCargadas = true;
        try {
            AWTLoader loader = new AWTLoader();

            BufferedImage imgMetal = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
            Graphics2D gm = imgMetal.createGraphics();
            gm.setPaint(new GradientPaint(0, 0, new Color(215, 220, 226), 128, 128, new Color(155, 162, 172)));
            gm.fillRect(0, 0, 128, 128);
            for (int y = 0; y < 128; y += 2) {
                int v = 165 + ((y * 29) % 45);
                gm.setColor(new Color(v, v, Math.min(255, v + 4), 70));
                gm.drawLine(0, y, 128, y);
            }
            gm.dispose();
            Image jmeMetal = loader.load(imgMetal, false);
            if (jmeMetal != null) {
                TEX_METAL = new Texture2D(jmeMetal);
                TEX_METAL.setWrap(Texture2D.WrapMode.Repeat);
            }

            BufferedImage imgPol = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
            Graphics2D gp = imgPol.createGraphics();
            gp.setColor(new Color(175, 178, 184));
            gp.fillRect(0, 0, 128, 128);
            for (int y = 0; y < 128; y += 3) {
                for (int x = 0; x < 128; x += 3) {
                    int s = 152 + (((x * 31 + y * 17) & 0x1F));
                    gp.setColor(new Color(s, s, Math.min(255, s + 2), 180));
                    gp.fillRect(x, y, 2, 2);
                }
            }
            gp.dispose();
            Image jmePol = loader.load(imgPol, false);
            if (jmePol != null) {
                TEX_POLIMERO = new Texture2D(jmePol);
                TEX_POLIMERO.setWrap(Texture2D.WrapMode.Repeat);
            }

            BufferedImage imgMad = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
            Graphics2D gw = imgMad.createGraphics();
            gw.setPaint(new GradientPaint(0, 0, new Color(196, 122, 68), 128, 0, new Color(120, 66, 32)));
            gw.fillRect(0, 0, 128, 128);
            gw.setStroke(new BasicStroke(1.4f));
            for (int y = 0; y < 128; y += 5) {
                gw.setColor(new Color(72, 32, 12, 70));
                for (int x = 0; x < 128; x += 8) {
                    int y1 = y + (int) (Math.sin(x * 0.06 + y * 0.08) * 3.0);
                    int y2 = y + (int) (Math.sin((x + 8) * 0.06 + y * 0.08) * 3.0);
                    gw.drawLine(x, y1, x + 8, y2);
                }
            }
            gw.dispose();
            Image jmeMad = loader.load(imgMad, false);
            if (jmeMad != null) {
                TEX_MADERA = new Texture2D(jmeMad);
                TEX_MADERA.setWrap(Texture2D.WrapMode.Repeat);
            }

            BufferedImage imgTela = new BufferedImage(128, 128, BufferedImage.TYPE_INT_ARGB);
            Graphics2D gt = imgTela.createGraphics();
            gt.setColor(new Color(180, 183, 188));
            gt.fillRect(0, 0, 128, 128);
            for (int y = 0; y < 128; y += 4) {
                for (int x = 0; x < 128; x += 4) {
                    int val = (((x + y) / 4) % 2 == 0) ? 198 : 162;
                    gt.setColor(new Color(val, val, val, 140));
                    gt.fillRect(x, y, 3, 3);
                }
            }
            gt.dispose();
            Image jmeTela = loader.load(imgTela, false);
            if (jmeTela != null) {
                TEX_TELA = new Texture2D(jmeTela);
                TEX_TELA.setWrap(Texture2D.WrapMode.Repeat);
            }
        } catch (Exception ignored) {
            TEX_METAL = null;
            TEX_POLIMERO = null;
            TEX_MADERA = null;
            TEX_TELA = null;
        }
    }

    public static Material obtenerMaterialDetallado(AssetManager am, String tipoSuperficie, ColorRGBA color, float shininess) {
        prepararTexturas(am);
        String tipo = tipoSuperficie != null ? tipoSuperficie : "metal";
        ColorRGBA col = color != null ? color : ColorRGBA.White;
        ClaveMaterial clave = new ClaveMaterial(tipo, col, shininess);
        Material mat = CACHE_MATERIALES.get(clave);
        if (mat != null) {
            return mat;
        }

        if ("emissive".equals(tipo)) {
            mat = new Material(am, "Common/MatDefs/Misc/Unshaded.j3md");
            mat.setColor("Color", col);
        } else {
            mat = new Material(am, "Common/MatDefs/Light/Lighting.j3md");
            mat.setBoolean("UseMaterialColors", true);
            mat.setColor("Diffuse", col);
            mat.setColor("Ambient", col.mult(0.52f));

            float spec = 0.28f;
            float shin = Math.max(14f, Math.min(28f, shininess));
            if ("metal".equals(tipo)) {
                // Metal más legible en viewmodel: especular alto y ambiente bajo.
                spec = 0.92f;
                shin = Math.max(48f, Math.min(96f, shininess + 18f));
                mat.setColor("Ambient", col.mult(0.38f));
            } else if ("polimero".equals(tipo)) {
                spec = 0.22f;
                shin = Math.max(18f, Math.min(36f, shininess));
                mat.setColor("Ambient", col.mult(0.45f));
            } else if ("tela".equals(tipo) || "piel".equals(tipo)) {
                spec = 0.10f;
                shin = Math.max(8f, Math.min(16f, shininess));
                mat.setColor("Ambient", col.mult(0.48f));
            } else if ("madera".equals(tipo)) {
                spec = 0.18f;
                shin = Math.max(12f, Math.min(22f, shininess));
            }
            mat.setColor("Specular", ColorRGBA.White.mult(spec));
            mat.setFloat("Shininess", shin);

            try {
                if ("madera".equals(tipo) && TEX_MADERA != null) {
                    mat.setTexture("DiffuseMap", TEX_MADERA);
                } else if ("tela".equals(tipo) && TEX_TELA != null) {
                    mat.setTexture("DiffuseMap", TEX_TELA);
                } else if ("polimero".equals(tipo) && TEX_POLIMERO != null) {
                    mat.setTexture("DiffuseMap", TEX_POLIMERO);
                } else if (TEX_METAL != null) {
                    mat.setTexture("DiffuseMap", TEX_METAL);
                }
            } catch (Exception ignored) {
            }
        }

        CACHE_MATERIALES.put(clave, mat);
        return mat;
    }

    public static void construirPrimeraPersona(
            AssetManager assetManager, Node nodoArma, Geometry fogonazoArma,
            int armaActual, int granadaSeleccionada, int cuchilloEquipado, int skin) {

        if (assetManager == null || nodoArma == null) {
            return;
        }

        if (fogonazoArma != null && fogonazoArma.getParent() != null) {
            fogonazoArma.removeFromParent();
        }
        nodoArma.detachAllChildren();

        Node modelo = new Node("ModeloDetalle");
        PaletaSkin paleta = obtenerPaletaSkin(skin);
        ColorRGBA metal = new ColorRGBA(0.14f, 0.16f, 0.19f, 1f);
        ColorRGBA acero = new ColorRGBA(0.58f, 0.62f, 0.68f, 1f);
        ColorRGBA polimero = new ColorRGBA(0.10f, 0.11f, 0.13f, 1f);
        ColorRGBA madera = new ColorRGBA(0.58f, 0.29f, 0.11f, 1f);
        ColorRGBA guante = new ColorRGBA(0.15f, 0.17f, 0.21f, 1f);

        if (armaActual == ConstantesJuego.INDICE_CUCHILLO) {
            construirCuchillo(assetManager, modelo, cuchilloEquipado, paleta, metal, acero, polimero, guante);
        } else if (armaActual == ConstantesJuego.INDICE_GRANADA) {
            construirGranada(assetManager, modelo, granadaSeleccionada, metal, polimero, guante);
        } else if (armaActual >= 0 && armaActual < Arsenal.ARSENAL.length && Arsenal.ARSENAL[armaActual] != null) {
            Arsenal.Arma a = Arsenal.ARSENAL[armaActual];
            String nom = a.nombre != null ? a.nombre.toLowerCase() : "";

            if (nom.contains("zeus") || nom.contains("taser") || nom.contains("x27")) {
                construirZeus(assetManager, modelo, fogonazoArma, paleta, metal, acero, polimero, guante);
            } else if (a.categoria == 0) {
                construirPistola(assetManager, modelo, fogonazoArma, nom, paleta, metal, acero, polimero, guante);
            } else if (nom.contains("negev")) {
                construirNegev(assetManager, modelo, fogonazoArma, paleta, metal, acero, polimero, guante);
            } else if (Arsenal.esFrancotirador(armaActual) || a.fovZoom <= 28f || nom.contains("awp") || nom.contains("scout") || nom.contains("ssg")) {
                construirFrancotirador(assetManager, modelo, fogonazoArma, nom, paleta, metal, acero, polimero, guante);
            } else if (Arsenal.esEscopeta(armaActual) || nom.contains("nova") || nom.contains("xm") || nom.contains("sawed") || nom.contains("mag-7") || nom.contains("mag7")) {
                construirEscopeta(assetManager, modelo, fogonazoArma, nom, paleta, metal, acero, polimero, madera, guante);
            } else if (a.categoria == 1 || nom.contains("mac") || nom.contains("mp9") || nom.contains("mp7") || nom.contains("mp5") || nom.contains("p90") || nom.contains("ump") || nom.contains("bizon")) {
                construirSubfusil(assetManager, modelo, fogonazoArma, nom, paleta, metal, acero, polimero, guante);
            } else {
                construirRifle(assetManager, modelo, fogonazoArma, nom, paleta, metal, acero, polimero, madera, guante);
            }
        }

        Node nodoC4 = crearModeloC4(assetManager, false);
        nodoC4.setName("DispositivoC4Mano");
        nodoC4.setCullHint(Spatial.CullHint.Always);
        nodoArma.attachChild(nodoC4);

        nodoArma.attachChild(modelo);
        nodoArma.setShadowMode(RenderQueue.ShadowMode.Off);
    }

    public static Node crearModeloC4(AssetManager am, boolean plantada) {
        ColorRGBA cuerpo = new ColorRGBA(0.28f, 0.32f, 0.22f, 1f);
        ColorRGBA carcasa = new ColorRGBA(0.12f, 0.14f, 0.17f, 1f);
        ColorRGBA acento = new ColorRGBA(0.86f, 0.44f, 0.10f, 1f);

        Node c4 = new Node(plantada ? "BombaC4Plantada" : "NodoC4");
        c4.attachChild(caja(am, "BloqueC4Base", new Vector3f(0f, 0.020f, 0f), new Vector3f(0.125f, 0.022f, 0.085f), "polimero", cuerpo, 16f));
        c4.attachChild(caja(am, "BloqueC4Sup", new Vector3f(0f, 0.042f, 0f), new Vector3f(0.115f, 0.016f, 0.075f), "polimero", cuerpo.mult(0.85f), 16f));
        for (int lado : new int[]{-1, 1}) {
            c4.attachChild(caja(am, "RefuerzoLateralC4_" + lado, new Vector3f(lado * 0.128f, 0.032f, 0f),
                    new Vector3f(0.005f, 0.024f, 0.068f), "metal", carcasa, 30f));
        }
        c4.attachChild(caja(am, "ModuloTeclado", new Vector3f(0f, 0.064f, 0.015f), new Vector3f(0.060f, 0.008f, 0.045f), "metal", carcasa, 30f));
        c4.attachChild(caja(am, "MarcoTeclado", new Vector3f(0f, 0.060f, 0.015f), new Vector3f(0.066f, 0.004f, 0.051f), "metal", acento, 30f));
        for (int f = 0; f < 3; f++) {
            for (int col = -1; col <= 1; col++) {
                c4.attachChild(caja(am, "Tecla_" + f + "_" + col,
                        new Vector3f(col * 0.032f, 0.073f, -0.008f + f * 0.020f),
                        new Vector3f(0.011f, 0.003f, 0.005f), "polimero", new ColorRGBA(0.24f, 0.26f, 0.30f, 1f), 16f));
            }
        }
        c4.attachChild(caja(am, "DisplayC4", new Vector3f(0f, 0.066f, -0.045f), new Vector3f(0.050f, 0.008f, 0.016f), "emissive", new ColorRGBA(0.95f, 0.18f, 0.18f, 1f), 40f));
        c4.attachChild(caja(am, "LedC4", new Vector3f(0.042f, 0.072f, -0.045f), new Vector3f(0.006f, 0.006f, 0.006f), "emissive", ColorRGBA.Orange, 42f));
        c4.attachChild(cilindroZ(am, "AntenaC4", new Vector3f(0f, 0.058f, 0.072f), 0.010f, 0.042f, "metal", carcasa, 32f));
        c4.attachChild(cilindroZ(am, "PuntaAntenaC4", new Vector3f(0f, 0.058f, 0.096f), 0.006f, 0.012f, "metal", acento, 36f));
        return c4;
    }

    public static Node crearModeloJugadorTactico(
            AssetManager am, String nombre, ColorRGBA colorUniforme, ColorRGBA colorAcento, boolean conCasco, Integer idEntidadColision) {
        int equipoInferido = conCasco ? ConstantesJuego.EQUIPO_ANTITERRORISTA : ConstantesJuego.EQUIPO_TERRORISTA;
        return crearModeloJugadorTactico(am, nombre, equipoInferido, false, -1, "idJugador", idEntidadColision, colorUniforme, colorAcento, conCasco);
    }

    public static Node crearModeloJugadorTactico(
            AssetManager am, String nombre, int equipo, boolean esFFA, int indiceArma, String claveIdUserData, Integer idEntidadColision) {
        ColorRGBA uniforme;
        ColorRGBA acento;
        boolean conCasco;
        if (esFFA) {
            uniforme = new ColorRGBA(0.36f, 0.22f, 0.46f, 1f);
            acento = new ColorRGBA(0.86f, 0.34f, 0.94f, 1f);
            conCasco = true;
        } else if (equipo == ConstantesJuego.EQUIPO_TERRORISTA) {
            uniforme = new ColorRGBA(0.56f, 0.38f, 0.22f, 1f);
            acento = new ColorRGBA(0.95f, 0.50f, 0.14f, 1f);
            conCasco = false;
        } else {
            uniforme = new ColorRGBA(0.18f, 0.30f, 0.48f, 1f);
            acento = new ColorRGBA(0.20f, 0.76f, 0.98f, 1f);
            conCasco = true;
        }
        return crearModeloJugadorTactico(am, nombre, equipo, esFFA, indiceArma, claveIdUserData, idEntidadColision, uniforme, acento, conCasco);
    }

    private static Node crearModeloJugadorTactico(
            AssetManager am, String nombre, int equipo, boolean esFFA, int indiceArma,
            String claveIdUserData, Integer idEntidadColision,
            ColorRGBA colorUniforme, ColorRGBA colorAcento, boolean conCasco) {

        ColorRGBA piel = new ColorRGBA(0.88f, 0.68f, 0.50f, 1f);
        ColorRGBA pantalon = colorUniforme.mult(0.62f);
        ColorRGBA bota = new ColorRGBA(0.10f, 0.11f, 0.13f, 1f);
        ColorRGBA equipoOsc = new ColorRGBA(0.14f, 0.16f, 0.20f, 1f);
        ColorRGBA chalecoCol = conCasco ? new ColorRGBA(0.16f, 0.22f, 0.30f, 1f) : new ColorRGBA(0.24f, 0.20f, 0.16f, 1f);

        Node raiz = new Node(nombre);

        // Torso, chaleco tactico, portacargadores, cinturon y mochila
        raiz.attachChild(caja(am, "TorsoRemoto", new Vector3f(0f, 1.17f, 0f), new Vector3f(0.225f, 0.295f, 0.138f), "tela", colorUniforme, 14f));
        raiz.attachChild(caja(am, "ChalecoRemoto", new Vector3f(0f, 1.24f, 0.006f), new Vector3f(0.245f, 0.195f, 0.160f), "polimero", chalecoCol, 20f));
        raiz.attachChild(caja(am, "PlacaPecho", new Vector3f(0f, 1.26f, 0.168f), new Vector3f(0.145f, 0.125f, 0.016f), "polimero", colorAcento.mult(0.85f), 22f));
        for (int p = -1; p <= 1; p++) {
            raiz.attachChild(caja(am, "Pouch_" + p, new Vector3f(p * 0.078f, 1.12f, 0.172f), new Vector3f(0.032f, 0.055f, 0.022f), "tela", equipoOsc, 16f));
        }
        raiz.attachChild(caja(am, "CinturonRemoto", new Vector3f(0f, 0.94f, 0f), new Vector3f(0.236f, 0.040f, 0.148f), "polimero", equipoOsc, 18f));
        raiz.attachChild(caja(am, "MochilaRemota", new Vector3f(0f, 1.22f, -0.175f), new Vector3f(0.155f, 0.185f, 0.068f), "tela", equipoOsc, 14f));
        raiz.attachChild(cilindroY(am, "RadioAntena", new Vector3f(-0.14f, 1.46f, -0.15f), 0.008f, 0.14f, "metal", equipoOsc, 28f));
        raiz.attachChild(cilindroY(am, "CuelloRemoto", new Vector3f(0f, 1.49f, 0f), 0.070f, 0.085f, "piel", piel, 12f));

        // Mochila C4 visible solo cuando porta la bomba
        Node nodoMochilaC4 = new Node("MochilaC4");
        nodoMochilaC4.setLocalTranslation(0f, 1.24f, -0.255f);
        nodoMochilaC4.attachChild(caja(am, "C4BackBase", Vector3f.ZERO, new Vector3f(0.13f, 0.14f, 0.045f), "polimero", new ColorRGBA(0.28f, 0.32f, 0.22f, 1f), 18f));
        nodoMochilaC4.attachChild(caja(am, "C4BackLed", new Vector3f(0.05f, 0.06f, -0.048f), new Vector3f(0.024f, 0.024f, 0.010f), "emissive", new ColorRGBA(1f, 0.28f, 0.12f, 1f), 42f));
        nodoMochilaC4.setCullHint(Spatial.CullHint.Always);
        raiz.attachChild(nodoMochilaC4);

        // Cabeza articulada en cuello (y = 1.54)
        Node nodoCabeza = new Node("Cabeza");
        nodoCabeza.setLocalTranslation(0f, 1.54f, 0f);
        Geometry cabeza = caja(am, "CabezaRemota", new Vector3f(0f, 0.13f, 0f), new Vector3f(0.128f, 0.138f, 0.132f), "piel", conCasco ? piel : new ColorRGBA(0.16f, 0.16f, 0.18f, 1f), 12f);
        nodoCabeza.attachChild(cabeza);

        if (conCasco) {
            nodoCabeza.attachChild(caja(am, "CascoRemoto", new Vector3f(0f, 0.21f, 0.002f), new Vector3f(0.148f, 0.082f, 0.154f), "polimero", equipoOsc, 22f));
            nodoCabeza.attachChild(caja(am, "CascoLados", new Vector3f(0f, 0.15f, -0.02f), new Vector3f(0.144f, 0.055f, 0.132f), "polimero", equipoOsc, 20f));
            nodoCabeza.attachChild(caja(am, "MonturaNVG", new Vector3f(0f, 0.23f, 0.154f), new Vector3f(0.032f, 0.026f, 0.018f), "metal", new ColorRGBA(0.32f, 0.36f, 0.42f, 1f), 34f));
            nodoCabeza.attachChild(caja(am, "VisorRemoto", new Vector3f(0f, 0.155f, 0.136f), new Vector3f(0.114f, 0.028f, 0.014f), "emissive", colorAcento, 40f));
        } else {
            // Terrorista: pasamontanas + gafas tacticas naranjas + banda/auricular
            nodoCabeza.attachChild(caja(am, "MascaraT", new Vector3f(0f, 0.095f, 0.008f), new Vector3f(0.132f, 0.092f, 0.136f), "tela", new ColorRGBA(0.13f, 0.14f, 0.16f, 1f), 12f));
            nodoCabeza.attachChild(caja(am, "BandaT", new Vector3f(0f, 0.225f, 0.0f), new Vector3f(0.136f, 0.042f, 0.140f), "tela", colorAcento.mult(0.85f), 14f));
            nodoCabeza.attachChild(caja(am, "GafasT", new Vector3f(0f, 0.165f, 0.135f), new Vector3f(0.106f, 0.024f, 0.014f), "emissive", colorAcento, 38f));
        }
        raiz.attachChild(nodoCabeza);

        // Brazos articulados desde hombros (y = 1.38)
        for (int lado : new int[]{-1, 1}) {
            String suf = (lado < 0) ? "Izq" : "Der";
            Node brazo = new Node("Brazo" + suf);
            brazo.setLocalTranslation(lado * 0.295f, 1.38f, 0f);
            brazo.attachChild(caja(am, "Hombrera_" + suf, new Vector3f(0f, 0.02f, 0f), new Vector3f(0.074f, 0.058f, 0.106f), "polimero", colorAcento.mult(0.90f), 20f));
            brazo.attachChild(caja(am, "BrazoSup_" + suf, new Vector3f(0f, -0.15f, 0.02f), new Vector3f(0.056f, 0.15f, 0.056f), "tela", colorUniforme, 14f));
            brazo.attachChild(caja(am, "Antebrazo_" + suf, new Vector3f(0f, -0.32f, 0.11f), new Vector3f(0.050f, 0.11f, 0.052f), "tela", colorUniforme.mult(0.92f), 14f));
            brazo.attachChild(caja(am, "Guante_" + suf, new Vector3f(0f, -0.38f, 0.20f), new Vector3f(0.046f, 0.046f, 0.050f), "polimero", equipoOsc, 18f));
            raiz.attachChild(brazo);
        }

        // Piernas articuladas desde cadera (y = 0.88)
        for (int lado : new int[]{-1, 1}) {
            String suf = (lado < 0) ? "Izq" : "Der";
            Node pierna = new Node("Pierna" + suf);
            pierna.setLocalTranslation(lado * 0.115f, 0.88f, 0f);
            pierna.attachChild(caja(am, "Muslo_" + suf, new Vector3f(0f, -0.21f, 0f), new Vector3f(0.084f, 0.21f, 0.088f), "tela", pantalon, 14f));
            pierna.attachChild(caja(am, "Rodillera_" + suf, new Vector3f(0f, -0.43f, 0.088f), new Vector3f(0.068f, 0.056f, 0.018f), "polimero", equipoOsc, 22f));
            pierna.attachChild(caja(am, "Espinilla_" + suf, new Vector3f(0f, -0.61f, 0f), new Vector3f(0.072f, 0.18f, 0.076f), "tela", pantalon.mult(0.92f), 14f));
            pierna.attachChild(caja(am, "Bota_" + suf, new Vector3f(0f, -0.805f, 0.035f), new Vector3f(0.084f, 0.075f, 0.128f), "polimero", bota, 20f));
            if (lado > 0) {
                pierna.attachChild(caja(am, "CartucheraMuslo", new Vector3f(0.088f, -0.20f, 0f), new Vector3f(0.022f, 0.085f, 0.065f), "polimero", equipoOsc, 20f));
            }
            raiz.attachChild(pierna);
        }

        // Arma en tercera persona segun categoria equipada
        Node arma = construirArmaTerceraPersona(am, indiceArma, colorAcento);
        arma.setLocalTranslation(0.24f, 1.05f, 0.24f);
        raiz.attachChild(arma);

        if (idEntidadColision != null) {
            final String clave = (claveIdUserData != null && !claveIdUserData.isEmpty()) ? claveIdUserData : "idJugador";
            raiz.depthFirstTraversal(spatial -> {
                if (spatial instanceof Geometry) {
                    String n = spatial.getName() != null ? spatial.getName() : "";
                    boolean esCab = n.contains("Cabeza") || n.contains("Casco") || n.contains("Visor") || n.contains("Mascara") || n.contains("Gafas") || n.contains("Banda") || n.contains("Montura");
                    spatial.setUserData(clave, idEntidadColision);
                    spatial.setUserData("esCabeza", esCab);
                }
            });
        }

        return raiz;
    }

    public static Node construirArmaTerceraPersona(AssetManager am, int indiceArma, ColorRGBA colorAcento) {
        Node arma = new Node("ArmaRemota");
        ColorRGBA metal = new ColorRGBA(0.15f, 0.17f, 0.20f, 1f);
        ColorRGBA acero = new ColorRGBA(0.56f, 0.60f, 0.66f, 1f);
        ColorRGBA madera = new ColorRGBA(0.54f, 0.28f, 0.12f, 1f);
        ColorRGBA acento = (colorAcento != null) ? colorAcento : new ColorRGBA(0.85f, 0.55f, 0.18f, 1f);

        if (indiceArma == ConstantesJuego.INDICE_CUCHILLO) {
            arma.attachChild(caja(am,"NucleoMangoCuch3P",new Vector3f(0f,-0.002f,0.018f),new Vector3f(0.014f,0.018f,0.064f),"polimero",metal,24f));
            arma.attachChild(caja(am,"CachaCuch3P_A",new Vector3f(-0.011f,-0.002f,0.018f),new Vector3f(0.004f,0.015f,0.055f),"polimero",new ColorRGBA(0.10f,0.12f,0.15f,1f),26f));
            arma.attachChild(caja(am,"CachaCuch3P_B",new Vector3f(0.011f,-0.002f,0.018f),new Vector3f(0.004f,0.015f,0.055f),"polimero",new ColorRGBA(0.10f,0.12f,0.15f,1f),26f));
            arma.attachChild(caja(am,"PomoCuch3P",new Vector3f(0f,-0.002f,-0.050f),new Vector3f(0.015f,0.019f,0.006f),"metal",acero,40f));
            arma.attachChild(caja(am,"GuardaCuch3P",new Vector3f(0f,0.002f,0.082f),new Vector3f(0.023f,0.024f,0.009f),"metal",acento,40f));
            Vector2f[] perfil = {new Vector2f(0.080f,-0.020f),new Vector2f(0.205f,-0.014f),new Vector2f(0.265f,0.004f),new Vector2f(0.225f,0.014f),new Vector2f(0.080f,0.008f)};
            arma.attachChild(extruirPerfilZY(am,"HojaPerfilCuch3P",perfil,0.004f,"metal",acero,42f));
            arma.attachChild(caja(am,"VaceoCuch3P",new Vector3f(0f,0.010f,0.165f),new Vector3f(0.0025f,0.002f,0.060f),"metal",metal,36f));
            arma.attachChild(caja(am,"FiloCuch3P",new Vector3f(0.006f,0.010f,0.174f),new Vector3f(0.0018f,0.0018f,0.065f),"metal",new ColorRGBA(0.86f,0.90f,0.96f,1f),48f));
            for(int i=0;i<3;i++) arma.attachChild(caja(am,"SurcoMangoCuch3P_"+i,new Vector3f(0f,0.017f,-0.010f+i*0.025f),new Vector3f(0.010f,0.0018f,0.003f),"metal",acero,30f));
            return arma;
        }

        Arsenal.Arma info = Arsenal.obtenerArma(indiceArma);
        String nom = (info != null && info.nombre != null) ? info.nombre.toLowerCase() : "";
        int cat = (info != null) ? info.categoria : 2;

        if (cat == 0) {
            // Pistola
            arma.attachChild(caja(am, "EmpPist3P", new Vector3f(0f, -0.035f, -0.02f), new Vector3f(0.016f, 0.048f, 0.024f), "polimero", metal, 18f));
            arma.attachChild(caja(am, "CorrederaPist3P", new Vector3f(0f, 0.012f, 0.045f), new Vector3f(0.018f, 0.020f, 0.095f), "metal", acero, 34f));
            if (nom.contains("cz75") || nom.contains("cz")) {
                arma.attachChild(caja(am, "CargadorDelCZ3P", new Vector3f(0f, -0.028f, 0.082f), new Vector3f(0.012f, 0.032f, 0.015f), "metal", acero, 32f));
            } else if (nom.contains("usp")) {
                arma.attachChild(cilindroZ(am, "SilPist3P", new Vector3f(0f, 0.012f, 0.19f), 0.014f, 0.12f, "metal", metal, 30f));
            }
        } else if (Arsenal.esFrancotirador(indiceArma)) {
            // Francotirador largo + visor + bipode
            ColorRGBA cuerpoSniper = nom.contains("awp") ? new ColorRGBA(0.18f, 0.34f, 0.20f, 1f) : metal;
            arma.attachChild(caja(am, "CulataSnip3P", new Vector3f(0f, -0.01f, -0.14f), new Vector3f(0.022f, 0.042f, 0.14f), "polimero", cuerpoSniper, 20f));
            arma.attachChild(caja(am, "CuerpoSnip3P", new Vector3f(0f, 0.006f, 0.09f), new Vector3f(0.024f, 0.036f, 0.19f), "polimero", cuerpoSniper, 22f));
            arma.attachChild(cilindroZ(am, "CanonSnip3P", new Vector3f(0f, 0.022f, 0.44f), 0.012f, 0.38f, "metal", acero, 38f));
            arma.attachChild(cilindroZ(am, "MiraSnip3P", new Vector3f(0f, 0.068f, 0.10f), 0.018f, 0.22f, "metal", metal, 34f));
            arma.attachChild(cilindroZ(am, "LenteSnip3P", new Vector3f(0f, 0.068f, 0.215f), 0.014f, 0.01f, "emissive", acento, 44f));
        } else if (Arsenal.esEscopeta(indiceArma)) {
            // Escopeta con tubo inferior
            arma.attachChild(caja(am, "CulataEsc3P", new Vector3f(0f, -0.012f, -0.10f), new Vector3f(0.022f, 0.038f, 0.11f), "madera", madera, 18f));
            arma.attachChild(caja(am, "CuerpoEsc3P", new Vector3f(0f, 0.005f, 0.09f), new Vector3f(0.024f, 0.034f, 0.16f), "metal", metal, 30f));
            arma.attachChild(cilindroZ(am, "CanonEsc3P", new Vector3f(0f, 0.022f, 0.34f), 0.014f, 0.28f, "metal", acero, 36f));
            arma.attachChild(cilindroZ(am, "TuboEsc3P", new Vector3f(0f, -0.004f, 0.31f), 0.011f, 0.22f, "polimero", madera, 20f));
        } else if (cat == 1) {
            // Subfusil compacto
            arma.attachChild(caja(am, "CuerpoSMG3P", new Vector3f(0f, 0.006f, 0.05f), new Vector3f(0.022f, 0.034f, 0.13f), "polimero", metal, 24f));
            arma.attachChild(caja(am, "MagSMG3P", new Vector3f(0f, -0.065f, 0.08f), new Vector3f(0.013f, 0.058f, 0.020f), "metal", acero, 30f));
            arma.attachChild(cilindroZ(am, "CanonSMG3P", new Vector3f(0f, 0.012f, 0.24f), 0.011f, 0.13f, "metal", acero, 34f));
        } else {
            // Rifle de asalto (AK / M4 / FAMAS / AUG)
            boolean esAK = nom.contains("ak") || nom.contains("galil");
            ColorRGBA guardamanos = esAK ? madera : metal;
            arma.attachChild(caja(am, "CulataRif3P", new Vector3f(0f, -0.008f, -0.11f), new Vector3f(0.021f, 0.040f, 0.12f), esAK ? "madera" : "polimero", guardamanos, 20f));
            arma.attachChild(caja(am, "CuerpoRif3P", new Vector3f(0f, 0.006f, 0.07f), new Vector3f(0.023f, 0.035f, 0.16f), "metal", metal, 32f));
            arma.attachChild(caja(am, "GuardamanosRif3P", new Vector3f(0f, 0.006f, 0.24f), new Vector3f(0.020f, 0.027f, 0.095f), esAK ? "madera" : "polimero", guardamanos, 22f));
            arma.attachChild(caja(am, "CargadorRif3P", new Vector3f(0f, -0.068f, 0.10f), new Vector3f(0.014f, 0.062f, 0.024f), "metal", esAK ? new ColorRGBA(0.55f, 0.34f, 0.16f, 1f) : acero, 30f));
            arma.attachChild(cilindroZ(am, "CanonRif3P", new Vector3f(0f, 0.014f, 0.39f), 0.010f, 0.18f, "metal", acero, 36f));
            arma.attachChild(cilindroZ(am, "BocachaRif3P", new Vector3f(0f, 0.014f, 0.49f), 0.012f, 0.03f, "metal", acento, 38f));
        }
        return arma;
    }

    public static Node crearModeloArmaSuelo(AssetManager am, int indiceArma) {
        Node nodo = construirArmaTerceraPersona(am, indiceArma, new ColorRGBA(0.95f, 0.60f, 0.18f, 1f));
        nodo.setName("ArmaSuelo_" + indiceArma);
        nodo.setLocalScale(1.18f);
        return nodo;
    }

    // ==================== PISTOLAS ====================

    private static void construirPistola(
            AssetManager am, Node root, Geometry fogonazo, String nom,
            PaletaSkin paleta, ColorRGBA metal, ColorRGBA acero, ColorRGBA polimero, ColorRGBA guante) {

        float shin = paleta != null ? paleta.shininess : 30f;
        ColorRGBA prim = usarSkin(paleta) ? paleta.primario : new ColorRGBA(0.16f, 0.18f, 0.21f, 1f);
        ColorRGBA acen = usarSkin(paleta) ? paleta.acento : new ColorRGBA(0.11f, 0.12f, 0.14f, 1f);

        if (nom.contains("dual") || nom.contains("beretta")) {
            Node corredera = new Node("CorrederaArma");
            Node cargador = new Node("CargadorArma");
            float[] xs = {0.01f, 0.39f};
            float[] ry = {-0.08f, 0.08f};
            for (int i = 0; i < 2; i++) {
                String suf = i == 0 ? "_D" : "_I";
                Node p = new Node("Beretta" + suf);
                p.setLocalTranslation(xs[i], 0f, 0f);
                p.setLocalRotation(new Quaternion().fromAngleAxis(ry[i], Vector3f.UNIT_Y));
                anclarEmpunadura(am, p, "Emp" + suf, new Vector3f(0f, -0.022f, -0.036f), 0.038f, 0.22f, polimero);
                p.attachChild(caja(am, "Armazon" + suf, new Vector3f(0f, -0.002f, 0.022f), new Vector3f(0.013f, 0.008f, 0.066f), "metal", metal, 28f));
                p.attachChild(caja(am, "Guardamonte" + suf, new Vector3f(0f, -0.020f, 0.010f), new Vector3f(0.005f, 0.0028f, 0.019f), "metal", metal, 28f));
                p.attachChild(cilindroZ(am, "Canon" + suf, new Vector3f(0f, 0.018f, 0.066f), 0.0052f, 0.094f, "metal", acero, 38f));

                Node s = new Node("Slide" + suf);
                s.setLocalTranslation(xs[i], 0f, 0f);
                s.setLocalRotation(new Quaternion().fromAngleAxis(ry[i], Vector3f.UNIT_Y));
                ColorRGBA slideCol = usarSkin(paleta) ? prim : acero;
                s.attachChild(caja(am, "Corredera" + suf, new Vector3f(0f, 0.018f, 0.022f), new Vector3f(0.0142f, 0.0102f, 0.068f), "metal", slideCol, shin));
                s.attachChild(caja(am, "LomoSlide" + suf, new Vector3f(0f, 0.029f, 0.022f), new Vector3f(0.0105f, 0.0025f, 0.064f), "metal", slideCol.mult(1.12f), shin));
                s.attachChild(caja(am, "Mira" + suf, new Vector3f(0f, 0.032f, 0.084f), new Vector3f(0.0022f, 0.0035f, 0.0045f), "emissive", ColorRGBA.White, 45f));
                corredera.attachChild(s);

                Geometry m = caja(am, "Mag" + suf, new Vector3f(xs[i], -0.044f, -0.044f), new Vector3f(0.010f, 0.032f, 0.014f), "metal", acero, 32f);
                m.setLocalRotation(new Quaternion().fromAngleAxis(ry[i] + 0.22f, Vector3f.UNIT_Y));
                cargador.attachChild(m);
                root.attachChild(p);
            }
            root.attachChild(corredera);
            root.attachChild(cargador);
            adjuntarMano(am, root, new Vector3f(-0.076f, -0.035f, -0.015f), new Vector3f(0.2f, -0.08f, -0.2f), guante);
            adjuntarMano(am, root, new Vector3f(-0.336f, -0.035f, -0.015f), new Vector3f(0.2f, 0.08f, 0.2f), guante);
            colocarFogonazo(root, fogonazo, new Vector3f(-0.08f, 0.018f, 0.116f));
            return;
        }


        if (nom.contains("desert") || nom.contains("deagle") || nom.contains("eagle")) {
            ColorRGBA cromo = usarSkin(paleta) ? prim : new ColorRGBA(0.84f, 0.87f, 0.91f, 1f);
            anclarEmpunadura(am, root, "EmpDeagle", new Vector3f(0f, -0.024f, -0.042f), 0.042f, 0.23f, polimero);
            root.attachChild(caja(am, "ArmazonDeagle", new Vector3f(0f, -0.002f, 0.028f), new Vector3f(0.0155f, 0.010f, 0.078f), "metal", cromo, Math.max(38f, shin)));
            root.attachChild(caja(am, "GuardamonteDeagle", new Vector3f(0f, -0.024f, 0.010f), new Vector3f(0.006f, 0.003f, 0.024f), "metal", cromo, shin));
            root.attachChild(caja(am, "GatilloDeagle", new Vector3f(0f, -0.016f, 0.004f), new Vector3f(0.003f, 0.007f, 0.005f), "metal", acero, 38f));

            Node corredera = new Node("CorrederaArma");
            corredera.attachChild(caja(am, "SlideDeagle", new Vector3f(0f, 0.022f, 0.024f), new Vector3f(0.017f, 0.0145f, 0.082f), "metal", cromo, Math.max(38f, shin)));
            corredera.attachChild(caja(am, "VentanaSlideDeagle", new Vector3f(0f, 0.024f, 0.056f), new Vector3f(0.0178f, 0.0065f, 0.028f), "metal", acen, 34f));
            corredera.attachChild(caja(am, "MiraDeagle", new Vector3f(0f, 0.040f, 0.098f), new Vector3f(0.0025f, 0.004f, 0.005f), "emissive", new ColorRGBA(1f, 0.35f, 0.2f, 1f), 45f));
            root.attachChild(corredera);

            root.attachChild(cilindroZ(am, "CanonDeagle", new Vector3f(0f, 0.022f, 0.114f), 0.0074f, 0.036f, "metal", acero, 38f));
            root.attachChild(cilindroZ(am, "FrenoDeagle", new Vector3f(0f, 0.022f, 0.134f), 0.0086f, 0.010f, "metal", cromo, 40f));

            Node cargador = new Node("CargadorArma");
            Geometry mag = caja(am, "MagDeagle", new Vector3f(0f, -0.046f, -0.048f), new Vector3f(0.0115f, 0.036f, 0.015f), "metal", acen, 32f);
            mag.setLocalRotation(new Quaternion().fromAngleAxis(0.23f, Vector3f.UNIT_X));
            cargador.attachChild(mag);
            Geometry baseMag = caja(am, "BaseMagDeagle", new Vector3f(0f, -0.081f, -0.056f), new Vector3f(0.0128f, 0.005f, 0.017f), "polimero", polimero, 20f);
            baseMag.setLocalRotation(new Quaternion().fromAngleAxis(0.23f, Vector3f.UNIT_X));
            cargador.attachChild(baseMag);
            root.attachChild(cargador);

            adjuntarMano(am, root, new Vector3f(0.004f, -0.040f, -0.016f), new Vector3f(0.2f, 0f, -0.2f), guante);
            colocarFogonazo(root, fogonazo, new Vector3f(0f, 0.022f, 0.142f));
            return;
        }

        ColorRGBA slideColor = prim;
        ColorRGBA armazonColor = polimero;
        if (nom.contains("five") || nom.contains("5-7")) {
            armazonColor = usarSkin(paleta) ? acen : new ColorRGBA(0.66f, 0.56f, 0.40f, 1f);
        } else if (nom.contains("p250") && !usarSkin(paleta)) {
            slideColor = new ColorRGBA(0.36f, 0.39f, 0.44f, 1f);
        }

        anclarEmpunadura(am, root, "EmpPistola", new Vector3f(0f, -0.022f, -0.036f), 0.036f, 0.22f, armazonColor);
        root.attachChild(caja(am, "ArmazonPistola", new Vector3f(0f, -0.002f, 0.022f), new Vector3f(0.0135f, 0.008f, 0.066f), "polimero", armazonColor, 16f));
        root.attachChild(caja(am, "GuardamontePistola", new Vector3f(0f, -0.020f, 0.010f), new Vector3f(0.0052f, 0.0028f, 0.020f), "polimero", armazonColor, 16f));
        root.attachChild(caja(am, "RielInferiorPistola", new Vector3f(0f, -0.006f, 0.068f), new Vector3f(0.011f, 0.005f, 0.018f), "metal", acero, 34f));

        Node corredera = new Node("CorrederaArma");
        corredera.attachChild(caja(am, "SlidePistola", new Vector3f(0f, 0.018f, 0.022f), new Vector3f(0.0145f, 0.0105f, 0.070f), "metal", slideColor, shin));
        corredera.attachChild(caja(am, "LomoPistola", new Vector3f(0f, 0.029f, 0.022f), new Vector3f(0.011f, 0.0025f, 0.064f), "metal", slideColor.mult(1.10f), shin));
        corredera.attachChild(caja(am, "MiraPistola", new Vector3f(0f, 0.032f, 0.086f), new Vector3f(0.0022f, 0.0038f, 0.0045f), "emissive", ColorRGBA.White, 45f));
        root.attachChild(corredera);

        float zBoca = 0.105f;
        if (nom.contains("cz75") || nom.contains("cz")) {
            root.attachChild(caja(am, "CargadorDelanteroCZ", new Vector3f(0f, -0.028f, 0.072f), new Vector3f(0.011f, 0.028f, 0.013f), "metal", acero, 32f));
            root.attachChild(cilindroZ(am, "CanonCZ75", new Vector3f(0f, 0.018f, 0.104f), 0.0060f, 0.030f, "metal", acero, 38f));
            zBoca = 0.122f;
        } else if (nom.contains("usp")) {
            root.attachChild(cilindroZ(am, "AcopleSilenciador", new Vector3f(0f, 0.018f, 0.098f), 0.0115f, 0.016f, "metal", slideColor, shin));
            root.attachChild(cilindroZ(am, "SilenciadorUSP", new Vector3f(0f, 0.018f, 0.164f), 0.0105f, 0.122f, "metal", acen, 34f));
            root.attachChild(cilindroZ(am, "BandaSilenciadorUSP", new Vector3f(0f, 0.018f, 0.145f), 0.0110f, 0.010f, "metal", acero, 36f));
            zBoca = 0.230f;
        } else if (nom.contains("tec-9") || nom.contains("tec9") || nom.contains("tec")) {
            root.attachChild(cilindroZ(am, "CanonTec9", new Vector3f(0f, 0.018f, 0.098f), 0.0062f, 0.036f, "metal", acero, 36f));
            zBoca = 0.118f;
        } else {
            root.attachChild(cilindroZ(am, "CanonPistola", new Vector3f(0f, 0.018f, 0.095f), 0.0052f, 0.020f, "metal", acero, 36f));
        }

        Node cargador = new Node("CargadorArma");
        if (nom.contains("tec-9") || nom.contains("tec9") || nom.contains("tec")) {
            cargador.attachChild(caja(am, "MagTec9", new Vector3f(0f, -0.048f, 0.044f), new Vector3f(0.0105f, 0.034f, 0.013f), "metal", acero, 32f));
            cargador.attachChild(caja(am, "BaseMagTec9", new Vector3f(0f, -0.083f, 0.044f), new Vector3f(0.012f, 0.0045f, 0.015f), "polimero", polimero, 20f));
        } else {
            Geometry mag = caja(am, "MagPistola", new Vector3f(0f, -0.042f, -0.042f), new Vector3f(0.0105f, 0.032f, 0.014f), "metal", acero, 32f);
            mag.setLocalRotation(new Quaternion().fromAngleAxis(0.22f, Vector3f.UNIT_X));
            cargador.attachChild(mag);
            Geometry baseMag = caja(am, "BaseMagPistola", new Vector3f(0f, -0.074f, -0.049f), new Vector3f(0.0118f, 0.0045f, 0.016f), "polimero", polimero, 20f);
            baseMag.setLocalRotation(new Quaternion().fromAngleAxis(0.22f, Vector3f.UNIT_X));
            cargador.attachChild(baseMag);
        }
        root.attachChild(cargador);

        adjuntarMano(am, root, new Vector3f(0.004f, -0.035f, -0.015f), new Vector3f(0.2f, 0f, -0.2f), guante);
        colocarFogonazo(root, fogonazo, new Vector3f(0f, 0.018f, zBoca));
    }

    // ==================== SUBFUSILES (SMGs) ====================

    private static void construirSubfusil(
            AssetManager am, Node root, Geometry fogonazo, String nom,
            PaletaSkin paleta, ColorRGBA metal, ColorRGBA acero, ColorRGBA polimero, ColorRGBA guante) {

        float shin = paleta != null ? paleta.shininess : 30f;
        ColorRGBA prim = usarSkin(paleta) ? paleta.primario : new ColorRGBA(0.16f, 0.18f, 0.21f, 1f);
        ColorRGBA acen = usarSkin(paleta) ? paleta.acento : new ColorRGBA(0.11f, 0.12f, 0.14f, 1f);

        if (nom.contains("p90")) {
            root.attachChild(caja(am, "CuerpoP90", new Vector3f(0f, 0.012f, 0.025f), new Vector3f(0.018f, 0.024f, 0.130f), "polimero", prim, 20f));
            root.attachChild(caja(am, "CulataP90", new Vector3f(0f, 0.004f, -0.118f), new Vector3f(0.017f, 0.026f, 0.024f), "polimero", acen, 18f));
            root.attachChild(caja(am, "CantoneraP90", new Vector3f(0f, 0.004f, -0.144f), new Vector3f(0.0175f, 0.027f, 0.005f), "tela", polimero, 14f));
            root.attachChild(caja(am, "GuardamanosP90", new Vector3f(0f, 0.004f, 0.142f), new Vector3f(0.016f, 0.014f, 0.018f), "polimero", acen, 18f));
            root.attachChild(cilindroZ(am, "CanonP90", new Vector3f(0f, 0.018f, 0.168f), 0.0068f, 0.032f, "metal", acero, 36f));
            root.attachChild(cilindroZ(am, "BocachaP90", new Vector3f(0f, 0.018f, 0.186f), 0.0080f, 0.008f, "metal", metal, 38f));

            Node cargador = new Node("CargadorArma");
            cargador.attachChild(caja(am, "MagSupP90", new Vector3f(0f, 0.043f, 0.025f), new Vector3f(0.016f, 0.009f, 0.120f), "metal", acero, 32f));
            cargador.attachChild(caja(am, "MiraP90", new Vector3f(0f, 0.056f, 0.025f), new Vector3f(0.010f, 0.005f, 0.042f), "metal", metal, 30f));
            cargador.attachChild(caja(am, "FibraMiraP90", new Vector3f(0f, 0.062f, 0.058f), new Vector3f(0.002f, 0.002f, 0.005f), "emissive", new ColorRGBA(0.2f, 0.9f, 0.4f, 1f), 45f));
            root.attachChild(cargador);

            Node corredera = new Node("CorrederaArma");
            corredera.attachChild(caja(am, "CerrojoP90", new Vector3f(0.020f, 0.020f, 0.035f), new Vector3f(0.0045f, 0.0045f, 0.014f), "metal", acero, 36f));
            root.attachChild(corredera);

            adjuntarMano(am, root, new Vector3f(-0.012f, -0.022f, 0.115f), new Vector3f(0.20f, 0.20f, 0.40f), guante);
            colocarFogonazo(root, fogonazo, new Vector3f(0f, 0.018f, 0.194f));
            return;
        }

        if (nom.contains("bizon") || nom.contains("pp")) {
            anclarEmpunadura(am, root, "EmpBizon", new Vector3f(0f, -0.022f, -0.024f), 0.036f, 0.22f, polimero);
            root.attachChild(caja(am, "ReceptorBizon", new Vector3f(0f, 0.018f, 0.032f), new Vector3f(0.0175f, 0.022f, 0.100f), "metal", prim, shin));
            root.attachChild(caja(am, "RielSupBizon", new Vector3f(0f, 0.042f, 0.032f), new Vector3f(0.010f, 0.003f, 0.078f), "metal", metal, 32f));
            root.attachChild(caja(am, "CulataBizon", new Vector3f(0f, 0.012f, -0.105f), new Vector3f(0.015f, 0.020f, 0.048f), "polimero", acen, 18f));
            root.attachChild(caja(am, "CantoneraBizon", new Vector3f(0f, 0.012f, -0.155f), new Vector3f(0.0155f, 0.022f, 0.005f), "tela", polimero, 14f));
            root.attachChild(cilindroZ(am, "CanonBizon", new Vector3f(0f, 0.020f, 0.175f), 0.007f, 0.078f, "metal", acero, 36f));
            root.attachChild(cilindroZ(am, "BocachaBizon", new Vector3f(0f, 0.020f, 0.218f), 0.0085f, 0.012f, "metal", metal, 38f));

            Node cargador = new Node("CargadorArma");
            cargador.attachChild(cilindroZ(am, "TamborBizon", new Vector3f(0f, -0.004f, 0.105f), 0.0145f, 0.098f, "metal", acero, 32f));
            cargador.attachChild(cilindroZ(am, "AnilloTamborBizon", new Vector3f(0f, -0.004f, 0.105f), 0.0152f, 0.008f, "metal", metal, 34f));
            root.attachChild(cargador);

            Node corredera = new Node("CorrederaArma");
            corredera.attachChild(caja(am, "CerrojoBizon", new Vector3f(0.0195f, 0.020f, 0.042f), new Vector3f(0.005f, 0.0045f, 0.016f), "metal", acero, 36f));
            root.attachChild(corredera);

            adjuntarMano(am, root, new Vector3f(-0.012f, -0.024f, 0.125f), new Vector3f(0.20f, 0.22f, 0.42f), guante);
            colocarFogonazo(root, fogonazo, new Vector3f(0f, 0.020f, 0.228f));
            return;
        }

        // MAC-10, MP9, MP7, UMP-45
        float zReceptor = 0.032f;
        float extZReceptor = 0.088f;
        float altoMag = 0.038f;
        float zMag = 0.025f;
        float zCanon = 0.155f;
        float largoCanon = 0.034f;
        ColorRGBA colorBase = prim;
        if (nom.contains("mp9") && !usarSkin(paleta)) {
            colorBase = new ColorRGBA(0.25f, 0.28f, 0.23f, 1f);
        }

        anclarEmpunadura(am, root, "EmpSMG", new Vector3f(0f, -0.022f, -0.028f), 0.036f, 0.22f, polimero);
        root.attachChild(caja(am, "ReceptorSMG", new Vector3f(0f, 0.018f, zReceptor), new Vector3f(0.0165f, 0.022f, extZReceptor), "metal", colorBase, shin));
        root.attachChild(caja(am, "RielSupSMG", new Vector3f(0f, 0.042f, zReceptor), new Vector3f(0.0095f, 0.0025f, extZReceptor * 0.78f), "metal", metal, 32f));
        root.attachChild(caja(am, "GuardamonteSMG", new Vector3f(0f, -0.014f, 0.008f), new Vector3f(0.0052f, 0.0028f, 0.016f), "polimero", polimero, 16f));

        if (nom.contains("mac")) {
            zReceptor = 0.022f;
            extZReceptor = 0.064f;
            altoMag = 0.044f;
            zMag = 0.016f;
            zCanon = 0.098f;
            largoCanon = 0.030f;
            root.attachChild(caja(am, "CulataMAC10", new Vector3f(0f, 0.022f, -0.072f), new Vector3f(0.013f, 0.004f, 0.036f), "metal", acen, 30f));
            root.attachChild(caja(am, "PalaMAC10", new Vector3f(0f, 0.018f, -0.110f), new Vector3f(0.014f, 0.014f, 0.005f), "polimero", polimero, 18f));
        } else {
            root.attachChild(caja(am, "CulataSMG", new Vector3f(0f, 0.015f, -0.095f), new Vector3f(0.0145f, 0.018f, 0.042f), "polimero", acen, 18f));
            root.attachChild(caja(am, "CantoneraSMG", new Vector3f(0f, 0.015f, -0.139f), new Vector3f(0.015f, 0.020f, 0.005f), "tela", polimero, 14f));
        }

        if (nom.contains("mp9")) {
            root.attachChild(caja(am, "AgarreDelanteroMP9", new Vector3f(0f, -0.012f, zReceptor + extZReceptor * 0.65f),
                    new Vector3f(0.010f, 0.020f, 0.012f), "polimero", polimero, 18f));
        }

        root.attachChild(cilindroZ(am, "CanonSMG", new Vector3f(0f, 0.020f, zCanon), 0.0066f, largoCanon, "metal", acero, 36f));
        root.attachChild(cilindroZ(am, "BocachaSMG", new Vector3f(0f, 0.020f, zCanon + largoCanon * 0.5f + 0.004f), 0.0078f, 0.009f, "metal", metal, 38f));

        Node cargador = new Node("CargadorArma");
        cargador.attachChild(caja(am, "MagSMG", new Vector3f(0f, -0.010f - altoMag, zMag), new Vector3f(0.011f, altoMag, 0.015f), "metal", acero, 32f));
        cargador.attachChild(caja(am, "BaseMagSMG", new Vector3f(0f, -0.010f - altoMag * 2f - 0.003f, zMag), new Vector3f(0.0124f, 0.004f, 0.017f), "polimero", polimero, 20f));
        root.attachChild(cargador);

        Node corredera = new Node("CorrederaArma");
        corredera.attachChild(caja(am, "CerrojoSMG", new Vector3f(0.0185f, 0.020f, zReceptor + 0.010f), new Vector3f(0.005f, 0.0045f, 0.016f), "metal", acero, 36f));
        root.attachChild(corredera);

        adjuntarMano(am, root, new Vector3f(0.004f, -0.035f, -0.012f), new Vector3f(0.20f, 0f, -0.20f), guante);
        colocarFogonazo(root, fogonazo, new Vector3f(0f, 0.020f, zCanon + largoCanon * 0.5f + 0.012f));
    }

    // ==================== RIFLES ====================

    private static void construirRifle(
            AssetManager am, Node root, Geometry fogonazo, String nom,
            PaletaSkin paleta, ColorRGBA metal, ColorRGBA acero, ColorRGBA polimero, ColorRGBA madera, ColorRGBA guante) {

        float shin = paleta != null ? paleta.shininess : 30f;
        ColorRGBA prim = usarSkin(paleta) ? paleta.primario : new ColorRGBA(0.16f, 0.18f, 0.21f, 1f);
        ColorRGBA acen = usarSkin(paleta) ? paleta.acento : new ColorRGBA(0.11f, 0.12f, 0.14f, 1f);

        if (nom.contains("famas") || nom.contains("aug")) {
            boolean esAUG = nom.contains("aug");
            ColorRGBA cuerpo = usarSkin(paleta) ? prim : (esAUG ? new ColorRGBA(0.24f, 0.27f, 0.22f, 1f) : new ColorRGBA(0.16f, 0.17f, 0.20f, 1f));
            ColorRGBA det = usarSkin(paleta) ? acen : new ColorRGBA(0.11f, 0.12f, 0.14f, 1f);

            root.attachChild(caja(am, "CuerpoBullpup", new Vector3f(0f, 0.012f, 0.015f), new Vector3f(0.0195f, 0.025f, 0.125f), "polimero", cuerpo, 20f));
            root.attachChild(caja(am, "GuardamanosBullpup", new Vector3f(0f, 0.012f, 0.165f), new Vector3f(0.017f, 0.017f, 0.044f), "polimero", det, 18f));
            root.attachChild(caja(am, "CulataBullpup", new Vector3f(0f, 0.004f, -0.118f), new Vector3f(0.018f, 0.028f, 0.020f), "polimero", det, 18f));
            root.attachChild(caja(am, "CantoneraBullpup", new Vector3f(0f, 0.004f, -0.140f), new Vector3f(0.0185f, 0.030f, 0.005f), "tela", polimero, 14f));
            root.attachChild(cilindroZ(am, "CanonBullpup", new Vector3f(0f, 0.018f, 0.245f), 0.007f, 0.084f, "metal", metal, 34f));
            root.attachChild(cilindroZ(am, "BocachaBullpup", new Vector3f(0f, 0.018f, 0.292f), 0.0088f, 0.020f, "metal", acero, 36f));

            if (esAUG) {
                anclarMira(am, root, 0.056f, 0.032f, 0.088f, 0.014f, det, acero, new ColorRGBA(0.20f, 0.92f, 0.45f, 1f));
                root.attachChild(caja(am, "EmpunaduraDelanteraAUG", new Vector3f(0f, -0.016f, 0.175f), new Vector3f(0.010f, 0.022f, 0.012f), "polimero", det, 18f));
                root.attachChild(caja(am, "PuntoHoloAUG", new Vector3f(0f, 0.056f, -0.010f), new Vector3f(0.002f, 0.002f, 0.002f), "emissive", ColorRGBA.Green, 45f));
            } else {
                root.attachChild(caja(am, "AsaFamas", new Vector3f(0f, 0.046f, 0.025f), new Vector3f(0.012f, 0.009f, 0.084f), "polimero", det, 20f));
                root.attachChild(caja(am, "MiraDelanteraFamas", new Vector3f(0f, 0.057f, 0.102f), new Vector3f(0.002f, 0.004f, 0.004f), "metal", acero, 36f));
            }

            Node corredera = new Node("CorrederaArma");
            corredera.attachChild(caja(am, "CerrojoBullpup", new Vector3f(0.021f, 0.020f, 0.042f), new Vector3f(0.0055f, 0.005f, 0.018f), "metal", acero, 38f));
            root.attachChild(corredera);

            Node cargador = new Node("CargadorArma");
            cargador.attachChild(crearCargadorCurvo(am, "MagBullpup", new Vector3f(0f, -0.010f, -0.016f), 0.0125f, 0.068f, 0.018f, 0.012f, "metal", det, 30f));
            root.attachChild(cargador);

            adjuntarMano(am, root, new Vector3f(-0.012f, -0.022f, 0.150f), new Vector3f(0.20f, 0.22f, 0.42f), guante);
            colocarFogonazo(root, fogonazo, new Vector3f(0f, 0.018f, 0.308f));
            return;
        }

        // AK-47, M4A4, M4A1-S, Galil AR, SG 553
        boolean esAK = nom.contains("ak");
        boolean esM4A1S = nom.contains("m4a1") || nom.contains("silenced");
        boolean esSG = nom.contains("sg");

        ColorRGBA acabado = esAK ? (usarSkin(paleta) ? acen : madera) : (usarSkin(paleta) ? acen : polimero);
        String tipoAcabado = esAK && !usarSkin(paleta) ? "madera" : "polimero";

        anclarEmpunadura(am, root, "EmpRifle", new Vector3f(0f, -0.022f, -0.030f), 0.040f, 0.22f, acabado, tipoAcabado);
        root.attachChild(caja(am, "ReceptorRifle", new Vector3f(0f, 0.018f, 0.040f), new Vector3f(0.019f, 0.021f, 0.115f), "metal", prim, shin));
        root.attachChild(caja(am, "RielSupRifle", new Vector3f(0f, 0.041f, 0.065f), new Vector3f(0.010f, 0.0025f, 0.082f), "metal", metal, 32f));
        root.attachChild(caja(am, "GuardamanosRifle", new Vector3f(0f, 0.016f, 0.195f), new Vector3f(0.0175f, 0.018f, 0.086f), tipoAcabado, acabado, 18f));
        root.attachChild(caja(am, "CulataRifle", new Vector3f(0f, 0.005f, -0.150f), new Vector3f(0.016f, 0.028f, 0.072f), tipoAcabado, acabado, 18f));
        root.attachChild(caja(am, "CantoneraRifle", new Vector3f(0f, 0.005f, -0.225f), new Vector3f(0.0168f, 0.031f, 0.006f), "tela", polimero, 14f));

        if (esAK) {
            root.attachChild(caja(am, "TapaReceptorAK", new Vector3f(0f, 0.040f, 0.012f), new Vector3f(0.017f, 0.004f, 0.082f), "metal", prim.mult(1.08f), shin));
            root.attachChild(caja(am, "AlzaAK", new Vector3f(0f, 0.043f, 0.105f), new Vector3f(0.009f, 0.003f, 0.008f), "metal", acero, 36f));
            root.attachChild(caja(am, "TuboGasAK", new Vector3f(0f, 0.032f, 0.195f), new Vector3f(0.009f, 0.007f, 0.080f), "metal", metal, 32f));
            root.attachChild(caja(am, "PuntoMiraAK", new Vector3f(0f, 0.042f, 0.278f), new Vector3f(0.002f, 0.010f, 0.006f), "emissive", new ColorRGBA(0.2f, 1f, 0.4f, 1f), 42f));
        } else if (!esSG) {
            root.attachChild(caja(am, "AlzaRifle", new Vector3f(0f, 0.046f, 0.010f), new Vector3f(0.008f, 0.005f, 0.008f), "metal", metal, 34f));
            root.attachChild(caja(am, "PuntoMiraRifle", new Vector3f(0f, 0.044f, 0.272f), new Vector3f(0.0022f, 0.012f, 0.007f), "metal", metal, 34f));
            root.attachChild(caja(am, "TritioRifle", new Vector3f(0f, 0.056f, 0.272f), new Vector3f(0.0018f, 0.002f, 0.002f), "emissive", ColorRGBA.Green, 45f));
        }

        if (esSG) {
            anclarMira(am, root, 0.056f, 0.045f, 0.092f, 0.014f, metal, acero, new ColorRGBA(0.95f, 0.35f, 0.15f, 1f));
            root.attachChild(caja(am, "PuntoHoloSG", new Vector3f(0f, 0.056f, -0.002f), new Vector3f(0.002f, 0.002f, 0.002f), "emissive", ColorRGBA.Red, 45f));
        }

        float zBoca = 0.405f;
        if (esM4A1S) {
            root.attachChild(cilindroZ(am, "CanonM4A1", new Vector3f(0f, 0.020f, 0.285f), 0.0068f, 0.074f, "metal", metal, 34f));
            root.attachChild(cilindroZ(am, "SilenciadorM4A1", new Vector3f(0f, 0.020f, 0.382f), 0.012f, 0.136f, "metal", acen, 34f));
            root.attachChild(cilindroZ(am, "AnilloSilenciadorM4A1", new Vector3f(0f, 0.020f, 0.322f), 0.0126f, 0.012f, "metal", acero, 36f));
            zBoca = 0.455f;
        } else {
            root.attachChild(cilindroZ(am, "CanonRifle", new Vector3f(0f, 0.020f, 0.325f), 0.0072f, 0.126f, "metal", metal, 34f));
            root.attachChild(cilindroZ(am, "BocachaRifle", new Vector3f(0f, 0.020f, 0.394f), 0.0088f, 0.022f, "metal", acero, 36f));
        }

        Node corredera = new Node("CorrederaArma");
        corredera.attachChild(caja(am, "CerrojoRifle", new Vector3f(0.0215f, 0.022f, 0.058f), new Vector3f(0.0055f, 0.005f, 0.020f), "metal", acero, 38f));
        root.attachChild(corredera);

        Node cargador = new Node("CargadorArma");
        float curva = esAK ? 0.036f : 0.014f;
        cargador.attachChild(crearCargadorCurvo(am, "MagRifle", new Vector3f(0f, -0.004f, 0.070f), 0.013f, 0.084f, 0.019f, curva, "metal", metal, 30f));
        root.attachChild(cargador);

        adjuntarMano(am, root, new Vector3f(-0.014f, -0.020f, 0.190f), new Vector3f(0.18f, 0.25f, 0.45f), guante);
        colocarFogonazo(root, fogonazo, new Vector3f(0f, 0.020f, zBoca));
    }

    // ==================== FRANCOTIRADORES ====================

    private static void construirFrancotirador(
            AssetManager am, Node root, Geometry fogonazo, String nom,
            PaletaSkin paleta, ColorRGBA metal, ColorRGBA acero, ColorRGBA polimero, ColorRGBA guante) {

        float shin = paleta != null ? paleta.shininess : 34f;
        boolean esScout = nom.contains("scout") || nom.contains("ssg");
        ColorRGBA chasis = usarSkin(paleta) ? paleta.primario : (esScout ? new ColorRGBA(0.22f, 0.26f, 0.32f, 1f) : new ColorRGBA(0.25f, 0.29f, 0.20f, 1f));
        ColorRGBA det = usarSkin(paleta) ? paleta.acento : new ColorRGBA(0.11f, 0.12f, 0.14f, 1f);

        anclarEmpunadura(am, root, "EmpSniper", new Vector3f(0f, -0.024f, -0.034f), 0.040f, 0.20f, polimero);
        root.attachChild(caja(am, "ChasisSniper", new Vector3f(0f, 0.012f, 0.055f), new Vector3f(0.020f, 0.023f, 0.165f), "metal", chasis, shin));
        root.attachChild(caja(am, "GuardamanosSniper", new Vector3f(0f, 0.010f, 0.215f), new Vector3f(0.0185f, 0.018f, 0.050f), "polimero", det, 18f));
        root.attachChild(caja(am, "CulataSniper", new Vector3f(0f, 0.004f, -0.165f), new Vector3f(0.0175f, 0.032f, 0.084f), "polimero", det, 18f));
        root.attachChild(caja(am, "CantoneraSniper", new Vector3f(0f, 0.004f, -0.252f), new Vector3f(0.0185f, 0.035f, 0.006f), "tela", polimero, 14f));
        root.attachChild(caja(am, "ApoyoMejillaSniper", new Vector3f(0f, 0.038f, -0.145f), new Vector3f(0.016f, 0.008f, 0.054f), "polimero", chasis, 22f));

        for (int lado : new int[]{-1, 1}) {
            root.attachChild(cilindroY(am, "BipodePata_" + lado, new Vector3f(lado * 0.022f, -0.018f, 0.245f), 0.003f, 0.045f, "metal", acero, 36f));
        }

        float zCanon = esScout ? 0.285f : 0.345f;
        float largoCanon = esScout ? 0.185f : 0.265f;
        root.attachChild(cilindroZ(am, "CanonSniper", new Vector3f(0f, 0.022f, zCanon), esScout ? 0.008f : 0.010f, largoCanon, "metal", metal, 36f));
        root.attachChild(cilindroZ(am, "AcAnaladoSniper", new Vector3f(0f, 0.022f, zCanon - 0.020f), esScout ? 0.0092f : 0.0112f, 0.014f, "metal", acero, 38f));
        root.attachChild(cilindroZ(am, "BocaSniper", new Vector3f(0f, 0.022f, zCanon + largoCanon * 0.5f + 0.010f), 0.0115f, 0.024f, "metal", acero, 36f));

        anclarMira(am, root, 0.058f, 0.055f, 0.135f, esScout ? 0.0155f : 0.0185f, metal, acero, new ColorRGBA(0.15f, 0.65f, 1f, 1f));

        Node corredera = new Node("CorrederaArma");
        corredera.attachChild(cilindroZ(am, "CilindroCerrojoSniper", new Vector3f(0.020f, 0.022f, 0.015f), 0.006f, 0.055f, "metal", acero, 38f));
        corredera.attachChild(caja(am, "CerrojoSniper", new Vector3f(0.026f, 0.022f, 0.005f), new Vector3f(0.012f, 0.0055f, 0.008f), "metal", acero, 40f));
        root.attachChild(corredera);

        Node cargador = new Node("CargadorArma");
        cargador.attachChild(caja(am, "MagSniper", new Vector3f(0f, -0.020f, 0.060f), new Vector3f(0.014f, 0.026f, 0.026f), "metal", det, 30f));
        cargador.attachChild(caja(am, "BaseMagSniper", new Vector3f(0f, -0.048f, 0.060f), new Vector3f(0.0155f, 0.0045f, 0.028f), "metal", acero, 34f));
        root.attachChild(cargador);

        adjuntarMano(am, root, new Vector3f(-0.013f, -0.024f, 0.185f), new Vector3f(0.16f, 0.22f, 0.42f), guante);
        colocarFogonazo(root, fogonazo, new Vector3f(0f, 0.022f, zCanon + largoCanon * 0.5f + 0.028f));
    }

    // ==================== ESCOPETAS Y PESADAS ====================

    private static void construirEscopeta(
            AssetManager am, Node root, Geometry fogonazo, String nom,
            PaletaSkin paleta, ColorRGBA metal, ColorRGBA acero, ColorRGBA polimero, ColorRGBA madera, ColorRGBA guante) {

        float shin = paleta != null ? paleta.shininess : 30f;
        ColorRGBA prim = usarSkin(paleta) ? paleta.primario : new ColorRGBA(0.16f, 0.18f, 0.21f, 1f);
        ColorRGBA acen = usarSkin(paleta) ? paleta.acento : new ColorRGBA(0.11f, 0.12f, 0.14f, 1f);
        boolean esSawed = nom.contains("sawed");
        boolean esMag7 = nom.contains("mag-7") || nom.contains("mag7");

        root.attachChild(caja(am, "CuerpoEscopeta", new Vector3f(0f, 0.016f, 0.036f), new Vector3f(0.0195f, 0.023f, 0.108f), "metal", prim, shin));
        root.attachChild(caja(am, "RielEscopeta", new Vector3f(0f, 0.040f, 0.036f), new Vector3f(0.0095f, 0.0022f, 0.072f), "metal", metal, 32f));
        if (!esMag7) {
            ColorRGBA culCol = esSawed && !usarSkin(paleta) ? madera : acen;
            String culTipo = esSawed && !usarSkin(paleta) ? "madera" : "polimero";
            root.attachChild(caja(am, "CulataEscopeta", new Vector3f(0f, 0.003f, -0.155f), new Vector3f(0.0175f, 0.030f, 0.082f), culTipo, culCol, 18f));
            root.attachChild(caja(am, "CantoneraEscopeta", new Vector3f(0f, 0.003f, -0.240f), new Vector3f(0.0185f, 0.033f, 0.006f), "tela", polimero, 14f));
        } else {
            anclarEmpunadura(am, root, "EmpMAG7", new Vector3f(0f, -0.024f, -0.022f), 0.038f, 0.20f, polimero);
        }

        float zCanon = esSawed ? 0.155f : (esMag7 ? 0.150f : 0.255f);
        float largoCanon = esSawed ? 0.098f : (esMag7 ? 0.088f : 0.175f);
        root.attachChild(cilindroZ(am, "CanonEscopeta", new Vector3f(0f, 0.025f, zCanon), 0.0095f, largoCanon, "metal", metal, 34f));
        root.attachChild(cilindroZ(am, "TuboCartuchosEscopeta", new Vector3f(0f, 0.011f, zCanon - 0.015f), 0.0075f, largoCanon * 0.72f, "metal", acero, 34f));
        root.attachChild(cilindroZ(am, "BocaEscopeta", new Vector3f(0f, 0.025f, zCanon + largoCanon * 0.5f + 0.004f), 0.0108f, 0.010f, "metal", acero, 36f));

        Node corredera = new Node("CorrederaArma");
        corredera.attachChild(caja(am, "BombeoEscopeta", new Vector3f(0f, 0.008f, zCanon - 0.010f), new Vector3f(0.0205f, 0.017f, 0.052f), "polimero", polimero, 18f));
        root.attachChild(corredera);

        Node cargador = new Node("CargadorArma");
        if (esMag7) {
            cargador.attachChild(caja(am, "MagMAG7", new Vector3f(0f, -0.034f, 0.048f), new Vector3f(0.013f, 0.034f, 0.020f), "metal", acero, 32f));
            cargador.attachChild(caja(am, "BaseMagMAG7", new Vector3f(0f, -0.070f, 0.048f), new Vector3f(0.0145f, 0.0045f, 0.022f), "polimero", polimero, 20f));
        }
        root.attachChild(cargador);

        adjuntarMano(am, root, new Vector3f(-0.012f, -0.025f, zCanon - 0.010f), new Vector3f(0.16f, 0.20f, 0.40f), guante);
        colocarFogonazo(root, fogonazo, new Vector3f(0f, 0.025f, zCanon + largoCanon * 0.5f + 0.016f));
    }

    private static void construirNegev(
            AssetManager am, Node root, Geometry fogonazo,
            PaletaSkin paleta, ColorRGBA metal, ColorRGBA acero, ColorRGBA polimero, ColorRGBA guante) {

        float shin = paleta != null ? paleta.shininess : 30f;
        ColorRGBA prim = usarSkin(paleta) ? paleta.primario : new ColorRGBA(0.16f, 0.18f, 0.21f, 1f);
        ColorRGBA acen = usarSkin(paleta) ? paleta.acento : new ColorRGBA(0.32f, 0.28f, 0.18f, 1f);

        anclarEmpunadura(am, root, "EmpNegev", new Vector3f(0f, -0.024f, -0.030f), 0.040f, 0.22f, polimero);
        root.attachChild(caja(am, "ReceptorNegev", new Vector3f(0f, 0.018f, 0.045f), new Vector3f(0.021f, 0.024f, 0.130f), "metal", prim, shin));
        root.attachChild(caja(am, "CubiertaAlimentacionNegev", new Vector3f(0f, 0.044f, 0.055f), new Vector3f(0.018f, 0.005f, 0.062f), "metal", metal, 32f));
        root.attachChild(caja(am, "CulataNegev", new Vector3f(0f, 0.004f, -0.148f), new Vector3f(0.0175f, 0.030f, 0.068f), "polimero", polimero, 18f));
        root.attachChild(caja(am, "CantoneraNegev", new Vector3f(0f, 0.004f, -0.219f), new Vector3f(0.0185f, 0.032f, 0.006f), "tela", polimero, 14f));
        root.attachChild(cilindroZ(am, "CanonNegev", new Vector3f(0f, 0.022f, 0.290f), 0.0088f, 0.155f, "metal", metal, 35f));
        root.attachChild(cilindroZ(am, "BocachaNegev", new Vector3f(0f, 0.022f, 0.372f), 0.0108f, 0.018f, "metal", acero, 38f));

        Node corredera = new Node("CorrederaArma");
        corredera.attachChild(caja(am, "CerrojoNegev", new Vector3f(0.023f, 0.022f, 0.058f), new Vector3f(0.006f, 0.005f, 0.020f), "metal", acero, 38f));
        root.attachChild(corredera);

        Node cargador = new Node("CargadorArma");
        cargador.attachChild(caja(am, "CajaNegev", new Vector3f(0f, -0.026f, 0.055f), new Vector3f(0.024f, 0.028f, 0.034f), "metal", acen, 28f));
        cargador.attachChild(caja(am, "TapaCajaNegev", new Vector3f(0f, -0.056f, 0.055f), new Vector3f(0.025f, 0.004f, 0.035f), "metal", metal, 32f));
        root.attachChild(cargador);

        adjuntarMano(am, root, new Vector3f(-0.014f, -0.024f, 0.180f), new Vector3f(0.16f, 0.22f, 0.42f), guante);
        colocarFogonazo(root, fogonazo, new Vector3f(0f, 0.022f, 0.386f));
    }

    // ==================== ZEUS, CUCHILLOS Y GRANADAS ====================

    private static void construirZeus(
            AssetManager am, Node root, Geometry fogonazo,
            PaletaSkin paleta, ColorRGBA metal, ColorRGBA acero, ColorRGBA polimero, ColorRGBA guante) {

        ColorRGBA amarillo = usarSkin(paleta) ? paleta.primario : new ColorRGBA(0.96f, 0.80f, 0.10f, 1f);
        ColorRGBA negro = usarSkin(paleta) ? paleta.acento : new ColorRGBA(0.11f, 0.12f, 0.15f, 1f);

        anclarEmpunadura(am, root, "EmpZeus", new Vector3f(0f, -0.020f, -0.030f), 0.034f, 0.22f, negro);
        root.attachChild(caja(am, "CuerpoZeus", new Vector3f(0f, 0.012f, 0.022f), new Vector3f(0.015f, 0.015f, 0.068f), "polimero", amarillo, 30f));
        root.attachChild(caja(am, "RielZeus", new Vector3f(0f, 0.028f, 0.022f), new Vector3f(0.010f, 0.0025f, 0.054f), "metal", negro, 32f));
        root.attachChild(caja(am, "CabezalZeus", new Vector3f(0f, 0.015f, 0.098f), new Vector3f(0.018f, 0.0175f, 0.022f), "polimero", amarillo, 30f));
        root.attachChild(cilindroZ(am, "ElectrodoSup", new Vector3f(0f, 0.022f, 0.136f), 0.0035f, 0.026f, "metal", acero, 38f));
        root.attachChild(cilindroZ(am, "ElectrodoInf", new Vector3f(0f, 0.008f, 0.136f), 0.0035f, 0.026f, "metal", acero, 38f));
        root.attachChild(caja(am, "ChispaSup", new Vector3f(0f, 0.022f, 0.151f), new Vector3f(0.003f, 0.003f, 0.005f), "emissive", new ColorRGBA(0.45f, 0.85f, 1f, 1f), 45f));
        root.attachChild(caja(am, "ChispaInf", new Vector3f(0f, 0.008f, 0.151f), new Vector3f(0.003f, 0.003f, 0.005f), "emissive", new ColorRGBA(0.45f, 0.85f, 1f, 1f), 45f));

        adjuntarMano(am, root, new Vector3f(0.004f, -0.032f, -0.012f), new Vector3f(0.20f, 0f, -0.20f), guante);
        colocarFogonazo(root, fogonazo, new Vector3f(0f, 0.015f, 0.160f));
    }

    private static void construirCuchillo(
            AssetManager am, Node root, int tipoCuchillo,
            PaletaSkin paleta, ColorRGBA metal, ColorRGBA acero, ColorRGBA polimero, ColorRGBA guante) {
        int tipo = Math.max(0, Math.min(3, tipoCuchillo));
        ColorRGBA acabadoHoja = tipo == 0 ? acero : paleta.primario;
        ColorRGBA brillo = paleta.detalleBrillante != null ? paleta.detalleBrillante : ColorRGBA.White;
        ColorRGBA goma = new ColorRGBA(0.075f, 0.085f, 0.10f, 1f);

        // Empunadura con cachas, ranuras y tornilleria.
        if (tipo == 3) {
            root.attachChild(caja(am, "MangoMariposaA", new Vector3f(-0.010f,-0.016f,0.012f), new Vector3f(0.006f,0.015f,0.060f), "metal", paleta.acento, 38f));
            root.attachChild(caja(am, "MangoMariposaB", new Vector3f(0.010f,-0.016f,0.012f), new Vector3f(0.006f,0.015f,0.060f), "polimero", polimero, 24f));
            root.attachChild(caja(am, "EjeMariposa", new Vector3f(0f,-0.016f,0.012f), new Vector3f(0.004f,0.018f,0.012f), "metal", acero, 42f));
        } else {
            root.attachChild(caja(am, "NucleoEmpunadura", new Vector3f(0f,-0.016f,0.012f), new Vector3f(0.0125f,0.016f,0.058f), "polimero", goma, 20f));
            root.attachChild(caja(am, "CachaIzquierda", new Vector3f(-0.010f,-0.016f,0.012f), new Vector3f(0.0045f,0.014f,0.052f), "polimero", tipo == 2 ? paleta.acento : polimero, 26f));
            root.attachChild(caja(am, "CachaDerecha", new Vector3f(0.010f,-0.016f,0.012f), new Vector3f(0.0045f,0.014f,0.052f), "polimero", polimero, 26f));
            root.attachChild(caja(am, "PomoCuchillo", new Vector3f(0f,-0.016f,-0.047f), new Vector3f(0.014f,0.018f,0.006f), "metal", acero, 40f));
            for (int i=0;i<3;i++) root.attachChild(caja(am,"RanuraAgarre_"+i,new Vector3f(0f,-0.0005f,-0.018f+i*0.026f),new Vector3f(0.0105f,0.0014f,0.0032f),"metal",metal,18f));
            root.attachChild(cilindroZ(am,"RemacheCachaA",new Vector3f(-0.0148f,-0.016f,0.012f),0.0032f,0.003f,"metal",acero,42f));
            root.attachChild(cilindroZ(am,"RemacheCachaB",new Vector3f(0.0148f,-0.016f,0.012f),0.0032f,0.003f,"metal",acero,42f));
        }
        root.attachChild(caja(am,"GuardaCuchillo",new Vector3f(0f,-0.014f,0.073f),new Vector3f(0.021f,0.023f,0.008f),"metal",paleta.acento,paleta.shininess));
        root.attachChild(caja(am,"RefuerzoGuarda",new Vector3f(0f,-0.014f,0.080f),new Vector3f(0.010f,0.006f,0.004f),"metal",acero,44f));

        Node hoja = new Node("CuchilloHoja");
        if (tipo == 2) {
            // Karambit curvo con anillo reforzado.
            root.attachChild(cilindroZ(am,"AnilloKarambit",new Vector3f(0f,-0.018f,-0.058f),0.016f,0.007f,"metal",paleta.acento,40f));
            root.attachChild(cilindroZ(am,"RefuerzoAnilloKarambit",new Vector3f(0f,-0.018f,-0.058f),0.010f,0.008f,"metal",acero,42f));
            Vector2f[] curva = {new Vector2f(0.078f,-0.016f),new Vector2f(0.112f,-0.006f),new Vector2f(0.145f,0.012f),new Vector2f(0.171f,0.040f),new Vector2f(0.174f,0.058f),new Vector2f(0.155f,0.060f),new Vector2f(0.132f,0.035f),new Vector2f(0.105f,0.014f),new Vector2f(0.078f,0.002f)};
            hoja.attachChild(extruirPerfilZY(am,"MallaKarambit",curva,0.0045f,"metal",acabadoHoja,paleta.shininess));
            hoja.attachChild(caja(am,"FiloKarambit",new Vector3f(0f,0.010f,0.125f),new Vector3f(0.0022f,0.0018f,0.040f),"metal",brillo,48f));
        } else {
            Vector2f[] perfil;
            if (tipo == 1) perfil = new Vector2f[]{new Vector2f(0.078f,-0.020f),new Vector2f(0.220f,-0.014f),new Vector2f(0.265f,0.004f),new Vector2f(0.236f,0.010f),new Vector2f(0.078f,0.008f)};
            else if (tipo == 3) perfil = new Vector2f[]{new Vector2f(0.078f,-0.018f),new Vector2f(0.190f,-0.014f),new Vector2f(0.260f,0f),new Vector2f(0.228f,0.010f),new Vector2f(0.078f,0.008f)};
            else perfil = new Vector2f[]{new Vector2f(0.078f,-0.020f),new Vector2f(0.185f,-0.018f),new Vector2f(0.238f,-0.006f),new Vector2f(0.264f,0.006f),new Vector2f(0.224f,0.012f),new Vector2f(0.078f,0.008f)};
            hoja.attachChild(extruirPerfilZY(am,"MallaHoja",perfil,0.0045f,"metal",acabadoHoja,paleta.shininess));
            hoja.attachChild(caja(am,"VaceoCentralHoja",new Vector3f(0f,0.0105f,0.166f),new Vector3f(0.0024f,0.0018f,tipo==1?0.072f:0.060f),"metal",metal,36f));
            hoja.attachChild(caja(am,"FiloPulidoHoja",new Vector3f(0.006f,0.010f,0.174f),new Vector3f(0.0018f,0.0018f,0.067f),"metal",brillo,48f));
            if (tipo == 1) {
                for (int d=0;d<6;d++) hoja.attachChild(caja(am,"DienteM9_"+d,new Vector3f(0f,0.010f,0.095f+d*0.019f),new Vector3f(0.0032f,0.004f,0.0055f),"metal",acero,40f));
                hoja.attachChild(caja(am,"GuiaM9",new Vector3f(0f,0.012f,0.228f),new Vector3f(0.003f,0.002f,0.020f),"metal",paleta.acento,42f));
            }
        }
        root.attachChild(hoja);
        adjuntarMano(am,root,new Vector3f(0.008f,-0.030f,0.010f),new Vector3f(0.25f,-0.2f,-0.3f),guante);
    }

    private static void construirGranada(AssetManager am, Node root, int tipo, ColorRGBA metal, ColorRGBA polimero, ColorRGBA guante) {
        if (tipo == ConstantesJuego.GRANADA_MOLOTOV) {
            root.attachChild(cilindroY(am, "BotellaMolotov", new Vector3f(0f, -0.005f, 0.010f), 0.023f, 0.066f, "metal", new ColorRGBA(0.78f, 0.44f, 0.14f, 1f), 38f));
            root.attachChild(cilindroY(am, "CuelloMolotov", new Vector3f(0f, 0.035f, 0.010f), 0.0095f, 0.024f, "metal", new ColorRGBA(0.78f, 0.44f, 0.14f, 1f), 38f));
            root.attachChild(caja(am, "TrapoMolotov", new Vector3f(0f, 0.056f, 0.014f), new Vector3f(0.010f, 0.015f, 0.014f), "tela", new ColorRGBA(0.90f, 0.88f, 0.82f, 1f), 12f));
            root.attachChild(caja(am, "LlamaMolotov", new Vector3f(0f, 0.068f, 0.016f), new Vector3f(0.006f, 0.008f, 0.006f), "emissive", ColorRGBA.Orange, 45f));
        } else if (tipo == ConstantesJuego.GRANADA_HUMO) {
            root.attachChild(cilindroY(am, "CuerpoHumo", new Vector3f(0f, 0.004f, 0.006f), 0.023f, 0.086f, "metal", new ColorRGBA(0.62f, 0.66f, 0.70f, 1f), 32f));
            root.attachChild(cilindroY(am, "BandaHumo", new Vector3f(0f, 0.028f, 0.006f), 0.024f, 0.012f, "polimero", polimero, 20f));
            root.attachChild(caja(am, "EspoletaHumo", new Vector3f(0f, 0.054f, 0.006f), new Vector3f(0.014f, 0.012f, 0.014f), "metal", metal, 28f));
            root.attachChild(caja(am, "PalancaHumo", new Vector3f(0.018f, 0.026f, 0.006f), new Vector3f(0.003f, 0.028f, 0.008f), "metal", metal, 30f));
        } else {
            ColorRGBA col = tipo == ConstantesJuego.GRANADA_FRAG
                    ? new ColorRGBA(0.25f, 0.38f, 0.22f, 1f)
                    : new ColorRGBA(0.78f, 0.82f, 0.86f, 1f);
            Geometry esfera = new Geometry("CuerpoGranada", new Sphere(20, 20, 0.042f));
            esfera.setLocalScale(0.95f, 1.22f, 0.95f);
            esfera.setMaterial(obtenerMaterialDetallado(am, "metal", col, 26f));
            root.attachChild(esfera);
            root.attachChild(caja(am, "EspoletaGranada", new Vector3f(0f, 0.058f, 0f), new Vector3f(0.014f, 0.012f, 0.014f), "metal", metal, 28f));
            root.attachChild(caja(am, "PalancaGranada", new Vector3f(0.016f, 0.026f, 0f), new Vector3f(0.003f, 0.026f, 0.008f), "metal", metal, 30f));
            root.attachChild(caja(am, "AnillaGranada", new Vector3f(0.020f, 0.060f, 0f), new Vector3f(0.011f, 0.011f, 0.0035f), "metal", ColorRGBA.Yellow, 36f));
        }
        adjuntarMano(am, root, new Vector3f(0.005f, -0.040f, -0.010f), new Vector3f(0.20f, 0f, -0.20f), guante);
    }

    // ==================== HELPERS GEOMETRICOS ====================

    private static boolean usarSkin(PaletaSkin p) {
        if (p == null) return false;
        return !(FastMath.abs(p.primario.r - 0.20f) < 0.02f
                && FastMath.abs(p.primario.g - 0.23f) < 0.02f
                && FastMath.abs(p.primario.b - 0.27f) < 0.02f);
    }

    private static void colocarFogonazo(Node root, Geometry fogonazo, Vector3f pos) {
        if (fogonazo == null) {
            return;
        }

        // Un unico nodo permite activar, escalar y ocultar todo el fogonazo a la vez.
        Node grupo = new Node("GrupoFogonazoArma");
        fogonazo.setLocalTranslation(pos);
        fogonazo.setLocalScale(0.78f, 0.78f, 1.35f);
        fogonazo.setCullHint(Spatial.CullHint.Inherit);
        grupo.attachChild(fogonazo);

        // Halo naranja de baja opacidad para dar volumen sin luces dinamicas costosas.
        Sphere mallaHalo = new Sphere(6, 10, 0.072f);
        Geometry halo = new Geometry("HaloFogonazo", mallaHalo);
        Material matHalo = fogonazo.getMaterial().clone();
        matHalo.setColor("Color", new ColorRGBA(1.0f, 0.34f, 0.055f, 0.66f));
        matHalo.getAdditionalRenderState().setBlendMode(RenderState.BlendMode.Alpha);
        matHalo.getAdditionalRenderState().setDepthWrite(false);
        halo.setMaterial(matHalo);
        halo.setQueueBucket(RenderQueue.Bucket.Transparent);
        halo.setLocalTranslation(pos);
        halo.setLocalScale(1.12f, 1.02f, 1.85f);
        grupo.attachChild(halo);

        // Nucleo amarillo corto y brillante, alineado con el eje del cañon.
        Sphere mallaNucleo = new Sphere(5, 8, 0.045f);
        Geometry nucleo = new Geometry("NucleoFogonazo", mallaNucleo);
        Material matNucleo = fogonazo.getMaterial().clone();
        matNucleo.setColor("Color", new ColorRGBA(1.0f, 0.91f, 0.48f, 0.88f));
        matNucleo.getAdditionalRenderState().setBlendMode(RenderState.BlendMode.Alpha);
        matNucleo.getAdditionalRenderState().setDepthWrite(false);
        nucleo.setMaterial(matNucleo);
        nucleo.setQueueBucket(RenderQueue.Bucket.Transparent);
        nucleo.setLocalTranslation(pos);
        nucleo.setLocalScale(0.62f, 0.62f, 1.48f);
        grupo.attachChild(nucleo);

        grupo.setCullHint(Spatial.CullHint.Always);
        root.attachChild(grupo);
    }

    private static void anclarEmpunadura(AssetManager am, Node root, String nombre, Vector3f pos, float semiAlto, float inclinacionX, ColorRGBA color) {
        anclarEmpunadura(am, root, nombre, pos, semiAlto, inclinacionX, color, "polimero");
    }

    private static void anclarEmpunadura(AssetManager am, Node root, String nombre, Vector3f pos, float semiAlto, float inclinacionX, ColorRGBA color, String tipoMat) {
        Geometry emp = caja(am, nombre, pos, new Vector3f(0.0135f, semiAlto, 0.018f), tipoMat, color, 18f);
        emp.setLocalRotation(new Quaternion().fromAngleAxis(inclinacionX, Vector3f.UNIT_X));
        root.attachChild(emp);
    }

    private static void anclarMira(AssetManager am, Node root, float y, float z, float largo, float radioCampana, ColorRGBA metal, ColorRGBA acero, ColorRGBA lente) {
        root.attachChild(caja(am, "AnillaVisorA", new Vector3f(0f, y - 0.016f, z - largo * 0.28f), new Vector3f(0.010f, 0.012f, 0.011f), "metal", metal, 30f));
        root.attachChild(caja(am, "AnillaVisorB", new Vector3f(0f, y - 0.016f, z + largo * 0.28f), new Vector3f(0.010f, 0.012f, 0.011f), "metal", metal, 30f));
        root.attachChild(cilindroZ(am, "TuboVisor", new Vector3f(0f, y, z), 0.0115f, largo, "metal", metal, 34f));
        root.attachChild(cilindroZ(am, "AnilloAumentosVisor", new Vector3f(0f, y, z - largo * 0.14f), 0.0125f, 0.008f, "metal", acero, 36f));
        root.attachChild(cilindroZ(am, "TorretaVisor", new Vector3f(0f, y + 0.014f, z), 0.005f, 0.010f, "metal", acero, 34f));
        root.attachChild(cilindroZ(am, "CampanaVisor", new Vector3f(0f, y, z + largo * 0.44f), radioCampana, largo * 0.24f, "metal", metal, 34f));
        root.attachChild(cilindroZ(am, "LenteVisor", new Vector3f(0f, y, z + largo * 0.56f), radioCampana * 0.80f, 0.003f, "emissive", lente, 45f));
    }

    private static void adjuntarMano(AssetManager am, Node root, Vector3f pos, Vector3f rotEuler, ColorRGBA guante) {
        // Nombre estable consumido por AnimadorPrimeraPersona para la recarga.
        Node mano = new Node("ManoApoyoArma");
        mano.setLocalTranslation(pos);
        mano.setLocalRotation(new Quaternion().fromAngles(rotEuler.x, rotEuler.y, rotEuler.z));

        ColorRGBA manga = new ColorRGBA(0.16f, 0.20f, 0.26f, 1f);
        ColorRGBA guanteClaro = guante.mult(1.18f);
        ColorRGBA guanteOscuro = guante.mult(0.78f);
        // Palma y dorso con más volumen y contraste para lectura en FPS.
        mano.attachChild(caja(am, "PalmaMano", new Vector3f(0f, -0.006f, 0.006f),
                new Vector3f(0.026f, 0.010f, 0.030f), "tela", guanteOscuro, 11f));
        mano.attachChild(caja(am, "DorsoMano", Vector3f.ZERO,
                new Vector3f(0.029f, 0.013f, 0.036f), "tela", guante, 12f));
        mano.attachChild(caja(am, "NudillosMano", new Vector3f(0f, 0.011f, 0.024f),
                new Vector3f(0.027f, 0.0065f, 0.009f), "polimero", guanteClaro, 24f));
        mano.attachChild(caja(am, "MunecaMano", new Vector3f(0f, -0.004f, -0.050f),
                new Vector3f(0.025f, 0.016f, 0.026f), "tela", guanteOscuro, 12f));
        // Brazo articulado con solapes para evitar huecos al flexionar.
        mano.attachChild(caja(am, "AntebrazoFP", new Vector3f(0f, -0.012f, -0.116f),
                new Vector3f(0.031f, 0.026f, 0.076f), "tela", manga, 14f));
        mano.attachChild(caja(am, "RefuerzoAntebrazoFP", new Vector3f(0f, -0.004f, -0.182f),
                new Vector3f(0.028f, 0.023f, 0.036f), "tela", manga.mult(0.90f), 14f));
        Node codo = new Node("CodoApoyoFP");
        codo.setLocalTranslation(0f, -0.010f, -0.226f);
        codo.attachChild(new Geometry("ArticulacionCodoFP", new Sphere(12, 12, 0.027f)));
        Geometry codoMat = (Geometry) codo.getChild("ArticulacionCodoFP");
        codoMat.setMaterial(obtenerMaterialDetallado(am, "tela", manga, 14f));
        codo.attachChild(caja(am, "BrazoSuperiorFP", new Vector3f(0f, -0.004f, -0.076f),
                new Vector3f(0.035f, 0.031f, 0.080f), "tela", manga, 14f));
        Node hombro = new Node("HombroApoyoFP");
        hombro.setLocalTranslation(0f, 0.002f, -0.154f);
        hombro.attachChild(new Geometry("ArticulacionHombroFP", new Sphere(12, 12, 0.040f)));
        Geometry hombroMat = (Geometry) hombro.getChild("ArticulacionHombroFP");
        hombroMat.setMaterial(obtenerMaterialDetallado(am, "tela", manga, 14f));
        hombro.attachChild(caja(am, "ManguitoHombroFP", new Vector3f(0f, 0f, -0.042f),
                new Vector3f(0.040f, 0.035f, 0.050f), "tela", manga.mult(0.94f), 14f));
        codo.attachChild(hombro);
        mano.attachChild(codo);
        mano.attachChild(caja(am, "CorreaRelojFP", new Vector3f(0f, 0.014f, -0.074f),
                new Vector3f(0.026f, 0.0045f, 0.013f), "polimero",
                new ColorRGBA(0.08f, 0.10f, 0.13f, 1f), 28f));

        // Dedos con pivote en nudillo + falange distal (animación de pinza).
        float[] xDedos = {-0.020f, -0.007f, 0.007f, 0.020f};
        float[] zDedos = {0.040f, 0.044f, 0.041f, 0.034f};
        float[] largoDedo = {0.011f, 0.012f, 0.0115f, 0.010f};
        for (int i = 0; i < 4; i++) {
            Node dedo = new Node("DedoApoyo_" + i);
            dedo.setLocalTranslation(xDedos[i], -0.008f, zDedos[i]);
            Geometry falange = caja(am, "Falange_" + i,
                    new Vector3f(0f, 0f, largoDedo[i] * 0.9f),
                    new Vector3f(0.0058f, 0.0058f, largoDedo[i]),
                    "polimero", guanteClaro, 16f);
            Node articulacion = new Node("DedoApoyoDistal_" + i);
            articulacion.setLocalTranslation(0f, 0f, largoDedo[i] * 1.75f);
            articulacion.attachChild(caja(am, "FalangeDistal_" + i,
                    new Vector3f(0f, 0f, 0.0065f),
                    new Vector3f(0.0050f, 0.0050f, 0.0075f),
                    "polimero", guante.mult(1.05f), 16f));
            dedo.attachChild(falange);
            dedo.attachChild(articulacion);
            mano.attachChild(dedo);
        }

        Node pulgar = new Node("PulgarApoyo");
        pulgar.setLocalTranslation(-0.031f, 0.002f, 0.012f);
        pulgar.setLocalRotation(new Quaternion().fromAngles(0.22f, 0.48f, -0.38f));
        pulgar.attachChild(caja(am, "PulgarMano", Vector3f.ZERO,
                new Vector3f(0.007f, 0.007f, 0.019f), "polimero", guanteClaro, 16f));
        mano.attachChild(pulgar);

        root.attachChild(mano);
        if (pos.z > 0.05f && root.getChild("ManoFuerteArma") == null) {
            adjuntarManoFuerte(am, root, guante, manga);
        }
    }

    private static void adjuntarManoFuerte(AssetManager am, Node root, ColorRGBA guante, ColorRGBA manga) {
        Node brazo = new Node("ManoFuerteArma");
        brazo.setLocalTranslation(0.006f, -0.038f, -0.025f);
        brazo.setLocalRotation(new Quaternion().fromAngles(0.16f, 0.02f, -0.08f));
        brazo.attachChild(caja(am, "PalmaManoFuerte", Vector3f.ZERO,
                new Vector3f(0.027f, 0.013f, 0.033f), "tela", guante, 12f));
        brazo.attachChild(caja(am, "NudillosManoFuerte", new Vector3f(0f, 0.010f, 0.022f),
                new Vector3f(0.026f, 0.006f, 0.009f), "polimero", guante.mult(1.2f), 20f));
        for (int i = 0; i < 4; i++) {
            float x = -0.019f + i * 0.0125f;
            Node dedo = new Node("DedoFuerte_" + i);
            dedo.setLocalTranslation(x, -0.004f, 0.040f);
            dedo.attachChild(caja(am, "FalangeFuerte_" + i, new Vector3f(0f, 0f, 0.010f),
                    new Vector3f(0.0052f, 0.0052f, 0.012f), "polimero", guante.mult(1.08f), 16f));
            dedo.setLocalRotation(new Quaternion().fromAngles(-0.55f, 0f, 0f));
            brazo.attachChild(dedo);
        }
        Node pulgar = new Node("PulgarFuerte");
        pulgar.setLocalTranslation(0.029f, 0.001f, 0.005f);
        pulgar.setLocalRotation(new Quaternion().fromAngles(-0.28f, -0.18f, 0.42f));
        pulgar.attachChild(caja(am, "FalangePulgarFuerte", Vector3f.ZERO,
                new Vector3f(0.007f, 0.006f, 0.019f), "polimero", guante, 16f));
        brazo.attachChild(pulgar);
        brazo.attachChild(caja(am, "MunecaFuerteFP", new Vector3f(0f, -0.003f, -0.052f),
                new Vector3f(0.024f, 0.015f, 0.025f), "tela", guante.mult(0.82f), 12f));
        brazo.attachChild(caja(am, "AntebrazoFuerteFP", new Vector3f(0f, -0.010f, -0.130f),
                new Vector3f(0.030f, 0.024f, 0.083f), "tela", manga, 14f));
        Node codo = new Node("CodoFuerteFP");
        codo.setLocalTranslation(0f, -0.010f, -0.220f);
        codo.attachChild(new Geometry("ArticulacionCodoFuerteFP", new Sphere(10, 10, 0.026f)));
        ((Geometry) codo.getChild("ArticulacionCodoFuerteFP")).setMaterial(
                obtenerMaterialDetallado(am, "tela", manga, 14f));
        codo.attachChild(caja(am, "BrazoSuperiorFuerteFP", new Vector3f(0f, -0.004f, -0.074f),
                new Vector3f(0.034f, 0.030f, 0.078f), "tela", manga, 14f));
        brazo.attachChild(codo);
        root.attachChild(brazo);
    }

    private static Geometry crearCargadorCurvo(
            AssetManager am, String nombre, Vector3f origen,
            float semiAnchoX, float altoTotal, float espesorZ, float curvaZ,
            String tipoMat, ColorRGBA color, float shininess) {

        int pasos = 6;
        Vector2f[] contorno = new Vector2f[pasos * 2];
        for (int i = 0; i < pasos; i++) {
            float t = i / (float) (pasos - 1);
            float y = -t * altoTotal;
            float zC = curvaZ * t * t;
            contorno[i] = new Vector2f(zC + espesorZ * 0.5f, y);
        }
        for (int i = pasos - 1; i >= 0; i--) {
            float t = i / (float) (pasos - 1);
            float y = -t * altoTotal;
            float zC = curvaZ * t * t;
            contorno[pasos + (pasos - 1 - i)] = new Vector2f(zC - espesorZ * 0.5f, y);
        }

        Geometry g = extruirPerfilZY(am, nombre, contorno, semiAnchoX, tipoMat, color, shininess);
        g.setLocalTranslation(origen);
        return g;
    }

    private static Geometry extruirPerfilZY(
            AssetManager am, String nombre, Vector2f[] puntosZY, float extX,
            String tipoMat, ColorRGBA color, float shininess) {

        int n = puntosZY.length;
        if (n < 3) {
            return caja(am, nombre, Vector3f.ZERO, new Vector3f(extX, 0.01f, 0.01f), tipoMat, color, shininess);
        }

        Vector2f centro = new Vector2f(0f, 0f);
        for (Vector2f p : puntosZY) {
            centro.addLocal(p);
        }
        centro.divideLocal(n);

        Vector3f[] verts = new Vector3f[n * 2 + 2];
        Vector2f[] uvs = new Vector2f[n * 2 + 2];

        for (int i = 0; i < n; i++) {
            float z = puntosZY[i].x;
            float y = puntosZY[i].y;
            verts[i] = new Vector3f(extX, y, z);
            verts[n + i] = new Vector3f(-extX, y, z);
            uvs[i] = new Vector2f(z * 12f + 0.5f, y * 12f + 0.5f);
            uvs[n + i] = new Vector2f(z * 12f + 0.5f, y * 12f + 0.5f);
        }

        int idxCentroMasX = n * 2;
        int idxCentroMenosX = n * 2 + 1;
        verts[idxCentroMasX] = new Vector3f(extX, centro.y, centro.x);
        verts[idxCentroMenosX] = new Vector3f(-extX, centro.y, centro.x);
        uvs[idxCentroMasX] = new Vector2f(centro.x * 12f + 0.5f, centro.y * 12f + 0.5f);
        uvs[idxCentroMenosX] = new Vector2f(centro.x * 12f + 0.5f, centro.y * 12f + 0.5f);

        int[] indices = new int[n * 4 * 3];
        int k = 0;

        for (int i = 0; i < n; i++) {
            int sig = (i + 1) % n;
            int f0 = i;
            int f1 = sig;
            int b0 = n + i;
            int b1 = n + sig;

            indices[k++] = f0;
            indices[k++] = b0;
            indices[k++] = b1;

            indices[k++] = f0;
            indices[k++] = b1;
            indices[k++] = f1;

            indices[k++] = idxCentroMasX;
            indices[k++] = f0;
            indices[k++] = f1;

            indices[k++] = idxCentroMenosX;
            indices[k++] = b1;
            indices[k++] = b0;
        }

        Mesh mesh = new Mesh();
        mesh.setBuffer(VertexBuffer.Type.Position, 3, BufferUtils.createFloatBuffer(verts));
        mesh.setBuffer(VertexBuffer.Type.TexCoord, 2, BufferUtils.createFloatBuffer(uvs));
        mesh.setBuffer(VertexBuffer.Type.Index, 3, BufferUtils.createIntBuffer(indices));
        mesh.updateBound();
        mesh.setBuffer(VertexBuffer.Type.Normal, 3, BufferUtils.createFloatBuffer(calcularNormales(verts, indices)));

        Geometry geom = new Geometry(nombre, mesh);
        geom.setMaterial(obtenerMaterialDetallado(am, tipoMat, color, shininess));
        return geom;
    }

    private static Vector3f[] calcularNormales(Vector3f[] verts, int[] indices) {
        Vector3f[] normales = new Vector3f[verts.length];
        for (int i = 0; i < normales.length; i++) {
            normales[i] = new Vector3f();
        }
        Vector3f e1 = new Vector3f();
        Vector3f e2 = new Vector3f();
        Vector3f n = new Vector3f();
        for (int i = 0; i < indices.length; i += 3) {
            int i0 = indices[i];
            int i1 = indices[i + 1];
            int i2 = indices[i + 2];
            verts[i1].subtract(verts[i0], e1);
            verts[i2].subtract(verts[i0], e2);
            e1.cross(e2, n);
            normales[i0].addLocal(n);
            normales[i1].addLocal(n);
            normales[i2].addLocal(n);
        }
        for (Vector3f normal : normales) {
            if (normal.lengthSquared() > 1e-10f) {
                normal.normalizeLocal();
            } else {
                normal.set(Vector3f.UNIT_Y);
            }
        }
        return normales;
    }

    private static Geometry caja(AssetManager am, String nombre, Vector3f pos, Vector3f semiExt, String tipoMat, ColorRGBA color, float shininess) {
        Geometry g = new Geometry(nombre, new Box(semiExt.x, semiExt.y, semiExt.z));
        g.setMaterial(obtenerMaterialDetallado(am, tipoMat, color, shininess));
        g.setLocalTranslation(pos);
        return g;
    }

    private static Geometry cilindroZ(AssetManager am, String nombre, Vector3f pos, float radio, float largo, String tipoMat, ColorRGBA color, float shininess) {
        Geometry g = new Geometry(nombre, new Cylinder(20, 24, radio, largo, true));
        g.setMaterial(obtenerMaterialDetallado(am, tipoMat, color, shininess));
        g.setLocalTranslation(pos);
        return g;
    }

    private static Geometry cilindroY(AssetManager am, String nombre, Vector3f pos, float radio, float largo, String tipoMat, ColorRGBA color, float shininess) {
        Geometry g = new Geometry(nombre, new Cylinder(16, 20, radio, largo, true));
        g.setMaterial(obtenerMaterialDetallado(am, tipoMat, color, shininess));
        g.setLocalTranslation(pos);
        g.setLocalRotation(ROT_EJE_Y);
        return g;
    }

    private static PaletaSkin obtenerPaletaSkin(int skin) {
        switch (skin) {
            case 1:
                return new PaletaSkin(
                        new ColorRGBA(0.84f, 0.22f, 0.64f, 1f),
                        new ColorRGBA(0.94f, 0.56f, 0.18f, 1f),
                        new ColorRGBA(0.98f, 0.80f, 0.88f, 1f),
                        36f
                );
            case 2:
                return new PaletaSkin(
                        new ColorRGBA(0.86f, 0.88f, 0.92f, 1f),
                        new ColorRGBA(0.95f, 0.46f, 0.07f, 1f),
                        new ColorRGBA(0.14f, 0.16f, 0.20f, 1f),
                        30f
                );
            case 3:
                return new PaletaSkin(
                        new ColorRGBA(0.14f, 0.15f, 0.18f, 1f),
                        new ColorRGBA(0.90f, 0.12f, 0.16f, 1f),
                        new ColorRGBA(0.96f, 0.36f, 0.40f, 1f),
                        28f
                );
            case 4:
                return new PaletaSkin(
                        new ColorRGBA(0.10f, 0.22f, 0.44f, 1f),
                        new ColorRGBA(0.14f, 0.84f, 0.94f, 1f),
                        new ColorRGBA(0.70f, 0.92f, 0.98f, 1f),
                        38f
                );
            case 5:
                return new PaletaSkin(
                        new ColorRGBA(0.92f, 0.93f, 0.96f, 1f),
                        new ColorRGBA(0.12f, 0.13f, 0.16f, 1f),
                        new ColorRGBA(0.86f, 0.45f, 0.95f, 1f),
                        40f
                );
            case 6:
                return new PaletaSkin(
                        new ColorRGBA(0.92f, 0.72f, 0.16f, 1f),
                        new ColorRGBA(0.98f, 0.88f, 0.48f, 1f),
                        new ColorRGBA(0.24f, 0.18f, 0.04f, 1f),
                        44f
                );
            default:
                return new PaletaSkin(
                        new ColorRGBA(0.20f, 0.23f, 0.27f, 1f),
                        new ColorRGBA(0.42f, 0.47f, 0.53f, 1f),
                        new ColorRGBA(0.68f, 0.74f, 0.82f, 1f),
                        26f
                );
        }
    }
}