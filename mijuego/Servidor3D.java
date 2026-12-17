package com.mijuego;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import com.jme3.network.ConnectionListener;
import com.jme3.network.Filters;
import com.jme3.network.HostedConnection;
import com.jme3.network.Message;
import com.jme3.network.MessageListener;
import com.jme3.network.Network;
import com.jme3.network.Server;

public class Servidor3D implements MessageListener<HostedConnection>, ConnectionListener {

    private static final int MAX_JUGADORES_SALA_DEFAULT = 10;
    private static final int MIN_BOTS = 0;
    private static final int MAX_BOTS = 11;

    private static final class MiembroSala {
        final int idConexion;
        final String nombre;
        int equipo;

        MiembroSala(int idConexion, String nombre, int equipo) {
            this.idConexion = idConexion;
            this.nombre = nombre;
            this.equipo = equipo;
        }
    }

    private static final class SalaLobby {
        final int idSala;
        String nombreSala;
        int idHost;
        int idMapa;
        int modoJuego;
        int cantidadBots;
        final int maxJugadores = MAX_JUGADORES_SALA_DEFAULT;
        boolean partidaEnCurso = false;
        final List<MiembroSala> miembros = new ArrayList<MiembroSala>();

        SalaLobby(int idSala, String nombreSala, int idHost, int idMapa, int modoJuego, int cantidadBots) {
            this.idSala = idSala;
            this.nombreSala = nombreSala;
            this.idHost = idHost;
            this.idMapa = sanitizarMapa(idMapa);
            this.modoJuego = sanitizarModo(modoJuego);
            this.cantidadBots = sanitizarBots(cantidadBots);
        }
    }

    private Server servidor;
    private volatile boolean ejecutando = false;
    private final AtomicInteger generadorIdSala = new AtomicInteger(1);
    private final Map<Integer, SalaLobby> salas = new ConcurrentHashMap<Integer, SalaLobby>();
    private final Map<Integer, Integer> salaPorJugador = new ConcurrentHashMap<Integer, Integer>();

    public static void main(String[] args) {
        new Servidor3D().iniciar();
    }

    public void iniciar() {
        try {
            RedUtil.registrarMensajes();
            int puertoLocal = RedUtil.leerConfiguracionRed().puertoLocal;

            // Segundo parametro en -1: desactiva UDP y usa solo TCP
            servidor = Network.createServer(puertoLocal, -1);
            servidor.addConnectionListener(this);
            servidor.addMessageListener(
                    this,
                    MsgPosicion.class,
                    MsgDisparo.class,
                    MsgGranada.class,
                    MsgBombaC4.class,
                    MsgKillfeed.class,
                    MsgEstadoRonda.class,
                    MsgLobbyAccion.class
            );
            servidor.start();
            ejecutando = true;

            String ipLocal = obtenerIpLocalSegura();
            System.out.println("==============================================================");
            System.out.println(" SERVIDOR TACTICAL STRIKE 3D + LOBBIES ACTIVO (SOLO TCP)");
            System.out.println(" Puerto TCP local : " + puertoLocal);
            System.out.println(" IP en red local  : " + ipLocal);
            System.out.println("==============================================================");

            while (ejecutando && servidor.isRunning()) {
                Thread.sleep(250L);
            }
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            detener();
        }
    }

    public void detener() {
        ejecutando = false;
        if (servidor != null) {
            try {
                if (servidor.isRunning()) {
                    servidor.close();
                }
            } catch (Exception ignored) {
            }
        }
    }

