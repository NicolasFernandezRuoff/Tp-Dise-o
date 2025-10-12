package ar.edu.utn.frba.dds.metaMapa.controllers.impl.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.ubicacion.ILocalidadController;
import ar.edu.utn.frba.dds.metaMapa.exception.exceptions.LocalidadNotFound;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion.LocalidadOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Localidad;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.ILocalidadRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IMunicipioRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IProvinciaRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.adapters.LocalidadAdapterGeoref;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("api/agregacion/localidades")
public class LocalidadController implements ILocalidadController {

    private final ILocalidadRepository localidadRepository;
    private final LocalidadAdapterGeoref localidadesAdapterGeoref;
    private final IMunicipioRepository municipioRepository;
    private final IProvinciaRepository provinciaRepository;

    public LocalidadController(ILocalidadRepository localidadRepository,
                               LocalidadAdapterGeoref localidadesAdapterGeoref,
                               IMunicipioRepository municipioRepository,
                               IProvinciaRepository provinciaRepository) {
        this.localidadRepository = localidadRepository;
        this.localidadesAdapterGeoref = localidadesAdapterGeoref;
        this.municipioRepository = municipioRepository;
        this.provinciaRepository = provinciaRepository;
    }

    @Override
    @PostMapping
    public Flux<LocalidadOutputDTO> uploadLocalidades() {
        // Creamos la default
        Localidad defaultLocalidad = new Localidad();
        defaultLocalidad.setNombre("DESCONOCIDO");

        return this.localidadesAdapterGeoref.buscarLocalidades()
                .flatMap(l -> this.provinciaRepository.findByNombre(l.provincia().nombre())
                        .flatMap(prov ->
                                this.municipioRepository.findByNombreAndProvincia(l.municipio().nombre(), prov)
                                        .switchIfEmpty(Mono.error(new LocalidadNotFound("Pepe")))
                        .map(m -> {
                            Localidad loc = new Localidad();
                            loc.setNombre(l.nombre());
                            loc.setMunicipio(m);
                            return loc;
                        }))
                )
                .collectList()
                .flatMapMany(localidades -> {
                    // Agregamos la default al inicio
                    localidades.add(0, defaultLocalidad);

                    return this.localidadRepository.saveAll(localidades)
                            .map(loc -> new LocalidadOutputDTO(loc.getNombre(), loc.getId()));
                });
    }

    @Override
    public Flux<LocalidadOutputDTO> findAllLocalidades() {
        return this.localidadRepository.findAll()
                .map(l -> new LocalidadOutputDTO(l.getNombre(), l.getId()));
    }

}
