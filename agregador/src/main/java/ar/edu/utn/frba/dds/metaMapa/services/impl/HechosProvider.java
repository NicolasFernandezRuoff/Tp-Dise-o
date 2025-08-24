package ar.edu.utn.frba.dds.metaMapa.services.impl;

import ar.edu.utn.frba.dds.metaMapa.models.entities.coleccion.Coleccion;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.HechoDTO;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IColeccionService;
import ar.edu.utn.frba.dds.metaMapa.services.interfaces.IHechoService;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

// Facade para simplificar el uso de obtener hechos por coleccion en una sola interfaz
@Service
public class HechosProvider {
    private IColeccionService coleccionService;
    private IHechoService hechoService;

    public HechosProvider(IColeccionService coleccionService,
                          IHechoService hechoService) {
        this.coleccionService = coleccionService;
        this.hechoService = hechoService;
    }

    public Mono<List<HechoDTO>> findHechosPerCollection(String idColeccion) {
        Mono<ColeccionOutputDTO> coleccionDTO = this.coleccionService.getColeccion(idColeccion);
        Coleccion coleccion = coleccionDTO.
    }

}
