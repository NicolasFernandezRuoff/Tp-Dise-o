package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.ubicaciones;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Provincia;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaProvinciaRepository extends JpaRepository<Provincia, Long>, JpaSpecificationExecutor<Provincia> {
    Optional<Provincia> findFirstByNombre(String nombre);
    List<Provincia> findAll(Specification<Provincia> a);
}