package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.ConsensoExecutionFlag;
import reactor.core.publisher.Mono;

public interface IConsensoExecutionFlagRepository {
    
    /**
     * Obtiene el flag de ejecución de consenso
     */
    Mono<ConsensoExecutionFlag> getExecutionFlag();
    
    /**
     * Actualiza el flag de ejecución de consenso
     */
    Mono<ConsensoExecutionFlag> updateExecutionFlag(ConsensoExecutionFlag flag);
    
    /**
     * Marca que se debe ejecutar el consenso
     */
    Mono<ConsensoExecutionFlag> requestExecution(String adminId);
    
    /**
     * Verifica si hay una ejecución pendiente
     */
    Mono<Boolean> isPendingExecution();
}
