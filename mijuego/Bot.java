package com.mijuego;

import java.util.ArrayList;
import java.util.List;
import com.jme3.asset.AssetManager;
import com.jme3.bullet.BulletAppState;
import com.jme3.bullet.collision.shapes.CapsuleCollisionShape;
import com.jme3.bullet.control.CharacterControl;
import com.jme3.collision.CollisionResult;
import com.jme3.collision.CollisionResults;
import com.jme3.math.ColorRGBA;
import com.jme3.math.FastMath;
import com.jme3.math.Quaternion;
import com.jme3.math.Ray;
import com.jme3.math.Vector3f;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.Spatial;

public class Bot {

    public static final int ROL_ASALTO = 0;
    public static final int ROL_FLANQUEADOR = 1;
    public static final int ROL_GUARDIAN = 2;

    public enum EstadoTactico {
        PATRULLAR_RUTA,
        COMBATE,
        CUBRIRSE_RECARGA,
        PERSEGUIR_ENEMIGO,
        OBJETIVO_C4
    }

    private final int id;
    private int equipo;
    private int rolTactico;
    private int vida = 100;
    private boolean vivo = true;
    private boolean enEspacioFisico = false;
    private float tiempoParaReaparecer = 0f;

    // Estadísticas para TAB y Carrera de Armamento
    private int bajas = 0;
    private int muertes = 0;
    private int nivelArmaGunGame = 0;

    // Modo Bomba (C4)
    private boolean tieneC4 = false;
    private float progresoAccionBomba = 0f;
    private boolean plantoBombaEsteFrame = false;
    private String sitioPlantadoEsteFrame = null;
    private boolean desactivoBombaEsteFrame = false;
    private String sitioObjetivoRonda = "A";

    private boolean agachado = false;
    private EstadoTactico estadoTactico = EstadoTactico.PATRULLAR_RUTA;

    private final AssetManager assetManager;
    private final Node nodo;
    private Node modeloTactico;
    private Spatial mochilaC4;
    private final CharacterControl controlFisico;
    private final AnimadorPersonajes3D animador = new AnimadorPersonajes3D();

    // Navegacion por grafo de waypoints + evasion local
    private final List<Vector3f> rutaWaypoints = new ArrayList<>();
    private int indiceWaypoint = 0;
    private Vector3f destinoFinalRuta;
    private float temporizadorCambioRuta = 4.5f;

    // Limita los raycasts de percepcion y navegacion: no es necesario repetirlos 60 veces/segundo.
    private float temporizadorPercepcion = 0f;
    private static final float INTERVALO_PERCEPCION = 0.22f;
    private Vector3f objetivoVisibleCache = null;
    private Bot botObjetivoCache = null;
    private boolean objetivoCacheEsJugador = false;
    private float temporizadorRaycastNavegacion = 0f;

    // Combate, percepcion y memoria tactica
    private float tiempoAvistamiento = 0f;
    private float temporizadorStrafe = 0f;
    private float temporizadorRafaga = 0f;
    private float enfriamientoSalto = 0f;
    private float cooldownEvasion = 0f;
    private float tiempoEvasion = 0f;
    private int direccionLateral = 1;
    private int rafagaRestanteEnSerie = 0;
    private int balasEnCargador = 20;
    private boolean recargando = false;
    private float tiempoRecargaRestante = 0f;
    private int tirosEnRafagaActual = 0;

    private Vector3f ultimaPosicionEnemigoVista = null;
    private Vector3f direccionUltimaVista = new Vector3f();
    private float tiempoMemoriaEnemigo = 0f;
    private Vector3f puntoMiradaSuave = null;

    private Vector3f ultimaMuestraPos = null;
    private float temporizadorMuestra = 0f;

    private float yawActual = 0f;
    private boolean ultimoModoFFA = false;

    // Salida de eventos por frame hacia Juego3D
    private boolean disparoEsteFrame = false;
    private int danoEsteFrame = 0;
    private boolean headshotEsteFrame = false;
    private boolean impactoJugadorEsteFrame = false;
    private Bot botImpactadoEsteFrame = null;
    private Vector3f origenDisparo = new Vector3f();
    private Vector3f destinoDisparo = new Vector3f();

    // Utilidad / Granadas de bots
    private int granadasRestantes = 1;
    private float cooldownGranada = 6.0f;
    private boolean lanzoGranadaEsteFrame = false;
    private int tipoGranadaLanzada = ConstantesJuego.GRANADA_FLASH;
    private Vector3f origenGranadaLanzada = new Vector3f();
    private Vector3f dirGranadaLanzada = new Vector3f();

    // Economia y equipamiento
    private int dineroBot = 800;
    private int indiceArmaEquipada = -1;
    private int indiceArmaVisual = -99;
    private boolean tieneBlindajeBot = false;
    private String planCompraActual = "PISTOLA";

    public Bot(int id, int equipo, AssetManager assetManager, BulletAppState motorFisicas,
               Node mundoDisparable, MapaBase mapaActual) {
        this.id = id;
        this.equipo = equipo;
        this.rolTactico = id % 3;
        this.assetManager = assetManager;
        this.nodo = new Node("Bot_" + id);

        CapsuleCollisionShape capsula = new CapsuleCollisionShape(0.5f, 1.8f, 1);
        controlFisico = new CharacterControl(capsula, 0.35f);
        controlFisico.setJumpSpeed(14f);
        controlFisico.setFallSpeed(30f);
        controlFisico.setGravity(30f);

        reconstruirModeloVisual(false);
        reaparecer(motorFisicas, mundoDisparable, false, mapaActual);
    }

    private void reconstruirModeloVisual(boolean esFFA) {
        this.ultimoModoFFA = esFFA;
        int armaObj = getIndiceArmaActual();
        this.indiceArmaVisual = armaObj;
        boolean teniaC4 = this.tieneC4;

        if (modeloTactico != null) {
            modeloTactico.removeFromParent();
        }
        animador.limpiarTodo();

        modeloTactico = ModelosDetallados.crearModeloJugadorTactico(
                assetManager,
                "ModeloBot_" + id,
                equipo,
                esFFA,
                armaObj,
                "idBot",
                id
        );
        modeloTactico.setLocalScale(1.20f);
        nodo.setLocalTranslation(Vector3f.ZERO);
        nodo.setLocalRotation(Quaternion.IDENTITY);
        modeloTactico.setLocalTranslation(0f, -1.46f, 0f);
        nodo.attachChild(modeloTactico);

        mochilaC4 = modeloTactico.getChild("MochilaC4");
        if (mochilaC4 != null) {
            mochilaC4.setCullHint(teniaC4 ? Spatial.CullHint.Inherit : Spatial.CullHint.Always);
        }
    }

    public void actualizarAspectoModo(boolean esFFA) {
        if (this.ultimoModoFFA != esFFA || modeloTactico == null) {
            reconstruirModeloVisual(esFFA);
        }
    }

    public void setEquipo(int nuevoEquipo) {
        if (this.equipo != nuevoEquipo) {
            this.equipo = nuevoEquipo;
            reconstruirModeloVisual(ultimoModoFFA);
        }
    }

    public int getEquipo() { return equipo; }
    public boolean estaVivo() { return vivo; }
    public EstadoTactico getEstadoTactico() { return estadoTactico; }

    public void setTieneC4(boolean tieneC4) {
        this.tieneC4 = tieneC4 && vivo && (equipo == ConstantesJuego.EQUIPO_TERRORISTA);
        if (mochilaC4 != null) {
            mochilaC4.setCullHint(this.tieneC4 ? Spatial.CullHint.Inherit : Spatial.CullHint.Always);
        }
    }

    public boolean tieneC4() { return tieneC4; }

    public void registrarBaja() {
        bajas++;
        nivelArmaGunGame = Math.min(Arsenal.ARSENAL.length, nivelArmaGunGame + 1);
        int armaObj = getIndiceArmaActual();
        if (armaObj != indiceArmaVisual) {
            reconstruirModeloVisual(ultimoModoFFA);
            recargarCargadorCompleto();
        }
    }

