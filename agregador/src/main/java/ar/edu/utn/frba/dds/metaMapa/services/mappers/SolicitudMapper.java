package ar.edu.utn.frba.dds.metaMapa.services.mappers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.SolicitudDeEliminacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.SolicitudDeEliminacionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.exceptions.CaracteresObligatoriosException;

public class SolicitudMapper {
    public static SolicitudDeEliminacion toDomain(SolicitudDeEliminacionInputDTO solicitudInput)
        throws CaracteresObligatoriosException {

        return new SolicitudDeEliminacion(
                solicitudInput.getHechoHashCode(),
                solicitudInput.getMotivoDeEliminacion(),
                solicitudInput.getIdContribuyente()
        );
    }

    public static SolicitudDeEliminacionOutputDTO toDTO(SolicitudDeEliminacion solicitud) {
        return SolicitudDeEliminacionOutputDTO.builder()
                .idContribuyente(solicitud.getIdContribuyente())
                .idSolicitud(solicitud.getId())
                .hechoHashCode(solicitud.getHechoHashCode())
                .estadoReciente(solicitud.estadoReciente())
                .motivoDeEliminacion(solicitud.getMotivoDeEliminacion())
                .build();
    }
}
