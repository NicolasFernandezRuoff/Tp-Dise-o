package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl.hechos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoConsensuado;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechoConsensuadoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Repository
public class HechoConsensuadoRepository implements IHechoConsensuadoRepository {
    private static final Logger logger = LoggerFactory.getLogger(HechoConsensuadoRepository.class);
    private HashMap<String, List<HechoConsensuado>> hechosConsensuadosPorColeccion = new HashMap<>();

    @Override
    public Mono<HechoConsensuado> save(HechoConsensuado hechoConsensuado) {
        return Mono.fromCallable(() -> {
            String uuid = hechoConsensuado.getColeccion().getId().toString();

            // Obtener o crear la lista para esta colección
            List<HechoConsensuado> lista = hechosConsensuadosPorColeccion
                    .computeIfAbsent(uuid, k -> new ArrayList<>());

            // Buscar si ya existe un hecho con los mismos identificadores
            Optional<HechoConsensuado> hechoExistenteOpt = lista.stream()
                    .filter(h -> h.getHecho().getId().equals(hechoConsensuado.getHecho().getId()) &&
                            h.getHecho().getOrigen().equals(hechoConsensuado.getHecho().getOrigen()) &&
                            h.getHecho().getIdFuente().equals(hechoConsensuado.getHecho().getIdFuente()))
                    .findFirst();

            if (hechoExistenteOpt.isPresent()) {
                // Si existe, reemplazarlo
                HechoConsensuado hechoExistente = hechoExistenteOpt.get();
                int index = lista.indexOf(hechoExistente);
                lista.set(index, hechoConsensuado); // Reemplazar el existente
                logger.info("Hecho consensuado actualizado: {}", hechoConsensuado);
            } else {
                // Si no existe, agregarlo
                lista.add(hechoConsensuado);
                logger.info("Hecho consensuado agregado: {}", hechoConsensuado);
            }

            return hechoConsensuado;
        });
    }

    @Override
    public Mono<List<HechoConsensuado>> findByColeccion(String coleccion) {
        List<HechoConsensuado> hechosConsensuados = hechosConsensuadosPorColeccion.get(coleccion);
        if (hechosConsensuados == null) {
            return Mono.just(new ArrayList<>());
        }
        return Mono.just(hechosConsensuados.stream().collect(toList()));
    }

    @Override
    public Mono<List<HechoConsensuado>> findByColeccion(Long coleccion) {
        String coleccionStr = coleccion.toString();
        List<HechoConsensuado> hechosConsensuados = hechosConsensuadosPorColeccion.get(coleccionStr);
        if (hechosConsensuados == null) {
            return Mono.just(new ArrayList<>());
        }
        return Mono.just(hechosConsensuados.stream().collect(toList()));
    }

    @Override
    public Mono<Set<Long>> findIdsByColeccion(String handle) {
        List<HechoConsensuado> hechos = hechosConsensuadosPorColeccion.get(handle);
        if (hechos == null) {
            return Mono.just(new HashSet<>());
        }
        return Mono.just(hechos.stream()
                .map(h -> h.getHecho().getId())
                .collect(Collectors.toSet()));
    }

    @Override
    public Mono<Void> deleteByColeccion(String idColeccion) {
        return Mono.fromRunnable(() -> {
            List<HechoConsensuado> removed = hechosConsensuadosPorColeccion.remove(idColeccion);
            if (removed != null) {
                logger.info("Eliminados {} hechos consensuados de la colección: {}", removed.size(), idColeccion);
            } else {
                logger.debug("No se encontraron hechos consensuados para eliminar en colección: {}", idColeccion);
            }
        });
    }

    @Override
    public Mono<Void> saveAll(List<HechoConsensuado> hechosConsensuados) {
        return Mono.fromRunnable(() -> {
            if (hechosConsensuados.isEmpty()) {
                return;
            }
            
            // Agrupar por colección para operación batch eficiente
            Map<String, List<HechoConsensuado>> hechosPorColeccion = hechosConsensuados.stream()
                    .collect(Collectors.groupingBy(h -> h.getColeccion().getId().toString()));
            
            int totalGuardados = 0;
            for (Map.Entry<String, List<HechoConsensuado>> entry : hechosPorColeccion.entrySet()) {
                String idColeccion = entry.getKey();
                List<HechoConsensuado> hechosDeColeccion = entry.getValue();
                
                // Obtener o crear la lista para esta colección
                List<HechoConsensuado> lista = hechosConsensuadosPorColeccion
                        .computeIfAbsent(idColeccion, k -> new ArrayList<>());
                
                // Agregar todos los hechos de una vez
                for (HechoConsensuado hechoConsensuado : hechosDeColeccion) {
                    // Verificar si ya existe para evitar duplicados
                    Optional<HechoConsensuado> existente = lista.stream()
                            .filter(h -> h.getHecho().getId().equals(hechoConsensuado.getHecho().getId()) &&
                                    h.getHecho().getOrigen().equals(hechoConsensuado.getHecho().getOrigen()) &&
                                    h.getHecho().getIdFuente().equals(hechoConsensuado.getHecho().getIdFuente()))
                            .findFirst();
                    
                    if (existente.isPresent()) {
                        // Reemplazar existente
                        int index = lista.indexOf(existente.get());
                        lista.set(index, hechoConsensuado);
                    } else {
                        // Agregar nuevo
                        lista.add(hechoConsensuado);
                    }
                }
                totalGuardados += hechosDeColeccion.size();
            }
            
            logger.info("Guardados {} hechos consensuados en batch para {} colecciones", 
                       totalGuardados, hechosPorColeccion.size());
        });
    }
}