    public int getBajas() { return bajas; }
    public int getMuertes() { return muertes; }
    public int getNivelArmaGunGame() { return nivelArmaGunGame; }

    public void reiniciarEstadisticas() {
        bajas = 0;
        muertes = 0;
        nivelArmaGunGame = 0;
        reconstruirModeloVisual(ultimoModoFFA);
    }

    public float getTiempoParaReaparecer() { return tiempoParaReaparecer; }
    public void reducirTiempoReaparicion(float tpf) {
        if (!vivo && tiempoParaReaparecer > 0f) {
            tiempoParaReaparecer = Math.max(0f, tiempoParaReaparecer - tpf);
        }
    }

    public void alertarPorRuido(Vector3f posRuido, float radioAudicion) {
        if (!vivo || posRuido == null) return;
        float dist = getPosicion().distance(posRuido);
        if (dist <= radioAudicion && tiempoAvistamiento <= 0f) {
            ultimaPosicionEnemigoVista = posRuido.add(0f, 0.8f, 0f);
            tiempoMemoriaEnemigo = Math.max(tiempoMemoriaEnemigo, 2.8f);
            Vector3f dir = ultimaPosicionEnemigoVista.subtract(getPosicion());
            dir.y = 0f;
            if (dir.lengthSquared() > 0.01f) {
                direccionUltimaVista = dir.normalizeLocal();
            }
        }
    }

    public int recibirDano(int cantidad) {
        if (!vivo) return 0;
        int danoFinal = cantidad;
        if (tieneBlindajeBot) {
            danoFinal = Math.max(1, Math.round(cantidad * 0.78f));
        }
        vida -= danoFinal;
        animador.registrarImpactoEntidad("Bot_" + id);
        direccionLateral *= -1;
        temporizadorStrafe = 0.65f + FastMath.nextRandomFloat() * 0.45f;
        return vida;
    }

    public void morir(BulletAppState motorFisicas, Node mundoDisparable) {
        if (vivo) {
            muertes++;
        }
        vivo = false;
        vida = 0;
        tiempoParaReaparecer = 2.8f;
        tieneC4 = false;
        progresoAccionBomba = 0f;
        recargando = false;
        tiempoRecargaRestante = 0f;
        if (mochilaC4 != null) {
            mochilaC4.setCullHint(Spatial.CullHint.Always);
        }
        disparoEsteFrame = false;
        danoEsteFrame = 0;
        headshotEsteFrame = false;
        impactoJugadorEsteFrame = false;
        botImpactadoEsteFrame = null;
        lanzoGranadaEsteFrame = false;
        controlFisico.setWalkDirection(Vector3f.ZERO);
        if (nodo.getParent() != null) {
            mundoDisparable.detachChild(nodo);
        }
        if (enEspacioFisico) {
            motorFisicas.getPhysicsSpace().remove(controlFisico);
            enEspacioFisico = false;
        }
    }

    private void recargarCargadorCompleto() {
        Arsenal.Arma a = Arsenal.obtenerArma(getIndiceArmaActual());
        balasEnCargador = (a != null) ? a.cargador : 25;
        recargando = false;
        tiempoRecargaRestante = 0f;
    }

    public void reaparecer(BulletAppState motorFisicas, Node mundoDisparable, boolean spawnFFA, MapaBase mapaActual) {
        vivo = true;
        vida = 100;
        tiempoParaReaparecer = 0f;
        agachado = false;
        estadoTactico = EstadoTactico.PATRULLAR_RUTA;
        progresoAccionBomba = 0f;
        plantoBombaEsteFrame = false;
        sitioPlantadoEsteFrame = null;
        desactivoBombaEsteFrame = false;
        disparoEsteFrame = false;
        danoEsteFrame = 0;
        headshotEsteFrame = false;
        impactoJugadorEsteFrame = false;
        botImpactadoEsteFrame = null;
        lanzoGranadaEsteFrame = false;
        ultimaPosicionEnemigoVista = null;
        direccionUltimaVista = new Vector3f();
        puntoMiradaSuave = null;
        tiempoMemoriaEnemigo = 0f;
        tiempoAvistamiento = 0f;
        enfriamientoSalto = 0f;
        cooldownEvasion = 0f;
        tiempoEvasion = 0f;
        temporizadorMuestra = 0f;
        temporizadorPercepcion = (id % 5) * 0.018f;
        objetivoVisibleCache = null;
        botObjetivoCache = null;
        objetivoCacheEsJugador = false;
        temporizadorRaycastNavegacion = 0f;
        rafagaRestanteEnSerie = 0;
        tirosEnRafagaActual = 0;
        granadasRestantes = 1;
        cooldownGranada = 5.0f + FastMath.nextRandomFloat() * 5.0f;
        direccionLateral = (FastMath.nextRandomFloat() < 0.5f) ? 1 : -1;
        temporizadorRafaga = 0.35f + FastMath.nextRandomFloat() * 0.45f;
        rolTactico = (id + bajas + muertes) % 3;
        sitioObjetivoRonda = ((id + bajas) % 2 == 0) ? "A" : "B";

        recargarCargadorCompleto();
        actualizarAspectoModo(spawnFFA);

        if (nodo.getParent() == null) {
            mundoDisparable.attachChild(nodo);
        }
        if (!enEspacioFisico) {
            motorFisicas.getPhysicsSpace().add(controlFisico);
            enEspacioFisico = true;
        }

        Vector3f spawn;
        if (mapaActual != null) {
            spawn = spawnFFA
                ? mapaActual.obtenerSpawnFFA()
                : mapaActual.obtenerSpawnPorIndice(equipo, id);
        } else {
            spawn = spawnFFA
                ? ConstantesJuego.obtenerPuntoSpawnFFA()
                : ConstantesJuego.obtenerPuntoSpawnAleatorio(equipo);
        }

        controlFisico.setWalkDirection(Vector3f.ZERO);
        controlFisico.setPhysicsLocation(spawn);
        nodo.setLocalTranslation(Vector3f.ZERO);
        nodo.setLocalRotation(Quaternion.IDENTITY);
        ultimaMuestraPos = spawn.clone();
        yawActual = FastMath.atan2(-spawn.x, -spawn.z);
        animador.actualizarEntidad(0.016f, "Bot_" + id, modeloTactico, spawn.add(0f, -1.36f, 0f), yawActual, true, false, false);

        rutaWaypoints.clear();
        indiceWaypoint = 0;
        elegirSiguienteObjetivoTactico(mapaActual, spawn, false, null, null, null);
    }

    private void asignarRutaHacia(MapaBase mapaActual, Vector3f miPos, Vector3f destino) {
        if (destino == null) return;
        float limite = ConstantesJuego.MITAD_MAPA - 6.5f;
        Vector3f destSeguro = new Vector3f(
            FastMath.clamp(destino.x, -limite, limite),
            1.5f,
            FastMath.clamp(destino.z, -limite, limite)
        );
        destinoFinalRuta = destSeguro;
        rutaWaypoints.clear();
        indiceWaypoint = 0;
        if (mapaActual != null) {
            rutaWaypoints.addAll(mapaActual.calcularRutaWaypoints(miPos, destSeguro));
        } else {
            rutaWaypoints.add(destSeguro);
        }
    }

    private Vector3f obtenerWaypointActual() {
        if (rutaWaypoints.isEmpty()) {
            return destinoFinalRuta;
        }
        int idx = Math.min(indiceWaypoint, rutaWaypoints.size() - 1);
        return rutaWaypoints.get(idx);
    }

