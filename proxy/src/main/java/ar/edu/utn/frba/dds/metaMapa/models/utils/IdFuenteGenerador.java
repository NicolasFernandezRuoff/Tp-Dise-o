package ar.edu.utn.frba.dds.metaMapa.models.utils;

import java.util.concurrent.atomic.AtomicInteger;

public class IdFuenteGenerador {
    private static final AtomicInteger contador = new AtomicInteger(0);

    public static int generarId() {
        return contador.incrementAndGet();
    }
}
