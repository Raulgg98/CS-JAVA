package com.mijuego;

import com.jme3.network.AbstractMessage;
import com.jme3.network.serializing.Serializable;

@Serializable
public class MsgGranada extends AbstractMessage {
    public int idLanzador;
    public int tipoGranada;
    public float ox, oy, oz;
    public float dx, dy, dz;
    public boolean lanzamientoLargo;

    public MsgGranada() {}

    public MsgGranada(int idLanzador, int tipoGranada, float ox, float oy, float oz, float dx, float dy, float dz, boolean lanzamientoLargo) {
        this.idLanzador = idLanzador;
        this.tipoGranada = tipoGranada;
        this.ox = ox;
        this.oy = oy;
        this.oz = oz;
        this.dx = dx;
        this.dy = dy;
        this.dz = dz;
        this.lanzamientoLargo = lanzamientoLargo;
    }
}
