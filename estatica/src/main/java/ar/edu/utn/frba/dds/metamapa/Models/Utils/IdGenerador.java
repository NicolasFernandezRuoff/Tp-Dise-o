package ar.edu.utn.frba.dds.metamapa.Models.Utils;

import java.util.concurrent.atomic.AtomicInteger;

public class IdGenerador {
    private static final AtomicInteger contador = new AtomicInteger(0);
    private static final AtomicInteger contadorFuentes = new AtomicInteger(0);

    public static int generarId() { //hechos
        return contador.incrementAndGet();
    }

    public static int generarFuenteId() {
        return contadorFuentes.incrementAndGet();
    }


}
