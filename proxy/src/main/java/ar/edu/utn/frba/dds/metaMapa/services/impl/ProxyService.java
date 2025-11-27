package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.models.Filtros.HechoFiltroDTO;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.RecursoNoEncontrado;
import ar.edu.utn.frba.dds.metaMapa.models.Fuente.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.Fuente.FuenteDTOInput;
import ar.edu.utn.frba.dds.metaMapa.models.Fuente.TipoFuente;
import ar.edu.utn.frba.dds.metaMapa.models.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.MapperProxy;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repository.IApiHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repository.IFuenteProxyRepository;
import ar.edu.utn.frba.dds.metaMapa.schedulers.HechosScheduler;
import ar.edu.utn.frba.dds.metaMapa.services.IProxyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProxyService implements IProxyService {
    private static final AtomicLong contador = new AtomicLong(0);
    private final IFuenteProxyRepository fuenteRepository;
    private final IApiHechoRepository hechosRepository;
    private final String baseAgregacion;
    private static final Logger logger = LoggerFactory.getLogger(ProxyService.class);

    public ProxyService(IFuenteProxyRepository fuenteRepository,
                        IApiHechoRepository apiHechoRepository,
                        @Value("${APIAgregacion.api.base-url}") String baseUrlAgregacion){
        this.fuenteRepository = fuenteRepository;
        this.hechosRepository = apiHechoRepository;
        this.baseAgregacion = baseUrlAgregacion;
    }



    @Override
    public Mono<Void> actualizarHechos(HechoFiltroDTO filtro) {

        return this.obtenerTodosLosHechos(filtro)
                .collectList()
                .flatMap(hechos -> {
                    logger.info("[Proxy.ProxyService] Obteniendo {} hechos", hechos.size());
                    if (hechos.isEmpty()) {
                        return Mono.empty();
                    } else {
                        return this.hechosRepository.actualizarHechos(filtro.getId(), hechos);
                    }
                });
    }

    @Override
    public Flux<HechoDTO> obtenerHechos(Long id, HechoFiltroDTO filtros) {
        return this.obtenerFuentePorId(id)
                .flatMapMany(fuente -> {
                    if ((fuente.getTipoFuente() == TipoFuente.CATEDRA) && this.fuenteRepository.existeFuenteCon(id)) {
                        Flux<Hecho> hechos = this.hechosRepository.obtenerHechosDeUnaPagina(id,filtros.getPagina(), filtros.getPageSize(), filtros.getLastUpdateAsDateTime());
                        return hechos.map(h -> MapperProxy.hechoToHechoDTO(h, id));
                    } else {

                        Flux<Hecho> hechos = fuente.getAdapter().obteneHecho(filtros)
                                .filter(h -> {
                                    if (filtros.getLastUpdateAsDateTime() == null) return true;
                                    if (h.getUpdateAt() == null) return true;
                                    return h.getUpdateAt().isAfter(filtros.getLastUpdateAsDateTime());
                                });
                        return  hechos.map(h -> MapperProxy.hechoToHechoDTO(h, id));
                    }
                });
    }    

    @Override
    public Mono<Long> agregarFuente(FuenteDTOInput fuenteDTOInput){
        logger.info("[Proxy.ProxyService] Agregando Fuente {} - {}", fuenteDTOInput.toString(), fuenteDTOInput.getUrl());
        Fuente fuente = new Fuente(fuenteDTOInput.getTipoFuente(), fuenteDTOInput.getUrl(), fuenteDTOInput.getApiKey());
        this.fuenteRepository.agregarFuente(fuente.getId(),fuente);
        return Mono.just(fuente.getId());
    }

    @Override
    public Mono<HechoDTO> obtenerHechoPorId(Long idFuente, Long idHecho) {
        return this.hechosRepository.obtenerHechoPor(idFuente, idHecho)
                .map(h -> MapperProxy.hechoToHechoDTO(h, idFuente))
                .switchIfEmpty(Mono.error(new RecursoNoEncontrado("No se encontró el hecho con ID: " + idHecho + " y fuente ID: " + idFuente)));
    }

    @Override
    public Flux<ColeccionOutputDTO> obtenerColeccionesPorIdMetaMapa(Long idFuente) {
        return this.obtenerFuentePorId(idFuente)
                .flatMapMany(fuente -> {
                    if (fuente.getTipoFuente() == TipoFuente.METAMAPA) {
                        return fuente.getAdapter().obtenerColecciones();
                    }
                    return Flux.empty();
                });
    }

    @Override
    public Flux<HechoDTO> obtenerHechosPorIdMetaMapaYIdColeccion(Long idFuente, Long idColecion){
        return this.obtenerFuentePorId(idFuente)
                .flatMapMany(fuente -> {
                    if (fuente.getTipoFuente() == TipoFuente.METAMAPA) {
                        return fuente.getAdapter().obtenerColeccionesPorId(idColecion);
                    }
                    return Flux.empty();
                });
    }

    @Override
    public Mono<Void> generarSolicitudDeEliminacion(Long idFuente, SolicitudDeEliminacionDTO solicitudEliminacionDTO) {
        return this.obtenerFuentePorId(idFuente)
                .flatMapMany(fuente -> {
                    if (fuente.getTipoFuente() == TipoFuente.METAMAPA) {
                        return fuente.getAdapter().generarSolicitud(solicitudEliminacionDTO);
                    }
                    return Flux.empty();
                }).then();
    }


    private Flux<Hecho> obtenerTodosLosHechos(HechoFiltroDTO filtro) {
        return this.solicitarApi(filtro)
                .collectList()
                .flatMapMany(hechos -> {
                    if (hechos.isEmpty()) {
                        return Flux.empty();
                    } else {
                        // Nuevo filtro con la página incrementada
                        HechoFiltroDTO nuevoFiltro = MapperProxy.actualizarFiltro(filtro);

                        return Flux.fromIterable(hechos)
                                .concatWith(obtenerTodosLosHechos(nuevoFiltro));
                    }
                });
    }
    private Flux<Hecho> solicitarApi(HechoFiltroDTO filtro) {
        return this.obtenerFuentePorId(filtro.getId())
                .flatMapMany(fuente -> {
                    if (fuente.getAdapter() == null) {
                        return Flux.empty();
                    }
                    Flux<Hecho> hechos = fuente.getAdapter().obteneHecho(filtro);
                    return hechos.collectList()
                            .flatMapMany(lista -> this.hechosRepository.guardarHechos(filtro.getId(), lista)
                                    .thenMany(Flux.fromIterable(lista))
                            );
                })
                .switchIfEmpty(Flux.defer(() -> {
                    return Flux.empty();
                }));
    }

    private Mono<Fuente> obtenerFuentePorId(Long id) {
        return this.fuenteRepository.obtenerFuentePorId(id);
    }

    private List<Hecho> filtrarPorFecha(List<Hecho> hechos, LocalDateTime updatedAt) {
        if (updatedAt == null)
            return hechos;
        else
            return hechos.stream().filter(h -> h.getUpdateAt().isAfter(updatedAt)).toList();
    }
}