    /**
     * Planifica la ruta tactica por grafo de waypoints segun situacion de bomba, rol y memoria.
     */
    private void elegirSiguienteObjetivoTactico(
            MapaBase mapaActual, Vector3f miPos, boolean bombaPlantada, Vector3f posBombaPlantada,
            Vector3f posC4Caida, Vector3f posPortadorC4Aliado) {

        if (mapaActual == null) {
            asignarRutaHacia(null, miPos, new Vector3f(0f, 1.5f, 0f));
            temporizadorCambioRuta = 5.0f;
            return;
        }

        // 1. Bomba plantada: CTs rotan a desactivar; Ts defienden angulos cercanos
        if (bombaPlantada && posBombaPlantada != null) {
            if (equipo == ConstantesJuego.EQUIPO_ANTITERRORISTA) {
                asignarRutaHacia(mapaActual, miPos, posBombaPlantada);
            } else {
                String sitioC4 = (posBombaPlantada.x < 0f) ? "A" : "B";
                Vector3f puntoGuardia = mapaActual.obtenerPuntoDefensa(sitioC4, id + bajas);
                asignarRutaHacia(mapaActual, miPos, puntoGuardia);
            }
            temporizadorCambioRuta = 5.5f;
            return;
        }

        // 2. Terrorista con C4: ruta directa al sitio objetivo A o B
        if (tieneC4) {
            Vector3f centroSitio = "A".equals(sitioObjetivoRonda) ? mapaActual.centroZonaA : mapaActual.centroZonaB;
            Vector3f destC4 = new Vector3f(
                centroSitio.x + (FastMath.nextRandomFloat() - 0.5f) * 2.2f,
                1.5f,
                centroSitio.z + (FastMath.nextRandomFloat() - 0.5f) * 2.2f
            );
            asignarRutaHacia(mapaActual, miPos, destC4);
            temporizadorCambioRuta = 9.0f;
            return;
        }

        // 3. C4 caido en el suelo: Terrorista mas cercano va a recogerlo
        if (equipo == ConstantesJuego.EQUIPO_TERRORISTA && posC4Caida != null) {
            asignarRutaHacia(mapaActual, miPos, posC4Caida);
            temporizadorCambioRuta = 5.0f;
            return;
        }

        // 4. Memoria de enemigo reciente (solo si no estamos recargando/heridos)
        if (ultimaPosicionEnemigoVista != null && tiempoMemoriaEnemigo > 0f && vida >= 38 && !recargando) {
            Vector3f prediccion = ultimaPosicionEnemigoVista.add(direccionUltimaVista.mult(3.5f));
            asignarRutaHacia(mapaActual, miPos, prediccion);
            temporizadorCambioRuta = 3.5f;
            return;
        }

        // 5. Logica diferenciada por bando y rol tactico
        Vector3f candidato;
        if (equipo == ConstantesJuego.EQUIPO_ANTITERRORISTA) {
            // CTs cubren sitios A, B y Mid antes de que planten
            if (rolTactico == ROL_GUARDIAN) {
                String sitio = (id % 2 == 0) ? "A" : "B";
                candidato = mapaActual.obtenerPuntoDefensa(sitio, id);
            } else if (rolTactico == ROL_FLANQUEADOR) {
                candidato = mapaActual.obtenerPuntoDefensa("MID", id);
            } else {
                String sitio = ((id + bajas) % 2 == 0) ? "A" : "B";
                candidato = mapaActual.obtenerPuntoDefensa(sitio, id + 1);
            }
            temporizadorCambioRuta = 7.5f + FastMath.nextRandomFloat() * 2.5f;
        } else {
            // Terroristas: escoltan al portador de C4 o toman carriles / flancos
            if (rolTactico == ROL_ASALTO && posPortadorC4Aliado != null) {
                candidato = posPortadorC4Aliado.add((FastMath.nextRandomFloat() - 0.5f) * 4f, 0f, (FastMath.nextRandomFloat() - 0.5f) * 4f);
                temporizadorCambioRuta = 4.5f;
            } else if (rolTactico == ROL_FLANQUEADOR) {
                candidato = (FastMath.nextRandomFloat() < 0.5f)
                        ? mapaActual.obtenerPuntoDefensa("MID", id)
                        : mapaActual.centroZonaB.add(0f, 1.5f, 4f);
                temporizadorCambioRuta = 6.5f + FastMath.nextRandomFloat() * 2.0f;
            } else {
                candidato = ((id + bajas) % 2 == 0)
                        ? mapaActual.centroZonaA.add(0f, 1.5f, 0f)
                        : mapaActual.centroZonaB.add(0f, 1.5f, 0f);
                temporizadorCambioRuta = 6.5f + FastMath.nextRandomFloat() * 2.0f;
            }
        }

        asignarRutaHacia(mapaActual, miPos, candidato);
    }

    private boolean estaEnConoVision(Vector3f misOjos, Vector3f objetivoOjos, float dist) {
        if (dist <= 5.5f) {
            return true; // Percepcion cercana de proximidad
        }
        Vector3f haciaObj = objetivoOjos.subtract(misOjos);
        haciaObj.y = 0f;
        if (haciaObj.lengthSquared() < 0.001f) return true;
        haciaObj.normalizeLocal();

        Vector3f frente = new Vector3f(FastMath.sin(yawActual), 0f, FastMath.cos(yawActual));
        float dot = frente.dot(haciaObj);
        // Cono amplio (~125 grados totales) si patrulla; aun mas amplio si ya estaba alerta
        float umbralCos = (tiempoMemoriaEnemigo > 0f || tiempoAvistamiento > 0f) ? 0.05f : 0.42f;
        return dot >= umbralCos;
    }

    private boolean tieneLineaVision(Vector3f origenOjos, Vector3f objetivoOjos, Node nodoMapa, GestorGranadas gestorGranadas) {
        if (nodoMapa == null) return true;
        float dist = origenOjos.distance(objetivoOjos);
        if (dist > 56f) return false;
        if (!estaEnConoVision(origenOjos, objetivoOjos, dist)) return false;
        if (gestorGranadas != null && gestorGranadas.lineaBloqueadaPorHumo(origenOjos, objetivoOjos)) return false;
        Vector3f dir = objetivoOjos.subtract(origenOjos).normalizeLocal();
        Ray rayo = new Ray(origenOjos, dir);
        CollisionResults obstaculos = new CollisionResults();
        nodoMapa.collideWith(rayo, obstaculos);
        return obstaculos.size() == 0 || obstaculos.getClosestCollision().getDistance() >= dist - 0.35f;
    }

    private boolean tieneAliadoEnLineaTiro(Vector3f origen, Vector3f dirNorm, float distObjetivo, List<Bot> todosLosBots, boolean esFFA) {
        if (esFFA || todosLosBots == null) return false;
        for (Bot otro : todosLosBots) {
            if (otro == this || !otro.estaVivo() || otro.getEquipo() != this.equipo) continue;
            Vector3f centroOtro = otro.getPosicion().add(0f, 0.2f, 0f);
            Vector3f hacia = centroOtro.subtract(origen);
            float proy = hacia.dot(dirNorm);
            if (proy > 0.4f && proy < distObjetivo - 0.4f) {
                Vector3f masCercano = origen.add(dirNorm.mult(proy));
                if (masCercano.distance(centroOtro) < 0.65f) {
                    return true;
                }
            }
        }
        return false;
    }

    private float medirDistanciaObstaculo(Vector3f miPos, Vector3f dirHorizontal, float alturaOffset, Node nodoMapa, float maxDist) {
        if (nodoMapa == null || dirHorizontal.lengthSquared() < 0.0001f) return maxDist;
        Vector3f origen = miPos.add(0f, alturaOffset, 0f);
        Ray rayo = new Ray(origen, dirHorizontal.normalize());
        CollisionResults res = new CollisionResults();
        nodoMapa.collideWith(rayo, res);
        if (res.size() > 0) {
            float d = res.getClosestCollision().getDistance();
            if (d <= maxDist) {
                return d;
            }
        }
        return maxDist;
    }

