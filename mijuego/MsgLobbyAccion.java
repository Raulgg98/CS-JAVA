package com.mijuego;

import com.jme3.network.AbstractMessage;
import com.jme3.network.serializing.Serializable;

@Serializable
public class MsgLobbyAccion extends AbstractMessage {
    public static final int LISTAR = 1;
    public static final int CREAR = 2;
    public static final int UNIRSE = 3;
    public static final int CAMBIAR_EQUIPO = 4;
    public static final int CONFIGURAR = 5;
    public static final int SALIR = 6;
    public static final int INICIAR = 7;

    public int accion;
    public int idSala;
    public String nombreSala;
    public String nombreJugador;
    public int idMapa;
    public int modoJuego;
    public int cantidadBots;

    public MsgLobbyAccion() {}

    public MsgLobbyAccion(int accion, int idSala, String nombreSala, String nombreJugador, int idMapa, int modoJuego, int cantidadBots) {
        this.accion = accion;
        this.idSala = idSala;
        this.nombreSala = nombreSala;
        this.nombreJugador = nombreJugador;
        this.idMapa = idMapa;
        this.modoJuego = modoJuego;
        this.cantidadBots = cantidadBots;
    }
}
