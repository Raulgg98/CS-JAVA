package com.mijuego;

import com.jme3.input.KeyInput;
import com.jme3.math.ColorRGBA;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

public class ConfiguracionUsuario {

    private static final String ARCHIVO_CONFIG = "ajustes_cs2.properties";

    // Sensibilidad
    private float sensibilidadRaton = 1.0f; // 0.25f .. 3.0f

    // Mira personalizada (estilo CS2)
    private int colorMiraIdx = 0; // 0: Verde, 1: Cian, 2: Amarillo, 3: Blanco, 4: Rojo, 5: Rosa
    private float tamanoMira = 9.0f;   // 4 .. 18
    private float grosorMira = 2.0f;   // 1 .. 4
    private float huecoMira = 5.0f;    // 1 .. 14
    private boolean puntoCentralMira = true;
    private boolean sombrasActivas = false;
    private boolean pantallaCompleta = false;

    // Teclas configurables
    private int keyAdelante = KeyInput.KEY_W;
    private int keyAtras = KeyInput.KEY_S;
    private int keyIzquierda = KeyInput.KEY_A;
    private int keyDerecha = KeyInput.KEY_D;
    private int keySaltar = KeyInput.KEY_SPACE;
    private int keyAgacharse = KeyInput.KEY_LCONTROL;
    private int keySigilo = KeyInput.KEY_LMENU;
    private int keySprint = KeyInput.KEY_LSHIFT;
    private int keyRecargar = KeyInput.KEY_R;
    private int keyInteractuar = KeyInput.KEY_E;
    private int keyTienda = KeyInput.KEY_B;
    private int keySoltar = KeyInput.KEY_G;
    private int keyInspeccionar = KeyInput.KEY_F;
    private int keyCambioRapido = KeyInput.KEY_Q;

    public static final String[] NOMBRES_COLORES_MIRA = {
        "Verde CS", "Cian", "Amarillo", "Blanco", "Rojo", "Rosa"
    };

    public static final ColorRGBA[] COLORES_MIRA = {
        new ColorRGBA(0.20f, 1.00f, 0.42f, 0.95f),
        new ColorRGBA(0.18f, 0.88f, 1.00f, 0.95f),
        new ColorRGBA(1.00f, 0.88f, 0.18f, 0.95f),
        new ColorRGBA(0.96f, 0.96f, 0.96f, 0.95f),
        new ColorRGBA(1.00f, 0.22f, 0.22f, 0.95f),
        new ColorRGBA(1.00f, 0.35f, 0.82f, 0.95f)
    };

    public ConfiguracionUsuario() {
        cargar();
    }

    public void cargar() {
        File f = new File(ARCHIVO_CONFIG);
        if (!f.exists()) return;
        Properties p = new Properties();
        try (FileInputStream fis = new FileInputStream(f)) {
            p.load(fis);
            sensibilidadRaton = parseFloat(p.getProperty("sensibilidad"), 1.0f, 0.25f, 3.0f);
            colorMiraIdx = parseInt(p.getProperty("mira.color"), 0, 0, COLORES_MIRA.length - 1);
            tamanoMira = parseFloat(p.getProperty("mira.tamano"), 9.0f, 4.0f, 18.0f);
            grosorMira = parseFloat(p.getProperty("mira.grosor"), 2.0f, 1.0f, 4.0f);
            huecoMira = parseFloat(p.getProperty("mira.hueco"), 5.0f, 1.0f, 14.0f);
            puntoCentralMira = Boolean.parseBoolean(p.getProperty("mira.punto", "true"));
            sombrasActivas = Boolean.parseBoolean(p.getProperty("graficos.sombras", "false"));
            pantallaCompleta = Boolean.parseBoolean(p.getProperty("pantalla.completa", "false"));

            keyAdelante = parseInt(p.getProperty("key.adelante"), KeyInput.KEY_W, 1, 250);
            keyAtras = parseInt(p.getProperty("key.atras"), KeyInput.KEY_S, 1, 250);
            keyIzquierda = parseInt(p.getProperty("key.izquierda"), KeyInput.KEY_A, 1, 250);
            keyDerecha = parseInt(p.getProperty("key.derecha"), KeyInput.KEY_D, 1, 250);
            keySaltar = parseInt(p.getProperty("key.saltar"), KeyInput.KEY_SPACE, 1, 250);
            keyAgacharse = parseInt(p.getProperty("key.agacharse"), KeyInput.KEY_LCONTROL, 1, 250);
            keySigilo = parseInt(p.getProperty("key.sigilo"), KeyInput.KEY_LMENU, 1, 250);
            // Compatibilidad: en revisiones anteriores SHIFT estaba asignado a caminar despacio.
            if (keySigilo == KeyInput.KEY_LSHIFT) keySigilo = KeyInput.KEY_LMENU;
            keySprint = parseInt(p.getProperty("key.sprint"), KeyInput.KEY_LSHIFT, 1, 250);
            keyRecargar = parseInt(p.getProperty("key.recargar"), KeyInput.KEY_R, 1, 250);
            keyInteractuar = parseInt(p.getProperty("key.interactuar"), KeyInput.KEY_E, 1, 250);
            keyTienda = parseInt(p.getProperty("key.tienda"), KeyInput.KEY_B, 1, 250);
            keySoltar = parseInt(p.getProperty("key.soltar"), KeyInput.KEY_G, 1, 250);
            keyInspeccionar = parseInt(p.getProperty("key.inspeccionar"), KeyInput.KEY_F, 1, 250);
            keyCambioRapido = parseInt(p.getProperty("key.cambiorapido"), KeyInput.KEY_Q, 1, 250);
        } catch (Exception ignored) {
        }
    }

