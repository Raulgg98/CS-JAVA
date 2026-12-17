package com.mijuego;

import com.jme3.network.AbstractMessage;
import com.jme3.network.serializing.Serializable;

@Serializable
public class MsgDesconexion extends AbstractMessage {
    public int idJugador;

    public MsgDesconexion() {}

    public MsgDesconexion(int idJugador) {
        this.idJugador = idJugador;
    }
}