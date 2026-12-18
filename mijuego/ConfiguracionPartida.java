package com.mijuego;

public class ConfiguracionPartida {

    public static final int MODO_BOMBA = 0;               // Buscar y Destruir (C4 en A/B)
    public static final int MODO_DUELO_EQUIPOS = 1;       // Team Deathmatch (40 bajas)
    public static final int MODO_TODOS_CONTRA_TODOS = 2;  // Deathmatch FFA (30 bajas)
    public static final int MODO_CARRERA_ARMAMENTO = 3;   // Gun Game (10 armas + Cuchillo)
    public static final int MODO_COMPETITIVO = 4;         // Competitivo 5v5 Clasificatorio
    public static final int MODO_COMPETITIVO_CS = MODO_COMPETITIVO;

    public static final String[] NOMBRES_MODOS = {
        "Buscar y Destruir (C4)",
        "Duelo por Equipos (TDM)",
        "Todos contra Todos (FFA)",
        "Carrera de Armamento",
        "Competitivo 5v5 (Clasificatoria)"
    };

    public static final String[] DESCRIPCIONES_MODOS = {
        "Modo tactico por rondas: planta o desactiva el C4 en A/B. Sin reaparicion en ronda.",
        "Combate continuo T vs CT con reaparicion rapida (3s). Gana el equipo que llegue a 40 bajas.",
        "Cada jugador por su cuenta sin equipos. Reaparicion rapida y gana el primero en 30 bajas.",
        "Empiezas con pistola y cada baja te asciende de arma. Gana con baja final de cuchillo.",
        "Partida clasificada 5v5 a 10 rondas (C4). Gana o pierde puntos RP para subir de rango."
    };

    public static final int DIFICULTAD_RECLUTA = 0;
    public static final int DIFICULTAD_TACTICO = 1;
    public static final int DIFICULTAD_ELITE = 2;

    public static final String[] NOMBRES_DIFICULTAD = {
        "Recluta",
        "Tactico",
        "Elite"
    };

    private int modoJuego = MODO_BOMBA;
    private int equipoInicial = ConstantesJuego.EQUIPO_TERRORISTA;
    private int cantidadBots = 9;
    private int dificultad = DIFICULTAD_TACTICO;
    private boolean intentarMultijugador = true;

    public static int totalMapas() {
        return 5;
    }

    public static String nombreMapa(int idMapa) {
        switch (idMapa) {
            case 0:
                return "Instalacion";
            case 1:
                return "Almacen";
            case 2:
                return "Desierto";
            case 3:
                return "Ciudadela";
            default:
                return "Estacion";
        }
    }

    public int getModoJuego() { return modoJuego; }
    public void setModoJuego(int modoJuego) { this.modoJuego = modoJuego; }

    public int getEquipoInicial() { return equipoInicial; }
    public void setEquipoInicial(int equipoInicial) { this.equipoInicial = equipoInicial; }

    public int getCantidadBots() { return cantidadBots; }
    public void setCantidadBots(int cantidadBots) {
        this.cantidadBots = Math.max(0, Math.min(11, cantidadBots));
    }

    public int getCantidadBotsEfectiva() {
        return esCompetitivo() ? 9 : cantidadBots;
    }

    public int getDificultad() { return dificultad; }
    public void setDificultad(int dificultad) { this.dificultad = dificultad; }

    public int getDificultadEfectiva() {
        return Math.max(DIFICULTAD_RECLUTA, Math.min(DIFICULTAD_ELITE, dificultad));
    }

    public boolean isIntentarMultijugador() { return intentarMultijugador; }
    public void setIntentarMultijugador(boolean intentarMultijugador) { this.intentarMultijugador = intentarMultijugador; }

    public boolean esCompetitivo() {
        return modoJuego == MODO_COMPETITIVO;
    }

    public boolean esModoPorEquipos() {
        return modoJuego == MODO_BOMBA || modoJuego == MODO_DUELO_EQUIPOS || modoJuego == MODO_COMPETITIVO;
    }

    public boolean permiteReaparicion() {
        return modoJuego != MODO_BOMBA && modoJuego != MODO_COMPETITIVO;
    }

    public boolean tieneC4() {
        return modoJuego == MODO_BOMBA || modoJuego == MODO_COMPETITIVO;
    }

    public boolean tieneTienda() {
        return modoJuego != MODO_CARRERA_ARMAMENTO;
    }
}
