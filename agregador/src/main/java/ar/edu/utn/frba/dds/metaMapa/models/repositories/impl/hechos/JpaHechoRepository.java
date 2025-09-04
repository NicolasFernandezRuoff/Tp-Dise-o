package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaHechoRepository extends JpaRepository<Hecho, Long> {
}