    public void guardar() {
        Properties p = new Properties();
        p.setProperty("sensibilidad", String.valueOf(sensibilidadRaton));
        p.setProperty("mira.color", String.valueOf(colorMiraIdx));
        p.setProperty("mira.tamano", String.valueOf(tamanoMira));
        p.setProperty("mira.grosor", String.valueOf(grosorMira));
        p.setProperty("mira.hueco", String.valueOf(huecoMira));
        p.setProperty("mira.punto", String.valueOf(puntoCentralMira));
        p.setProperty("graficos.sombras", String.valueOf(sombrasActivas));
        p.setProperty("pantalla.completa", String.valueOf(pantallaCompleta));

        p.setProperty("key.adelante", String.valueOf(keyAdelante));
        p.setProperty("key.atras", String.valueOf(keyAtras));
        p.setProperty("key.izquierda", String.valueOf(keyIzquierda));
        p.setProperty("key.derecha", String.valueOf(keyDerecha));
        p.setProperty("key.saltar", String.valueOf(keySaltar));
        p.setProperty("key.agacharse", String.valueOf(keyAgacharse));
        p.setProperty("key.sigilo", String.valueOf(keySigilo));
        p.setProperty("key.sprint", String.valueOf(keySprint));
        p.setProperty("key.recargar", String.valueOf(keyRecargar));
        p.setProperty("key.interactuar", String.valueOf(keyInteractuar));
        p.setProperty("key.tienda", String.valueOf(keyTienda));
        p.setProperty("key.soltar", String.valueOf(keySoltar));
        p.setProperty("key.inspeccionar", String.valueOf(keyInspeccionar));
        p.setProperty("key.cambiorapido", String.valueOf(keyCambioRapido));

        final Properties copia = p;
        MotorHilosCS.ejecutarIO(() -> {
            try (FileOutputStream fos = new FileOutputStream(ARCHIVO_CONFIG)) {
                copia.store(fos, "Ajustes de Tactical Strike 3D (CS2)");
            } catch (Exception ignored) {
            }
        });
    }

    private float parseFloat(String val, float def, float min, float max) {
        if (val == null) return def;
        try {
            return Math.max(min, Math.min(max, Float.parseFloat(val.trim())));
        } catch (Exception e) {
            return def;
        }
    }

