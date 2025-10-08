package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.criterios;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;

@Repository
public interface JpaCriterioDePertenenciaRepository extends JpaRepository<CriterioDePertenencia, Long> {
    
}