package ar.edu.utn.frba.dds.metaMapa.models.repositories;


import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitudes.SolicitudDeModificacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaSolicitudRepository extends JpaRepository<SolicitudDeModificacion, Long> {
    boolean existsByIdSolicitud(Long idSolicitud);
}
