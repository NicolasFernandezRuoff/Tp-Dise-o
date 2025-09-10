package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.fuentes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository

public interface JpaFuenteRepository extends JpaRepository<Fuente, Long> {
    Optional<Fuente> findByTipoFuenteAndIdFuenteExterna(OrigenHecho tipoFuente, Long idFuenteExterna);

    @Query("SELECT f FROM Fuente f WHERE f.idFuenteExterna IN :ids AND f.tipoFuente = :tipoOrigen")
    List<Fuente> findAllByIdFuenteExternaIn(@Param("ids") Collection<Long> ids,
                                           @Param("tipoOrigen") OrigenHecho tipoOrigen);
}
