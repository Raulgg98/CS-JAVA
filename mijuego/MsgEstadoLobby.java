package com.mijuego;

import com.jme3.network.AbstractMessage;
import com.jme3.network.serializing.Serializable;

@Serializable
public class MsgEstadoLobby extends AbstractMessage {
    public int idSala;
    public String nombreSala;
    public int idHost;
    public int idMapa;
    public int modoJuego;
    public int cantidadBots;
    public int maxJugadores;
    public int[] idsJugadores;
    public String[] nombresJugadores;
    public int[] equiposJugadores;
    public String mensajeError;

    public MsgEstadoLobby() {}
}
