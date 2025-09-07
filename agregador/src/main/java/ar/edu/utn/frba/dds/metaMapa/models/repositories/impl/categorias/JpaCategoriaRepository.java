package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.categorias;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaCategoriaRepository extends JpaRepository<Categoria, Long > {
}
