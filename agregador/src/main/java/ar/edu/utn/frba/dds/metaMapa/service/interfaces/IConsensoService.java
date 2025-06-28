package ar.edu.utn.frba.dds.metaMapa.service.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import reactor.core.publisher.Mono;

public interface IConsensoService {
    
    /**
     * Ejecuta el algoritmo de consenso para una colección específica
     * Este método se ejecuta en horarios de baja carga
     * @param coleccion La colección para la cual evaluar el consenso
     * @return Mono<Void> cuando termina la evaluación
     */
    Mono<Void> ejecutarConsensoParaColeccion(Coleccion coleccion);
    
    /**
     * Ejecuta el algoritmo de consenso para todas las colecciones
     * Este método se ejecuta en horarios de baja carga
     * @return Mono<Void> cuando termina la evaluación
     */
    Mono<Void> ejecutarConsensoParaTodasLasColecciones();
    
    /**
     * Determina si un hecho específico está consensuado en una colección
     * @param hecho El hecho a evaluar
     * @param coleccion La colección donde evaluar
     * @return true si está consensuado, false en caso contrario
     */
    Mono<Boolean> estaHechoConsensuado(Hecho hecho, Coleccion coleccion);
} 