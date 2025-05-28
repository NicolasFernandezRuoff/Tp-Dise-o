package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.excepciones.ColeccionNotFoundException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.excepciones.HechoValidationException;
import ar.edu.utn.frba.dds.metaMapa.models.keys.FuenteKey;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.repository.IAgregacionRepository;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IAgregacionService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AgregacionService implements IAgregacionService {
    private static final Logger logger = LoggerFactory.getLogger(AgregacionService.class);

    private final IClient dinamicaClient;
    private final IClient estaticaClient;
    private final IClient proxyClient;

    private final IAgregacionRepository agregacionRepository;

    public AgregacionService( @Qualifier("dinamicaClient") IClient dinamicaClient,
                              @Qualifier("estaticaClient") IClient estaticaClient,
                              @Qualifier("proxyAPIClient") IClient proxyClient,
                             IAgregacionRepository agregacionRepository) {
        this.dinamicaClient = dinamicaClient;
        this.estaticaClient = estaticaClient;
        this.proxyClient = proxyClient;
        this.agregacionRepository = agregacionRepository;
    }

    @Override // Push-Based: Cuando el cliente, es decir, una Fuente, tiene nuevo hecho, nos avisa y guardamos
    public Mono<HechoDTO> create(HechoDTO hechoDTO) {
        Hecho hechoNuevo = dtoToHecho(hechoDTO);
        return agregacionRepository.save(hechoNuevo)
                .map(this::hechoToDTO);
    }

    @Override // Pull-Based: el servidor (agregacion) le pregunta al cliente (fuentes) si tienen hechos modificados
    public Mono<Void> actualizarHechosModificados() {
        return Mono.whenDelayError(
                dinamicaClient.actualizarHechos(),
                estaticaClient.actualizarHechos(),
                proxyClient.actualizarHechos()
        ); // El whenDelayError espera cada actualizacion y, en caso de excepciones en alguna, no altera a las demás
    }

    public Hecho dtoToHecho(HechoDTO hechoDTO) {
        return Hecho.builder()
                .id(hechoDTO.getIdHecho())
                .idFuente(hechoDTO.getIdFuente())
                .descripcion(hechoDTO.getDescripcion())
                .titulo(hechoDTO.getTitulo())
                .categoria(hechoDTO.getCategoria())
                .etiquetas(hechoDTO.getEtiquetas())
                .multimedia(hechoDTO.getMultimedia())
                .ubicacion(hechoDTO.getUbicacion())
                .origen(hechoDTO.getOrigen())
                .fechaAcontecimiento(hechoDTO.getFechaAcontecimiento())
                .fechaAlta(hechoDTO.getFechaAlta())
                .build();
    }

    public HechoDTO hechoToDTO(Hecho hecho) {
        validarHecho(hecho);
        return HechoDTO.builder()
                .idHecho(hecho.getId())
                .idFuente(hecho.getIdFuente())
                .descripcion(hecho.getDescripcion())
                .titulo(hecho.getTitulo())
                .categoria(hecho.getCategoria())
                .etiquetas(hecho.getEtiquetas())
                .multimedia(hecho.getMultimedia())
                .ubicacion(hecho.getUbicacion())
                .origen(hecho.getOrigen())
                .fechaAcontecimiento(hecho.getFechaAcontecimiento())
                .fechaAlta(hecho.getFechaAlta())
                .eliminado(hecho.isEliminado())
                .build();
    }

    @Override
    public Mono<List<HechoDTO>> findById(Long id) {
        return this.agregacionRepository.findColeccionById(id)
                .switchIfEmpty(Mono.error(new ColeccionNotFoundException(id)))
                .flatMap(coleccion -> {
                    List<FuenteKey> fuenteKeys = coleccion.getFuentesKeys();
                    return agregacionRepository.findByFuenteKeys(fuenteKeys)
                            .map(hechos -> hechos.stream()
                                    .filter(coleccion::hechoCumpleCriterio)
                                    .map(this::hechoToDTO)
                                    .collect(Collectors.toList())
                            );
                });
    }

    private void validarHecho(Hecho hecho) {
        if (hecho.getId() == null ||
            hecho.getDescripcion() == null ||
            hecho.getOrigen() == null ||
            hecho.getFechaAcontecimiento() == null ||
            hecho.getFechaAlta() == null ||
            hecho.getUbicacion() == null ||
            hecho.getCategoria() == null ||
            hecho.getTitulo() == null ||
            hecho.getIdFuente() == null) {
            throw new HechoValidationException("¡Faltan parámetros para crear un Hecho!");
        }
    }

    @Override
    public Mono<List<HechoDTO>> findAll() {
        return this.agregacionRepository.findAll()
                .flatMapMany(Flux::fromIterable)
                .map(this::hechoToDTO)
                .collectList()
                .doOnError(e -> {
                    logger.error("Error al convertir hechos a DTOs", e);
                });
    }
}
