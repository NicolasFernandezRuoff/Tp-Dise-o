package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.HechoValidationException;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteAdapterFactory;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.repository.IAgregacionRepository;
import ar.edu.utn.frba.dds.metaMapa.repository.IFuenteRepository;
import ar.edu.utn.frba.dds.metaMapa.repository.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IAgregacionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.*;

@Service
public class AgregacionService implements IAgregacionService {
    private static final Logger logger = LoggerFactory.getLogger(AgregacionService.class);
    private final IAgregacionRepository agregacionRepository;

    public AgregacionService(IFuenteRepository fuenteRepository,
                             IAgregacionRepository agregacionRepository,
                             IHechoRepository hechoRepository) {
        this.agregacionRepository = agregacionRepository;
    }

    @Override // Push-Based: Cuando el cliente, es decir, una Fuente, tiene nuevo hecho, nos avisa y guardamos
    public Mono<HechoDTO> saveHecho(HechoDTO hechoDTO) {
        Hecho hechoNuevo = dtoToHecho(hechoDTO);
        return agregacionRepository.saveHecho(hechoNuevo)
                .map(this::hechoToDTO);
    }

    @Override
    public Mono<FuenteDTO> saveFuente(FuenteDTO fuenteDTO) {
        Fuente nuevaFuente = dtoToFuente(fuenteDTO);
        return this.agregacionRepository.saveFuente(nuevaFuente)
                .map(this::fuenteToDTO);
    }

    @Override
    public Mono<Void> actualizarHechosModificados() {
        System.out.println("Actualizando Hechos");
        return agregacionRepository.findAllFuentes()
                .flatMapMany(Flux::fromIterable)
                .flatMap(fuente -> {
                    System.out.println("Url que llega: " + fuente.getURIString());
                    return Flux.fromIterable(fuente.getHechos());})
                .flatMap(agregacionRepository::saveHecho)
                .then();
    }

    @Override
    public Mono<List<HechoDTO>> findById(Long id) {
        return Mono.empty();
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
        return this.agregacionRepository.findAllHechos()
                .flatMapMany(Flux::fromIterable)
                .map(this::hechoToDTO)
                .collectList()
                .doOnError(e -> {
                    logger.error("Error al convertir hechos a DTOs", e);
                });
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

    public FuenteDTO fuenteToDTO(Fuente fuente) {
        return FuenteDTO.builder()
                .id(fuente.getId())
                .path(fuente.getUrl())
                .tipoFuente(fuente.getTipoFuente())
                .build();
    }

    public Fuente dtoToFuente(FuenteDTO fuenteDTO) {
        Fuente fuente = new Fuente(fuenteDTO.getPath(), fuenteDTO.getTipoFuente());
        fuente.setId(fuenteDTO.getId());
        fuente.setAdapter(FuenteAdapterFactory.getAdapter(fuenteDTO.getTipoFuente()));
        return fuente;
    }
}