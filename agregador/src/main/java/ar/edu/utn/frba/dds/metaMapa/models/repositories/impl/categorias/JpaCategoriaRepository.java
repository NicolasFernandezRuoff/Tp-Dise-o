package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.categorias;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaCategoriaRepository extends JpaRepository<Categoria, Long > {
    Optional<Categoria> findFirstByDescripcion(String descripcion);
    List<Categoria> findAllByDescripcionIn(List<String> descripciones);
    List<Categoria> findAllByCreatedAtAfter(LocalDateTime createdAt);
}
