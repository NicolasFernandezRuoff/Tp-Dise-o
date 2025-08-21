package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.SolicitudNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.AlreadyCancelled;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.*;
import ar.edu.utn.frba.dds.metaMapa.models.exceptions.CaracteresObligatoriosException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.spam.interfaz.ISpamDetector;
import ar.edu.utn.frba.dds.metaMapa.repository.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.repository.ISolicitudRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.ISolicitudService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.SolicitudMapper;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.stream.Collectors;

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
        SolicitudDeEliminacion.caracteresMinimos = 20; // Solo de chequeo en pruebas
    }

    @Override
    public Mono<SolicitudDeEliminacionOutputDTO> create(SolicitudDeEliminacionInputDTO solicitudDTO) {
                try {
                    return solicitudRepository.save(SolicitudMapper.toDomain(solicitudDTO))
                            .map(SolicitudMapper::toDTO);
                } catch (CaracteresObligatoriosException e){
                    throw new RuntimeException(e);
                }
    }

//    public Mono<SolicitudDeEliminacion> dtoToSolicitud(SolicitudDeEliminacionInputDTO solicitudDTO) {
//        return hechoRepository.findByHechoKey(solicitudDTO.getHechoHashCode())
//            .flatMap(hecho -> {
//                Mono<SolicitudDeEliminacion> solicitud = null;
//                try {
//                    solicitud = SolicitudMapper.toDomain(solicitudDTO);
//                } catch (CaracteresObligatoriosException e) {
//                    throw new RuntimeException(e);
//                }
//
//                return  //checkIfSpam(solicitud) ToDo
//                        //.then(dinamicaClient.sendDeletedHecho(solicitudDTO.getHechoKey()))
//                        Mono.just(solicitud);
//
//            });
//    }

//    public SolicitudDeEliminacionOutputDTO solicitudToOutputDTO(SolicitudDeEliminacion solicitud) {
//        return SolicitudDeEliminacionOutputDTO.builder()
//                .hechoHashCode(new HechoHashCode(solicitud.getHecho().getId(), new FuenteHashCode(solicitud.getHecho().getOrigen(), solicitud.getHecho().getIdFuente())))
//                .motivoDeEliminacion(solicitud.getMotivoDeEliminacion())
//                .estadoReciente(solicitud.estadoReciente())
//                .idSolicitud(solicitud.getId())
//                .build();
//    }

    public Mono<SolicitudDeEliminacionOutputDTO> accept(Long id) {
        return addState(id, EstadoSolicitud.ACEPTADO)
                .flatMap(solicitud -> {

                    // TODO: CHECKEAR
//                    HechoHashCode hechoKey = new HechoHashCode(
//                            solicitud.getHecho().getId(),
//                            new FuenteHashCode(solicitud.getHecho().getOrigen(), solicitud.getHecho().getIdFuente())
//                    );

                    return hechoRepository.delete(solicitud.getHechoHashCode()) // Seteamos en true el isEliminado en el hecho solicitado
                            .thenReturn(solicitud);
                }).map(SolicitudMapper::toDTO);
    }

    public Mono<SolicitudDeEliminacionOutputDTO> decline(Long id) {
        return addState(id, EstadoSolicitud.CANCELADO)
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

    public Mono<List<SolicitudDeEliminacionOutputDTO>> findAll(){
        return solicitudRepository.findAll()
                .map(lista -> lista.stream()
                        .map(SolicitudMapper::toDTO)
                        .toList()
                );
    }

}
