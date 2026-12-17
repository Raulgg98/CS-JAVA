package com.mijuego;

import com.jme3.math.Vector3f;

public class GestorRondas {

    public enum EstadoRonda {
        FASE_COMPRA,
        EN_CURSO,
        FIN_RONDA
    }

    public interface EventosRondaListener {
        void alIniciarRonda(int numeroRonda, float duracionCompra);
        void alComenzarCombate(int numeroRonda);
        void alPlantarBomba(String sitio, Vector3f posicion);
        void alDetonarBomba(Vector3f posicion);
        void alTerminarRonda(int equipoGanador, String motivo, int recompensaJugador);
        void alTerminarPartida(int equipoCampeon, String resumenCampeon);
    }

    public static final int RONDAS_PARA_GANAR = 8;
    public static final int RONDAS_PARA_GANAR_COMPETITIVO = 13; // Formato CS2 MR12 (primero a 13)
    public static final int BAJAS_OBJETIVO_TDM = 40;
    public static final int BAJAS_OBJETIVO_FFA = 30;

    public static final float DURACION_COMPRA = 8.0f;
    public static final float DURACION_VENTANA_COMPRA_EXTRA = 15.0f;
    public static final float DURACION_COMBATE = 115.0f; // 1:55 oficial CS
    public static final float DURACION_ARCADE = 360.0f;
    public static final float DURACION_FIN_RONDA = 4.0f;

    // Valores oficiales de Economía Counter-Strike
    public static final int DINERO_RONDA_PISTOLAS = 800;
    public static final int DINERO_MAXIMO_CS = 16000;
    public static final int RECOMPENSA_VICTORIA_RONDA = 3250;
    public static final int RECOMPENSA_VICTORIA_OBJETIVO = 3500; // Detonación o desactivación C4
    public static final int RECOMPENSA_DERROTA_RONDA = 1400;   // Base de racha de derrotas ($1400 -> $3400)
    public static final int INCREMENTO_RACHA_DERROTA = 500;
    public static final int BONUS_PLANTAR_C4_EQUIPO = 800;
    public static final int RECOMPENSA_PLANTAR_O_DESACTIVAR_INDIVIDUAL = 300;

    private final EventosRondaListener listener;

    private int modoJuego = ConfiguracionPartida.MODO_BOMBA;
    private int rondaActual = 1;
    private int puntosT = 0;
    private int puntosCT = 0;
    private int bajasEquipoT = 0;
    private int bajasEquipoCT = 0;

    // Estado económico CS por equipo
    private int rachaDerrotasT = 0;
    private int rachaDerrotasCT = 0;
    private int ultimaRecompensaT = DINERO_RONDA_PISTOLAS;
    private int ultimaRecompensaCT = DINERO_RONDA_PISTOLAS;
    private String ultimoConceptoEconomiaT = "Ronda de Pistolas ($800)";
    private String ultimoConceptoEconomiaCT = "Ronda de Pistolas ($800)";

    private EstadoRonda estado = EstadoRonda.FASE_COMPRA;
    private float tiempoRestante = DURACION_COMPRA;
    private float tiempoTranscurridoCombate = 0f;
    private boolean partidaFinalizada = false;
    private boolean eventoFinPartidaEmitido = false;

    private boolean bombaPlantada = false;
    private boolean bombaFuePlantadaEnRonda = false;
    private String sitioPlantado = null;
    private Vector3f posBombaPlantada = null;
    private float tiempoBombaRestante = 0f;

    public GestorRondas(EventosRondaListener listener) {
        this.listener = listener;
    }

    public void iniciarPartida(int modoJuego) {
        this.modoJuego = modoJuego;
        rondaActual = 1;
        puntosT = 0;
        puntosCT = 0;
        bajasEquipoT = 0;
        bajasEquipoCT = 0;
        rachaDerrotasT = 0;
        rachaDerrotasCT = 0;
        ultimaRecompensaT = DINERO_RONDA_PISTOLAS;
        ultimaRecompensaCT = DINERO_RONDA_PISTOLAS;
        ultimoConceptoEconomiaT = "Ronda de Pistolas ($800)";
        ultimoConceptoEconomiaCT = "Ronda de Pistolas ($800)";
        partidaFinalizada = false;
        eventoFinPartidaEmitido = false;
        iniciarNuevaRonda();
    }

    private boolean esModoBomba() {
        return modoJuego == ConfiguracionPartida.MODO_BOMBA
            || modoJuego == ConfiguracionPartida.MODO_COMPETITIVO;
    }

    public int getRondasObjetivo() {
        return (modoJuego == ConfiguracionPartida.MODO_COMPETITIVO)
            ? RONDAS_PARA_GANAR_COMPETITIVO
            : RONDAS_PARA_GANAR;
    }