    private int parseInt(String val, int def, int min, int max) {
        if (val == null) return def;
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(val.trim())));
        } catch (Exception e) {
            return def;
        }
    }

    public static String nombreTecla(int keyCode) {
        switch (keyCode) {
            case KeyInput.KEY_W: return "W";
            case KeyInput.KEY_A: return "A";
            case KeyInput.KEY_S: return "S";
            case KeyInput.KEY_D: return "D";
            case KeyInput.KEY_E: return "E";
            case KeyInput.KEY_R: return "R";
            case KeyInput.KEY_F: return "F";
            case KeyInput.KEY_G: return "G";
            case KeyInput.KEY_Q: return "Q";
            case KeyInput.KEY_B: return "B";
            case KeyInput.KEY_T: return "T";
            case KeyInput.KEY_C: return "C";
            case KeyInput.KEY_V: return "V";
            case KeyInput.KEY_X: return "X";
            case KeyInput.KEY_Z: return "Z";
            case KeyInput.KEY_SPACE: return "ESPACIO";
            case KeyInput.KEY_LCONTROL: return "CTRL IZQ";
            case KeyInput.KEY_LSHIFT: return "SHIFT IZQ";
            case KeyInput.KEY_LMENU: return "ALT IZQ";
            default: return "KEY_" + keyCode;
        }
    }

    public float getSensibilidadRaton() { return sensibilidadRaton; }
    public void setSensibilidadRaton(float s) { this.sensibilidadRaton = Math.max(0.25f, Math.min(3.0f, s)); }

    public int getColorMiraIdx() { return colorMiraIdx; }
    public void setColorMiraIdx(int idx) { this.colorMiraIdx = Math.max(0, Math.min(COLORES_MIRA.length - 1, idx)); }
    public ColorRGBA getColorMira() { return COLORES_MIRA[colorMiraIdx]; }

    public float getTamanoMira() { return tamanoMira; }
    public void setTamanoMira(float t) { this.tamanoMira = Math.max(4f, Math.min(18f, t)); }

    public float getGrosorMira() { return grosorMira; }
    public void setGrosorMira(float g) { this.grosorMira = Math.max(1f, Math.min(4f, g)); }

    public float getHuecoMira() { return huecoMira; }
    public void setHuecoMira(float h) { this.huecoMira = Math.max(1f, Math.min(14f, h)); }

    public boolean isPuntoCentralMira() { return puntoCentralMira; }
    public void setPuntoCentralMira(boolean p) { this.puntoCentralMira = p; }

    public boolean isSombrasActivas() { return sombrasActivas; }
    public void setSombrasActivas(boolean s) { this.sombrasActivas = s; }

    public boolean isPantallaCompleta() { return pantallaCompleta; }
    public void setPantallaCompleta(boolean completa) { this.pantallaCompleta = completa; }

    public int getKeyAdelante() { return keyAdelante; }
    public void setKeyAdelante(int k) { this.keyAdelante = k; }
    public int getKeyAtras() { return keyAtras; }
    public void setKeyAtras(int k) { this.keyAtras = k; }
    public int getKeyIzquierda() { return keyIzquierda; }
    public void setKeyIzquierda(int k) { this.keyIzquierda = k; }
    public int getKeyDerecha() { return keyDerecha; }
    public void setKeyDerecha(int k) { this.keyDerecha = k; }
    public int getKeySaltar() { return keySaltar; }
    public void setKeySaltar(int k) { this.keySaltar = k; }
    public int getKeyAgacharse() { return keyAgacharse; }
    public void setKeyAgacharse(int k) { this.keyAgacharse = k; }
    public int getKeySigilo() { return keySigilo; }
    public void setKeySigilo(int k) { this.keySigilo = k; }
    public int getKeySprint() { return keySprint; }
    public void setKeySprint(int k) { this.keySprint = k; }
    public int getKeyRecargar() { return keyRecargar; }
    public void setKeyRecargar(int k) { this.keyRecargar = k; }
    public int getKeyInteractuar() { return keyInteractuar; }
    public void setKeyInteractuar(int k) { this.keyInteractuar = k; }
    public int getKeyTienda() { return keyTienda; }
    public void setKeyTienda(int k) { this.keyTienda = k; }
    public int getKeySoltar() { return keySoltar; }
    public void setKeySoltar(int k) { this.keySoltar = k; }
    public int getKeyInspeccionar() { return keyInspeccionar; }
    public void setKeyInspeccionar(int k) { this.keyInspeccionar = k; }
    public int getKeyCambioRapido() { return keyCambioRapido; }
    public void setKeyCambioRapido(int k) { this.keyCambioRapido = k; }
}
