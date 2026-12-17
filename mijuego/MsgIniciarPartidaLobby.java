package com.mijuego;

import com.jme3.network.AbstractMessage;
import com.jme3.network.serializing.Serializable;

@Serializable
public class MsgIniciarPartidaLobby extends AbstractMessage {
    public int idSala;
    public int idMapa;
    public int modoJuego;
    public int cantidadBots;

    public MsgIniciarPartidaLobby() {}

    public MsgIniciarPartidaLobby(int idSala, int idMapa, int modoJuego, int cantidadBots) {
        this.idSala = idSala;
        this.idMapa = idMapa;
        this.modoJuego = modoJuego;
        this.cantidadBots = cantidadBots;
    }
}
