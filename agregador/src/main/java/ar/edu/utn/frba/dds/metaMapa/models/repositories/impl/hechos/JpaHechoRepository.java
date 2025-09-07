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
    /**
     * Convencion de JPA poner el ByTitulo para que busque automáticamente la columna titulo
     * @param titulo
     * @return Optional<Hecho>
     */
    Optional<Hecho> findByTitulo(String titulo);

    /**
     * Fuente_Id es convencion de JPA, lo que hace es ir a la columna Fuente de Hecho y buscar la FK
     * @param id de la fuente INTERNA de agregacion
     * @return List<Hecho>
     */
    List<Hecho> findByFuente_Id(Long id);
}
