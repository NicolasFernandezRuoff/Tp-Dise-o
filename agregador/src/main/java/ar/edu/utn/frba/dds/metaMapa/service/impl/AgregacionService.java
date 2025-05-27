package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.repository.IAgregacionRepository;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IAgregacionService;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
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
                .build();
    }

    @Override
    public Mono<List<HechoDTO>> findAllColecciones(){
        return agregacionRepository.findAllColecciones()
                .map(hechos -> hechos
                        .stream()
                        .map(this::hechoToDTO)
                        .collect(Collectors.toList()));
    }

    
}
