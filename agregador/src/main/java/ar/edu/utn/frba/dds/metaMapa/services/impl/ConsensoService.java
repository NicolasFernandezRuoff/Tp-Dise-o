package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.AlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.AlgoritmoConsensoFactory;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.IAlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoConsensuado;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoConsensuadoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.hechos.HechoSpecsHelper;
import ar.edu.utn.frba.dds.metaMapa.services.impl.hechos.HechosProvider;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IConsensoService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ConsensoService implements IConsensoService {

    private static final Logger logger = LoggerFactory.getLogger(ConsensoService.class);

    private final IColeccionRepository coleccionRepository;
    private final IHechoConsensuadoRepository hechoConsensuadoRepository;
    private final HechosProvider hechosProvider;

    public ConsensoService(IColeccionRepository coleccionRepository,
                           IHechoConsensuadoRepository hechoConsensuadoRepository,
                           HechosProvider hechosProvider) {
        this.coleccionRepository = coleccionRepository;
        this.hechoConsensuadoRepository = hechoConsensuadoRepository;
        this.hechosProvider = hechosProvider;
    }

    @Override
    public Mono<Void> ejecutarConsensoParaTodasLasColecciones() {
        logger.info("[Agregacion.ConsensoService] Ejecutando consenso para todas las colecciones");

        return this.coleccionRepository.findAll()
                .doOnNext(c -> System.out.println(c.getAlgoritmoConsenso()))
                .flatMap(this::procesarConsensoDe)
                .then();
    }

    @Override
    @Transactional
    public Mono<Void> procesarConsensoDe(Coleccion coleccion) {
        logger.info("[Agregacion.ConsensoService] Ejecutando consenso para colección: {}", coleccion.getId());

        AlgoritmoConsenso algoritmoEnum = coleccion.getAlgoritmoConsenso();
        IAlgoritmoConsenso algoritmo = AlgoritmoConsensoFactory.getAlgoritmoFromEnum(algoritmoEnum);

        if (algoritmo == null) {
            logger.warn("[Agregacion.ConsensoService] No se encontró algoritmo de consenso para colección: {}", coleccion.getId());
            return Mono.empty();
        }

        return hechoConsensuadoRepository.deleteAllByColeccion_Id(coleccion.getId())
                .then(Mono.defer(() -> this.obtenerHechosDeColeccion(coleccion)
                        .collectList()
                        .flatMap(hechos -> procesarGruposDeHechos(hechos, coleccion, algoritmo))))
                .doOnSuccess(v -> logger.info("[Agregacion.ConsensoService] Consenso ejecutado exitosamente para colección: {}", coleccion.getId()))
                .doOnError(error -> logger.error("[Agregacion.ConsensoService] Error ejecutando consenso para colección {}: {}", coleccion.getId(), error.getMessage()));
    }

    private Mono<Void> procesarGruposDeHechos(List<Hecho> hechos,
                                              Coleccion coleccion,
                                              IAlgoritmoConsenso algoritmo) {
        Map<String, List<Hecho>> hechosPorTitulo = hechos.stream()
                .collect(Collectors.groupingBy(Hecho::getTitulo));

        return Flux.fromIterable(hechosPorTitulo.entrySet())
                .flatMap(entry -> evaluarConsensoPorGrupo(entry.getKey(), entry.getValue(), coleccion, algoritmo))
                .collectList()
                .flatMap(hechosConsensuados -> {
                    if (hechosConsensuados.isEmpty()) {
                        logger.info("[Agregacion.ConsensoService] No hay hechos consensuados para guardar en colección: {}", coleccion.getId());
                        return Mono.empty();
                    }
                    return hechoConsensuadoRepository.saveAll(hechosConsensuados)
                            .doOnSuccess(v -> logger.info("[Agregacion.ConsensoService] Guardados {} hechos consensuados en batch para colección: {}",
                                    hechosConsensuados.size(), coleccion.getId()));
                }).then();
    }

    private Flux<HechoConsensuado> evaluarConsensoPorGrupo(String titulo,
                                                           List<Hecho> hechosSimilares,
                                                           Coleccion coleccion,
                                                           IAlgoritmoConsenso algoritmo) {
        return Flux.fromIterable(hechosSimilares)
                .filter(hecho -> {
                    boolean consensuado = algoritmo.estaConsensuado(hecho, hechosSimilares, coleccion);
                    if (!consensuado) {
                        logger.warn("[Agregacion.ConsensoService] Hecho '{}' NO alcanzó consenso en colección: {}", titulo, coleccion.getId());
                        return false;
                    }
                    return true;
                })
                .map(hecho -> {
                    logger.debug("[Agregacion.ConsensoService] Hecho '{}' fue CONSENSUADO en colección: {}", titulo, coleccion.getId());
                    return crearHechoConsensuado(hecho, coleccion);
                })
                .distinct(HechoConsensuado::getHecho);
    }

    private HechoConsensuado crearHechoConsensuado(Hecho hecho, Coleccion coleccion) {
        return HechoConsensuado.builder()
                .hecho(hecho)
                .coleccion(coleccion)
                .build();
    }

    private Flux<Hecho> obtenerHechosDeColeccion(Coleccion coleccion) {
        Specification<Hecho> specs = HechoSpecsHelper.isNotEliminado();
        return this.coleccionRepository.findByIdWithCriterios(coleccion.getId())
                .flatMapMany(c -> this.hechosProvider.findAllHechos(c, specs, null, null));
    }




}
