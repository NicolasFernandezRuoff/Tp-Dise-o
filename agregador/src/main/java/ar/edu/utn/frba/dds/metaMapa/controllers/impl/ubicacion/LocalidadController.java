package ar.edu.utn.frba.dds.metaMapa.controllers.impl.ubicacion;


import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.ubicacion.ILocalidadController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion.LocalidadOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Localidad;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Municipio;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.ILocalidadRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IMunicipioRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IProvinciaRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.adapters.LocalidadAdapterGeoref;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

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

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Flux<LocalidadOutputDTO> uploadLocalidades() {
        return this.localidadesAdapterGeoref.buscarLocalidades()
                .flatMap(l -> this.provinciaRepository.findByNombre(l.provincia().nombre())
                        .flatMap(prov ->
                                this.municipioRepository.findByNombreAndProvincia(l.municipio().nombre(), prov)
                                        .switchIfEmpty(this.municipioRepository.save(Municipio.builder()
                                                .nombre("DESCONOCIDO")
                                                .provincia(prov)
                                                .build()))
                                        .map(m -> {
                                            Localidad loc = new Localidad();
                                            loc.setNombre(l.nombre());
                                            loc.setMunicipio(m);
                                            return loc;
                                        }))
                )
                .collectList()
                .flatMapMany(localidades ->
                        Flux.fromIterable(localidades)
                                .flatMap(this.localidadRepository::save)
                                .map(loc -> new LocalidadOutputDTO(loc.getNombre(), loc.getId(), loc.getMunicipio().getId()))
                );
    }

    @PreAuthorize("permitAll()")
    @Override
    @GetMapping
    public Flux<LocalidadOutputDTO> findAllLocalidades() {
        Specification<Localidad> spec = (root, query, criteriaBuilder) ->
                criteriaBuilder.notEqual(root.get("nombre"), "DESCONOCIDO");
        return this.localidadRepository.findAll(spec)
                .map(l -> new LocalidadOutputDTO(l.getNombre(), l.getId(), l.getMunicipio().getId()));
    }

}