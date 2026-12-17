package com.mijuego;

import java.util.prefs.Preferences;
import com.jme3.math.ColorRGBA;

public class SistemaProgresion {

    public static class ResultadoXP {
        public final int xpGanada;
        public final boolean subioNivel;
        public final int nivelActual;
        public final String desbloqueoNuevo;

        public ResultadoXP(int xpGanada, boolean subioNivel, int nivelActual, String desbloqueoNuevo) {
            this.xpGanada = xpGanada;
            this.subioNivel = subioNivel;
            this.nivelActual = nivelActual;
            this.desbloqueoNuevo = desbloqueoNuevo;
        }
    }

    public static class ResultadoFinPartida {
        public final boolean victoria;
        public final boolean esCompetitivo;
        public final int xpGanada;
        public final boolean subioNivel;
        public final int nivelActual;
        public final String desbloqueoNuevo;
        public final int cambioPuntosRP;
        public final int puntosRPActuales;
        public final String rangoAnterior;
        public final String rangoActual;
        public final boolean ascendioRango;
        public final boolean descendioRango;

        public ResultadoFinPartida(boolean victoria, boolean esCompetitivo, int xpGanada, boolean subioNivel,
                                   int nivelActual, String desbloqueoNuevo, int cambioPuntosRP,
                                   int puntosRPActuales, String rangoAnterior, String rangoActual,
                                   boolean ascendioRango, boolean descendioRango) {
            this.victoria = victoria;
            this.esCompetitivo = esCompetitivo;
            this.xpGanada = xpGanada;
            this.subioNivel = subioNivel;
            this.nivelActual = nivelActual;
            this.desbloqueoNuevo = desbloqueoNuevo;
            this.cambioPuntosRP = cambioPuntosRP;
            this.puntosRPActuales = puntosRPActuales;
            this.rangoAnterior = rangoAnterior;
            this.rangoActual = rangoActual;
            this.ascendioRango = ascendioRango;
            this.descendioRango = descendioRango;
        }
    }

    private static final int NIVEL_MAXIMO = 99;
    private static final int XP_MAXIMA = 50_000_000;
    private static final int RP_MAXIMO = 10_000;

    private static final String[] RANGOS_NIVEL = {
        "RECLUTA",
        "SOLDADO",
        "CABO TACTICO",
        "SARGENTO",
        "TENIENTE",
        "CAPITAN",
        "COMANDANTE",
        "ELITE OPERATIVA",
        "MAESTRO DE ARMAS",
        "VETERANO"
    };

    private static final String[] RECOMPENSAS_NIVEL = {
        "Equipamiento Base",
        "Skin Camuflaje Urbano",
        "Cuchillo Tactico",
        "Skin Tigre Dorado",
        "Cuchillo Karambit",
        "Skin Cobalto Neon",
        "Cuchillo Mariposa",
        "Skin Carmesi Real",
        "Skin Asiimov Tactic",
        "Acabado Titanio Supremo"
    };

    private static final String[] RANGOS_COMPETITIVOS = {
        "HIERRO I",
        "HIERRO II",
        "BRONCE I",
        "BRONCE II",
        "PLATA I",
        "PLATA II",
        "ORO I",
        "ORO II",
        "PLATINO I",
        "PLATINO II",
        "DIAMANTE I",
        "DIAMANTE II",
        "MAESTRO",
        "LEYENDA GLOBAL"
    };

    private static final int[] UMBRALES_RP = {
        0, 200, 400, 600, 800, 1000, 1200, 1450, 1700, 2000, 2300, 2650, 3000, 3500
    };

    private final Preferences prefs;
    private int xpTotal;
    private int nivel;
    private int puntosRP;
    private int partidasCompetitivas;
    private int victoriasCompetitivas;
    private ResultadoFinPartida ultimoResultadoPartida;

