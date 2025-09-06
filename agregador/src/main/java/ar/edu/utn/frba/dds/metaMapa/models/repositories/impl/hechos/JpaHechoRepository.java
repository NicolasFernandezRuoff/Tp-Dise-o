package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Profile("jpa")
public interface JpaHechoRepository extends JpaRepository<Hecho, Long> {
    Optional<Hecho> findByTitulo(String titulo);
    List<Hecho> findByFuente(Fuente fuente);
}
