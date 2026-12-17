package com.mijuego;

import com.jme3.network.AbstractMessage;
import com.jme3.network.serializing.Serializable;

@Serializable
public class MsgPosicion extends AbstractMessage {
    public int idJugador;
    public float x, y, z;
    public float rotY;
    public int equipo;      // Ajusta el tipo si equipoJugador es String o Enum
    public int armaActual;  // Ajusta el tipo según la declaración de armaActual

    public MsgPosicion() {} // Constructor vacío obligatorio para SpiderMonkey

    public MsgPosicion(int idJugador, float x, float y, float z, float rotY, int equipo, int armaActual) {
        this.idJugador = idJugador;
        this.x = x;
        this.y = y;
        this.z = z;
        this.rotY = rotY;
        this.equipo = equipo;
        this.armaActual = armaActual;
    }
}