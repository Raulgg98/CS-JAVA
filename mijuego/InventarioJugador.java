package com.mijuego;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

public class InventarioJugador {

    public static final String[] NOMBRES_CUCHILLOS = {
        "Cuchillo Tactico",
        "Bayoneta M9",
        "Karambit",
        "Cuchillo Mariposa"
    };

    public static final String[] NOMBRES_SKINS = {
        "Estandar",
        "Degradado (Fade)",
        "Asiimov",
        "Linea Roja",
        "Hiperbestia",
        "Printstream",
        "Dorado"
    };

    private static final String ARCHIVO_GUARDADO = "inventario_cs.properties";

    private int pistolaInicialT = Arsenal.buscarIndicePorNombre("Glock-18");
    private int pistolaInicialCT = Arsenal.buscarIndicePorNombre("USP-S");
    private int armaFavoritaT = Arsenal.buscarIndicePorNombre("AK-47");
    private int armaFavoritaCT = Arsenal.buscarIndicePorNombre("M4A1-S");
    private int cuchilloEquipado = 0;  // 0..3

    private final int[] skinPorArma = new int[Arsenal.ARSENAL.length];
    private int skinCuchillo = 0;

    public InventarioJugador() {
        cargar();
    }

    public int getPistolaInicial(int equipo) {
        return (equipo == ConstantesJuego.EQUIPO_TERRORISTA) ? pistolaInicialT : pistolaInicialCT;
    }

    public void setPistolaInicial(int equipo, int indiceArma) {
        if (indiceArma < 0 || indiceArma >= Arsenal.ARSENAL.length || Arsenal.ARSENAL[indiceArma].categoria != 0) {
            return;
        }
        if (equipo == ConstantesJuego.EQUIPO_TERRORISTA) {
            pistolaInicialT = indiceArma;
        } else {
            pistolaInicialCT = indiceArma;
        }
        guardar();
    }

    public int getArmaFavorita(int equipo) {
        return (equipo == ConstantesJuego.EQUIPO_TERRORISTA) ? armaFavoritaT : armaFavoritaCT;
    }

    public void setArmaFavorita(int equipo, int indiceArma) {
        if (indiceArma < 0 || indiceArma >= Arsenal.ARSENAL.length || Arsenal.ARSENAL[indiceArma].categoria == 0) {
            return;
        }
        if (equipo == ConstantesJuego.EQUIPO_TERRORISTA) {
            armaFavoritaT = indiceArma;
        } else {
            armaFavoritaCT = indiceArma;
        }
        guardar();
    }

    public int getCuchilloEquipado() {
        return cuchilloEquipado;
    }

    public void setCuchilloEquipado(int cuchilloEquipado) {
        this.cuchilloEquipado = Math.max(0, Math.min(NOMBRES_CUCHILLOS.length - 1, cuchilloEquipado));
        guardar();
    }

    public int getSkinArma(int indiceArma) {
        if (indiceArma == ConstantesJuego.INDICE_CUCHILLO) {
            return skinCuchillo;
        }
        if (indiceArma >= 0 && indiceArma < skinPorArma.length) {
            return skinPorArma[indiceArma];
        }
        return 0;
    }

    public void setSkinArma(int indiceArma, int indiceSkin) {
        int skinValida = Math.max(0, Math.min(NOMBRES_SKINS.length - 1, indiceSkin));
        if (indiceArma == ConstantesJuego.INDICE_CUCHILLO) {
            skinCuchillo = skinValida;
        } else if (indiceArma >= 0 && indiceArma < skinPorArma.length) {
            skinPorArma[indiceArma] = skinValida;
        }
        guardar();
    }

    public void siguienteSkin(int indiceArma) {
        int actual = getSkinArma(indiceArma);
        setSkinArma(indiceArma, (actual + 1) % NOMBRES_SKINS.length);
    }

    public void guardar() {
        Properties props = new Properties();
        props.setProperty("pistolaT", String.valueOf(pistolaInicialT));
        props.setProperty("pistolaCT", String.valueOf(pistolaInicialCT));
        props.setProperty("favoritaT", String.valueOf(armaFavoritaT));
        props.setProperty("favoritaCT", String.valueOf(armaFavoritaCT));
        props.setProperty("cuchillo", String.valueOf(cuchilloEquipado));
        props.setProperty("skinCuchillo", String.valueOf(skinCuchillo));
        for (int i = 0; i < skinPorArma.length; i++) {
            props.setProperty("skinArma_" + i, String.valueOf(skinPorArma[i]));
        }
        final Properties copia = props;
        MotorHilosCS.ejecutarIO(() -> {
            try (FileOutputStream out = new FileOutputStream(ARCHIVO_GUARDADO)) {
                copia.store(out, "Inventario y Loadout CS");
            } catch (Exception ignored) {
            }
        });
    }

    public void cargar() {
        File f = new File(ARCHIVO_GUARDADO);
        if (!f.exists()) {
            return;
        }
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream(f)) {
            props.load(in);
            int defPistT = Arsenal.buscarIndicePorNombre("Glock-18");
            int defPistCT = Arsenal.buscarIndicePorNombre("USP-S");
            int defFavT = Arsenal.buscarIndicePorNombre("AK-47");
            int defFavCT = Arsenal.buscarIndicePorNombre("M4A1-S");
            pistolaInicialT = validarIndiceCategoria(leerEntero(props, "pistolaT", defPistT), 0, defPistT);
            pistolaInicialCT = validarIndiceCategoria(leerEntero(props, "pistolaCT", defPistCT), 0, defPistCT);
            armaFavoritaT = validarIndiceNoPistola(leerEntero(props, "favoritaT", defFavT), defFavT);
            armaFavoritaCT = validarIndiceNoPistola(leerEntero(props, "favoritaCT", defFavCT), defFavCT);
            cuchilloEquipado = leerEntero(props, "cuchillo", 0);
            skinCuchillo = leerEntero(props, "skinCuchillo", 0);
            for (int i = 0; i < skinPorArma.length; i++) {
                skinPorArma[i] = leerEntero(props, "skinArma_" + i, 0);
            }
        } catch (Exception ignored) {
        }
    }

    private int leerEntero(Properties props, String clave, int defecto) {
        try {
            return Integer.parseInt(props.getProperty(clave, String.valueOf(defecto)));
        } catch (NumberFormatException e) {
            return defecto;
        }
    }

    private int validarIndiceCategoria(int idx, int categoria, int defecto) {
        if (idx >= 0 && idx < Arsenal.ARSENAL.length && Arsenal.ARSENAL[idx] != null && Arsenal.ARSENAL[idx].categoria == categoria) {
            return idx;
        }
        return (defecto >= 0 && defecto < Arsenal.ARSENAL.length) ? defecto : 0;
    }

    private int validarIndiceNoPistola(int idx, int defecto) {
        if (idx >= 0 && idx < Arsenal.ARSENAL.length && Arsenal.ARSENAL[idx] != null && Arsenal.ARSENAL[idx].categoria > 0) {
            return idx;
        }
        return (defecto >= 0 && defecto < Arsenal.ARSENAL.length) ? defecto : 0;
    }
}