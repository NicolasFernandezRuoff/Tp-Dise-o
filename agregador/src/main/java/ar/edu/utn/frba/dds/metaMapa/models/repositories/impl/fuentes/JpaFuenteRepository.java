package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.fuentes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository

public interface JpaFuenteRepository extends JpaRepository<Fuente, Long> {
    Optional<Fuente> findByTipoFuenteAndIdFuenteExterna(OrigenHecho tipoFuente, Long idFuenteExterna);
}