    public boolean esRondaDePistolas() {
        if (!esModoBomba()) return false;
        int mitad = getRondasObjetivo() - 1;
        return rondaActual == 1 || rondaActual == (mitad + 1);
    }

    public boolean esCambioDeBando() {
        if (!esModoBomba()) return false;
        int mitad = getRondasObjetivo() - 1;
        return rondaActual == (mitad + 1);
    }

    public boolean puedeComprarAhora() {
        if (!esModoBomba()) return true;
        if (estado == EstadoRonda.FASE_COMPRA) return true;
        return estado == EstadoRonda.EN_CURSO && tiempoTranscurridoCombate <= DURACION_VENTANA_COMPRA_EXTRA;
    }

    public void iniciarNuevaRonda() {
        bombaPlantada = false;
        bombaFuePlantadaEnRonda = false;
        sitioPlantado = null;
        posBombaPlantada = null;
        tiempoBombaRestante = 0f;
        tiempoTranscurridoCombate = 0f;

        if (esCambioDeBando()) {
            rachaDerrotasT = 0;
            rachaDerrotasCT = 0;
        }

        if (esModoBomba()) {
            estado = EstadoRonda.FASE_COMPRA;
            tiempoRestante = DURACION_COMPRA;
            if (listener != null) {
                listener.alIniciarRonda(rondaActual, DURACION_COMPRA);
            }
        } else {
            estado = EstadoRonda.EN_CURSO;
            tiempoRestante = DURACION_ARCADE;
            if (listener != null) {
                listener.alIniciarRonda(rondaActual, 0f);
                listener.alComenzarCombate(rondaActual);
            }
        }
    }

    public void registrarBajaEquipo(int equipoAtacante) {
        if (estado != EstadoRonda.EN_CURSO || partidaFinalizada) return;
        if (equipoAtacante == ConstantesJuego.EQUIPO_TERRORISTA) {
            bajasEquipoT++;
        } else {
            bajasEquipoCT++;
        }
    }

    public void plantarBomba(String sitio, Vector3f posicion) {
        if (!esModoBomba() || estado != EstadoRonda.EN_CURSO || bombaPlantada || partidaFinalizada) {
            return;
        }
        bombaPlantada = true;
        bombaFuePlantadaEnRonda = true;
        sitioPlantado = sitio;
        posBombaPlantada = (posicion != null) ? posicion.clone() : Vector3f.ZERO.clone();
        tiempoBombaRestante = ConstantesJuego.TIEMPO_DETONACION_C4;
        if (listener != null) {
            listener.alPlantarBomba(sitio, posBombaPlantada);
        }
    }

    public void desactivarBomba(int equipoActor) {
        if (!esModoBomba() || estado != EstadoRonda.EN_CURSO || !bombaPlantada || partidaFinalizada) {
            return;
        }
        bombaPlantada = false;
        declararFinRonda(ConstantesJuego.EQUIPO_ANTITERRORISTA, "BOMBA C4 DESACTIVADA", equipoActor);
    }

    public void declararVictoriaArcade(int equipoGanador, String descripcionCampeon) {
        if (partidaFinalizada || estado == EstadoRonda.FIN_RONDA) return;
        estado = EstadoRonda.FIN_RONDA;
        tiempoRestante = DURACION_FIN_RONDA;
        partidaFinalizada = true;
        if (!eventoFinPartidaEmitido && listener != null) {
            eventoFinPartidaEmitido = true;
            listener.alTerminarPartida(equipoGanador, descripcionCampeon);
        }
    }

