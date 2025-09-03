package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.ConsensoExecutionFlag;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IConsensoExecutionFlagRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public class ConsensoExecutionFlagRepository implements IConsensoExecutionFlagRepository {
    
    private static final Logger logger = LoggerFactory.getLogger(ConsensoExecutionFlagRepository.class);
    
    // En memoria por simplicidad - en producción sería en base de datos
    private ConsensoExecutionFlag currentFlag = new ConsensoExecutionFlag();
    
    @Override
    public Mono<ConsensoExecutionFlag> getExecutionFlag() {
        return Mono.just(currentFlag);
    }
    
    @Override
    public Mono<ConsensoExecutionFlag> updateExecutionFlag(ConsensoExecutionFlag flag) {
        return Mono.fromCallable(() -> {
            this.currentFlag = flag;
            logger.info("Flag de ejecución actualizado: status={}, executeConsenso={}", 
                       flag.getStatus(), flag.isExecuteConsenso());
            return flag;
        });
    }
    
    @Override
    public Mono<ConsensoExecutionFlag> requestExecution(String adminId) {
        return Mono.fromCallable(() -> {
            currentFlag.markAsRequested(adminId);
            logger.info("Ejecución de consenso solicitada por admin: {}", adminId);
            return currentFlag;
        });
    }
    
    @Override
    public Mono<Boolean> isPendingExecution() {
        return Mono.just(currentFlag.isExecuteConsenso() && 
                        ("PENDING".equals(currentFlag.getStatus()) || 
                         "EXECUTING".equals(currentFlag.getStatus())));
    }
}
