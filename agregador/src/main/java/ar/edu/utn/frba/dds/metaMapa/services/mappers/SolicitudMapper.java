package ar.edu.utn.frba.dds.metaMapa.services.mappers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.CambioDeEstadoOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.CambioDeEstado;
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

    public static SolicitudDeEliminacionOutputDTO toDTO(SolicitudDeEliminacion solicitud, CambioDeEstado cambioDeEstado) {
        return SolicitudDeEliminacionOutputDTO.builder()
                .idSolicitud(solicitud.getId())
                .idHecho(solicitud.getHecho().getId())
                .estadoReciente(toDTO(cambioDeEstado))
                .motivoDeEliminacion(solicitud.getMotivoDeEliminacion())
                .build();
    }

    public static CambioDeEstadoOutputDTO toDTO(CambioDeEstado cambioDeEstado) {
        return CambioDeEstadoOutputDTO.builder()
                .fechaCambio(cambioDeEstado.getFechaCambio())
                .estado(cambioDeEstado.getEstado())
                .build();
    }
}
