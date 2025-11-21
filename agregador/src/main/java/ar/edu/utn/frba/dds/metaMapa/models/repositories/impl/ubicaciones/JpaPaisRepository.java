package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.ubicaciones;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Pais;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JpaPaisRepository extends JpaRepository<Pais, Long> {
    Optional<Pais> findByNombre(String nombre);
}