    public SistemaProgresion() {
        this.prefs = Preferences.userNodeForPackage(SistemaProgresion.class);
        this.xpTotal = clampInt(prefs.getInt("xp_total", 0), 0, XP_MAXIMA);
        this.nivel = calcularNivelDesdeXP(this.xpTotal);
        this.puntosRP = clampInt(prefs.getInt("puntos_competitivo", 0), 0, RP_MAXIMO);
        this.partidasCompetitivas = Math.max(0, prefs.getInt("partidas_comp", 0));
        this.victoriasCompetitivas = Math.max(0, prefs.getInt("victorias_comp", 0));
    }

    private void guardarPrefs() {
        try {
            prefs.flush();
        } catch (Exception ignored) {
        }
    }

    private static int clampInt(int valor, int min, int max) {
        return Math.max(min, Math.min(max, valor));
    }

    public int getXpTotal() {
        return xpTotal;
    }

    public int getNivel() {
        return nivel;
    }

    public String getNombreRango() {
        int idx = Math.min(RANGOS_NIVEL.length - 1, Math.max(0, (nivel - 1) / 2));
        return RANGOS_NIVEL[idx];
    }

    public int getXpNivelActual() {
        int baseNivel = xpParaNivel(nivel);
        return Math.max(0, xpTotal - baseNivel);
    }

    public int getXpNecesariaSiguienteNivel() {
        return Math.max(1, xpParaNivel(nivel + 1) - xpParaNivel(nivel));
    }

    public float getProgresoNivel() {
        int nec = getXpNecesariaSiguienteNivel();
        return Math.min(1f, Math.max(0f, (float) getXpNivelActual() / (float) nec));
    }

    public int getSkinDesbloqueadaMaxima() {
        return Math.min(4, Math.max(0, (nivel - 1) / 2));
    }

    public int getCuchilloDesbloqueadoMaximo() {
        int totalCuchillos = InventarioJugador.NOMBRES_CUCHILLOS.length;
        return Math.min(totalCuchillos - 1, Math.max(0, (nivel - 1) / 2));
    }

    public ResultadoXP otorgarXP(int cantidad) {
        if (cantidad <= 0) {
            return new ResultadoXP(0, false, nivel, null);
        }
        int nivelAnterior = nivel;
        xpTotal = clampInt(xpTotal + cantidad, 0, XP_MAXIMA);
        nivel = calcularNivelDesdeXP(xpTotal);
        prefs.putInt("xp_total", xpTotal);
        guardarPrefs();

        boolean subio = nivel > nivelAnterior;
        String desbloqueo = null;
        if (subio) {
            int idxRec = Math.min(RECOMPENSAS_NIVEL.length - 1, nivel - 1);
            desbloqueo = RECOMPENSAS_NIVEL[idxRec];
        }
        return new ResultadoXP(cantidad, subio, nivel, desbloqueo);
    }

    public int getPuntosRP() {
        return puntosRP;
    }

    public int getIndiceRangoCompetitivo() {
        int idx = 0;
        for (int i = 0; i < UMBRALES_RP.length; i++) {
            if (puntosRP >= UMBRALES_RP[i]) {
                idx = i;
            } else {
                break;
            }
        }
        return idx;
    }

    public String getNombreRangoCompetitivo() {
        return RANGOS_COMPETITIVOS[getIndiceRangoCompetitivo()];
    }

    public int getPuntosSiguienteRango() {
        int idx = getIndiceRangoCompetitivo();
        if (idx >= UMBRALES_RP.length - 1) {
            return UMBRALES_RP[UMBRALES_RP.length - 1];
        }
        return UMBRALES_RP[idx + 1];
    }

    public float getProgresoRangoCompetitivo() {
        int idx = getIndiceRangoCompetitivo();
        if (idx >= UMBRALES_RP.length - 1) {
            return 1f;
        }
        int min = UMBRALES_RP[idx];
        int max = UMBRALES_RP[idx + 1];
        if (max <= min) {
            return 1f;
        }
        return Math.min(1f, Math.max(0f, (float) (puntosRP - min) / (float) (max - min)));
    }

