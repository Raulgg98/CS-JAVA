package com.mijuego;

import com.jme3.math.Vector3f;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

public class SistemaAudioCS {

    private static final float SAMPLE_RATE = 44100f;
    private static final float DISTANCIA_MAX_AUDIO = 50f;
    private static final int MAX_SONIDOS_SIMULTANEOS = 10;

    private final Vector3f ultimaPosOyente = new Vector3f();
    private final AtomicInteger sonidosActivos = new AtomicInteger(0);
    private final Map<String, byte[]> cacheBuffers = new ConcurrentHashMap<>();

    private final ExecutorService poolAudio = Executors.newCachedThreadPool(new ThreadFactory() {
        private final AtomicInteger idx = new AtomicInteger(1);

        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "AudioCS-DSP-" + idx.getAndIncrement());
            t.setDaemon(true);
            return t;
        }
    });

    public SistemaAudioCS() {
        // Precargar en segundo plano los sonidos mas frecuentes
        poolAudio.execute(() -> {
            obtenerBufferDisparo("ak-47");
            obtenerBufferDisparo("m4a4");
            obtenerBufferDisparo("awp");
            obtenerBufferDisparo("glock-18");
            obtenerBufferImpacto(true, false);
            obtenerBufferImpacto(false, true);
            obtenerBufferPaso();
        });
    }

    public void reproducirDisparo(String nombreArma, Vector3f pos, boolean esJugador) {
        if (esJugador && pos != null) {
            ultimaPosOyente.set(pos);
        }
        float vol = calcularVolumen(pos, esJugador, 0.58f);
        if (vol <= 0.02f) return;

        String clave = (nombreArma != null) ? nombreArma.toLowerCase() : "rifle";
        byte[] buf = obtenerBufferDisparo(clave);
        reproducirBufferAsync(buf, vol);
    }

    public void reproducirRecarga(Vector3f pos, boolean esJugador) {
        if (esJugador && pos != null) {
            ultimaPosOyente.set(pos);
        }
        float vol = calcularVolumen(pos, esJugador, 0.42f);
        if (vol <= 0.02f) return;

        byte[] buf = cacheBuffers.computeIfAbsent("recarga", k -> sintetizarRecarga());
        reproducirBufferAsync(buf, vol);
    }

    public void reproducirImpacto(boolean headshot, boolean conBlindaje, Vector3f pos, boolean audible) {
        if (!audible) return;
        float vol = calcularVolumen(pos, true, 0.48f);
        byte[] buf = obtenerBufferImpacto(headshot, conBlindaje);
        reproducirBufferAsync(buf, vol);
    }

    public void reproducirC4(String tipo, Vector3f pos, float intensidad) {
        float base = ("explosion".equalsIgnoreCase(tipo)) ? 0.85f : 0.42f;
        float vol = calcularVolumen(pos, false, Math.max(base, intensidad * 0.65f));
        if (vol <= 0.02f) return;

        String k = "c4_" + (tipo != null ? tipo.toLowerCase() : "bip");
        byte[] buf = cacheBuffers.computeIfAbsent(k, key -> {
            if ("explosion".equalsIgnoreCase(tipo)) return sintetizarExplosion(650, 62f);
            if ("bip".equalsIgnoreCase(tipo)) return sintetizarTonoLimpio(2250f, 55, 0.8f);
            return sintetizarTonoLimpio(880f, 95, 0.7f);
        });
        reproducirBufferAsync(buf, vol);
    }

    public void reproducirGranada(String tipo, Vector3f pos) {
        float vol = calcularVolumen(pos, true, 0.72f);
        if (vol <= 0.02f) return;
        String k = "granada_" + (tipo != null ? tipo.toLowerCase() : "frag");
        byte[] buf = cacheBuffers.computeIfAbsent(k, key -> {
            if ("flash".equalsIgnoreCase(tipo)) return sintetizarFlashbang();
            return sintetizarExplosion(520, 78f);
        });
        reproducirBufferAsync(buf, vol);
    }

    public void reproducirPaso(Vector3f pos, boolean esJugador) {
        if (esJugador && pos != null) {
            ultimaPosOyente.set(pos);
        }
        float vol = calcularVolumen(pos, esJugador, 0.24f);
        if (vol <= 0.02f) return;
        reproducirBufferAsync(obtenerBufferPaso(), vol);
    }

    public void reproducirTickRuleta() {
        byte[] buf = cacheBuffers.computeIfAbsent("tick_ruleta", k -> sintetizarTonoLimpio(1450f, 22, 0.6f));
        reproducirBufferAsync(buf, 0.40f);
    }

    public void reproducirPremioRuleta(boolean esRaro) {
        String k = esRaro ? "premio_raro" : "premio_normal";
        byte[] buf = cacheBuffers.computeIfAbsent(k, key -> sintetizarTonoLimpio(esRaro ? 980f : 660f, 240, 0.85f));
        reproducirBufferAsync(buf, 0.55f);
    }

    public void cerrar() {
        poolAudio.shutdownNow();
    }

    private byte[] obtenerBufferDisparo(String nombre) {
        String cat = "rifle";
        if (nombre.contains("awp") || nombre.contains("ssg") || nombre.contains("scout")) cat = "sniper";
        else if (nombre.contains("nova") || nombre.contains("xm1014") || nombre.contains("mag") || nombre.contains("sawed")) cat = "shotgun";
        else if (nombre.contains("glock") || nombre.contains("usp") || nombre.contains("p250") || nombre.contains("deagle") || nombre.contains("tec") || nombre.contains("five") || nombre.contains("beretta")) cat = "pistol";
        else if (nombre.contains("mp") || nombre.contains("mac") || nombre.contains("p90") || nombre.contains("ump") || nombre.contains("bizon")) cat = "smg";

        final String tipoCat = cat;
        return cacheBuffers.computeIfAbsent("gun_" + tipoCat, k -> sintetizarDisparoDSP(tipoCat));
    }

    private byte[] obtenerBufferImpacto(boolean hs, boolean armor) {
        String k = hs ? "imp_hs" : (armor ? "imp_armor" : "imp_body");
        return cacheBuffers.computeIfAbsent(k, key -> {
            if (hs) return sintetizarTonoLimpio(1680f, 85, 0.9f);
            if (armor) return sintetizarTonoLimpio(520f, 55, 0.7f);
            return sintetizarTonoLimpio(220f, 45, 0.65f);
        });
    }

    private byte[] obtenerBufferPaso() {
        return cacheBuffers.computeIfAbsent("paso", k -> sintetizarPaso());
    }

    private byte[] sintetizarDisparoDSP(String cat) {
        int ms = "sniper".equals(cat) ? 320 : ("shotgun".equals(cat) ? 260 : ("pistol".equals(cat) ? 140 : 185));
        int samples = (int) ((SAMPLE_RATE * ms) / 1000f);
        byte[] data = new byte[samples * 2];

        float freqPunch = "sniper".equals(cat) ? 95f : ("shotgun".equals(cat) ? 115f : ("pistol".equals(cat) ? 175f : 145f));
        float decayNoise = "sniper".equals(cat) ? 9.5f : ("pistol".equals(cat) ? 22f : 16f);
        float lp = 0f;
        long seed = cat.hashCode() * 31L + 7L;

        for (int i = 0; i < samples; i++) {
            float t = i / SAMPLE_RATE;
            // 1. Transiente inicial seco (crack)
            float crack = (t < 0.008f) ? (1.0f - t / 0.008f) * 0.9f : 0f;
            // 2. Golpe sub-grave con caida de frecuencia
            float f = freqPunch * (float) Math.exp(-t * 18.0);
            float punch = (float) Math.sin(2.0 * Math.PI * f * t) * (float) Math.exp(-t * 24.0) * 0.85f;
            // 3. Ruido de polvora filtrado (low-pass) + cola de eco
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            float white = ((seed / (float) 0x7fffffffL) * 2f - 1f);
            lp = lp + 0.28f * (white - lp);
            float bodyNoise = lp * (float) Math.exp(-t * decayNoise) * 0.95f;
            float tail = lp * (float) Math.exp(-t * 5.2f) * 0.22f;

            float mix = Math.max(-1f, Math.min(1f, crack + punch + bodyNoise + tail));
            short s = (short) (mix * 32000f);
            data[i * 2] = (byte) (s & 0xff);
            data[i * 2 + 1] = (byte) ((s >> 8) & 0xff);
        }
        return data;
    }

    private byte[] sintetizarExplosion(int ms, float freqBase) {
        int samples = (int) ((SAMPLE_RATE * ms) / 1000f);
        byte[] data = new byte[samples * 2];
        float lp = 0f;
        long seed = 987654321L;
        for (int i = 0; i < samples; i++) {
            float t = i / SAMPLE_RATE;
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            float white = ((seed / (float) 0x7fffffffL) * 2f - 1f);
            lp = lp + 0.14f * (white - lp);
            float boom = (float) Math.sin(2.0 * Math.PI * freqBase * Math.exp(-t * 3.0) * t) * (float) Math.exp(-t * 4.5);
            float mix = Math.max(-1f, Math.min(1f, (boom * 0.7f + lp * 0.9f) * (float) Math.exp(-t * 3.8)));
            short s = (short) (mix * 32000f);
            data[i * 2] = (byte) (s & 0xff);
            data[i * 2 + 1] = (byte) ((s >> 8) & 0xff);
        }
        return data;
    }

    private byte[] sintetizarFlashbang() {
        int samples = (int) ((SAMPLE_RATE * 360) / 1000f);
        byte[] data = new byte[samples * 2];
        for (int i = 0; i < samples; i++) {
            float t = i / SAMPLE_RATE;
            float env = (float) Math.exp(-t * 6.5);
            float ring = (float) Math.sin(2.0 * Math.PI * 2650.0 * t) * 0.55f + (float) Math.sin(2.0 * Math.PI * 1920.0 * t) * 0.35f;
            short s = (short) (Math.max(-1f, Math.min(1f, ring * env)) * 28000f);
            data[i * 2] = (byte) (s & 0xff);
            data[i * 2 + 1] = (byte) ((s >> 8) & 0xff);
        }
        return data;
    }

    private byte[] sintetizarRecarga() {
        int samples = (int) ((SAMPLE_RATE * 140) / 1000f);
        byte[] data = new byte[samples * 2];
        for (int i = 0; i < samples; i++) {
            float t = i / SAMPLE_RATE;
            float click1 = (t < 0.03f) ? (float) Math.sin(2.0 * Math.PI * 920.0 * t) * (float) Math.exp(-t * 80.0) : 0f;
            float click2 = (t > 0.07f && t < 0.11f) ? (float) Math.sin(2.0 * Math.PI * 1240.0 * (t - 0.07f)) * (float) Math.exp(-(t - 0.07f) * 75.0) : 0f;
            short s = (short) (Math.max(-1f, Math.min(1f, click1 + click2)) * 28000f);
            data[i * 2] = (byte) (s & 0xff);
            data[i * 2 + 1] = (byte) ((s >> 8) & 0xff);
        }
        return data;
    }

    private byte[] sintetizarPaso() {
        int samples = (int) ((SAMPLE_RATE * 65) / 1000f);
        byte[] data = new byte[samples * 2];
        float lp = 0f;
        long seed = 13579L;
        for (int i = 0; i < samples; i++) {
            float t = i / SAMPLE_RATE;
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            float white = ((seed / (float) 0x7fffffffL) * 2f - 1f);
            lp = lp + 0.18f * (white - lp);
            float env = (float) Math.exp(-t * 48.0);
            float thud = (float) Math.sin(2.0 * Math.PI * 110.0 * t) * env * 0.5f;
            short s = (short) (Math.max(-1f, Math.min(1f, thud + lp * env * 0.7f)) * 24000f);
            data[i * 2] = (byte) (s & 0xff);
            data[i * 2 + 1] = (byte) ((s >> 8) & 0xff);
        }
        return data;
    }

    private byte[] sintetizarTonoLimpio(float freq, int ms, float amp) {
        int samples = (int) ((SAMPLE_RATE * ms) / 1000f);
        byte[] data = new byte[samples * 2];
        for (int i = 0; i < samples; i++) {
            float t = i / SAMPLE_RATE;
            float env = 1.0f - (i / (float) samples);
            float val = (float) Math.sin(2.0 * Math.PI * freq * t) * env * env * amp;
            short s = (short) (Math.max(-1f, Math.min(1f, val)) * 30000f);
            data[i * 2] = (byte) (s & 0xff);
            data[i * 2 + 1] = (byte) ((s >> 8) & 0xff);
        }
        return data;
    }

    private float calcularVolumen(Vector3f pos, boolean esJugador, float base) {
        if (esJugador || pos == null) return base;
        float dist = pos.distance(ultimaPosOyente);
        if (dist >= DISTANCIA_MAX_AUDIO) return 0f;
        float factor = 1f - (dist / DISTANCIA_MAX_AUDIO);
        return base * (factor * factor);
    }

    private void reproducirBufferAsync(final byte[] buffer, final float volumen) {
        if (buffer == null || buffer.length == 0 || volumen <= 0.01f || poolAudio.isShutdown()) return;
        if (sonidosActivos.get() >= MAX_SONIDOS_SIMULTANEOS) return;

        try {
            poolAudio.execute(() -> {
                if (sonidosActivos.incrementAndGet() > MAX_SONIDOS_SIMULTANEOS) {
                    sonidosActivos.decrementAndGet();
                    return;
                }
                SourceDataLine linea = null;
                try {
                    AudioFormat fmt = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
                    linea = AudioSystem.getSourceDataLine(fmt);
                    linea.open(fmt, Math.min(buffer.length, 4096));
                    linea.start();

                    if (volumen >= 0.98f) {
                        linea.write(buffer, 0, buffer.length);
                    } else {
                        byte[] escalado = new byte[buffer.length];
                        for (int i = 0; i + 1 < buffer.length; i += 2) {
                            short s = (short) ((buffer[i] & 0xff) | (buffer[i + 1] << 8));
                            short sv = (short) Math.max(-32767, Math.min(32767, Math.round(s * volumen)));
                            escalado[i] = (byte) (sv & 0xff);
                            escalado[i + 1] = (byte) ((sv >> 8) & 0xff);
                        }
                        linea.write(escalado, 0, escalado.length);
                    }
                    linea.drain();
                } catch (Exception ignored) {
                } finally {
                    if (linea != null) {
                        try {
                            linea.stop();
                            linea.close();
                        } catch (Exception ignored) {
                        }
                    }
                    sonidosActivos.decrementAndGet();
                }
            });
        } catch (RejectedExecutionException ignored) {
        }
    }
}