    private static String obtenerIpLocalSegura() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return "127.0.0.1";
        }
    }

    private static int sanitizarMapa(int idMapa) {
        return Math.max(0, idMapa);
    }

    private static int sanitizarModo(int modoJuego) {
        int maxModos = ConfiguracionPartida.NOMBRES_MODOS.length - 1;
        return Math.max(0, Math.min(maxModos, modoJuego));
    }

    private static int sanitizarBots(int cantidadBots) {
        return Math.max(MIN_BOTS, Math.min(MAX_BOTS, cantidadBots));
    }

    @Override
    public void connectionAdded(Server server, HostedConnection conn) {
        System.out.println("[+] Jugador #" + conn.getId() + " conectado desde " + conn.getAddress());
        enviarListaSalasA(conn);
    }

    @Override
    public void connectionRemoved(Server server, HostedConnection conn) {
        int idJugador = conn.getId();
        System.out.println("[-] Jugador #" + idJugador + " desconectado.");
        sacarJugadorDeSala(idJugador, false);
        servidor.broadcast(new MsgDesconexion(idJugador));
    }

    @Override
    public void messageReceived(HostedConnection source, Message m) {
        if (source == null || m == null) {
            return;
        }
        if (m instanceof MsgLobbyAccion) {
            procesarAccionLobby(source, (MsgLobbyAccion) m);
            return;
        }

        int idEmisor = source.getId();
        Integer idSala = salaPorJugador.get(idEmisor);

        if (m instanceof MsgPosicion) {
            MsgPosicion msg = (MsgPosicion) m;
            msg.idJugador = idEmisor;
            reenviarEnSalaOGeneral(source, idSala, msg);
        } else if (m instanceof MsgDisparo) {
            MsgDisparo msg = (MsgDisparo) m;
            msg.idAtacante = idEmisor;
            reenviarEnSalaOGeneral(source, idSala, msg);
        } else if (m instanceof MsgGranada) {
            MsgGranada msg = (MsgGranada) m;
            msg.idLanzador = idEmisor;
            reenviarEnSalaOGeneral(source, idSala, msg);
        } else if (m instanceof MsgBombaC4 || m instanceof MsgKillfeed || m instanceof MsgEstadoRonda) {
            reenviarEnSalaOGeneral(source, idSala, m);
        }
    }

    private void reenviarEnSalaOGeneral(HostedConnection source, Integer idSala, Message msg) {
        if (idSala == null) {
            servidor.broadcast(Filters.notEqualTo(source), msg);
            return;
        }
        SalaLobby sala = salas.get(idSala);
        if (sala == null) {
            return;
        }
        List<Integer> destinos = new ArrayList<Integer>();
        synchronized (sala) {
            for (MiembroSala miembro : sala.miembros) {
                if (miembro.idConexion != source.getId()) {
                    destinos.add(miembro.idConexion);
                }
            }
        }
        for (Integer idDest : destinos) {
            HostedConnection dest = servidor.getConnection(idDest);
            if (dest != null) {
                dest.send(msg);
            }
        }
    }

    private void procesarAccionLobby(HostedConnection source, MsgLobbyAccion msg) {
        int idJugador = source.getId();
        String nombreLimpio = RedUtil.sanitizarNombre(msg.nombreJugador, idJugador);

        switch (msg.accion) {
            case MsgLobbyAccion.LISTAR:
                enviarListaSalasA(source);
                break;

            case MsgLobbyAccion.CREAR: {
                sacarJugadorDeSala(idJugador, false);
                int nuevoId = generadorIdSala.getAndIncrement();
                String nombreSala = (msg.nombreSala == null || msg.nombreSala.trim().isEmpty())
                        ? "Sala de " + nombreLimpio
                        : msg.nombreSala.trim();
                if (nombreSala.length() > 32) {
                    nombreSala = nombreSala.substring(0, 32);
                }
                SalaLobby nueva = new SalaLobby(
                        nuevoId,
                        nombreSala,
                        idJugador,
                        msg.idMapa,
                        msg.modoJuego,
                        msg.cantidadBots
                );
                nueva.miembros.add(new MiembroSala(idJugador, nombreLimpio, ConstantesJuego.EQUIPO_TERRORISTA));
                salas.put(nuevoId, nueva);
                salaPorJugador.put(idJugador, nuevoId);
                System.out.println("[LOBBY] Sala #" + nuevoId + " '" + nombreSala + "' creada por Jugador #" + idJugador);
                difundirEstadoSala(nueva);
                difundirListaSalasATodos();
                break;
            }

            case MsgLobbyAccion.UNIRSE: {
                SalaLobby sala = salas.get(msg.idSala);
                if (sala == null) {
                    enviarErrorLobby(source, "La sala ya no existe.");
                    enviarListaSalasA(source);
                    return;
                }
                synchronized (sala) {
                    if (sala.miembros.size() >= sala.maxJugadores) {
                        enviarErrorLobby(source, "La lobby esta llena (" + sala.maxJugadores + "/" + sala.maxJugadores + ").");
                        return;
                    }
                    sacarJugadorDeSala(idJugador, false);
                    int countT = 0;
                    int countCT = 0;
                    for (MiembroSala m : sala.miembros) {
                        if (m.equipo == ConstantesJuego.EQUIPO_TERRORISTA) {
                            countT++;
                        } else {
                            countCT++;
                        }
                    }
                    int eqAsignado = (countT <= countCT)
                            ? ConstantesJuego.EQUIPO_TERRORISTA
                            : ConstantesJuego.EQUIPO_ANTITERRORISTA;
                    sala.miembros.add(new MiembroSala(idJugador, nombreLimpio, eqAsignado));
                    salaPorJugador.put(idJugador, sala.idSala);
                }
                difundirEstadoSala(sala);
                difundirListaSalasATodos();
                break;
            }

            case MsgLobbyAccion.CAMBIAR_EQUIPO: {
                Integer idSala = salaPorJugador.get(idJugador);
                if (idSala == null) {
                    return;
                }
                SalaLobby sala = salas.get(idSala);
                if (sala == null) {
                    return;
                }
                synchronized (sala) {
                    for (MiembroSala m : sala.miembros) {
                        if (m.idConexion == idJugador) {
                            m.equipo = (m.equipo == ConstantesJuego.EQUIPO_TERRORISTA)
                                    ? ConstantesJuego.EQUIPO_ANTITERRORISTA
                                    : ConstantesJuego.EQUIPO_TERRORISTA;
                            break;
                        }
                    }
                }
                difundirEstadoSala(sala);
                break;
            }

            case MsgLobbyAccion.CONFIGURAR: {
                Integer idSala = salaPorJugador.get(idJugador);
                if (idSala == null) {
                    return;
                }
                SalaLobby sala = salas.get(idSala);
                if (sala == null || sala.idHost != idJugador) {
                    return;
                }
                synchronized (sala) {
                    sala.idMapa = sanitizarMapa(msg.idMapa);
                    sala.modoJuego = sanitizarModo(msg.modoJuego);
                    sala.cantidadBots = sanitizarBots(msg.cantidadBots);
                }
                difundirEstadoSala(sala);
                difundirListaSalasATodos();
                break;
            }

            case MsgLobbyAccion.SALIR: {
                sacarJugadorDeSala(idJugador, true);
                enviarListaSalasA(source);
                break;
            }

            case MsgLobbyAccion.INICIAR: {
                Integer idSala = salaPorJugador.get(idJugador);
                if (idSala == null) {
                    return;
                }
                SalaLobby sala = salas.get(idSala);
                if (sala == null || sala.idHost != idJugador) {
                    return;
                }

                MsgIniciarPartidaLobby inicio;
                List<Integer> destinatarios = new ArrayList<Integer>();
                synchronized (sala) {
                    sala.partidaEnCurso = true;
                    inicio = new MsgIniciarPartidaLobby(sala.idSala, sala.idMapa, sala.modoJuego, sala.cantidadBots);
                    for (MiembroSala m : sala.miembros) {
                        destinatarios.add(m.idConexion);
                    }
                }
                for (Integer idDest : destinatarios) {
                    HostedConnection dest = servidor.getConnection(idDest);
                    if (dest != null) {
                        dest.send(inicio);
                    }
                }
                System.out.println("[LOBBY] Sala #" + sala.idSala + " iniciada por el anfitrion #" + idJugador);
                difundirListaSalasATodos();
                break;
            }
        }
    }

    private void enviarErrorLobby(HostedConnection conn, String mensaje) {
        if (conn == null) {
            return;
        }
        MsgEstadoLobby err = new MsgEstadoLobby();
        err.mensajeError = mensaje;
        conn.send(err);
    }

    private void sacarJugadorDeSala(int idJugador, boolean notificarDesconexionPartida) {
        Integer idSala = salaPorJugador.remove(idJugador);
        if (idSala == null) {
            return;
        }
        SalaLobby sala = salas.get(idSala);
        if (sala == null) {
            return;
        }

        boolean eliminarSala = false;
        synchronized (sala) {
            for (int i = 0; i < sala.miembros.size(); i++) {
                if (sala.miembros.get(i).idConexion == idJugador) {
                    sala.miembros.remove(i);
                    break;
                }
            }
            if (sala.miembros.isEmpty()) {
                eliminarSala = true;
            } else {
                if (sala.idHost == idJugador) {
                    sala.idHost = sala.miembros.get(0).idConexion;
                }
                if (sala.miembros.size() <= 1) {
                    sala.partidaEnCurso = false;
                }
            }
        }

        if (notificarDesconexionPartida) {
            servidor.broadcast(new MsgDesconexion(idJugador));
        }

        if (eliminarSala) {
            salas.remove(idSala);
        } else {
            difundirEstadoSala(sala);
        }
        difundirListaSalasATodos();
    }

    private void difundirEstadoSala(SalaLobby sala) {
        MsgEstadoLobby estado = new MsgEstadoLobby();
        List<Integer> destinatarios = new ArrayList<Integer>();
        synchronized (sala) {
            estado.idSala = sala.idSala;
            estado.nombreSala = sala.nombreSala;
            estado.idHost = sala.idHost;
            estado.idMapa = sala.idMapa;
            estado.modoJuego = sala.modoJuego;
            estado.cantidadBots = sala.cantidadBots;
            estado.maxJugadores = sala.maxJugadores;

            int n = sala.miembros.size();
            estado.idsJugadores = new int[n];
            estado.nombresJugadores = new String[n];
            estado.equiposJugadores = new int[n];

            for (int i = 0; i < n; i++) {
                MiembroSala m = sala.miembros.get(i);
                estado.idsJugadores[i] = m.idConexion;
                estado.nombresJugadores[i] = m.nombre;
                estado.equiposJugadores[i] = m.equipo;
                destinatarios.add(m.idConexion);
            }
        }

        for (Integer idDest : destinatarios) {
            HostedConnection dest = servidor.getConnection(idDest);
            if (dest != null) {
                dest.send(estado);
            }
        }
    }

    private MsgListaSalas construirListaSalas() {
        List<SalaLobby> lista = new ArrayList<SalaLobby>(salas.values());
        MsgListaSalas msg = new MsgListaSalas();
        int n = lista.size();
        msg.idsSalas = new int[n];
        msg.nombresSalas = new String[n];
        msg.hostsSalas = new String[n];
        msg.jugadoresActuales = new int[n];
        msg.jugadoresMaximos = new int[n];
        msg.mapasSalas = new int[n];
        msg.modosSalas = new int[n];
        msg.enCurso = new boolean[n];

        for (int i = 0; i < n; i++) {
            SalaLobby s = lista.get(i);
            synchronized (s) {
                msg.idsSalas[i] = s.idSala;
                msg.nombresSalas[i] = s.nombreSala;
                msg.hostsSalas[i] = s.miembros.isEmpty() ? "Host" : s.miembros.get(0).nombre;
                msg.jugadoresActuales[i] = s.miembros.size();
                msg.jugadoresMaximos[i] = s.maxJugadores;
                msg.mapasSalas[i] = s.idMapa;
                msg.modosSalas[i] = s.modoJuego;
                msg.enCurso[i] = s.partidaEnCurso;
            }
        }
        return msg;
    }

    private void enviarListaSalasA(HostedConnection conn) {
        if (conn != null) {
            conn.send(construirListaSalas());
        }
    }

    private void difundirListaSalasATodos() {
        servidor.broadcast(construirListaSalas());
    }
}
