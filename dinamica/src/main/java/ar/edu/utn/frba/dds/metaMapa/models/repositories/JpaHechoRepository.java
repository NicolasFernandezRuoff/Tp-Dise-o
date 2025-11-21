package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface JpaHechoRepository extends JpaRepository<Hecho, Long> {

    List<Hecho> findByUpdateAtAfter(LocalDateTime updatedAt);
    List<Hecho> findByIdContribuyente(Long idContribuyente);
    List<Hecho> findByIdContribuyenteAndUpdateAtAfter(Long idContribuyente, LocalDateTime updatedAt);
}