    private Vector3f rotarHorizontal(Vector3f dir, float anguloRad) {
        float cos = FastMath.cos(anguloRad);
        float sin = FastMath.sin(anguloRad);
        return new Vector3f(
            dir.x * cos - dir.z * sin,
            0f,
            dir.x * sin + dir.z * cos
        ).normalizeLocal();
    }

    private Vector3f aplicarNavegacionYObstaculos(
            float tpf, Vector3f miPos, Vector3f movimientoDeseado, Node nodoMapa, MapaBase mapaActual,
            boolean bombaPlantada, Vector3f posBombaPlantada, Vector3f posC4Caida, Vector3f posPortadorC4) {

        if (enfriamientoSalto > 0f) enfriamientoSalto = Math.max(0f, enfriamientoSalto - tpf);
        if (cooldownEvasion > 0f) cooldownEvasion = Math.max(0f, cooldownEvasion - tpf);

        if (movimientoDeseado.lengthSquared() < 0.0001f) {
            ultimaMuestraPos = miPos.clone();
            temporizadorMuestra = 0f;
            temporizadorRaycastNavegacion = 0f;
            return movimientoDeseado;
        }

        // CharacterControl ya resuelve la colision; la anticipacion de obstaculos puede muestrearse
        // a ~7 Hz en el perfil Intel UHD, sin lanzar varios rayos por bot en cada frame.
        temporizadorRaycastNavegacion -= tpf;
        if (temporizadorRaycastNavegacion > 0f) {
            return movimientoDeseado;
        }
        temporizadorRaycastNavegacion = 0.20f;

        temporizadorMuestra += tpf;
        if (temporizadorMuestra >= 1.15f) {
            temporizadorMuestra = 0f;
            if (ultimaMuestraPos != null) {
                float desplazado = new Vector3f(miPos.x, 0f, miPos.z)
                    .distance(new Vector3f(ultimaMuestraPos.x, 0f, ultimaMuestraPos.z));
                if (desplazado < 0.45f && cooldownEvasion <= 0f) {
                    tiempoEvasion = 0.85f;
                    cooldownEvasion = 1.6f;
                    direccionLateral *= -1;
                    // Avanzar waypoint o replanificar si quedo atascado
                    if (!rutaWaypoints.isEmpty() && indiceWaypoint + 1 < rutaWaypoints.size()) {
                        indiceWaypoint++;
                    } else {
                        elegirSiguienteObjetivoTactico(mapaActual, miPos, bombaPlantada, posBombaPlantada, posC4Caida, posPortadorC4);
                    }
                }
            }
            ultimaMuestraPos = miPos.clone();
        }

        float magnitud = movimientoDeseado.length();
        Vector3f dirBase = movimientoDeseado.normalize();

        if (tiempoEvasion > 0f) {
            tiempoEvasion = Math.max(0f, tiempoEvasion - tpf);
            Vector3f lateral = new Vector3f(-dirBase.z, 0f, dirBase.x).multLocal(direccionLateral);
            if (medirDistanciaObstaculo(miPos, lateral, 0.35f, nodoMapa, 1.5f) > 1.0f) {
                return lateral.normalizeLocal().multLocal(magnitud);
            }
        }

        float distFrente = medirDistanciaObstaculo(miPos, dirBase, 0.35f, nodoMapa, 1.45f);
        float distRodilla = medirDistanciaObstaculo(miPos, dirBase, -0.35f, nodoMapa, 1.25f);

        if (distRodilla < 1.10f && distFrente > 1.25f && controlFisico.onGround() && enfriamientoSalto <= 0f && !agachado) {
            controlFisico.jump();
            enfriamientoSalto = 0.85f;
        }

        if (distFrente < 1.35f) {
            Vector3f dirIzq = rotarHorizontal(dirBase, 0.78f);
            Vector3f dirDer = rotarHorizontal(dirBase, -0.78f);
            float libreIzq = medirDistanciaObstaculo(miPos, dirIzq, 0.35f, nodoMapa, 2.4f);
            float libreDer = medirDistanciaObstaculo(miPos, dirDer, 0.35f, nodoMapa, 2.4f);
            return ((libreIzq >= libreDer) ? dirIzq : dirDer).mult(magnitud);
        }

        return movimientoDeseado;
    }

    public void actualizar(float tpf, Vector3f posOjosJugador, boolean jugadorVivo, int equipoJugador,
                           List<Bot> todosLosBots, MapaBase mapaActual, GestorGranadas gestorGranadas,
                           boolean modoTieneC4, boolean bombaPlantada, Vector3f posBombaPlantada,
                           boolean esTodosContraTodos, int dificultad) {
        actualizar(tpf, posOjosJugador, jugadorVivo, equipoJugador, todosLosBots, mapaActual,
                gestorGranadas, modoTieneC4, bombaPlantada, posBombaPlantada, null, esTodosContraTodos, dificultad);
    }

