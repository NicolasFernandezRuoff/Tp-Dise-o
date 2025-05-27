package ar.edu.utn.frba.dds.metaMapa.models.utils;

import java.util.concurrent.atomic.AtomicLong;

public class IdHechosGenerador {
    private static final AtomicLong contador = new AtomicLong(0);
    private static final AtomicLong contadorImagnes = new AtomicLong(0);
    private static final AtomicLong contadorSolicitudes = new AtomicLong(0);

    public static Long generarId() {
        return contador.incrementAndGet();
    }

    public static Long generarImagen() {
        return contadorImagnes.incrementAndGet();
    }
    public static Long generarSolicitud() {
        return contadorSolicitudes.incrementAndGet();
    }
}