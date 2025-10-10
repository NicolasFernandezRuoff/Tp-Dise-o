package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.AlgoritmoConsensoFactory;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.IAlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoConsensuado;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IHechoConsensuadoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.hechos.HechosProvider;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IConsensoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private final ColeccionService coleccionService;

    public ConsensoService(IColeccionRepository coleccionRepository,
                           IHechoConsensuadoRepository hechoConsensuadoRepository,
                           HechosProvider hechosProvider, ColeccionService coleccionService) {
        this.coleccionRepository = coleccionRepository;
        this.hechoConsensuadoRepository = hechoConsensuadoRepository;
        this.hechosProvider = hechosProvider;
        this.coleccionService = coleccionService;
    }

    @Override
    public Mono<Void> ejecutarConsensoParaTodasLasColecciones() {
        logger.info("Ejecutando consenso para todas las colecciones");

        return this.coleccionRepository.findAll()
                .flatMap(this::procesarConsensoDe)
                .then()
                .doOnSuccess(v -> logger.info("Consenso ejecutado para todas las colecciones"))
                .doOnError(error -> logger.error("Error ejecutando consenso general: {}", error.getMessage()));
    }

    @Override
    public Mono<Void> procesarConsensoDe(Coleccion coleccion) {
        logger.info("Ejecutando consenso para colección: {}", coleccion.getId());

        String nombreAlgoritmo = coleccion.getNombreAlgoritmoConsenso();
        IAlgoritmoConsenso algoritmo = AlgoritmoConsensoFactory.getAlgoritmoFromString(nombreAlgoritmo);

        if (algoritmo == null) {
            logger.warn("No se encontró algoritmo de consenso para colección: {}", coleccion.getId());
            return Mono.empty();
        }

        // return this.hechoConsensuadoRepository.deleteByColeccion(coleccion.getId())
        //         .doOnSuccess(v -> logger.debug("Hechos consensuados previos eliminados para colección: {}", coleccion.getId()))
        //         .then(this.obtenerHechosDeColeccion(coleccion)
        //                 .collectList()
        //                 .flatMap(hechos -> procesarGruposDeHechos(hechos, coleccion, algoritmo)))
        //         .doOnSuccess(v -> logger.info("Consenso ejecutado exitosamente para colección: {}", coleccion.getId()))
        //         .doOnError(error -> logger.error("Error ejecutando consenso para colección {}: {}", coleccion.getId(), error.getMessage()));

        return Mono.fromRunnable(() -> hechoConsensuadoRepository.deleteByColeccion(coleccion.getId()))
            .then(this.obtenerHechosDeColeccion(coleccion)
                    .collectList()
                    .flatMap(hechos -> procesarGruposDeHechos(hechos, coleccion, algoritmo)))
            .doOnSuccess(v -> logger.info("Consenso ejecutado exitosamente para colección: {}", coleccion.getId()))
            .doOnError(error -> logger.error("Error ejecutando consenso para colección {}: {}", coleccion.getId(), error.getMessage()));
    }

    private Mono<Void> procesarGruposDeHechos(List<Hecho> hechos,
                                              Coleccion coleccion,
                                              IAlgoritmoConsenso algoritmo) {
        Map<String, List<Hecho>> hechosPorTitulo = hechos.stream()
                .collect(Collectors.groupingBy(Hecho::getTitulo));

        return Flux.fromIterable(hechosPorTitulo.entrySet())
                .flatMap(entry -> evaluarConsensoPorGrupo(entry.getKey(), entry.getValue(), coleccion, algoritmo))
                .collectList() // Recolectar todos los hechos consensuados
                .flatMap(hechosConsensuados -> {
                    if (hechosConsensuados.isEmpty()) {
                        logger.info("No hay hechos consensuados para guardar en colección: {}", coleccion.getId());
                        return Mono.empty();
                    }
                    // Guardar todos de una vez (operación batch)
                    return hechoConsensuadoRepository.saveAll(hechosConsensuados)
                            .doOnSuccess(v -> logger.info("Guardados {} hechos consensuados en batch para colección: {}",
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
                        logger.warn("Hecho '{}' NO alcanzó consenso en colección: {}", titulo, coleccion.getId());
                        return false;
                    }
                    return true;
                })
                .map(hecho -> {
                    logger.debug("Hecho '{}' fue CONSENSUADO en colección: {}", titulo, coleccion.getId());
                    return crearHechoConsensuado(hecho, coleccion);
                });
    }

    private HechoConsensuado crearHechoConsensuado(Hecho hecho, Coleccion coleccion) {
        return HechoConsensuado.builder()
                .hecho(hecho)
                .coleccion(coleccion)
                .build();
    }

    private Flux<Hecho> obtenerHechosDeColeccion(Coleccion coleccion) {
        return this.coleccionRepository.findById(coleccion.getId())
                .flatMap(coleccionService::inicializarCriterios)
                .flatMap(this.hechosProvider::findAllHechos)
                .flatMapMany(Flux::fromIterable);
    //             .flatMapMany(hechos -> Flux.fromIterable(hechos)
    //                     .filter(coleccion::hechoCumpleCriterio)   // aplica el criterio de la colección
    //             );
    }
    

} 