    public void actualizar(float tpf, Vector3f posOjosJugador, boolean jugadorVivo, int equipoJugador,
                           List<Bot> todosLosBots, MapaBase mapaActual, GestorGranadas gestorGranadas,
                           boolean modoTieneC4, boolean bombaPlantada, Vector3f posBombaPlantada,
                           Vector3f posC4Caida, boolean esTodosContraTodos, int dificultad) {

        disparoEsteFrame = false;
        danoEsteFrame = 0;
        headshotEsteFrame = false;
        impactoJugadorEsteFrame = false;
        botImpactadoEsteFrame = null;
        plantoBombaEsteFrame = false;
        sitioPlantadoEsteFrame = null;
        desactivoBombaEsteFrame = false;
        lanzoGranadaEsteFrame = false;

        if (!vivo) return;

        int armaObj = getIndiceArmaActual();
        if (armaObj != indiceArmaVisual) {
            reconstruirModeloVisual(esTodosContraTodos);
        }

        Node nodoMapa = (mapaActual != null) ? mapaActual.getNodoMapa() : null;
        Vector3f miPos = controlFisico.getPhysicsLocation();
        float alturaOjos = agachado ? 0.30f : 0.80f;
        Vector3f misOjos = miPos.add(0f, alturaOjos, 0f);

        // 1. Recarga activa
        Arsenal.Arma armaActualObj = Arsenal.obtenerArma(armaObj);
        if (recargando) {
            tiempoRecargaRestante -= tpf;
            if (tiempoRecargaRestante <= 0f) {
                recargarCargadorCompleto();
            }
        } else if (balasEnCargador <= 0) {
            recargando = true;
            tiempoRecargaRestante = (armaActualObj != null) ? armaActualObj.tiempoRecarga : 2.0f;
            tirosEnRafagaActual = 0;
            rafagaRestanteEnSerie = 0;
        }

        if (cooldownGranada > 0f) {
            cooldownGranada = Math.max(0f, cooldownGranada - tpf);
        }

        // 2. Localizar portador de C4 aliado para escoltarlo
        Vector3f posPortadorC4 = null;
        if (modoTieneC4 && !bombaPlantada && equipo == ConstantesJuego.EQUIPO_TERRORISTA && !tieneC4) {
            if (jugadorVivo && equipoJugador == ConstantesJuego.EQUIPO_TERRORISTA) {
                // Opcional: podrian ir juntos hacia sitio
            }
            for (Bot otro : todosLosBots) {
                if (otro != this && otro.estaVivo() && otro.tieneC4()) {
                    posPortadorC4 = otro.getPosicion();
                    break;
                }
            }
        }

        // 3. Deteccion visual escalonada. Los raycasts contra el mapa son costosos;
        // cada bot actualiza percepcion a ~4.5 Hz, desfasado respecto a los demas.
        Vector3f objetivoVisibleOjos = null;
        Bot botObjetivo = null;
        boolean objetivoEsJugador = false;

        temporizadorPercepcion -= tpf;
        if (temporizadorPercepcion <= 0f) {
            temporizadorPercepcion = INTERVALO_PERCEPCION + (id % 4) * 0.006f;

            Vector3f mejorObjetivo = null;
            Bot mejorBot = null;
            boolean mejorEsJugador = false;
            float menorDistVisible = Float.MAX_VALUE;

            if (jugadorVivo && (esTodosContraTodos || equipoJugador != this.equipo) && posOjosJugador != null) {
                float distJ = misOjos.distance(posOjosJugador);
                if (distJ < menorDistVisible && tieneLineaVision(misOjos, posOjosJugador, nodoMapa, gestorGranadas)) {
                    menorDistVisible = distJ;
                    mejorObjetivo = posOjosJugador.clone();
                    mejorEsJugador = true;
                }
            }

            for (Bot otro : todosLosBots) {
                if (otro == this || !otro.estaVivo()) continue;
                if (!esTodosContraTodos && otro.getEquipo() == this.equipo) continue;

                Vector3f ojosOtro = otro.getPosicion().add(0f, 0.72f, 0f);
                float distB = misOjos.distance(ojosOtro);
                if (distB < menorDistVisible && tieneLineaVision(misOjos, ojosOtro, nodoMapa, gestorGranadas)) {
                    menorDistVisible = distB;
                    mejorObjetivo = ojosOtro.clone();
                    mejorBot = otro;
                    mejorEsJugador = false;
                }
            }

            objetivoVisibleCache = mejorObjetivo;
            botObjetivoCache = mejorBot;
            objetivoCacheEsJugador = mejorEsJugador;
        }

        // Si el objetivo era un bot que ha muerto entre muestras, invalidar la memoria visual.
        if (botObjetivoCache != null && !botObjetivoCache.estaVivo()) {
            objetivoVisibleCache = null;
            botObjetivoCache = null;
            objetivoCacheEsJugador = false;
        }

        if (objetivoVisibleCache != null) {
            objetivoVisibleOjos = objetivoVisibleCache;
            botObjetivo = botObjetivoCache;
            objetivoEsJugador = objetivoCacheEsJugador;
        }

        if (objetivoVisibleOjos != null) {
            tiempoAvistamiento += tpf;
            if (ultimaPosicionEnemigoVista != null) {
                Vector3f delta = objetivoVisibleOjos.subtract(ultimaPosicionEnemigoVista);
                delta.y = 0f;
                if (delta.lengthSquared() > 0.04f) {
                    direccionUltimaVista = delta.normalizeLocal();
                }
            }
            ultimaPosicionEnemigoVista = objetivoVisibleOjos.clone();
            tiempoMemoriaEnemigo = 4.2f;

            // Seguimiento suavizado de punteria (evita aimbot magnetico instantaneo)
            float velTrack = (dificultad == ConfiguracionPartida.DIFICULTAD_ELITE) ? 11.5f
                    : (dificultad == ConfiguracionPartida.DIFICULTAD_RECLUTA ? 5.2f : 8.0f);
            if (puntoMiradaSuave == null) {
                // Pequeño desfase inicial realista al detectar al enemigo
                puntoMiradaSuave = objetivoVisibleOjos.add(
                        (FastMath.nextRandomFloat() - 0.5f) * 0.65f,
                        -0.25f,
                        (FastMath.nextRandomFloat() - 0.5f) * 0.65f
                );
            } else {
                puntoMiradaSuave.interpolateLocal(objetivoVisibleOjos, Math.min(1f, tpf * velTrack));
            }
        } else {
            tiempoAvistamiento = 0f;
            rafagaRestanteEnSerie = 0;
            tirosEnRafagaActual = Math.max(0, tirosEnRafagaActual - 1);
            puntoMiradaSuave = null;

            // Recarga tactica preventiva si no hay enemigo a la vista y queda menos de 35% del cargador
            if (!recargando && armaActualObj != null && balasEnCargador < Math.max(3, armaActualObj.cargador / 3)) {
                recargando = true;
                tiempoRecargaRestante = armaActualObj.tiempoRecarga;
            }

            if (tiempoMemoriaEnemigo > 0f) {
                tiempoMemoriaEnemigo = Math.max(0f, tiempoMemoriaEnemigo - tpf);
                if (tiempoMemoriaEnemigo <= 0f) {
                    ultimaPosicionEnemigoVista = null;
                }
            }
        }

        // 4. Uso tactico de granada cuando el enemigo esta tras cobertura o antes de entrar a sitio
        if (!recargando && granadasRestantes > 0 && cooldownGranada <= 0f && dificultad >= ConfiguracionPartida.DIFICULTAD_TACTICO) {
            if (objetivoVisibleOjos == null && ultimaPosicionEnemigoVista != null && tiempoMemoriaEnemigo > 1.8f) {
                float distMem = misOjos.distance(ultimaPosicionEnemigoVista);
                if (distMem >= 9f && distMem <= 28f && FastMath.nextRandomFloat() < 0.03f) {
                    lanzoGranadaEsteFrame = true;
                    granadasRestantes--;
                    cooldownGranada = 16.0f;
                    tipoGranadaLanzada = (rolTactico == ROL_ASALTO)
                            ? ConstantesJuego.GRANADA_FLASH
                            : (FastMath.nextRandomFloat() < 0.55f ? ConstantesJuego.GRANADA_FRAG : ConstantesJuego.GRANADA_HUMO);
                    origenGranadaLanzada = misOjos.add(getDireccionVista().mult(0.6f));
                    Vector3f haciaMem = ultimaPosicionEnemigoVista.subtract(misOjos).normalizeLocal();
                    dirGranadaLanzada = haciaMem.add(0f, 0.24f, 0f).normalizeLocal();
                }
            }
        }

        // 5. Plantar / desactivar C4
        if (modoTieneC4 && mapaActual != null && !recargando) {
            if (!bombaPlantada && tieneC4 && objetivoVisibleOjos == null) {
                String sitioActual = mapaActual.obtenerSitioBombaEnPosicion(miPos);
                if (sitioActual != null) {
                    estadoTactico = EstadoTactico.OBJETIVO_C4;
                    agachado = true;
                    controlFisico.setWalkDirection(Vector3f.ZERO);
                    progresoAccionBomba += tpf;
                    if (progresoAccionBomba >= ConstantesJuego.TIEMPO_PLANTAR_C4) {
                        progresoAccionBomba = 0f;
                        setTieneC4(false);
                        plantoBombaEsteFrame = true;
                        sitioPlantadoEsteFrame = sitioActual;
                    }
                    animador.actualizarEntidad(tpf, "Bot_" + id, modeloTactico, miPos.add(0f, -1.36f, 0f), yawActual, vivo, false, true);
                    return;
                }
            }

            if (bombaPlantada && equipo == ConstantesJuego.EQUIPO_ANTITERRORISTA && posBombaPlantada != null && objetivoVisibleOjos == null) {
                float distBomba = new Vector3f(miPos.x, 0, miPos.z).distance(new Vector3f(posBombaPlantada.x, 0, posBombaPlantada.z));
                if (distBomba <= 2.9f) {
                    estadoTactico = EstadoTactico.OBJETIVO_C4;
                    agachado = true;
                    controlFisico.setWalkDirection(Vector3f.ZERO);
                    progresoAccionBomba += tpf;
                    if (progresoAccionBomba >= ConstantesJuego.TIEMPO_DESACTIVAR_C4) {
                        progresoAccionBomba = 0f;
                        desactivoBombaEsteFrame = true;
                    }
                    animador.actualizarEntidad(tpf, "Bot_" + id, modeloTactico, miPos.add(0f, -1.36f, 0f), yawActual, vivo, false, true);
                    return;
                }
            }
        }
        progresoAccionBomba = 0f;

        // 6. Movimiento tactico y seleccion de estado
        temporizadorStrafe -= tpf;
        if (temporizadorStrafe <= 0f) {
            temporizadorStrafe = 0.75f + FastMath.nextRandomFloat() * 0.90f;
            direccionLateral = (FastMath.nextRandomFloat() < 0.5f) ? 1 : -1;
        }

        Vector3f vectorCaminar = new Vector3f();
        Vector3f puntoMirar = null;
        float multArma = (armaActualObj != null) ? armaActualObj.multiplicadorVelocidad : 0.90f;
        float velBase = ((dificultad == ConfiguracionPartida.DIFICULTAD_ELITE) ? 0.165f
                : (dificultad == ConfiguracionPartida.DIFICULTAD_RECLUTA ? 0.138f : 0.152f)) * (0.95f + (multArma - 0.85f) * 0.4f);
        if (rolTactico == ROL_ASALTO) velBase *= 1.04f;

        boolean esEscopeta = Arsenal.esEscopeta(armaObj);
        boolean esSniper = Arsenal.esFrancotirador(armaObj);

        if (recargando || (vida < 28 && objetivoVisibleOjos != null && rolTactico != ROL_GUARDIAN)) {
            estadoTactico = EstadoTactico.CUBRIRSE_RECARGA;
            agachado = (objetivoVisibleOjos == null && recargando);
            Vector3f amenaza = (objetivoVisibleOjos != null) ? objetivoVisibleOjos : ultimaPosicionEnemigoVista;
            if (amenaza != null) {
                Vector3f huida = miPos.subtract(amenaza);
                huida.y = 0f;
                if (huida.lengthSquared() > 0.01f) {
                    huida.normalizeLocal();
                    Vector3f lateral = new Vector3f(-huida.z, 0f, huida.x).multLocal(0.55f * direccionLateral);
                    vectorCaminar.addLocal(huida.add(lateral).normalizeLocal().multLocal(velBase * 0.96f));
                }
                puntoMirar = amenaza;
            }
        } else if (objetivoVisibleOjos != null) {
            estadoTactico = EstadoTactico.COMBATE;
            puntoMirar = objetivoVisibleOjos;
            Vector3f haciaEnemigo = objetivoVisibleOjos.subtract(miPos);
            haciaEnemigo.y = 0f;
            float distHoriz = haciaEnemigo.length();
            if (distHoriz > 0.01f) haciaEnemigo.normalizeLocal();

            float distOptimaMin = esEscopeta ? 4.5f : (esSniper ? 18f : 9f);
            float distOptimaMax = esEscopeta ? 11f : (esSniper ? 38f : 22f);

            boolean enRafagaActiva = temporizadorRafaga < 0.35f || rafagaRestanteEnSerie > 0;
            agachado = (!enRafagaActiva && distHoriz > 13f && (rolTactico == ROL_GUARDIAN || esSniper));

            if (distHoriz > distOptimaMax) {
                vectorCaminar.addLocal(haciaEnemigo.mult(velBase * 0.90f));
                Vector3f lateral = new Vector3f(-haciaEnemigo.z, 0f, haciaEnemigo.x).multLocal(velBase * 0.35f * direccionLateral);
                vectorCaminar.addLocal(lateral);
            } else if (distHoriz < distOptimaMin) {
                vectorCaminar.addLocal(haciaEnemigo.negate().mult(velBase * 0.78f));
                Vector3f lateral = new Vector3f(-haciaEnemigo.z, 0f, haciaEnemigo.x).multLocal(velBase * 0.65f * direccionLateral);
                vectorCaminar.addLocal(lateral);
            } else {
                // En rango optimo: strafe alternando micro-pausas para simular counter-strafe
                float factorStrafe = enRafagaActiva ? 0.25f : 0.72f;
                Vector3f lateral = new Vector3f(-haciaEnemigo.z, 0f, haciaEnemigo.x).multLocal(velBase * factorStrafe * direccionLateral);
                vectorCaminar.addLocal(lateral);
            }
        } else {
            agachado = false;
            estadoTactico = (ultimaPosicionEnemigoVista != null && tiempoMemoriaEnemigo > 0f)
                    ? EstadoTactico.PERSEGUIR_ENEMIGO
                    : ((tieneC4 || (modoTieneC4 && bombaPlantada)) ? EstadoTactico.OBJETIVO_C4 : EstadoTactico.PATRULLAR_RUTA);

            temporizadorCambioRuta -= tpf;
            Vector3f wpActual = obtenerWaypointActual();
            if (wpActual == null) {
                elegirSiguienteObjetivoTactico(mapaActual, miPos, modoTieneC4 && bombaPlantada, posBombaPlantada, posC4Caida, posPortadorC4);
                wpActual = obtenerWaypointActual();
            }

            if (wpActual != null) {
                float distWp = new Vector3f(miPos.x, 0f, miPos.z).distance(new Vector3f(wpActual.x, 0f, wpActual.z));
                if (distWp < 2.4f) {
                    if (indiceWaypoint + 1 < rutaWaypoints.size()) {
                        indiceWaypoint++;
                        wpActual = obtenerWaypointActual();
                    } else if (temporizadorCambioRuta <= 0f || !(equipo == ConstantesJuego.EQUIPO_ANTITERRORISTA && !bombaPlantada && rolTactico == ROL_GUARDIAN)) {
                        elegirSiguienteObjetivoTactico(mapaActual, miPos, modoTieneC4 && bombaPlantada, posBombaPlantada, posC4Caida, posPortadorC4);
                        wpActual = obtenerWaypointActual();
                    }
                } else if (temporizadorCambioRuta <= 0f) {
                    elegirSiguienteObjetivoTactico(mapaActual, miPos, modoTieneC4 && bombaPlantada, posBombaPlantada, posC4Caida, posPortadorC4);
                    wpActual = obtenerWaypointActual();
                }

                if (wpActual != null) {
                    float distRest = new Vector3f(miPos.x, 0f, miPos.z).distance(new Vector3f(wpActual.x, 0f, wpActual.z));
                    if (distRest > 1.6f) {
                        Vector3f haciaDestino = wpActual.subtract(miPos);
                        haciaDestino.y = 0f;
                        if (haciaDestino.lengthSquared() > 0.01f) {
                            haciaDestino.normalizeLocal();
                            Vector3f lateralSuave = new Vector3f(-haciaDestino.z, 0f, haciaDestino.x).multLocal(0.14f * direccionLateral);
                            vectorCaminar.addLocal(haciaDestino.add(lateralSuave).normalizeLocal().multLocal(velBase));
                            puntoMirar = (ultimaPosicionEnemigoVista != null && tiempoMemoriaEnemigo > 0f)
                                    ? ultimaPosicionEnemigoVista : wpActual;
                        }
                    } else if (mapaActual != null) {
                        // Guardando posicion: mirar hacia el centro / posible entrada enemiga
                        puntoMirar = (bombaPlantada && posBombaPlantada != null)
                                ? posBombaPlantada
                                : new Vector3f(0f, 1.5f, 0f);
                    }
                }
            }
        }

        vectorCaminar = aplicarNavegacionYObstaculos(
                tpf, miPos, vectorCaminar, nodoMapa, mapaActual,
                modoTieneC4 && bombaPlantada, posBombaPlantada, posC4Caida, posPortadorC4
        );

        Vector3f dirMirar = (puntoMirar != null) ? puntoMirar.subtract(miPos) : vectorCaminar;
        dirMirar.y = 0f;
        if (dirMirar.lengthSquared() > 0.001f) {
            dirMirar.normalizeLocal();
            float anguloObjetivo = FastMath.atan2(dirMirar.x, dirMirar.z);
            float diff = anguloObjetivo - yawActual;
            while (diff > FastMath.PI) diff -= FastMath.TWO_PI;
            while (diff < -FastMath.PI) diff += FastMath.TWO_PI;
            float velGiro = (objetivoVisibleOjos != null)
                    ? ((dificultad == ConfiguracionPartida.DIFICULTAD_ELITE) ? 8.8f : (dificultad == ConfiguracionPartida.DIFICULTAD_RECLUTA ? 4.4f : 6.4f))
                    : 5.8f;
            yawActual += FastMath.clamp(diff, -velGiro * tpf, velGiro * tpf);
        }

        controlFisico.setWalkDirection(vectorCaminar);

        // 7. Sistema de disparo justo, con dispersion angular y raycast real
        float tiempoReaccion = (dificultad == ConfiguracionPartida.DIFICULTAD_RECLUTA) ? 0.78f
                : (dificultad == ConfiguracionPartida.DIFICULTAD_ELITE ? 0.28f : 0.48f);

        temporizadorRafaga -= tpf;
        if (!recargando && balasEnCargador > 0 && objetivoVisibleOjos != null
                && tiempoAvistamiento >= tiempoReaccion && (temporizadorRafaga <= 0f || rafagaRestanteEnSerie > 0)) {

            Vector3f objetivoApuntar = (puntoMiradaSuave != null) ? puntoMiradaSuave : objetivoVisibleOjos;
            origenDisparo = miPos.add(new Quaternion().fromAngleAxis(yawActual, Vector3f.UNIT_Y)
                    .mult(new Vector3f(0.24f, agachado ? -0.10f : 0.35f, 0.75f)));

            Vector3f dirIdeal = objetivoApuntar.subtract(origenDisparo);
            float distObjetivo = dirIdeal.length();
            if (distObjetivo > 0.2f) {
                dirIdeal.normalizeLocal();

                if (!tieneAliadoEnLineaTiro(origenDisparo, dirIdeal, distObjetivo, todosLosBots, esTodosContraTodos)) {
                    if (rafagaRestanteEnSerie <= 0) {
                        int maxRafaga = (armaActualObj != null && !armaActualObj.automatica) ? 1
                                : (dificultad == ConfiguracionPartida.DIFICULTAD_ELITE ? 3 : 2);
                        rafagaRestanteEnSerie = 1 + (int) (Math.random() * maxRafaga);
                        tirosEnRafagaActual = 0;
                    }
                    rafagaRestanteEnSerie--;
                    tirosEnRafagaActual++;
                    balasEnCargador = Math.max(0, balasEnCargador - 1);

                    float cadenciaArma = (armaActualObj != null) ? armaActualObj.cadencia : 0.14f;
                    float multPausa = (dificultad == ConfiguracionPartida.DIFICULTAD_RECLUTA) ? 1.55f
                            : (dificultad == ConfiguracionPartida.DIFICULTAD_ELITE ? 0.95f : 1.22f);

                    if (rafagaRestanteEnSerie > 0) {
                        temporizadorRafaga = Math.max(0.11f, cadenciaArma * 1.15f * multPausa);
                    } else {
                        temporizadorRafaga = (0.58f + FastMath.nextRandomFloat() * 0.52f) * multPausa;
                    }

                    // Calcular cono de dispersion angular realista
                    float dispAngularBase = (dificultad == ConfiguracionPartida.DIFICULTAD_RECLUTA) ? 0.088f
                            : (dificultad == ConfiguracionPartida.DIFICULTAD_ELITE ? 0.027f : 0.050f);
                    float factorArma = (armaActualObj != null) ? FastMath.clamp(armaActualObj.dispersion / 0.016f, 0.55f, 1.85f) : 1.0f;
                    float factorMov = (vectorCaminar.lengthSquared() > 0.0004f) ? 1.42f : (agachado ? 0.78f : 1.0f);
                    float factorBloom = 1.0f + Math.min(0.65f, tirosEnRafagaActual * 0.14f);
                    float factorPrimerTiro = (tiempoAvistamiento < tiempoReaccion + 0.25f) ? 1.25f : 1.0f;

                    float sigma = dispAngularBase * factorArma * factorMov * factorBloom * factorPrimerTiro;
                    // Apuntar ligeramente al pecho (-0.18m) en lugar de la coronilla
                    Vector3f centroObjetivo = objetivoApuntar.add(0f, -0.22f, 0f);
                    Vector3f dirBaseTiro = centroObjetivo.subtract(origenDisparo).normalizeLocal();

                    // La dispersion se aplica en el plano perpendicular a la mira.
                    // Asi el cono conserva la misma forma independientemente de hacia donde mire el bot.
                    Vector3f referenciaVertical = Math.abs(dirBaseTiro.dot(Vector3f.UNIT_Y)) > 0.98f
                            ? Vector3f.UNIT_X : Vector3f.UNIT_Y;
                    Vector3f ejeLateral = dirBaseTiro.cross(referenciaVertical).normalizeLocal();
                    Vector3f ejeVertical = ejeLateral.cross(dirBaseTiro).normalizeLocal();
                    Vector3f dirDispersa = MecanicasCombateCS.aplicarDispersionAngular(
                            dirBaseTiro, ejeVertical, ejeLateral, sigma,
                            FastMath.nextRandomFloat(), FastMath.nextRandomFloat());

                    disparoEsteFrame = true;
                    float alcanceMax = 65f;
                    float distPared = alcanceMax;
                    if (nodoMapa != null) {
                        CollisionResults colPared = new CollisionResults();
                        nodoMapa.collideWith(new Ray(origenDisparo, dirDispersa), colPared);
                        if (colPared.size() > 0) {
                            distPared = colPared.getClosestCollision().getDistance();
                        }
                    }

                    // Verificar impacto real del rayo contra el objetivo
                    float tProy = objetivoApuntar.subtract(origenDisparo).dot(dirDispersa);
                    boolean impactoValido = false;
                    boolean fueHeadshot = false;

                    if (tProy > 0.3f && tProy < distPared + 0.2f) {
                        Vector3f puntoEnRayo = origenDisparo.add(dirDispersa.mult(tProy));
                        Vector3f posCabezaObj = objetivoVisibleOjos;
                        Vector3f posTorsoObj = objetivoVisibleOjos.add(0f, -0.45f, 0f);

                        float distCabeza = puntoEnRayo.distance(posCabezaObj);
                        float distTorsoHoriz = FastMath.sqrt(
                                FastMath.sqr(puntoEnRayo.x - posTorsoObj.x) + FastMath.sqr(puntoEnRayo.z - posTorsoObj.z)
                        );
                        float diffYTorso = Math.abs(puntoEnRayo.y - posTorsoObj.y);

                        if (distCabeza <= 0.165f) {
                            impactoValido = true;
                            fueHeadshot = (dificultad != ConfiguracionPartida.DIFICULTAD_RECLUTA) || FastMath.nextRandomFloat() < 0.35f;
                        } else if (distTorsoHoriz <= 0.36f && diffYTorso <= 0.58f) {
                            impactoValido = true;
                            fueHeadshot = false;
                        }
                        destinoDisparo = impactoValido ? puntoEnRayo : origenDisparo.add(dirDispersa.mult(Math.min(distPared, 45f)));
                    } else {
                        destinoDisparo = origenDisparo.add(dirDispersa.mult(Math.min(distPared, 45f)));
                    }

                    if (impactoValido) {
                        int baseCuerpo = (armaActualObj != null) ? Math.round(armaActualObj.danoCuerpo * 0.55f) : 14;
                        int baseCabeza = (armaActualObj != null) ? Math.round(armaActualObj.danoCabeza * 0.45f) : 24;
                        float multDifDano = (dificultad == ConfiguracionPartida.DIFICULTAD_RECLUTA) ? 0.62f
                                : (dificultad == ConfiguracionPartida.DIFICULTAD_ELITE ? 0.96f : 0.78f);
                        float caidaDist = FastMath.clamp(1.0f - Math.max(0f, distObjetivo - 18f) / 65f, 0.55f, 1.0f);

                        int danoRaw = fueHeadshot ? baseCabeza : baseCuerpo;
                        danoEsteFrame = Math.max(6, Math.round(danoRaw * multDifDano * caidaDist));
                        headshotEsteFrame = fueHeadshot;
                        if (objetivoEsJugador) {
                            impactoJugadorEsteFrame = true;
                        } else {
                            botImpactadoEsteFrame = botObjetivo;
                        }
                    } else {
                        danoEsteFrame = 0;
                    }
                }
            }
        }

        // 8. Animar personaje 3D articulado (piernas, brazos, torso, retroceso, agache)
        animador.actualizarEntidad(tpf, "Bot_" + id, modeloTactico, miPos.add(0f, -1.36f, 0f), yawActual, vivo, disparoEsteFrame, agachado);
    }

