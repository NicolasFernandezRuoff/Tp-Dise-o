package ar.edu.utn.frba.dds.metaMapa.services.mappers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.SolicitudDeEliminacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.SolicitudDeEliminacionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.CampoObligatorioException;

public class SolicitudMapper {
    public static SolicitudDeEliminacion toDomain(SolicitudDeEliminacionInputDTO solicitudInput)
        throws CampoObligatorioException {

        return new SolicitudDeEliminacion(
                solicitudInput.getIdHecho(),
                solicitudInput.getMotivoDeEliminacion(),
                solicitudInput.getIdContribuyente()
        );
    }

    public static SolicitudDeEliminacionOutputDTO toDTO(SolicitudDeEliminacion solicitud) {
        return SolicitudDeEliminacionOutputDTO.builder()
                .idContribuyente(solicitud.getIdContribuyente())
                .idSolicitud(solicitud.getId())
                .idHecho(solicitud.getIdHecho())
                .estadoReciente(solicitud.estadoReciente())
                .motivoDeEliminacion(solicitud.getMotivoDeEliminacion())
                .build();
    }
}
