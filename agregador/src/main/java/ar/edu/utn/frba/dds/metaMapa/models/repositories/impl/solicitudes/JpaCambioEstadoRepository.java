package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.solicitudes;

import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.CambioDeEstado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JpaCambioEstadoRepository extends JpaRepository<CambioDeEstado, Long> {
    Optional<CambioDeEstado> findTopBySolicitud_IdOrderByFechaCambioDesc(Long id);
    
    @Query("SELECT c FROM CambioDeEstado c WHERE c.idAdmin = :idAdmin")
    java.util.List<CambioDeEstado> findByIdAdmin(@org.springframework.data.repository.query.Param("idAdmin") Long idAdmin);
}
