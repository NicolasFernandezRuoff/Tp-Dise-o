package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.IAlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoConsensuado;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechoConsensuadoRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.hechos.HechosProvider;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IColeccionService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IConsensoService;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.ColeccionMapper;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.HechoMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ConsensoService implements IConsensoService {
    
    private static final Logger logger = LoggerFactory.getLogger(ConsensoService.class);
    
    private final IColeccionService coleccionService;
    private final IHechoConsensuadoRepository hechoConsensuadoRepository;

    public ConsensoService(IColeccionService coleccionService,
                           IHechoConsensuadoRepository hechoConsensuadoRepository,
                           HechosProvider hechosProvider) {
        this.coleccionService = coleccionService;
        this.hechoConsensuadoRepository = hechoConsensuadoRepository;
    }

    @Override
    public Mono<Void> ejecutarConsensoParaTodasLasColecciones() {
        logger.info("Ejecutando consenso para todas las colecciones");

        return this.coleccionService.getAllColecciones()
                .map(ColeccionMapper::toDomain)
                .flatMap(this::procesarConsensoDe)
                .then()
                .doOnSuccess(v -> logger.info("Consenso ejecutado para todas las colecciones"))
                .doOnError(error -> logger.error("Error ejecutando consenso general: {}", error.getMessage()));
    }

    @Override
    public Mono<Void> procesarConsensoDe(Coleccion coleccion) {
        logger.info("Ejecutando consenso para colección: {}", coleccion.getId());

        IAlgoritmoConsenso algoritmo = coleccion.getAlgoritmoConsenso();
        if (algoritmo == null) {
            logger.warn("No se encontró algoritmo de consenso para colección: {}", coleccion.getId());
            return Mono.empty();
        }

        return this.obtenerHechosDeColeccion(coleccion)
                .collectList()
                .flatMap(hechos -> procesarGruposDeHechos(hechos, coleccion, algoritmo))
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
                .then();
    }

    private Flux<HechoConsensuado> evaluarConsensoPorGrupo(String titulo,
                                                           List<Hecho> hechosSimilares,
                                                           Coleccion coleccion,
                                                           IAlgoritmoConsenso algoritmo) {
        return Flux.fromIterable(hechosSimilares)
                .flatMap(hecho -> {
                    boolean consensuado = algoritmo.estaConsensuado(hecho, hechosSimilares, coleccion);
                    if (!consensuado) {
                        logger.debug("Hecho '{}' NO alcanzó consenso en colección: {}", titulo, coleccion.getId());
                        return Mono.empty();
                    }
                    HechoConsensuado hechoConsensuado = crearHechoConsensuado(hecho, coleccion);
                    return hechoConsensuadoRepository.save(hechoConsensuado)
                            .doOnSuccess(saved ->
                                    logger.debug("Hecho '{}' fue CONSENSUADO en colección: {}", titulo, coleccion.getId()));
                });
    }

    private HechoConsensuado crearHechoConsensuado(Hecho hecho, Coleccion coleccion) {
        return new HechoConsensuado(
                hecho.getId(),
                coleccion.getId(),
                hecho.getIdFuente(),
                hecho.getOrigen(),
                new Date()
        );
    }


    /*
    @Override
    public Mono<Void> ejecutarConsensoParaColeccion(String coleccionId) {
        logger.info("Ejecutando consenso para colección: {}", coleccionId);
        
        return this.coleccionRepository.findById(coleccionId)
                .flatMap(coleccion -> {
                    IAlgoritmoConsenso algoritmo = coleccion.getAlgoritmoConsenso();
                    if (algoritmo == null) {
                        logger.warn("No se encontró algoritmo de consenso para colección: {}", coleccionId);
                        return Mono.empty();
                    }
                    
                    return this.obtenerHechosDeColeccion(coleccion)
                            .collectList()
                            .flatMap(hechos -> {
                                // Agrupar hechos por título para evaluar consenso
                                Map<String, List<Hecho>> hechosPorTitulo = hechos.stream()
                                        .collect(Collectors.groupingBy(Hecho::getTitulo));
                                
                                // Evaluar consenso para cada grupo de hechos similares
                                return Flux.fromIterable(hechosPorTitulo.entrySet())
                                        .flatMap(entry -> {
                                            String titulo = entry.getKey();
                                            List<Hecho> hechosSimilares = entry.getValue();
                                            
                                            return Flux.fromIterable(hechosSimilares)
                                                    .flatMap(hecho -> {
                                                        boolean consensuado = algoritmo.estaConsensuado(hecho, hechosSimilares, coleccion);
                                                        
                                                        // Marcar el hecho como consensuado o no
                                                        HechoConsensuado hechoConsensuado =
                                                                new HechoConsensuado(
                                                                        hecho.getId(),
                                                                        coleccion.getId(),
                                                                        hecho.getIdFuente(),
                                                                        hecho.getOrigen(),
                                                                        new Date());

                                                        // Guardar el hecho actualizado
                                                        return hechoConsensuadoRepository.save(hechoConsensuado)
                                                                .doOnSuccess(savedHecho -> 
                                                                    logger.debug("Hecho '{}' fue consensuado en: {}", hecho.getTitulo() ,hechoConsensuado.getIdColeccion())
                                                                );
                                                    });
                                        })
                                        .then();
                            });
                })
                .doOnSuccess(v -> logger.info("Consenso ejecutado exitosamente para colección: {}", coleccionId))
                .doOnError(error -> logger.error("Error ejecutando consenso para colección {}: {}", coleccionId, error.getMessage()));
    }
    */

    private Flux<Hecho> obtenerHechosDeColeccion(Coleccion coleccion) {
        return this.coleccionService
                .getAllHechosByID(coleccion.getId())
                .flatMapMany(hechos -> Flux.fromIterable(hechos)
                        .map(HechoMapper::toDomain)
                        .filter(coleccion::hechoCumpleCriterio)   // aplica el criterio de la colección
                );
    }

    /*
    @Override
    public Mono<Boolean> estaHechoConsensuado(Hecho hecho, Coleccion coleccion) {
        return this.obtenerHechosDeColeccion(coleccion)
                .collectList()
                .map(hechosList -> {
                    // Buscar hechos similares (mismo título)
                    List<Hecho> hechosSimilares = hechosList.stream()
                            .filter(h -> h.getTitulo().equals(hecho.getTitulo()))
                            .collect(Collectors.toList());
                    
                    return coleccion.getAlgoritmoConsenso().estaConsensuado(hecho, hechosSimilares, coleccion);
                });
    }
    */
} 