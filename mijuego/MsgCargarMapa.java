package com.mijuego;

import com.jme3.network.AbstractMessage;
import com.jme3.network.serializing.Serializable;

@Serializable
public class MsgCargarMapa extends AbstractMessage {
    public int idMapa;

    public MsgCargarMapa() {}

    public MsgCargarMapa(int idMapa) {
        this.idMapa = idMapa;
    }
}