package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.ILocalidadController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion.LocalidadOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Localidad;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ILocalidadRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.elasticSearch.LocalidadSearchService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.adapters.LocalidadAdapterGeoref;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("api/agregacion/localidades")
public class LocalidadController implements ILocalidadController {

    private final ILocalidadRepository localidadRepository;
    private final LocalidadAdapterGeoref localidadesAdapterGeoref;
    private final LocalidadSearchService localidadSearchService;

    public LocalidadController(ILocalidadRepository localidadRepository, LocalidadAdapterGeoref localidadesAdapterGeoref, LocalidadSearchService localidadSearchService) {
        this.localidadRepository = localidadRepository;
        this.localidadesAdapterGeoref = localidadesAdapterGeoref;
        this.localidadSearchService = localidadSearchService;
    }

    @Override
    @PostMapping
    public Flux<LocalidadOutputDTO> uploadLocalidades() {
        // Creamos la default
        Localidad defaultLocalidad = new Localidad();
        defaultLocalidad.setNombre("DESCONOCIDO");

        return this.localidadesAdapterGeoref.buscarLocalidades()
                .map(l -> {
                    Localidad loc = new Localidad();
                    loc.setNombre(l.nombre());
                    return loc;
                })
                .collectList()
                .flatMapMany(localidades -> {
                    // Agregamos la default al inicio
                    localidades.add(0, defaultLocalidad);

                    return this.localidadRepository.saveAll(localidades)
                            .map(loc -> new LocalidadOutputDTO(loc.getNombre(), loc.getId()));
                });
    }

}
