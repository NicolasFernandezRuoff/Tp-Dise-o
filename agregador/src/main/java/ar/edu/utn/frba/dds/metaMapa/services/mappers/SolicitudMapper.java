package ar.edu.utn.frba.dds.metaMapa.services.mappers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.SolicitudDeEliminacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.SolicitudDeEliminacionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.CampoObligatorioException;

public class SolicitudMapper {
    public static SolicitudDeEliminacion toDomain(SolicitudDeEliminacionInputDTO solicitudInput,
                                                  Hecho hecho)
        throws CampoObligatorioException {
        return new SolicitudDeEliminacion(
                hecho,
                solicitudInput.getMotivoDeEliminacion(),
                solicitudInput.getIdContribuyente()
        );
    }

    public static SolicitudDeEliminacionOutputDTO toDTO(SolicitudDeEliminacion solicitud) {
        return SolicitudDeEliminacionOutputDTO.builder()
                // .idContribuyente(solicitud.getContribuyente().getContr_id())
                .idSolicitud(solicitud.getId())
                .idHecho(solicitud.getHecho().getId())
                .estadoReciente(solicitud.estadoReciente())
                .motivoDeEliminacion(solicitud.getMotivoDeEliminacion())
                .build();
    }
}