    public void eliminar(BulletAppState motorFisicas, Node mundoDisparable) {
        vivo = false;
        tieneC4 = false;
        animador.limpiarTodo();
        if (nodo.getParent() != null) {
            mundoDisparable.detachChild(nodo);
        }
        if (enEspacioFisico) {
            motorFisicas.getPhysicsSpace().remove(controlFisico);
            enEspacioFisico = false;
        }
    }

    public Vector3f getDireccionVista() {
        return new Vector3f(FastMath.sin(yawActual), 0f, FastMath.cos(yawActual)).normalizeLocal();
    }

    public void marcarMuerteFinRonda() {
        this.indiceArmaEquipada = -1;
        this.tieneBlindajeBot = false;
        this.planCompraActual = "PISTOLA";
        reconstruirModeloVisual(ultimoModoFFA);
    }

    private int buscarIndiceArmaArsenal(String... nombresCandidatos) {
        if (Arsenal.ARSENAL == null || nombresCandidatos == null) return -1;
        for (String candidato : nombresCandidatos) {
            for (int i = 0; i < Arsenal.ARSENAL.length; i++) {
                Arsenal.Arma arma = Arsenal.ARSENAL[i];
                if (arma != null && arma.nombre != null && arma.nombre.equalsIgnoreCase(candidato)) {
                    return i;
                }
            }
        }
        return -1;
    }