    public void actualizar(float tpf, int vivosT, int vivosCT, int totalT, int totalCT,
                           int equipoJugador, int maxBajasFFA, String liderFFA) {
        if (partidaFinalizada) {
            return;
        }

        tiempoRestante -= tpf;

        if (estado == EstadoRonda.FASE_COMPRA) {
            if (tiempoRestante <= 0f) {
                estado = EstadoRonda.EN_CURSO;
                tiempoRestante = DURACION_COMBATE;
                tiempoTranscurridoCombate = 0f;
                if (listener != null) {
                    listener.alComenzarCombate(rondaActual);
                }
            }
        } else if (estado == EstadoRonda.EN_CURSO) {
            tiempoTranscurridoCombate += tpf;

            if (esModoBomba()) {
                if (bombaPlantada) {
                    tiempoBombaRestante -= tpf;
                    if (tiempoBombaRestante <= 0f) {
                        Vector3f posExplosion = (posBombaPlantada != null)
                            ? posBombaPlantada.clone()
                            : Vector3f.ZERO.clone();
                        bombaPlantada = false;
                        if (listener != null) {
                            listener.alDetonarBomba(posExplosion);
                        }
                        declararFinRonda(ConstantesJuego.EQUIPO_TERRORISTA, "OBJETIVO C4 DETONADO", equipoJugador);
                        return;
                    }
                }
                if (totalT > 0 && vivosT <= 0 && !bombaPlantada) {
                    declararFinRonda(ConstantesJuego.EQUIPO_ANTITERRORISTA, "TERRORISTAS ELIMINADOS", equipoJugador);
                    return;
                }
                if (totalCT > 0 && vivosCT <= 0) {
                    declararFinRonda(ConstantesJuego.EQUIPO_TERRORISTA, "ANTITERRORISTAS ELIMINADOS", equipoJugador);
                    return;
                }
                if (!bombaPlantada && tiempoRestante <= 0f) {
                    declararFinRonda(ConstantesJuego.EQUIPO_ANTITERRORISTA, "TIEMPO AGOTADO", equipoJugador);
                }
            } else if (modoJuego == ConfiguracionPartida.MODO_DUELO_EQUIPOS) {
                if (bajasEquipoT >= BAJAS_OBJETIVO_TDM) {
                    declararVictoriaArcade(ConstantesJuego.EQUIPO_TERRORISTA, "TERRORISTAS (" + bajasEquipoT + " bajas)");
                } else if (bajasEquipoCT >= BAJAS_OBJETIVO_TDM) {
                    declararVictoriaArcade(ConstantesJuego.EQUIPO_ANTITERRORISTA, "ANTITERRORISTAS (" + bajasEquipoCT + " bajas)");
                } else if (tiempoRestante <= 0f) {
                    int gan = (bajasEquipoT >= bajasEquipoCT) ? ConstantesJuego.EQUIPO_TERRORISTA : ConstantesJuego.EQUIPO_ANTITERRORISTA;
                    declararVictoriaArcade(gan, ConstantesJuego.nombreCompletoEquipo(gan) + " por tiempo");
                }
            } else if (modoJuego == ConfiguracionPartida.MODO_TODOS_CONTRA_TODOS) {
                if (maxBajasFFA >= BAJAS_OBJETIVO_FFA || tiempoRestante <= 0f) {
                    declararVictoriaArcade(-1, liderFFA + " (" + maxBajasFFA + " bajas)");
                }
            } else if (modoJuego == ConfiguracionPartida.MODO_CARRERA_ARMAMENTO) {
                if (tiempoRestante <= 0f) {
                    declararVictoriaArcade(-1, liderFFA + " por tiempo");
                }
            }
        } else if (estado == EstadoRonda.FIN_RONDA) {
            int objetivo = getRondasObjetivo();
            if (esModoBomba() && (puntosT >= objetivo || puntosCT >= objetivo)) {
                partidaFinalizada = true;
                int campeon = (puntosT >= objetivo)
                    ? ConstantesJuego.EQUIPO_TERRORISTA
                    : ConstantesJuego.EQUIPO_ANTITERRORISTA;
                if (!eventoFinPartidaEmitido && listener != null) {
                    eventoFinPartidaEmitido = true;
                    listener.alTerminarPartida(campeon, ConstantesJuego.nombreCompletoEquipo(campeon) + " (" + puntosT + " - " + puntosCT + ")");
                }
                return;
            }

            if (tiempoRestante <= 0f && esModoBomba()) {
                rondaActual++;
                iniciarNuevaRonda();
            }
        }
    }

