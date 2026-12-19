package com.mijuego;

import com.jme3.network.AbstractMessage;
import com.jme3.network.serializing.Serializable;

@Serializable
public class MsgBombaC4 extends AbstractMessage {
    public static final int PLANTADA = 1;
    public static final int DESACTIVADA = 2;
    public static final int DETONADA = 3;

    public int accion;
    public String sitio;
    public float x, y, z;
    public int equipoActor;

    public MsgBombaC4() {}

    public MsgBombaC4(int accion, String sitio, float x, float y, float z, int equipoActor) {
        this.accion = accion;
        this.sitio = sitio;
        this.x = x;
        this.y = y;
        this.z = z;
        this.equipoActor = equipoActor;
    }
}