    public void setDineroBot(int nuevoDinero, int topeDinero) {
        int limiteSuperior = Math.max(0, topeDinero);
        this.dineroBot = Math.max(0, Math.min(limiteSuperior, nuevoDinero));
    }

    public void sumarDineroBot(int cantidad, int topeDinero) {
        setDineroBot(this.dineroBot + cantidad, topeDinero);
    }

    public int getDineroBot() {
        return dineroBot;
    }

    public void decidirCompraRonda(int numeroRonda, int bonusDerrotaEquipo, boolean rondaPistolas, int topeDinero) {
        setDineroBot(this.dineroBot, topeDinero);

        if (rondaPistolas || numeroRonda == 1) {
            indiceArmaEquipada = (equipo == ConstantesJuego.EQUIPO_TERRORISTA) ? 0 : 1;
            tieneBlindajeBot = false;
            planCompraActual = "PISTOLA";
            reconstruirModeloVisual(ultimoModoFFA);
            recargarCargadorCompleto();
            return;
        }

        int idxRifle = (equipo == ConstantesJuego.EQUIPO_TERRORISTA)
                ? buscarIndiceArmaArsenal("AK-47", "Galil AR")
                : buscarIndiceArmaArsenal("M4A4", "M4A1-S", "FAMAS");
        Arsenal.Arma rifleObj = (idxRifle >= 0 && idxRifle < Arsenal.ARSENAL.length) ? Arsenal.ARSENAL[idxRifle] : null;

        boolean tieneBuenArma = indiceArmaEquipada >= 7;
        if (tieneBuenArma) {
            if (!tieneBlindajeBot && dineroBot >= 600) {
                dineroBot -= 600;
                tieneBlindajeBot = true;
                planCompraActual = "ARMOR_UP";
            } else {
                planCompraActual = "SAVE_WEAPON";
            }
            recargarCargadorCompleto();
            return;
        }

        if (rifleObj != null && dineroBot >= rifleObj.precio + 600) {
            dineroBot -= rifleObj.precio;
            dineroBot -= 600;
            tieneBlindajeBot = true;
            indiceArmaEquipada = idxRifle;
            planCompraActual = "FULL BUY";
            reconstruirModeloVisual(ultimoModoFFA);
            recargarCargadorCompleto();
            return;
        }

        int idxSMG = (equipo == ConstantesJuego.EQUIPO_TERRORISTA)
                ? buscarIndiceArmaArsenal("MAC-10", "UMP-45")
                : buscarIndiceArmaArsenal("MP9", "UMP-45");
        Arsenal.Arma smgObj = (idxSMG >= 0 && idxSMG < Arsenal.ARSENAL.length) ? Arsenal.ARSENAL[idxSMG] : null;

        if (smgObj != null && bonusDerrotaEquipo <= 1900 && dineroBot >= smgObj.precio + 400) {
            dineroBot -= smgObj.precio;
            dineroBot -= 400;
            tieneBlindajeBot = true;
            indiceArmaEquipada = idxSMG;
            planCompraActual = "ANTI-ECO / SMG";
            reconstruirModeloVisual(ultimoModoFFA);
            recargarCargadorCompleto();
            return;
        }

        if ((bonusDerrotaEquipo >= 2400 || dineroBot >= 2300) && rifleObj != null && dineroBot >= rifleObj.precio) {
            dineroBot -= rifleObj.precio;
            indiceArmaEquipada = idxRifle;
            planCompraActual = "FORCE BUY";
            reconstruirModeloVisual(ultimoModoFFA);
            recargarCargadorCompleto();
            return;
        }

        int idxPistolaBase = (equipo == ConstantesJuego.EQUIPO_TERRORISTA) ? 0 : 1;
        int idxP250 = buscarIndiceArmaArsenal("P250");
        Arsenal.Arma p250Obj = (idxP250 >= 0 && idxP250 < Arsenal.ARSENAL.length) ? Arsenal.ARSENAL[idxP250] : null;
        if (p250Obj != null && dineroBot >= 1900 + p250Obj.precio) {
            dineroBot -= p250Obj.precio;
            indiceArmaEquipada = idxP250;
        } else {
            indiceArmaEquipada = idxPistolaBase;
        }
        planCompraActual = "ECO";
        reconstruirModeloVisual(ultimoModoFFA);
        recargarCargadorCompleto();
    }

