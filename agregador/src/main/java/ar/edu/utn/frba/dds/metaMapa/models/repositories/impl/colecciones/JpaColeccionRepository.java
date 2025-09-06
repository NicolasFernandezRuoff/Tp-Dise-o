package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.colecciones;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile("jpa")
public interface JpaColeccionRepository extends JpaRepository<Coleccion, Long>{
    @Query("SELECT f FROM Coleccion c " +
            "JOIN c.fuentes f " +  // Asumiendo que tienes un campo "fuentes" en Coleccion
            "WHERE c.id = :coleccionId")
    List<Fuente> findFuentesByColeccionId(@Param("coleccionId") Long coleccionId);
}