    public ColorRGBA getColorRangoCompetitivo() {
        int idx = getIndiceRangoCompetitivo();
        if (idx <= 1) return new ColorRGBA(0.62f, 0.65f, 0.70f, 1f);
        if (idx <= 3) return new ColorRGBA(0.80f, 0.52f, 0.30f, 1f);
        if (idx <= 5) return new ColorRGBA(0.82f, 0.88f, 0.94f, 1f);
        if (idx <= 7) return new ColorRGBA(1.00f, 0.82f, 0.22f, 1f);
        if (idx <= 9) return new ColorRGBA(0.22f, 0.88f, 0.95f, 1f);
        if (idx <= 11) return new ColorRGBA(0.38f, 0.58f, 1.00f, 1f);
        if (idx == 12) return new ColorRGBA(0.78f, 0.40f, 1.00f, 1f);
        return new ColorRGBA(1.00f, 0.30f, 0.30f, 1f);
    }

    public int getPartidasCompetitivas() {
        return partidasCompetitivas;
    }

    public int getVictoriasCompetitivas() {
        return victoriasCompetitivas;
    }

    public ResultadoFinPartida registrarFinPartida(boolean victoria, boolean esCompetitivo,
                                                   int bajas, int muertes, int headshots,
                                                   int bajasCuchillo, int objetivosBomba, int rondasGanadas) {
        int xpCalculada = victoria ? 320 : 140;
        xpCalculada += Math.max(0, bajas) * 35;
        xpCalculada += Math.max(0, headshots) * 20;
        xpCalculada += Math.max(0, bajasCuchillo) * 40;
        xpCalculada += Math.max(0, objetivosBomba) * 60;
        xpCalculada += Math.max(0, rondasGanadas) * 25;
        if (esCompetitivo) {
            xpCalculada = Math.round(xpCalculada * 1.25f);
        }

        ResultadoXP resXP = otorgarXP(xpCalculada);

        int cambioRP = 0;
        String rangoAntes = getNombreRangoCompetitivo();
        int idxRangoAntes = getIndiceRangoCompetitivo();

        if (esCompetitivo) {
            partidasCompetitivas++;
            if (victoria) {
                victoriasCompetitivas++;
            }
            prefs.putInt("partidas_comp", partidasCompetitivas);
            prefs.putInt("victorias_comp", victoriasCompetitivas);

            int diferenciaKD = bajas - muertes;
            if (victoria) {
                cambioRP = 26 + clampInt(diferenciaKD * 2, -4, 18) + clampInt(objetivosBomba * 3, 0, 10);
                cambioRP = clampInt(cambioRP, 18, 55);
            } else {
                cambioRP = -24 + clampInt(diferenciaKD * 2, -8, 12) + clampInt(objetivosBomba * 2, 0, 6);
                cambioRP = clampInt(cambioRP, -34, -10);
            }

            puntosRP = clampInt(puntosRP + cambioRP, 0, RP_MAXIMO);
            prefs.putInt("puntos_competitivo", puntosRP);
            guardarPrefs();
        }

        int idxRangoDespues = getIndiceRangoCompetitivo();
        String rangoDespues = getNombreRangoCompetitivo();
        boolean ascendio = esCompetitivo && (idxRangoDespues > idxRangoAntes);
        boolean descendio = esCompetitivo && (idxRangoDespues < idxRangoAntes);

        ultimoResultadoPartida = new ResultadoFinPartida(
            victoria, esCompetitivo, resXP.xpGanada, resXP.subioNivel, resXP.nivelActual,
            resXP.desbloqueoNuevo, cambioRP, puntosRP, rangoAntes, rangoDespues, ascendio, descendio
        );
        return ultimoResultadoPartida;
    }

    public ResultadoFinPartida getUltimoResultadoPartida() {
        return ultimoResultadoPartida;
    }

    public void limpiarUltimoResultadoPartida() {
        ultimoResultadoPartida = null;
    }

    private int xpParaNivel(int n) {
        if (n <= 1) {
            return 0;
        }
        int lvl = n - 1;
        return lvl * 250 + (lvl * (lvl - 1) * 40);
    }

    private int calcularNivelDesdeXP(int xp) {
        int n = 1;
        while (n < NIVEL_MAXIMO && xp >= xpParaNivel(n + 1)) {
            n++;
        }
        return n;
    }
}