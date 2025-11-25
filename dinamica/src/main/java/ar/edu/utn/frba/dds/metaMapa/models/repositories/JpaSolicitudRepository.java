package ar.edu.utn.frba.dds.metaMapa.models.repositories;


import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes.EstadoModificacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes.SolicitudDeModificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JpaSolicitudRepository extends JpaRepository<SolicitudDeModificacion, Long> {
    boolean existsById(Long id);
    
    @Query("SELECT s FROM SolicitudDeModificacion s WHERE s.hechoAModificar.idContribuyente = :idContribuyente")
    List<SolicitudDeModificacion> findByIdContribuyente(@Param("idContribuyente") Long idContribuyente);

    @Query("""
            SELECT DISTINCT s
            FROM SolicitudDeModificacion s 
            JOIN s.cambiosDeEstado c 
            WHERE c.idAdministrador = :idAdministrador AND c.estado <> "PENDIENTE"
        """)
    List<SolicitudDeModificacion> findByAdministradorInvolucrado(@Param("idAdministrador") Long idAdministrador);

    Long id(Long id);
}
