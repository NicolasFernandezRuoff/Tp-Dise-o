package ar.edu.utn.frba.dds.metaMapa.service.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.keys.FuenteKey;
import ar.edu.utn.frba.dds.metaMapa.repository.IColeccionRepository;
import ar.edu.utn.frba.dds.metaMapa.service.interfaces.IConsensoService;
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
    
    public ConsensoService(IColeccionRepository coleccionRepository) {
        this.coleccionRepository = coleccionRepository;
    }
    
    @Override
    public Mono<Void> ejecutarConsensoParaColeccion(Coleccion coleccion) {
        logger.info("Ejecutando consenso para colección: {}", coleccion.getTitulo());
        
        return obtenerHechosDeColeccion(coleccion)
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
                                            boolean consensuado = coleccion.getAlgoritmoConsenso()
                                                    .estaConsensuado(hecho, hechosSimilares);
                                            
                                            // Marcar el hecho como consensuado o no
                                            hecho.setConsensuado(consensuado);
                                            
                                            // Guardar el hecho actualizado
                                            return coleccionRepository.save(hecho)
                                                    .doOnSuccess(savedHecho -> 
                                                        logger.debug("Hecho '{}' marcado como consensuado: {}", 
                                                            titulo, consensuado)
                                                    );
                                        });
                            })
                            .then();
                });
    }
    
    @Override
    public Mono<Void> ejecutarConsensoParaTodasLasColecciones() {
        logger.info("Iniciando ejecución de consenso para todas las colecciones");
        
        return coleccionRepository.findAll()
                .flatMap(this::ejecutarConsensoParaColeccion)
                .then()
                .doOnSuccess(v -> logger.info("Consenso ejecutado para todas las colecciones"))
                .doOnError(error -> logger.error("Error ejecutando consenso: {}", error.getMessage()));
    }
    
    @Override
    public Mono<Boolean> estaHechoConsensuado(Hecho hecho, Coleccion coleccion) {
        return obtenerHechosDeColeccion(coleccion)
                .map(hechos -> {
                    // Buscar hechos similares (mismo título)
                    List<Hecho> hechosSimilares = hechos.stream()
                            .filter(h -> h.getTitulo().equals(hecho.getTitulo()))
                            .collect(Collectors.toList());
                    
                    return coleccion.getAlgoritmoConsenso().estaConsensuado(hecho, hechosSimilares);
                });
    }
    
    private Mono<List<Hecho>> obtenerHechosDeColeccion(Coleccion coleccion) {
        List<FuenteKey> fuenteKeys = coleccion.getFuentesKeys();
        return coleccionRepository.findHechosByFuenteKeys(fuenteKeys)
                .map(hechos -> hechos.stream()
                        .filter(coleccion::hechoCumpleCriterio)
                        .collect(Collectors.toList())
                );
    }
} 