package com.mijuego;

import com.jme3.math.ColorRGBA;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.ThreadLocalRandom;

public class SistemaSkinsYCajas {

    private static final String ARCHIVO_CAJAS = "cajas_skins_cs2.properties";

    public enum Rareza {
        MIL_SPEC("Mil-Spec (Azul)", new ColorRGBA(0.24f, 0.50f, 0.96f, 1f), 79.92f),
        RESTRINGIDO("Restringido (Morado)", new ColorRGBA(0.58f, 0.28f, 0.94f, 1f), 15.98f),
        CLASIFICADO("Clasificado (Rosa)", new ColorRGBA(0.88f, 0.24f, 0.78f, 1f), 3.20f),
        ENCUBIERTO("Encubierto (Rojo)", new ColorRGBA(0.94f, 0.20f, 0.22f, 1f), 0.64f),
        DORADO("Cuchillo / Dorado", new ColorRGBA(1.00f, 0.80f, 0.16f, 1f), 0.26f);

        public final String nombre;
        public final ColorRGBA color;
        public final float probabilidad;

        Rareza(String nombre, ColorRGBA color, float probabilidad) {
            this.nombre = nombre;
            this.color = color;
            this.probabilidad = probabilidad;
        }
    }

    public static class ItemRuleta {
        public final String nombreSkin;
        public final String nombreArma;
        public final int indiceArma;
        public final int indiceSkin;
        public final int indiceCuchillo;
        public final Rareza rareza;

        public ItemRuleta(String nombreSkin, String nombreArma, int indiceArma, int indiceSkin, int indiceCuchillo, Rareza rareza) {
            this.nombreSkin = nombreSkin;
            this.nombreArma = nombreArma;
            this.indiceArma = indiceArma;
            this.indiceSkin = indiceSkin;
            this.indiceCuchillo = indiceCuchillo;
            this.rareza = rareza;
        }
    }

    private int cajasDisponibles = 2; // Cajas iniciales + 1 por cada subida de nivel
    private int ultimoNivelRecompensado = 1;
    private final boolean[][] skinsArmaDesbloqueadas = new boolean[Arsenal.ARSENAL.length][InventarioJugador.NOMBRES_SKINS.length];
    private final boolean[] cuchillosDesbloqueados = new boolean[InventarioJugador.NOMBRES_CUCHILLOS.length];
    private final List<String> historialPremios = new ArrayList<>();

    public SistemaSkinsYCajas() {
        for (int a = 0; a < Arsenal.ARSENAL.length; a++) {
            skinsArmaDesbloqueadas[a][0] = true; // Estandar siempre disponible
        }
        cuchillosDesbloqueados[0] = true;
        cargar();
    }

    public void sincronizarConNivel(int nivelActual) {
        if (nivelActual > ultimoNivelRecompensado) {
            int ganadas = nivelActual - ultimoNivelRecompensado;
            cajasDisponibles += ganadas;
            ultimoNivelRecompensado = nivelActual;
            guardar();
        }
    }

    public int getCajasDisponibles() {
        return cajasDisponibles;
    }

    public void agregarCaja() {
        cajasDisponibles++;
        guardar();
    }

    public boolean isSkinArmaDesbloqueada(int idxArma, int idxSkin) {
        if (idxSkin == 0) return true;
        if (idxArma < 0 || idxArma >= skinsArmaDesbloqueadas.length) return false;
        if (idxSkin < 0 || idxSkin >= skinsArmaDesbloqueadas[idxArma].length) return false;
        return skinsArmaDesbloqueadas[idxArma][idxSkin];
    }

    public boolean isSkinDesbloqueada(int idx) {
        if (idx == 0) return true;
        for (int a = 0; a < skinsArmaDesbloqueadas.length; a++) {
            if (idx >= 0 && idx < skinsArmaDesbloqueadas[a].length && skinsArmaDesbloqueadas[a][idx]) {
                return true;
            }
        }
        return false;
    }

    public boolean isCuchilloDesbloqueado(int idx) {
        if (idx < 0 || idx >= cuchillosDesbloqueados.length) return false;
        return cuchillosDesbloqueados[idx];
    }

    public List<String> getHistorialPremios() {
        return historialPremios;
    }

    public List<ItemRuleta> generarTiradaRuleta(int totalItems, int indiceGanador) {
        List<ItemRuleta> lista = new ArrayList<>();
        for (int i = 0; i < totalItems; i++) {
            lista.add(generarItemAleatorio());
        }
        return lista;
    }

    public void aplicarPremio(ItemRuleta premio) {
        if (premio == null) return;
        if (cajasDisponibles > 0) {
            cajasDisponibles--;
        }
        if (premio.indiceCuchillo >= 0 && premio.indiceCuchillo < cuchillosDesbloqueados.length) {
            cuchillosDesbloqueados[premio.indiceCuchillo] = true;
        } else if (premio.indiceArma >= 0 && premio.indiceArma < skinsArmaDesbloqueadas.length
                && premio.indiceSkin >= 0 && premio.indiceSkin < skinsArmaDesbloqueadas[premio.indiceArma].length) {
            skinsArmaDesbloqueadas[premio.indiceArma][premio.indiceSkin] = true;
        }
        historialPremios.add(0, "[" + premio.rareza.nombre.split(" ")[0] + "] " + premio.nombreArma + " | " + premio.nombreSkin);
        if (historialPremios.size() > 8) {
            historialPremios.remove(historialPremios.size() - 1);
        }
        guardar();
    }

