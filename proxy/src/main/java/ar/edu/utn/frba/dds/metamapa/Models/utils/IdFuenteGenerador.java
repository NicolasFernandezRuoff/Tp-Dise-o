package ar.edu.utn.frba.dds.metaMapa.models.utils;

import java.util.concurrent.atomic.AtomicLong;

public class IdFuenteGenerador {
    private static final AtomicLong contador = new AtomicLong(0);

    public static Long generarId() {
        return contador.incrementAndGet();
    }
}