package ar.edu.utn.frba.dds.metaMapa.services.impl.solicitud;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.AlreadyCancelled;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.SolicitudNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.SolicitudDeEliminacionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.CambioDeEstado;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.EstadoSolicitud;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacion;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IFuenteRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.ISolicitudRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.ICambioDeEstadoService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IFuenteService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.SolicitudMapper;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class CambioDeEstadoService implements ICambioDeEstadoService {
    private final ISolicitudRepository solicitudRepository;
    private final IFuenteService fuenteService;
    private final IHechoRepository hechoRepository;

    public CambioDeEstadoService(ISolicitudRepository solicitudRepository,
                                 IFuenteService fuenteService,
                                 IHechoRepository hechoRepository) {
        this.solicitudRepository = solicitudRepository;
        this.fuenteService = fuenteService;
        this.hechoRepository = hechoRepository;
    }

    public Mono<SolicitudDeEliminacionOutputDTO> accept(Long idSolicitud) {
        return this.addState(idSolicitud, EstadoSolicitud.ACEPTADO)
                .flatMap(s ->
                        {
                            return this.hechoRepository.delete(s.getHecho().getId())
                                    .then(this.fuenteService.sendDeletedHechoToDinamica(s.getHecho().getId())
                                            .thenReturn(SolicitudMapper.toDTO(s)));
                        }
                );
    }

    public Mono<SolicitudDeEliminacionOutputDTO> decline(Long idSolicitud) {
        return this.addState(idSolicitud, EstadoSolicitud.CANCELADO)
                .map(SolicitudMapper::toDTO);
    }

    private Mono<SolicitudDeEliminacion> addState(Long id, EstadoSolicitud state) {
        return solicitudRepository.findById(id)
                .switchIfEmpty(Mono.error(new SolicitudNotFoundException(id)))
                .flatMap(solicitud -> {
                    if(solicitud.estadoReciente().getEstado() == EstadoSolicitud.CANCELADO) {
                        return Mono.error(new AlreadyCancelled("¡La solicitud ya ha sido cancelada!"));
                    }
                    solicitud.agregarCambioDeEstado(CambioDeEstado.builder()
                            .estado(state)
                            .build());
                    return this.solicitudRepository.save(solicitud);
                });
    }
}
