package ar.edu.utn.frba.dds.metaMapa.models.repository.impl;

import ar.edu.utn.frba.dds.metaMapa.models.Fuente.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.repository.IFuenteProxyRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repository.JpaFuenteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.Optional;

@Repository
public class FuenteProxyRepository implements IFuenteProxyRepository {
    private static final Logger log = LoggerFactory.getLogger(FuenteProxyRepository.class.getName());


    private final JpaFuenteRepository jpaRepo;

    @Autowired
    public FuenteProxyRepository(JpaFuenteRepository jpaRepo) {
        this.jpaRepo = jpaRepo;
    }

    @Override
    public void agregarFuente(Long id, Fuente fuente) {
        log.info("[Proxy.FuenteProxyRepository] Agregando Fuente con ID: {}", id);
        jpaRepo.save(fuente);
    }

    @Override
    public Mono<Fuente> obtenerFuentePorId(Long id) {
        Optional<Fuente> fuente = jpaRepo.findById(id);
        return Mono.justOrEmpty(fuente);
    }

    @Override
    public Boolean existeFuenteCon(Long id) {
        return jpaRepo.existsById(id);
    }
}