package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import reactor.core.publisher.Mono;

public interface IConsensoService {

    /**
     * Ejecuta el algoritmo de consenso para una colección específica.
     *
     * @param coleccion Colección sobre la que se ejecuta el consenso.
     * @return Mono<Void> que se completa cuando termina el proceso.
     */
    Mono<Void> procesarConsensoDe(Coleccion coleccion);

    /**
     * Ejecuta el algoritmo de consenso para todas las colecciones.
     *
     * @return Mono<Void> que se completa cuando termina el proceso.
     */
    Mono<Void> ejecutarConsensoParaTodasLasColecciones();

    /*
    /**
     * Determina si un hecho específico está consensuado en una colección.
     *
     * @param hecho Hecho a evaluar.
     * @param coleccion Colección donde evaluar.
     * @return true si está consensuado, false en caso contrario.
     */
    /*
    Mono<Boolean> estaHechoConsensuado(Hecho hecho, Coleccion coleccion);
    */
}

