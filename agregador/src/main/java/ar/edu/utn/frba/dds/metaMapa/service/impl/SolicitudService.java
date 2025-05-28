package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.excepciones.SolicitudNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.excepciones.SpamException;
import ar.edu.utn.frba.dds.metaMapa.models.exceptions.CaracteresObligatoriosException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.solicitud.CambioDeEstado;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.solicitud.EstadoSolicitud;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.solicitud.SolicitudDeEliminacion;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.keys.FuenteKey;
import ar.edu.utn.frba.dds.metaMapa.models.keys.HechoKey;
import ar.edu.utn.frba.dds.metaMapa.models.spam.interfaz.ISpamDetector;
import ar.edu.utn.frba.dds.metaMapa.repository.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.repository.ISolicitudRepository;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ISolicitudService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class SolicitudService implements ISolicitudService {

    private final ISolicitudRepository solicitudRepository;
    private final IHechoRepository hechoRepository;
    private final ISpamDetector spamDetector;

    public SolicitudService(ISolicitudRepository solicitudRepository,
                            IHechoRepository hechoRepository,
                            ISpamDetector spamDetector) {
        this.solicitudRepository = solicitudRepository;
        this.hechoRepository = hechoRepository;
        this.spamDetector = spamDetector;
        SolicitudDeEliminacion.caracteresMinimos = 20;
    }

    @Override
    public Mono<SolicitudDeEliminacionDTO> create(SolicitudDeEliminacionDTO solicitudDTO) {
        if(spamDetector.esSpam(solicitudDTO.getMotivoDeEliminacion())) {
            System.out.println("¿Entró como Spam?");
            throw new SpamException("¡El motivo de eliminación es spam!");
        }
        return dtoToSolicitud(solicitudDTO)
                .flatMap(this.solicitudRepository::save)
                .map(this::solicitudToDTO);
    }

    public Mono<SolicitudDeEliminacion> dtoToSolicitud(SolicitudDeEliminacionDTO solicitudDTO) {
        return hechoRepository.findByHechoKey(solicitudDTO.getHechoKey())
            .flatMap(hecho -> {
                try {
                    SolicitudDeEliminacion solicitud = new SolicitudDeEliminacion(
                            hecho,
                            solicitudDTO.getMotivoDeEliminacion()
                    );
                    return Mono.just(solicitud);
                } catch (CaracteresObligatoriosException e) {
                    return Mono.error(e);
                }
            });
    }

    public SolicitudDeEliminacionDTO solicitudToDTO(SolicitudDeEliminacion solicitud) {
        return SolicitudDeEliminacionDTO.builder()
                .hechoKey(new HechoKey(solicitud.getHecho().getId(), new FuenteKey(solicitud.getHecho().getOrigen(), solicitud.getHecho().getIdFuente())))
                .motivoDeEliminacion(solicitud.getMotivoDeEliminacion())
                .build();
    }

    public Mono<SolicitudDeEliminacionDTO> accept(Long id) {
        return addState(id, EstadoSolicitud.ACEPTADO)
                .flatMap(solicitud -> {

                    HechoKey hechoKey = new HechoKey(
                            solicitud.getHecho().getId(),
                            new FuenteKey(solicitud.getHecho().getOrigen(), solicitud.getHecho().getIdFuente())
                    );
                    System.out.println("HechoKey: " + hechoKey.getIdHecho() + "|" + hechoKey.getFuenteKey().getOrigen() + "|" + hechoKey.getFuenteKey().getIdFuente());
                    return hechoRepository.delete(hechoKey) // Seteamos en true el isEliminado en el hecho solicitado
                            .thenReturn(solicitud);
                }).map(this::solicitudToDTO);
    }

    public Mono<SolicitudDeEliminacionDTO> decline(Long id) {
        return addState(id, EstadoSolicitud.CANCELADO)
                .map(this::solicitudToDTO);
    }

    private Mono<SolicitudDeEliminacion> addState(Long id, EstadoSolicitud state) {
        return solicitudRepository.findById(id)
                .switchIfEmpty(Mono.error(new SolicitudNotFoundException(id)))
                .flatMap(solicitud -> {
                    solicitud.agregarCambioDeEstado(CambioDeEstado.builder()
                            .estado(state)
                            .build());
                    return this.solicitudRepository.save(solicitud);
                });
    }

}