    public void declararFinRonda(int equipoGanador, String motivo, int equipoJugador) {
        if (estado == EstadoRonda.FIN_RONDA || partidaFinalizada) return;
        estado = EstadoRonda.FIN_RONDA;
        tiempoRestante = DURACION_FIN_RONDA;
        bombaPlantada = false;

        boolean porObjetivoC4 = motivo != null && (motivo.contains("C4") || motivo.contains("DETONADO") || motivo.contains("DESACTIVADA"));
        int premioVictoria = porObjetivoC4 ? RECOMPENSA_VICTORIA_OBJETIVO : RECOMPENSA_VICTORIA_RONDA;

        if (equipoGanador == ConstantesJuego.EQUIPO_TERRORISTA) {
            puntosT++;
            rachaDerrotasT = Math.max(0, rachaDerrotasT - 1);
            int bonusDerrotaCT = getBonusDerrotaActual(ConstantesJuego.EQUIPO_ANTITERRORISTA);
            rachaDerrotasCT = Math.min(4, rachaDerrotasCT + 1);

            ultimaRecompensaT = premioVictoria;
            ultimoConceptoEconomiaT = porObjetivoC4 ? "Detonacion C4 (+$3500)" : "Victoria Ronda (+$3250)";

            ultimaRecompensaCT = bonusDerrotaCT;
            ultimoConceptoEconomiaCT = "Derrota Racha x" + rachaDerrotasCT + " (+$" + bonusDerrotaCT + ")";
        } else {
            puntosCT++;
            rachaDerrotasCT = Math.max(0, rachaDerrotasCT - 1);
            int bonusDerrotaT = getBonusDerrotaActual(ConstantesJuego.EQUIPO_TERRORISTA);
            rachaDerrotasT = Math.min(4, rachaDerrotasT + 1);

            ultimaRecompensaCT = premioVictoria;
            ultimoConceptoEconomiaCT = porObjetivoC4 ? "Desactivacion C4 (+$3500)" : "Victoria Ronda (+$3250)";

            int extraPlantar = bombaFuePlantadaEnRonda ? BONUS_PLANTAR_C4_EQUIPO : 0;
            ultimaRecompensaT = bonusDerrotaT + extraPlantar;
            ultimoConceptoEconomiaT = "Derrota (+$" + bonusDerrotaT + ")" + (extraPlantar > 0 ? " + C4 Plantada (+$800)" : "");
        }

        int recompensa = (equipoJugador == ConstantesJuego.EQUIPO_TERRORISTA) ? ultimaRecompensaT : ultimaRecompensaCT;
        if (listener != null) {
            listener.alTerminarRonda(equipoGanador, motivo, recompensa);
        }
    }

    public int getBonusDerrotaActual(int equipo) {
        int racha = (equipo == ConstantesJuego.EQUIPO_TERRORISTA) ? rachaDerrotasT : rachaDerrotasCT;
        return RECOMPENSA_DERROTA_RONDA + Math.min(4, Math.max(0, racha)) * INCREMENTO_RACHA_DERROTA;
    }

    public int getRachaDerrotas(int equipo) {
        return (equipo == ConstantesJuego.EQUIPO_TERRORISTA) ? rachaDerrotasT : rachaDerrotasCT;
    }

    public int getUltimaRecompensaEquipo(int equipo) {
        return (equipo == ConstantesJuego.EQUIPO_TERRORISTA) ? ultimaRecompensaT : ultimaRecompensaCT;
    }

    public String getUltimoConceptoEconomia(int equipo) {
        return (equipo == ConstantesJuego.EQUIPO_TERRORISTA) ? ultimoConceptoEconomiaT : ultimoConceptoEconomiaCT;
    }

    public int getModoJuego() { return modoJuego; }
    public int getRondaActual() { return rondaActual; }
    public int getPuntosT() { return puntosT; }
    public int getPuntosCT() { return puntosCT; }
    public int getBajasEquipoT() { return bajasEquipoT; }
    public int getBajasEquipoCT() { return bajasEquipoCT; }
    public EstadoRonda getEstado() { return estado; }
    public boolean isBombaPlantada() { return bombaPlantada; }
    public String getSitioPlantado() { return sitioPlantado; }
    public Vector3f getPosBombaPlantada() { return posBombaPlantada; }
    public float getTiempoBombaRestante() { return tiempoBombaRestante; }

    public float getTiempoRestante() {
        float t = bombaPlantada ? tiempoBombaRestante : tiempoRestante;
        return Math.max(0f, t);
    }

    public float getTiempo() {
        return getTiempoRestante();
    }

    public float getTiempoRondaRestante() {
        return Math.max(0f, tiempoRestante);
    }

    public boolean esFaseCompra() {
        return estado == EstadoRonda.FASE_COMPRA;
    }

    public boolean esFinRonda() {
        return estado == EstadoRonda.FIN_RONDA;
    }

    public String getTiempoFormateado() {
        float t = bombaPlantada ? tiempoBombaRestante : tiempoRestante;
        int segTotales = (int) Math.ceil(Math.max(0f, t));
        int min = segTotales / 60;
        int seg = segTotales % 60;
        return String.format("%02d:%02d", min, seg);
    }

    public String getEtiquetaFase() {
        if (estado == EstadoRonda.FASE_COMPRA) return "COMPRA";
        if (estado == EstadoRonda.FIN_RONDA) return "FIN";
        if (esModoBomba()) {
            if (bombaPlantada) return "C4 EN " + sitioPlantado;
            return (modoJuego == ConfiguracionPartida.MODO_COMPETITIVO) ? "COMPETITIVO" : "COMBATE";
        }
        return ConfiguracionPartida.NOMBRES_MODOS[modoJuego];
    }
}