package com.mijuego;

import com.jme3.network.AbstractMessage;
import com.jme3.network.serializing.Serializable;

@Serializable
public class MsgKillfeed extends AbstractMessage {
    public String atacante;
    public int eqAtacante;
    public String victima;
    public int eqVictima;
    public String arma;
    public boolean headshot;
    public int idAtacante;
    public int idVictima;

    public MsgKillfeed() {}

    public MsgKillfeed(String atacante, int eqAtacante, String victima, int eqVictima, String arma, boolean headshot, int idAtacante, int idVictima) {
        this.atacante = atacante;
        this.eqAtacante = eqAtacante;
        this.victima = victima;
        this.eqVictima = eqVictima;
        this.arma = arma;
        this.headshot = headshot;
        this.idAtacante = idAtacante;
        this.idVictima = idVictima;
    }
}
