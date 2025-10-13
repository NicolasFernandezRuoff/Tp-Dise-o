package ar.edu.utn.frba.dds.metaMapa.services.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.HechoInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Hecho;
import reactor.core.publisher.Mono;

public interface INormalizacionService {
    /**
     * Devuelve un hecho normalizado en caso de exito
     * @param hecho
     * @param fuente
     * @param categoria
     * @return Hecho
     */
    Mono<Hecho> normalizarUbiYFecha(HechoInputDTO hecho, Fuente fuente, Categoria categoria);

    Mono<Categoria> normalizarCategoria(String nombreCategoria);
}
