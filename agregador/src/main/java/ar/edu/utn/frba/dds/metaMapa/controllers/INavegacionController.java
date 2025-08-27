package ar.edu.utn.frba.dds.metaMapa.controllers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.ModoNavegacion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.criterioDePertenencia.CriterioDePertenencia;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import reactor.core.publisher.Mono;

import java.util.List;

public interface INavegacionController {
    /**
     * Trae los hechos de una colección, opcionalmente filtrados y con modo de navegación.
     *
     * @param coleccionId id de la colección
     * @param modo "curado" o "irrestricto" (por defecto "curado")
     * @param criteriosDePertenencias lista de criterios de pertenencia para filtrar hechos (opcional)
     */
    Mono<List<HechoDTO>> findHechosFrom(String coleccionId,
                                        ModoNavegacion modo,
                                        List<String> criteriosDePertenencias);
}
