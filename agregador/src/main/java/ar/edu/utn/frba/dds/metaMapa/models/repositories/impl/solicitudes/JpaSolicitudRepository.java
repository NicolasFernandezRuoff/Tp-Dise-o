package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.solicitudes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.EstadoSolicitud;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JpaSolicitudRepository extends JpaRepository<SolicitudDeEliminacion, Long> {
    /**
     * Convencion de JPA para buscar por la FK a hecho
     * @param id
     * @return SolicitudDeEliminacion
     */
    SolicitudDeEliminacion findByHecho_Id(Long id);

    List<SolicitudDeEliminacion> findAllByIdContribuyente(Long id);

    @Query("SELECT s FROM SolicitudDeEliminacion s " +
            "JOIN s.cambiosDeEstado c " +
            "WHERE c.estado = :estado " +
            "AND c.fechaCambio = (" +
            "    SELECT MAX(c2.fechaCambio) " +
            "    FROM CambioDeEstado c2 " +
            "    WHERE c2.solicitud = s " +
            ")")
    List<SolicitudDeEliminacion> findByEstadoActual(@Param("estado") EstadoSolicitud estado);
}
