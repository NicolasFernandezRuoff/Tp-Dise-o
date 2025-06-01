package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.SolicitudNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.AlreadyCancelled;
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
import ar.edu.utn.frba.dds.metaMapa.service.impl.clients.DinamicaClient;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IClient;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IDinamicaClient;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.ISolicitudService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SolicitudService implements ISolicitudService {

    private final ISolicitudRepository solicitudRepository;
    private final IHechoRepository hechoRepository;
    private final ISpamDetector spamDetector;
    private final IDinamicaClient dinamicaClient;

    public SolicitudService(ISolicitudRepository solicitudRepository,
                            IHechoRepository hechoRepository,
                            ISpamDetector spamDetector,
                            IDinamicaClient dinamicaClient) {
        this.solicitudRepository = solicitudRepository;
        this.hechoRepository = hechoRepository;
        this.spamDetector = spamDetector;
        this.dinamicaClient = dinamicaClient;
        SolicitudDeEliminacion.caracteresMinimos = 20; // Solo de chequeo en pruebas
    }

    @Override
    public Mono<SolicitudDeEliminacionDTO> create(SolicitudDeEliminacionDTO solicitudDTO) {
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
                    return checkIfSpam(solicitud)
                            .then(dinamicaClient.sendDeletedHecho(solicitudDTO.getHechoKey()))
                            .thenReturn(solicitud);
                } catch (CaracteresObligatoriosException e) {
                    return Mono.error(e);
                }
            });
    }

    public SolicitudDeEliminacionDTO solicitudToDTO(SolicitudDeEliminacion solicitud) {
        return SolicitudDeEliminacionDTO.builder()
                .hechoKey(new HechoKey(solicitud.getHecho().getId(), new FuenteKey(solicitud.getHecho().getOrigen(), solicitud.getHecho().getIdFuente())))
                .motivoDeEliminacion(solicitud.getMotivoDeEliminacion())
                .estadoReciente(solicitud.estadoReciente())
                .idSolicitud(solicitud.getId())
                .build();
    }

    public Mono<SolicitudDeEliminacionDTO> accept(Long id) {
        return addState(id, EstadoSolicitud.ACEPTADO)
                .flatMap(solicitud -> {

                    HechoKey hechoKey = new HechoKey(
                            solicitud.getHecho().getId(),
                            new FuenteKey(solicitud.getHecho().getOrigen(), solicitud.getHecho().getIdFuente())
                    );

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
                    if(solicitud.estadoReciente().getEstado() == EstadoSolicitud.CANCELADO) {
                        return Mono.error(new AlreadyCancelled("¡La solicitud ya ha sido cancelada!"));
                    }
                    solicitud.agregarCambioDeEstado(CambioDeEstado.builder()
                            .estado(state)
                            .build());
                    return this.solicitudRepository.save(solicitud);
                });
    }

    public Mono<Void> checkIfSpam(SolicitudDeEliminacion solicitud) {
        String motivo = solicitud.getMotivoDeEliminacion();
        if(spamDetector.esSpam(motivo)) {
            CambioDeEstado rechazado = CambioDeEstado.builder()
                    .estado(EstadoSolicitud.RECHAZADO_SPAM)
                    .build();
            solicitud.agregarCambioDeEstado(rechazado);
        }
        return Mono.empty();
    }

    public Mono<List<SolicitudDeEliminacionDTO>> findAll(){
        return solicitudRepository.findAll()
                .map(s -> s.stream()
                        .map(this::solicitudToDTO)
                        .collect(Collectors.toList())
                );
    }

}
