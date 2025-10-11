package ar.edu.utn.frba.dds.metaMapa.controllers.impl.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.ubicacion.ILocalidadController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion.LocalidadOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Localidad;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.ILocalidadRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.adapters.LocalidadAdapterGeoref;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("api/agregacion/localidades")
public class LocalidadController implements ILocalidadController {

    private final ILocalidadRepository localidadRepository;
    private final LocalidadAdapterGeoref localidadesAdapterGeoref;

    public LocalidadController(ILocalidadRepository localidadRepository,
                               LocalidadAdapterGeoref localidadesAdapterGeoref) {
        this.localidadRepository = localidadRepository;
        this.localidadesAdapterGeoref = localidadesAdapterGeoref;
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
