package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.consenso.IAlgoritmoConsenso;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoConsensuado;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechoConsensuadoRepository;
import ar.edu.utn.frba.dds.metaMapa.repository.IAgregacionRepository;
import ar.edu.utn.frba.dds.metaMapa.repository.IColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.repository.IHechoRepository;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IConsensoService;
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
    
    private final IColeccionRepository coleccionRepository;
    private final IHechoConsensuadoRepository hechoConsensuadoRepository;
    private final IAgregacionRepository agregacionRepository;
    
    public ConsensoService(IColeccionRepository coleccionRepository, IHechoConsensuadoRepository hechoConsensuadoRepository, IAgregacionRepository agregacionRepository) {
        this.coleccionRepository = coleccionRepository;
        this.hechoConsensuadoRepository = hechoConsensuadoRepository;
        this.agregacionRepository = agregacionRepository;
    }
    
    @Override
    public Mono<Void> ejecutarConsensoParaColeccion(String coleccionId) {
        logger.info("Ejecutando consenso para colección: {}", coleccionId);
        
        return coleccionRepository.findById(coleccionId)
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
    
    @Override
    public Mono<Void> ejecutarConsensoParaTodasLasColecciones() {
        logger.info("Ejecutando consenso para todas las colecciones");
        
        return coleccionRepository.findAll()
                .flatMap(coleccion -> ejecutarConsensoParaColeccion(coleccion.getId()))
                .then()
                .doOnSuccess(v -> logger.info("Consenso ejecutado para todas las colecciones"))
                .doOnError(error -> logger.error("Error ejecutando consenso general: {}", error.getMessage()));
    }
    
    private Flux<Hecho> obtenerHechosDeColeccion(Coleccion coleccion) {
        return agregacionRepository
                .findHechosPerCollection(coleccion.getId()) // Mono<List<Hecho>>
                .flatMapMany(hechos -> Flux.fromIterable(hechos)
                        .filter(coleccion::hechoCumpleCriterio)
                );
    }
    
    @Override
    public Mono<Boolean> estaHechoConsensuado(Hecho hecho, Coleccion coleccion) {
        return obtenerHechosDeColeccion(coleccion)
                .collectList()
                .map(hechosList -> {
                    // Buscar hechos similares (mismo título)
                    List<Hecho> hechosSimilares = hechosList.stream()
                            .filter(h -> h.getTitulo().equals(hecho.getTitulo()))
                            .collect(Collectors.toList());
                    
                    return coleccion.getAlgoritmoConsenso().estaConsensuado(hecho, hechosSimilares, coleccion);
                });
    }
    
//     private Mono<List<Hecho>> obtenerHechosDeColeccion(Coleccion coleccion) {
//         List<FuenteKey> fuenteKeys = coleccion.getFuentesKeys();
//         return coleccionRepository.findHechosByFuenteKeys(fuenteKeys)
//                 .map(hechos -> hechos.stream()
//                         .filter(coleccion::hechoCumpleCriterio)
//                         .collect(Collectors.toList())
//                 );
//     }
} 