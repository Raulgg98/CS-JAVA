package com.mijuego;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import com.jme3.network.ConnectionListener;
import com.jme3.network.Filters;
import com.jme3.network.HostedConnection;
import com.jme3.network.Message;
import com.jme3.network.MessageListener;
import com.jme3.network.Network;
import com.jme3.network.Server;

public class ServidorJuego implements ConnectionListener, MessageListener<HostedConnection> {

    private Server servidor;
    private final Map<Integer, Integer> vidasJugadores = new ConcurrentHashMap<Integer, Integer>();

    public static void main(String[] args) throws Exception {
        new ServidorJuego().iniciar();
    }

    public void iniciar() throws Exception {
        RedUtil.registrarMensajes();
        servidor = Network.createServer(6143);
        servidor.addConnectionListener(this);
        servidor.addMessageListener(this, MsgPosicion.class, MsgDisparo.class);
        servidor.start();

        System.out.println("=== SERVIDOR INICIADO EN PUERTO 6143 ===");
        System.out.println("Esperando a que se conecten jugadores...");
        Thread.currentThread().join();
    }

    @Override
    public void connectionAdded(Server server, HostedConnection conn) {
        vidasJugadores.put(conn.getId(), 100);
        System.out.println("Jugador conectado -> ID: " + conn.getId());
    }

    @Override
    public void connectionRemoved(Server server, HostedConnection conn) {
        vidasJugadores.remove(conn.getId());
        System.out.println("Jugador desconectado -> ID: " + conn.getId());
        servidor.broadcast(new MsgDesconexion(conn.getId()));
    }

    @Override
    public void messageReceived(HostedConnection fuente, Message m) {
        if (m instanceof MsgPosicion) {
            MsgPosicion pos = (MsgPosicion) m;
            pos.idJugador = fuente.getId();
            servidor.broadcast(Filters.notEqualTo(fuente), pos);

        } else if (m instanceof MsgDisparo) {
            MsgDisparo disparo = (MsgDisparo) m;
            int danoAplicado = disparo.dano > 0 ? disparo.dano : (disparo.headshot ? 100 : 25);
            int vidaActual = vidasJugadores.getOrDefault(disparo.idVictima, 100) - danoAplicado;

            if (vidaActual <= 0) {
                String tipoBaja = disparo.headshot ? " (HEADSHOT)" : "";
                System.out.println("Jugador " + fuente.getId() + " eliminó al Jugador " + disparo.idVictima + tipoBaja);
                vidasJugadores.put(disparo.idVictima, 100);
                disparo.vidaRestante = 0;
            } else {
                vidasJugadores.put(disparo.idVictima, vidaActual);
                disparo.vidaRestante = vidaActual;
            }

            servidor.broadcast(disparo);
        }
    }
}