package ar.edu.utn.frba.dds.metamapa.Models.Utils;

import java.util.concurrent.atomic.AtomicInteger;

public class IdHechosGenerador {
    private static final AtomicInteger contador = new AtomicInteger(0);

    public static int generarId() {
        return contador.incrementAndGet();
    }
}