    public int getIndiceArmaActual() {
        if (nivelArmaGunGame > 0 && nivelArmaGunGame < Arsenal.ARSENAL.length) {
            return nivelArmaGunGame;
        }
        if (indiceArmaEquipada >= 0 && indiceArmaEquipada < Arsenal.ARSENAL.length) {
            return indiceArmaEquipada;
        }
        return (equipo == ConstantesJuego.EQUIPO_TERRORISTA) ? 0 : 1;
    }

    public String getNombreArmaActual() {
        if (nivelArmaGunGame >= Arsenal.ARSENAL.length) {
            return "Cuchillo";
        }
        int idx = getIndiceArmaActual();
        return (idx >= 0 && idx < Arsenal.ARSENAL.length) ? Arsenal.ARSENAL[idx].nombre : "Rifle";
    }

    public int getId() { return id; }
    public Vector3f getPosicion() { return controlFisico.getPhysicsLocation(); }
    public boolean haDisparado() { return disparoEsteFrame; }
    public int getDanoRealizado() { return danoEsteFrame; }
    public boolean haHechoHeadshot() { return headshotEsteFrame; }
    public boolean haImpactadoJugador() { return impactoJugadorEsteFrame; }
    public Bot getBotImpactado() { return botImpactadoEsteFrame; }
    public Vector3f getOrigenDisparo() { return origenDisparo; }
    public Vector3f getDestinoDisparo() { return destinoDisparo; }
    public boolean haPlantadoBomba() { return plantoBombaEsteFrame; }
    public String getSitioPlantado() { return sitioPlantadoEsteFrame; }
    public boolean haDesactivadoBomba() { return desactivoBombaEsteFrame; }
    public boolean haLanzadoGranada() { return lanzoGranadaEsteFrame; }
    public int getTipoGranadaLanzada() { return tipoGranadaLanzada; }
    public Vector3f getOrigenGranadaLanzada() { return origenGranadaLanzada; }
    public Vector3f getDirGranadaLanzada() { return dirGranadaLanzada; }
    public String getPlanCompraActual() { return planCompraActual; }
}
