package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.estadisticas.solicitudes.EstadisticasSolicitudesSpam;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EstadisticaSolicitudesSpamRepository extends JpaRepository<EstadisticasSolicitudesSpam, Long> {
}
