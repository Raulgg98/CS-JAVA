package com.mijuego;

import com.jme3.network.AbstractMessage;
import com.jme3.network.serializing.Serializable;

@Serializable
public class MsgEstadoRonda extends AbstractMessage {
    public int numeroRonda;
    public int puntosT;
    public int puntosCT;
    public int equipoGanador;
    public String motivo;

    public MsgEstadoRonda() {}

    public MsgEstadoRonda(int numeroRonda, int puntosT, int puntosCT, int equipoGanador, String motivo) {
        this.numeroRonda = numeroRonda;
        this.puntosT = puntosT;
        this.puntosCT = puntosCT;
        this.equipoGanador = equipoGanador;
        this.motivo = motivo;
    }
}
