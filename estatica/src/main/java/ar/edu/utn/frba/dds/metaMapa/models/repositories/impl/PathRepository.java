package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl;


import ar.edu.utn.frba.dds.metaMapa.models.entities.lector.FuenteEstatica;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IPathRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.JpaPathRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PathRepository implements IPathRepository {
    private final static Logger log = LoggerFactory.getLogger(PathRepository.class);

    private final JpaPathRepository jpaRepo;

    @Autowired
    public PathRepository(JpaPathRepository jpaRepo) {
        this.jpaRepo = jpaRepo;
    }

    public boolean tienePathLaFuente(Long idFuente) {
        return jpaRepo.existsById(idFuente);
    }

    @Override
    public void guardarDiccionarioPath(FuenteEstatica fuente) {
        log.info("[Estática.PathRepository] Guardando el path de la Fuente con ID: {}", fuente.getId());
        jpaRepo.save(fuente);
    }

    @Override
    public List<FuenteEstatica> todasLasFuentes() {
        return jpaRepo.findAll();
    }

    @Override
    public String idPorPath(Long idFuente) {
        return jpaRepo.findById(idFuente)
                .map(FuenteEstatica::getPath)
                .orElse(null);
    }

    @Override
    public FuenteEstatica getFuente(Long idFuente) {
        return jpaRepo.findById(idFuente)
                .orElse(null);
    }
}