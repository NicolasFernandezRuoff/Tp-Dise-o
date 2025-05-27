package ar.edu.utn.frba.dds.metaMapa.models.utils;

import java.util.concurrent.atomic.AtomicInteger;

public class IdHechosGenerador {
    private static final AtomicInteger contador = new AtomicInteger(0);
    private static final AtomicInteger contadorImagnes = new AtomicInteger(0);
    private static final AtomicInteger contadorSolicitudes = new AtomicInteger(0);

    public static int generarId() {
        return contador.incrementAndGet();
    }

    public static int generarImagen() {
        return contadorImagnes.incrementAndGet();
    }
    public static int generarSolicitud() {
        return contadorSolicitudes.incrementAndGet();
    }
}