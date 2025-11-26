package ar.edu.utn.frba.dds.metaMapa.models.repositories;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long>, JpaSpecificationExecutor<Categoria> {
}
