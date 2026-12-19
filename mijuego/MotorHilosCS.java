package com.mijuego;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Gestor central de hilos en segundo plano para evitar tirones en el hilo de renderizado:
 * - Precarga de texturas procedurales y mapas de normales
 * - Sintesis DSP de audio y persistencia en disco
 * - Tareas asincronas de preparacion de mapas e inventario
 */
public final class MotorHilosCS {

    private static final int HILOS_TRABAJO = Math.max(1, Math.min(4, Runtime.getRuntime().availableProcessors() - 2));

    private static final ExecutorService POOL_TRABAJO = Executors.newFixedThreadPool(HILOS_TRABAJO, new ThreadFactory() {
        private final AtomicInteger seq = new AtomicInteger(1);

        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "Shooter3D-Worker-" + seq.getAndIncrement());
            t.setDaemon(true);
            t.setPriority(Thread.NORM_PRIORITY - 1);
            return t;
        }
    });

    private static final ExecutorService POOL_IO = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "Shooter3D-IO");
            t.setDaemon(true);
            t.setPriority(Thread.NORM_PRIORITY - 2);
            return t;
        }
    });

    private MotorHilosCS() {}

    public static void ejecutarAsync(Runnable tarea) {
        if (tarea == null || POOL_TRABAJO.isShutdown()) return;
        POOL_TRABAJO.execute(tarea);
    }

    public static <T> Future<T> enviarCalculo(Callable<T> tarea) {
        return POOL_TRABAJO.submit(tarea);
    }

    public static void ejecutarIO(Runnable tarea) {
        if (tarea == null || POOL_IO.isShutdown()) return;
        POOL_IO.execute(tarea);
    }

    public static int getCantidadHilosTrabajo() {
        return HILOS_TRABAJO;
    }

    public static void apagar() {
        POOL_TRABAJO.shutdownNow();
        POOL_IO.shutdownNow();
    }
}