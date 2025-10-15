package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.ubicaciones;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Municipio;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Provincia;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaMunicipioRepository extends JpaRepository<Municipio, Long>, JpaSpecificationExecutor<Municipio> {
    Optional<Municipio> findByNombre(String nombre);
    Optional<Municipio> findByNombreAndProvincia(String nombre, Provincia provincia);
    List<Municipio> findAllByNombreAndProvincia(String nombre, Provincia provincia);
}