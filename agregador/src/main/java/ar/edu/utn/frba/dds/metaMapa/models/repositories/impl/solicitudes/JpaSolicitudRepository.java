package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.solicitudes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacion;
import org.springframework.data.jpa.repository.JpaRepository;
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
}
