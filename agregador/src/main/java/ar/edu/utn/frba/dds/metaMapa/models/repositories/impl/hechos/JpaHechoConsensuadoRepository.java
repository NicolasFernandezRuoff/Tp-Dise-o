package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoConsensuado;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
@Profile("jpa")
public interface JpaHechoConsensuadoRepository extends JpaRepository<HechoConsensuado, Long> {
}
