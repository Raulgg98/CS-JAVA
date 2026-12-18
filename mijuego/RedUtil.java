package com.mijuego;

import com.jme3.network.serializing.Serializer;

public final class RedUtil {

    public static final class ConfigRed {
        public String ip = ConstantesJuego.IP_SERVIDOR;
        public int puerto = ConstantesJuego.PUERTO_SERVIDOR;
        public int puertoLocal = ConstantesJuego.PUERTO_SERVIDOR_LOCAL;
    }

    private static boolean registrado = false;

    private RedUtil() {
    }

    public static synchronized void registrarMensajes() {
        if (registrado) {
            return;
        }
        Serializer.registerClass(MsgPosicion.class);
        Serializer.registerClass(MsgDisparo.class);
        Serializer.registerClass(MsgDesconexion.class);
        Serializer.registerClass(MsgCargarMapa.class);
        Serializer.registerClass(MsgGranada.class);
        Serializer.registerClass(MsgBombaC4.class);
        Serializer.registerClass(MsgKillfeed.class);
        Serializer.registerClass(MsgEstadoRonda.class);

        // Mensajes de Lobby / Partida Personalizada
        Serializer.registerClass(MsgLobbyAccion.class);
        Serializer.registerClass(MsgListaSalas.class);
        Serializer.registerClass(MsgEstadoLobby.class);
        Serializer.registerClass(MsgIniciarPartidaLobby.class);

        registrado = true;
    }

    public static ConfigRed leerConfiguracionRed() {
        ConfigRed cfg = new ConfigRed();
        cfg.ip = (ConstantesJuego.IP_SERVIDOR == null || ConstantesJuego.IP_SERVIDOR.trim().isEmpty())
                ? "127.0.0.1"
                : ConstantesJuego.IP_SERVIDOR.trim();
        cfg.puerto = ConstantesJuego.PUERTO_SERVIDOR;
        cfg.puertoLocal = ConstantesJuego.PUERTO_SERVIDOR_LOCAL;
        return cfg;
    }

    public static String sanitizarNombre(String nombre, int idFallback) {
        if (nombre == null) {
            return "Jugador #" + idFallback;
        }
        String limpio = nombre.trim().replaceAll("\\s+", " ");
        if (limpio.isEmpty()) {
            return "Jugador #" + idFallback;
        }
        return limpio.length() > 20 ? limpio.substring(0, 20) : limpio;
    }
}
