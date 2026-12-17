package com.mijuego;

import com.jme3.asset.AssetManager;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class GestorObjetosSuelo {

    public interface EventoRecogidaListener {
        void alRecogerC4Jugador();
        boolean alRecogerArmaJugador(int indiceArma, int balasCargador, int balasReserva, boolean esAutomatico);
    }

    public static class ObjetoSuelo {
        public final boolean esC4;
        public final int indiceArma;
        public final int balasCargador;
        public final int balasReserva;
        public final Node nodoVisual;
        public Vector3f posicion;
        public float cooldownRecogida;
        private float faseFlote;

        public ObjetoSuelo(boolean esC4, int indiceArma, int balasCargador, int balasReserva, Node nodoVisual, Vector3f posicion) {
            this.esC4 = esC4;
            this.indiceArma = indiceArma;
            this.balasCargador = balasCargador;
            this.balasReserva = balasReserva;
            this.nodoVisual = nodoVisual;
            this.posicion = posicion;
            this.cooldownRecogida = 0.75f;
            this.faseFlote = FastMath.nextRandomFloat() * FastMath.TWO_PI;
        }
    }

    private final AssetManager assetManager;
    private final Node nodoRaiz;
    private final List<ObjetoSuelo> objetos = new ArrayList<ObjetoSuelo>();

    public GestorObjetosSuelo(AssetManager assetManager, Node rootNode, Node mundoDisparable) {
        this.assetManager = assetManager;
        this.nodoRaiz = new Node("ObjetosSuelo");
        rootNode.attachChild(this.nodoRaiz);
    }

    public void soltarArma(int indiceArma, int balasCargador, int balasReserva, Vector3f origen, Vector3f direccion, float impulso) {
        if (indiceArma < 0 || indiceArma >= Arsenal.ARSENAL.length || origen == null) {
            return;
        }
        Vector3f dir = (direccion != null && direccion.lengthSquared() > 0.001f) ? direccion.normalize() : Vector3f.UNIT_Z;
        float sueloY = Math.max(0.14f, origen.y - 1.25f);
        Vector3f posCaida = new Vector3f(
                origen.x + dir.x * (0.65f + impulso),
                sueloY,
                origen.z + dir.z * (0.65f + impulso)
        );

        Node nodo = ModelosDetallados.crearModeloArmaSuelo(assetManager, indiceArma);
        nodo.setLocalTranslation(posCaida);
        nodoRaiz.attachChild(nodo);

        objetos.add(new ObjetoSuelo(false, indiceArma, balasCargador, balasReserva, nodo, posCaida));
    }

    public void soltarC4(Vector3f origen, Vector3f direccion, float impulso) {
        if (origen == null) {
            return;
        }
        Vector3f dir = (direccion != null && direccion.lengthSquared() > 0.001f) ? direccion.normalize() : Vector3f.UNIT_Z;
        float sueloY = Math.max(0.14f, origen.y - 1.25f);
        Vector3f posCaida = new Vector3f(
                origen.x + dir.x * (0.65f + impulso),
                sueloY,
                origen.z + dir.z * (0.65f + impulso)
        );

        Node nodo = new Node("C4Suelo");
        Geometry paquete = ConstantesJuego.crearBloque(assetManager, "C4Caida",
                Vector3f.ZERO, new Vector3f(0.14f, 0.055f, 0.10f), new ColorRGBA(0.30f, 0.34f, 0.24f, 1f));
        Geometry franja = ConstantesJuego.crearBloque(assetManager, "FranjaC4Caida",
                new Vector3f(0f, 0.058f, 0f), new Vector3f(0.145f, 0.012f, 0.025f), new ColorRGBA(0.92f, 0.45f, 0.10f, 1f));
        Geometry teclado = ConstantesJuego.crearBloque(assetManager, "TecladoC4Caida",
                new Vector3f(-0.02f, 0.062f, 0.01f), new Vector3f(0.05f, 0.008f, 0.035f), new ColorRGBA(0.16f, 0.18f, 0.20f, 1f));
        Geometry luz = ConstantesJuego.crearBloque(assetManager, "LuzC4Caida",
                new Vector3f(0.06f, 0.068f, -0.03f), new Vector3f(0.022f, 0.015f, 0.022f), new ColorRGBA(1.0f, 0.20f, 0.15f, 1f));

        nodo.attachChild(paquete);
        nodo.attachChild(franja);
        nodo.attachChild(teclado);
        nodo.attachChild(luz);
        nodo.setLocalTranslation(posCaida);
        nodoRaiz.attachChild(nodo);

        objetos.add(new ObjetoSuelo(true, -1, 0, 0, nodo, posCaida));
    }

    public Vector3f getPosicionC4Caida() {
        for (ObjetoSuelo obj : objetos) {
            if (obj.esC4) {
                return obj.posicion.clone();
            }
        }
        return null;
    }

    public ObjetoSuelo buscarObjetoMirado(Vector3f origenCamara, Vector3f dirCamara, float distanciaMax) {
        if (origenCamara == null || dirCamara == null) {
            return null;
        }
        Vector3f dir = dirCamara.normalize();
        ObjetoSuelo mejor = null;
        float mejorDist = distanciaMax;

        for (ObjetoSuelo obj : objetos) {
            Vector3f haciaObj = obj.posicion.subtract(origenCamara);
            float dist = haciaObj.length();
            if (dist <= mejorDist && dist > 0.05f) {
                float alineacion = haciaObj.divide(dist).dot(dir);
                if (alineacion >= 0.88f) {
                    mejorDist = dist;
                    mejor = obj;
                }
            }
        }
        return mejor;
    }

    public String obtenerTextoInteraccion(Vector3f origenCamara, Vector3f dirCamara) {
        ObjetoSuelo obj = buscarObjetoMirado(origenCamara, dirCamara, 3.2f);
        if (obj == null) {
            return null;
        }
        if (obj.esC4) {
            return "Pulsa [E] para recoger Bomba C4";
        }
        if (obj.indiceArma >= 0 && obj.indiceArma < Arsenal.ARSENAL.length) {
            return "Pulsa [E] para recoger " + Arsenal.ARSENAL[obj.indiceArma].nombre;
        }
        return null;
    }

    public void recogerObjetoManual(ObjetoSuelo objeto, EventoRecogidaListener listener) {
        if (objeto == null || listener == null || !objetos.contains(objeto)) {
            return;
        }
        if (objeto.esC4) {
            listener.alRecogerC4Jugador();
            eliminarObjeto(objeto);
        } else if (listener.alRecogerArmaJugador(objeto.indiceArma, objeto.balasCargador, objeto.balasReserva, false)) {
            eliminarObjeto(objeto);
        }
    }

    public void actualizar(float tpf, Vector3f posJugador, boolean jugadorVivo, int equipoJugador,
                           boolean jugadorTieneC4, int slotPistola, int slotPrincipal,
                           List<Bot> listaBots, boolean modoTieneC4, boolean bombaPlantada,
                           EventoRecogidaListener listener) {
        float dt = Math.min(tpf, 0.05f);
        Iterator<ObjetoSuelo> it = objetos.iterator();
        while (it.hasNext()) {
            ObjetoSuelo obj = it.next();
            obj.faseFlote += dt * 3.0f;
            obj.nodoVisual.rotate(0f, dt * 1.4f, 0f);
            float offsetFlote = FastMath.sin(obj.faseFlote) * 0.025f;
            obj.nodoVisual.setLocalTranslation(obj.posicion.x, obj.posicion.y + offsetFlote, obj.posicion.z);

            if (obj.cooldownRecogida > 0f) {
                obj.cooldownRecogida -= dt;
                continue;
            }

            if (jugadorVivo && posJugador != null && posJugador.distance(obj.posicion) <= 1.75f && listener != null) {
                if (obj.esC4 && modoTieneC4 && !bombaPlantada && equipoJugador == ConstantesJuego.EQUIPO_TERRORISTA && !jugadorTieneC4) {
                    listener.alRecogerC4Jugador();
                    nodoRaiz.detachChild(obj.nodoVisual);
                    it.remove();
                    continue;
                }
                if (!obj.esC4 && obj.indiceArma >= 0 && obj.indiceArma < Arsenal.ARSENAL.length) {
                    int cat = Arsenal.ARSENAL[obj.indiceArma].categoria;
                    boolean huecoLibre = (cat == 0 && slotPistola < 0) || (cat != 0 && slotPrincipal < 0);
                    if (huecoLibre && listener.alRecogerArmaJugador(obj.indiceArma, obj.balasCargador, obj.balasReserva, true)) {
                        nodoRaiz.detachChild(obj.nodoVisual);
                        it.remove();
                        continue;
                    }
                }
            }

            if (obj.esC4 && modoTieneC4 && !bombaPlantada && listaBots != null) {
                for (Bot b : listaBots) {
                    if (b.estaVivo() && b.getEquipo() == ConstantesJuego.EQUIPO_TERRORISTA && b.getPosicion().distance(obj.posicion) <= 1.8f) {
                        b.setTieneC4(true);
                        nodoRaiz.detachChild(obj.nodoVisual);
                        it.remove();
                        break;
                    }
                }
            }
        }
    }

    private void eliminarObjeto(ObjetoSuelo obj) {
        objetos.remove(obj);
        if (obj.nodoVisual != null) {
            nodoRaiz.detachChild(obj.nodoVisual);
        }
    }

    public void limpiarTodo() {
        nodoRaiz.detachAllChildren();
        objetos.clear();
    }
}
