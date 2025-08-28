package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.models.Filtros.HechoFiltroDTO;
import ar.edu.utn.frba.dds.metaMapa.models.adapters.pushBase.IPushBaseAdapter;
import ar.edu.utn.frba.dds.metaMapa.models.adapters.pushBase.PushBaseAgregacion;
import ar.edu.utn.frba.dds.metaMapa.models.errorHandler.errors.RecursoNoEncontrado;
import ar.edu.utn.frba.dds.metaMapa.models.fuente.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.fuente.FuenteDTOInput;
import ar.edu.utn.frba.dds.metaMapa.models.fuente.TipoFuente;
import ar.edu.utn.frba.dds.metaMapa.models.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.MapperProxy;
import ar.edu.utn.frba.dds.metaMapa.models.mapper.dto.SolicitudDeEliminacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repository.IApiHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repository.IFuenteRepository;
import ar.edu.utn.frba.dds.metaMapa.services.IProxyService;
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
    private final IFuenteRepository fuenteRepository;
    private final IApiHechoRepository hechosRepository;
    private final String baseAgregacion;
    private final IPushBaseAdapter pushBaseAdapter;

    public ProxyService(IFuenteRepository fuenteRepository,
                        IApiHechoRepository apiHechoRepository,
                        @Value("${APIAgregacion.api.base-url}") String baseUrlAgregacion){
        this.fuenteRepository = fuenteRepository;
        this.hechosRepository = apiHechoRepository;
        this.baseAgregacion = baseUrlAgregacion;
        this.pushBaseAdapter = new PushBaseAgregacion(baseUrlAgregacion);
    }



    @Override
    public Mono<Void> actualizarHechos(HechoFiltroDTO filtro) {
        return this.obtenerTodosLosHechos(filtro)
                .collectList()
                .flatMap(hechos -> {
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
                        System.out.println("Busco en el respository");
                        Flux<Hecho> hechos = this.hechosRepository.obtenerHechosDeUnaPagina(id,filtros.getPagina(), filtros.getPageSize(), filtros.getLastUpdateAsDateTime());
                        return hechos.map(MapperProxy::hechoToHechoDTO);
                    } else {
                        System.out.println(id);
                        Flux<Hecho> hechos = fuente.getAdapter().obteneHecho(filtros);
                        hechos = hechos.filter(h -> h.getUpdateAt().isAfter(filtros.getLastUpdateAsDateTime()));
                        return hechos.map(MapperProxy::hechoToHechoDTO);
                    }
                });
    }
    @Override
    public Mono<Long> agregarFuente(FuenteDTOInput fuenteDTOInput){
        Long id = this.generarId();
        Fuente fuente = new Fuente(id,fuenteDTOInput.getTipoFuente(), fuenteDTOInput.getUrl(), fuenteDTOInput.getApiKey());
        this.fuenteRepository.agregarFuente(id,fuente);
        System.out.println("Notificando a agregador");
        this.notificarAAgregador(id,fuente);
        return Mono.just(id);
    }

    @Override
    public Mono<HechoDTO> obtenerHechoPorId(Long idFuente, Long idHecho) {
        return this.hechosRepository.obtenerHechoPor(idFuente, idHecho)
                .map(MapperProxy::hechoToHechoDTO)
                .switchIfEmpty(Mono.error(new RecursoNoEncontrado("No se encontró el hecho con ID: " + idHecho + " y fuente ID: " + idFuente)));
    }

    @Override
    public Flux<ColeccionOutputDTO> obtenerColeccionesPorIdMetaMapa(Long idFuente) {
        return this.obtenerFuentePorId(idFuente)
                .flatMapMany(fuente -> {
                    if (fuente.getTipoFuente() == TipoFuente.METAMAPA) {
                        fuente.getAdapter().obtenerColecciones();
                    }
                    return null;
                });
    }

    @Override
    public Flux<HechoDTO> obtenerHechosPorIdMetaMapaYIdColeccion(Long idFuente, Long idColecion){
        return this.obtenerFuentePorId(idFuente)
                .flatMapMany(fuente -> {
                    if (fuente.getTipoFuente() == TipoFuente.METAMAPA) {
                        fuente.getAdapter().obtenerColeccionesPorId(idColecion);
                    }
                    return null;
                });
    }

    @Override
    public Mono<Void> generarSolicitudDeEliminacion(Long idFuente, SolicitudDeEliminacionDTO solicitudEliminacionDTO) {
        return this.obtenerFuentePorId(idFuente)
                .flatMapMany(fuente -> {
                    if (fuente.getTipoFuente() == TipoFuente.METAMAPA) {
                        fuente.getAdapter().generarSolicitud(solicitudEliminacionDTO);
                    }
                    return null;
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
                        System.out.println("Adapter nulo para fuente id " + filtro.getId());
                        return Flux.empty();
                    }
                    Flux<Hecho> hechos = fuente.getAdapter().obteneHecho(filtro);
                    return hechos.collectList()
                            .flatMapMany(lista -> this.hechosRepository.guardarHechos(filtro.getId(), lista)
                                    .thenMany(Flux.fromIterable(lista))
                            );
                })
                .switchIfEmpty(Flux.defer(() -> {
                    System.out.println("No se encontró fuente para id " + filtro.getId());
                    return Flux.empty();
                }));
    }

    private Mono<Fuente> obtenerFuentePorId(Long id) {
        return this.fuenteRepository.obtenerFuentePorId(id);
    }
    private Long generarId() {
        return contador.incrementAndGet();
    }

    private Mono<Void> notificarAAgregador(Long id, Fuente fuente) {
        this.pushBaseAdapter.notificarPushBase(id, "api/proxies/fuentes/");
        return Mono.empty();
    }

    private List<Hecho> filtrarPorFecha(List<Hecho> hechos, LocalDateTime updatedAt) {
        if (updatedAt == null)
            return hechos;
        else
            return hechos.stream().filter(h -> h.getUpdateAt().isAfter(updatedAt)).toList();
    }
}
