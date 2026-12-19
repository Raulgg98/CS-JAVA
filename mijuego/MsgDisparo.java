package com.mijuego;

import com.jme3.network.AbstractMessage;
import com.jme3.network.serializing.Serializable;

@Serializable
public class MsgDisparo extends AbstractMessage {
    public int idAtacante;
    public int idVictima;
    public int arma;
    public int vidaRestante;
    public boolean headshot;
    public int dano;

    public MsgDisparo() {}

    public MsgDisparo(int idAtacante, int idVictima, int arma, boolean headshot, int dano) {
        this.idAtacante = idAtacante;
        this.idVictima = idVictima;
        this.arma = arma;
        this.headshot = headshot;
        this.dano = dano;
    }
}
