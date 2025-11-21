package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JpaCategoriaRepository extends JpaRepository<Categoria, Long> {
    Optional<Categoria> findByDescripcion(String descripcion);
    
    @Query("SELECT c FROM Categoria c WHERE LOWER(TRIM(c.descripcion)) = LOWER(TRIM(:descripcion))")
    Optional<Categoria> findByDescripcionIgnoreCaseAndTrim(@Param("descripcion") String descripcion);
}

