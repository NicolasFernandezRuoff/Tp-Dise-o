package ar.edu.utn.frba.dds.metaMapa.services.mappers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.exceptions.CaracteresObligatoriosException;
import reactor.core.publisher.Mono;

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
        return new SolicitudDeEliminacionOutputDTO(
                solicitud.getHechoHashCode(),
                solicitud.getMotivoDeEliminacion(),
                solicitud.getCambiosDeEstado(),
                solicitud.getId()
        );
    }
}
