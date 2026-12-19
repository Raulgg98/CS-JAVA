package com.mijuego;

public final class GestorEconomiaCS {

    public static final int DINERO_INICIAL_RONDA_PISTOLAS = 800;
    public static final int TOPE_DINERO_COMPETITIVO = 16000;
    public static final int TOPE_DINERO_CASUAL = 10000;

    public static final int RECOMPENSA_VICTORIA_ESTANDAR = 3250;
    public static final int RECOMPENSA_VICTORIA_OBJETIVO_C4 = 3500;
    public static final int BONO_PLANTE_C4_EQUIPO = 800;
    public static final int RECOMPENSA_ACCION_C4_JUGADOR = 300;

    // Escalón de loss bonus (0 = primer escalón $1400 ... 4 = tope $3400)
    private static final int[] ESCALONES_LOSS_BONUS = {1400, 1900, 2400, 2900, 3400};

    private int escalonLossT = 0;
    private int escalonLossCT = 0;
    private String ultimoResumenT = "Ronda de pistolas ($800)";
    private String ultimoResumenCT = "Ronda de pistolas ($800)";

    public void reiniciarPartida() {
        escalonLossT = 0;
        escalonLossCT = 0;
        ultimoResumenT = "Inicio de partida ($800)";
        ultimoResumenCT = "Inicio de partida ($800)";
    }

    public void reiniciarMitad() {
        escalonLossT = 1; // Empieza cerca de $1,900 en cambio de bando como en CS2
        escalonLossCT = 1;
        ultimoResumenT = "Cambio de bando ($800)";
        ultimoResumenCT = "Cambio de bando ($800)";
    }

    public int getLossBonusActual(int equipo) {
        int idx = (equipo == ConstantesJuego.EQUIPO_TERRORISTA) ? escalonLossT : escalonLossCT;
        idx = Math.max(0, Math.min(ESCALONES_LOSS_BONUS.length - 1, idx));
        return ESCALONES_LOSS_BONUS[idx];
    }

    public String getUltimoResumen(int equipo) {
        return (equipo == ConstantesJuego.EQUIPO_TERRORISTA) ? ultimoResumenT : ultimoResumenCT;
    }

    public int calcularPagoFinRonda(
            int equipo,
            boolean ganoRonda,
            boolean victoriaPorObjetivoC4,
            boolean bombaPlantadaEnRonda,
            boolean terroristaSobrevivioSinPlantar,
            boolean esCompetitivo) {

        int tope = esCompetitivo ? TOPE_DINERO_COMPETITIVO : TOPE_DINERO_CASUAL;
        boolean esT = (equipo == ConstantesJuego.EQUIPO_TERRORISTA);

        if (ganoRonda) {
            if (esT) {
                escalonLossT = Math.max(0, escalonLossT - 1);
            } else {
                escalonLossCT = Math.max(0, escalonLossCT - 1);
            }
            int pago = victoriaPorObjetivoC4 ? RECOMPENSA_VICTORIA_OBJETIVO_C4 : RECOMPENSA_VICTORIA_ESTANDAR;
            String det = "Victoria +$" + pago;
            if (esT) ultimoResumenT = det;
            else ultimoResumenCT = det;
            return Math.min(tope, pago);
        }

        // Derrota: si es T y quedó vivo sin plantar al acabarse el tiempo, no cobra loss bonus
        if (esT && terroristaSobrevivioSinPlantar && !bombaPlantadaEnRonda) {
            escalonLossT = Math.min(ESCALONES_LOSS_BONUS.length - 1, escalonLossT + 1);
            ultimoResumenT = "Derrota sin plantar con T vivo ($0)";
            return 0;
        }

        int bonusActual = getLossBonusActual(equipo);
        int extraPlante = (esT && bombaPlantadaEnRonda) ? BONO_PLANTE_C4_EQUIPO : 0;
        int total = bonusActual + extraPlante;

        if (esT) {
            escalonLossT = Math.min(ESCALONES_LOSS_BONUS.length - 1, escalonLossT + 1);
            ultimoResumenT = "Derrota: Loss Bonus $" + bonusActual + (extraPlante > 0 ? " + Plante $" + extraPlante : "");
        } else {
            escalonLossCT = Math.min(ESCALONES_LOSS_BONUS.length - 1, escalonLossCT + 1);
            ultimoResumenCT = "Derrota: Loss Bonus $" + bonusActual;
        }

        return Math.min(tope, total);
    }
}