    private ItemRuleta generarItemAleatorio() {
        float r = ThreadLocalRandom.current().nextFloat() * 100f;
        Rareza rareza;
        if (r < 0.26f) {
            rareza = Rareza.DORADO;
        } else if (r < 0.90f) {
            rareza = Rareza.ENCUBIERTO;
        } else if (r < 4.10f) {
            rareza = Rareza.CLASIFICADO;
        } else if (r < 20.08f) {
            rareza = Rareza.RESTRINGIDO;
        } else {
            rareza = Rareza.MIL_SPEC;
        }

        if (rareza == Rareza.DORADO) {
            int cuch = 1 + ThreadLocalRandom.current().nextInt(Math.max(1, InventarioJugador.NOMBRES_CUCHILLOS.length - 1));
            String nomCuch = InventarioJugador.NOMBRES_CUCHILLOS[cuch];
            return new ItemRuleta("Fade / Doppler", nomCuch, ConstantesJuego.INDICE_CUCHILLO, 1, cuch, rareza);
        }

        int idxArma;
        int idxSkin;
        if (rareza == Rareza.ENCUBIERTO) {
            // Armas estrella CS2 para Encubierto (AK, AWP, M4, Deagle)
            int[] poolTop = {
                Arsenal.buscarIndicePorNombre("ak-47"),
                Arsenal.buscarIndicePorNombre("awp"),
                Arsenal.buscarIndicePorNombre("m4a4"),
                Arsenal.buscarIndicePorNombre("m4a1-s"),
                Arsenal.buscarIndicePorNombre("desert eagle")
            };
            int cand = poolTop[ThreadLocalRandom.current().nextInt(poolTop.length)];
            idxArma = (cand >= 0) ? cand : ThreadLocalRandom.current().nextInt(Arsenal.ARSENAL.length);
            idxSkin = ThreadLocalRandom.current().nextBoolean() ? 6 : 5; // Dorado o Printstream
        } else if (rareza == Rareza.CLASIFICADO) {
            idxArma = ThreadLocalRandom.current().nextInt(Arsenal.ARSENAL.length);
            idxSkin = ThreadLocalRandom.current().nextBoolean() ? 4 : 2; // Hiperbestia o Asiimov
        } else if (rareza == Rareza.RESTRINGIDO) {
            idxArma = ThreadLocalRandom.current().nextInt(Arsenal.ARSENAL.length);
            idxSkin = ThreadLocalRandom.current().nextBoolean() ? 3 : 1; // Linea Roja o Fade
        } else {
            idxArma = ThreadLocalRandom.current().nextInt(Arsenal.ARSENAL.length);
            idxSkin = 1 + ThreadLocalRandom.current().nextInt(3); // 1, 2, 3
        }

        idxSkin = Math.max(1, Math.min(InventarioJugador.NOMBRES_SKINS.length - 1, idxSkin));
        String nomArma = Arsenal.ARSENAL[idxArma].nombre;
        String nomSkin = InventarioJugador.NOMBRES_SKINS[idxSkin];
        return new ItemRuleta(nomSkin, nomArma, idxArma, idxSkin, -1, rareza);
    }

    public void cargar() {
        File f = new File(ARCHIVO_CAJAS);
        if (!f.exists()) return;
        Properties p = new Properties();
        try (FileInputStream fis = new FileInputStream(f)) {
            p.load(fis);
            cajasDisponibles = Math.max(0, Integer.parseInt(p.getProperty("cajas", "2")));
            ultimoNivelRecompensado = Math.max(1, Integer.parseInt(p.getProperty("nivel", "1")));
            for (int a = 0; a < skinsArmaDesbloqueadas.length; a++) {
                for (int s = 1; s < skinsArmaDesbloqueadas[a].length; s++) {
                    boolean legacy = Boolean.parseBoolean(p.getProperty("skin." + s, "false"));
                    boolean perWeapon = Boolean.parseBoolean(p.getProperty("wskin." + a + "." + s, "false"));
                    skinsArmaDesbloqueadas[a][s] = legacy || perWeapon;
                }
            }
            for (int i = 1; i < cuchillosDesbloqueados.length; i++) {
                cuchillosDesbloqueados[i] = Boolean.parseBoolean(p.getProperty("cuchillo." + i, "false"));
            }
        } catch (Exception ignored) {
        }
    }

    public void guardar() {
        Properties p = new Properties();
        p.setProperty("cajas", String.valueOf(cajasDisponibles));
        p.setProperty("nivel", String.valueOf(ultimoNivelRecompensado));
        for (int a = 0; a < skinsArmaDesbloqueadas.length; a++) {
            for (int s = 1; s < skinsArmaDesbloqueadas[a].length; s++) {
                if (skinsArmaDesbloqueadas[a][s]) {
                    p.setProperty("wskin." + a + "." + s, "true");
                }
            }
        }
        for (int i = 1; i < cuchillosDesbloqueados.length; i++) {
            p.setProperty("cuchillo." + i, String.valueOf(cuchillosDesbloqueados[i]));
        }
        final Properties copia = p;
        MotorHilosCS.ejecutarIO(() -> {
            try (FileOutputStream fos = new FileOutputStream(ARCHIVO_CAJAS)) {
                copia.store(fos, "Cajas y Skins CS2");
            } catch (Exception ignored) {
            }
        });
    }
}
