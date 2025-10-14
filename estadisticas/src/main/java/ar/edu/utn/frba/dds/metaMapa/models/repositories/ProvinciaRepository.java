package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Provincia;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProvinciaRepository extends JpaRepository<Provincia, Long> {
}
