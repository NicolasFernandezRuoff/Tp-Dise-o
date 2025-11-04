package ar.edu.utn.frba.dds.metaMapa.models.repositories;


import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes.EstadoModificacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes.SolicitudDeModificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JpaSolicitudRepository extends JpaRepository<SolicitudDeModificacion, Long> {
    boolean existsByIdSolicitud(Long idSolicitud);
    
    @Query("SELECT s FROM SolicitudDeModificacion s WHERE s.hechoAModificar.idContribuyente = :idContribuyente")
    List<SolicitudDeModificacion> findByIdContribuyente(@Param("idContribuyente") Long idContribuyente);
    
    @Query("SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END FROM SolicitudDeModificacion s WHERE s.idHecho.id = :idHecho AND s.estado = :estado")
    boolean existsSolicitudPendienteParaHecho(@Param("idHecho") Long idHecho, @Param("estado") EstadoModificacion estado);
}
