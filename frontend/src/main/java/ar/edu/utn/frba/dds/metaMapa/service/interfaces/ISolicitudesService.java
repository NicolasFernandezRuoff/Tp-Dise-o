package ar.edu.utn.frba.dds.metaMapa.service.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos.SolicitudDeModificacionDTO;

import java.util.List;

public interface ISolicitudesService {
    List<SolicitudDeEliminacionDTO> obtenerTodaSolicitudEliminacionPendiente();
    List<SolicitudDeEliminacionDTO> obtenerSolicitudesEliminacionDe(Long idUsuario);
    List<SolicitudDeEliminacionDTO> obtenerSolicitudesEliminacionGestionadasPor(Long idAdministrador);

    List<SolicitudDeModificacionDTO> obtenerTodaSolicitudModificacionPendiente();
    List<SolicitudDeModificacionDTO> obtenerSolicitudesDeModificacionDe(Long idAdministrador);
    List<SolicitudDeModificacionDTO> obtenerSolicitudesModificacionGestionadasPor(Long idAdministrador);

    SolicitudDeModificacionDTO buscarSolicitudPorId(Long idSolicitud, Long idContribuyente);
    SolicitudDeModificacionDTO buscarSolicitudPorIdComoAdmin(Long idSolicitud, Long idAdministrador);
    SolicitudDeEliminacionDTO buscarSolicitudPorIdEliminacion(Long idSolicitud);

    SolicitudDeModificacionDTO aprobarSolicitudPendiente(Long idFuente, Long idSolicitud, Long idAdministrador);
    SolicitudDeModificacionDTO rechazarSolicitudPendiente(Long idFuente, Long idSolicitud, Long idAdministrador);
    SolicitudDeModificacionDTO aceptarConSugerencia(Long idFuente, Long idSolicitud, Long idAdministrador, SolicitudDeModificacionDTO solicitudSugerida);

    SolicitudDeModificacionDTO aprobarSolicitudEliminacion(Long idSolicitud, Long idAdmin);
    SolicitudDeModificacionDTO rechazarSolicitudEliminacion(Long idSolicitud, Long idAdmin);

    SolicitudDeEliminacionDTO crearSolicitudEliminacion(SolicitudDeEliminacionDTO solicitudDeEliminacionDTO);
    void crearSolicitudDeModificacion(SolicitudDeModificacionDTO solicitudDeModificacionDTO);
}

