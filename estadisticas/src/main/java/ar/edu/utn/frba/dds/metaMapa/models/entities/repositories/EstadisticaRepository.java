package ar.edu.utn.frba.dds.metaMapa.models.entities.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public class EstadisticaRepository extends JpaRepository<Estadisticas, Long>,
                                            JpaSpecificationExecutor<Estadisticas> {


}
