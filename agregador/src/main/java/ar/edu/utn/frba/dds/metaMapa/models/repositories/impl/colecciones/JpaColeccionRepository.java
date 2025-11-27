package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.colecciones;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaColeccionRepository extends JpaRepository<Coleccion, Long>{
    @Query("SELECT f FROM Coleccion c " +
            "JOIN c.fuentes f " +  // Asumiendo que tienes un campo "fuentes" en Coleccion
            "WHERE c.id = :coleccionId")
    List<Fuente> findFuentesByColeccionId(@Param("coleccionId") Long coleccionId);


    @Query("SELECT c FROM Coleccion c LEFT JOIN FETCH c.criterios WHERE c.id = :id")
    Optional<Coleccion> findByIdWithCriterios(@Param("id") Long id);

    @Query("SELECT COUNT(h) FROM Hecho h " +
            "WHERE h.eliminado = false " +
            "AND h.fuente.id IN (" +
            "SELECT f.id FROM Coleccion c JOIN c.fuentes f WHERE c.id = :coleccionId" +
            ")")
    long countHechosByColeccionId(@Param("coleccionId") Long coleccionId);

    @Query("SELECT m " +
            "FROM Hecho h " +
            "JOIN h.multimedia m " +
            "WHERE h.eliminado = false " +
            "AND h.fuente.id IN (" +
            "SELECT f.id FROM Coleccion c JOIN c.fuentes f WHERE c.id = :coleccionId" +
            ") " +
            "ORDER BY h.fechaAcontecimiento DESC")
    List<String> findPrimeraFotoDeColeccion(@Param("coleccionId") Long coleccionId, Pageable pageable);
}

