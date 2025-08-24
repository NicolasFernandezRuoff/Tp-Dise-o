package ar.edu.utn.frba.dds.metaMapa.services.impl.solicitud;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.HechoAlreadyRequested;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.HechoNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.SolicitudNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.AlreadyCancelled;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.SolicitudDeEliminacionInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.SolicitudDeEliminacionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoHashCode;
import ar.edu.utn.frba.dds.metaMapa.models.entities.solicitud.*;
import ar.edu.utn.frba.dds.metaMapa.models.entities.spam.interfaz.ISpamDetector;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.ISolicitudRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.ISolicitudService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.SolicitudMapper;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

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
        return this.hechoRepository.findByHechoKey(solicitudDTO.getHechoHashCode())
                .switchIfEmpty(Mono.error(new HechoNotFoundException(solicitudDTO.getHechoHashCode())))
                .flatMap(this::checkIfAlreadyRequested) // chequeo si ya fue solicitado
                .flatMap(h -> Mono.fromCallable(() -> SolicitudMapper.toDomain(solicitudDTO))) // paso a dominio
                .flatMap(this::checkIfSpam)           // delego chequeo de spam
                .flatMap(solicitudRepository::save)   // guardar
                .map(SolicitudMapper::toDTO);         // mapear a DTO
    }

    public Mono<List<SolicitudDeEliminacionOutputDTO>> findAll(){
        return solicitudRepository.findAll()
                .map(lista -> lista.stream()
                        .map(SolicitudMapper::toDTO)
                        .toList()
                );
    }

    private Mono<Hecho> checkIfAlreadyRequested(Hecho hecho) {
        HechoHashCode hechoHS = new HechoHashCode(hecho.getId(),
                new FuenteHashCode(hecho.getOrigen(), hecho.getIdFuente()));

        return this.solicitudRepository.findByHecho(hechoHS)
                .flatMap(s -> Mono.<Hecho>error(new HechoAlreadyRequested(s.getHechoHashCode())))
                .switchIfEmpty(Mono.just(hecho));
    }

    private Mono<SolicitudDeEliminacion> checkIfSpam(SolicitudDeEliminacion solicitud) {
        String motivo = solicitud.getMotivoDeEliminacion();
        if(spamDetector.esSpam(motivo)) {
            CambioDeEstado rechazado = CambioDeEstado.builder()
                    .estado(EstadoSolicitud.RECHAZADO_SPAM)
                    .build();
            solicitud.agregarCambioDeEstado(rechazado);
        }
        return Mono.just(solicitud);
    }

}
