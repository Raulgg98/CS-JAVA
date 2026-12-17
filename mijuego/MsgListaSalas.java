package com.mijuego;

import com.jme3.network.AbstractMessage;
import com.jme3.network.serializing.Serializable;

@Serializable
public class MsgListaSalas extends AbstractMessage {
    public int[] idsSalas;
    public String[] nombresSalas;
    public String[] hostsSalas;
    public int[] jugadoresActuales;
    public int[] jugadoresMaximos;
    public int[] mapasSalas;
    public int[] modosSalas;
    public boolean[] enCurso;

    public MsgListaSalas() {}
}
