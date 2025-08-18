package ar.edu.utn.frba.dds.metaMapa.services.mappers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.exceptions.CaracteresObligatoriosException;
import reactor.core.publisher.Mono;

public class SolicitudMapper {
    public static Mono<SolicitudDeEliminacion> toDomain(SolicitudDeEliminacionInputDTO solicitudInput)
        throws CaracteresObligatoriosException {

        return Mono.just(new SolicitudDeEliminacion(
                solicitudInput.getHechoHashCode(),
                solicitudInput.getMotivoDeEliminacion(),
                solicitudInput.getIdContribuyente()
        ));
    }

    public static Mono<SolicitudDeEliminacionOutputDTO> toDTO(SolicitudDeEliminacion solicitud) {

    }
}
