package ar.edu.utn.frba.dds.metaMapa.models.utils;

import java.util.concurrent.atomic.AtomicLong;

public class IdGenerador {
    private static final AtomicLong contador = new AtomicLong(0);
    private static final AtomicLong contadorFuentes = new AtomicLong(0);

    public static Long generarId() { //hechos
        return contador.incrementAndGet();
    }

    public static Long generarFuenteId() {
        return contadorFuentes.incrementAndGet();
    }


}
