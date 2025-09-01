package ar.edu.utn.frba.dds.metaMapa.models.repositories.impl;



import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoConsensuado;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.IHechoConsensuadoRepository;
import ar.edu.utn.frba.dds.metaMapa.schedulers.RefrescoScheduler;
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


    public Mono<HechoConsensuado> save(HechoConsensuado hechoConsensuado) {
        return Mono.fromCallable(() -> {
            String uuid = hechoConsensuado.getIdColeccion();

            // Obtener o crear la lista para esta colección
            List<HechoConsensuado> lista = hechosConsensuadosPorColeccion
                    .computeIfAbsent(uuid, k -> new ArrayList<>());

            // Buscar si ya existe un hecho con los mismos identificadores
            Optional<HechoConsensuado> hechoExistenteOpt = lista.stream()
                    .filter(h -> h.getIdHecho().equals(hechoConsensuado.getIdHecho()) &&
                            h.getOrigenHecho().equals(hechoConsensuado.getOrigenHecho()) &&
                            h.getIdFuente().equals(hechoConsensuado.getIdFuente()))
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

    public Mono<List<HechoConsensuado>> findByColeccion(String coleccion){
        List <HechoConsensuado> hechosConsensuados = hechosConsensuadosPorColeccion.get(coleccion).stream().collect(toList());
        return Mono.justOrEmpty(hechosConsensuados);
    }

    public Mono<Set<Long>> findIdsByColeccion(String handle){
        return Mono.justOrEmpty(hechosConsensuadosPorColeccion
                .get(handle)
                .stream()
                .map(h -> h.getIdHecho())
                .collect(Collectors.toSet()));
    }

}
