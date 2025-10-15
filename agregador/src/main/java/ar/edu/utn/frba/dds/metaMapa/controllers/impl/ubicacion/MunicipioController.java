package ar.edu.utn.frba.dds.metaMapa.controllers.impl.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.ubicacion.IMunicipioController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion.MunicipioOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Municipio;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Provincia;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IMunicipioRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IProvinciaRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.adapters.MunicipiosAdapterGeoref;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("api/agregacion/municipios")
public class MunicipioController implements IMunicipioController {

    private final IMunicipioRepository municipioRepository;
    private final MunicipiosAdapterGeoref municipiosAdapterGeoref;
    private final IProvinciaRepository provinciaRepository;

    public MunicipioController(IMunicipioRepository municipioRepository,
                               MunicipiosAdapterGeoref municipiosAdapterGeoref,
                               IProvinciaRepository provinciaRepository) {
        this.municipioRepository = municipioRepository;
        this.municipiosAdapterGeoref = municipiosAdapterGeoref;
        this.provinciaRepository = provinciaRepository;
    }

    @Override
    @PostMapping
    public Flux<MunicipioOutputDTO> uploadMunicipios() {

        return this.municipiosAdapterGeoref.buscarMunicipios()
                .flatMap(m ->
                        Mono.fromCallable(() -> this.provinciaRepository.findByNombre(m.provincia().nombre()))
                                .subscribeOn(reactor.core.scheduler.Schedulers.boundedElastic())
                                .flatMap(monoProv -> monoProv)
                                .map(prov -> {
                                    Municipio municipio = new Municipio();
                                    municipio.setNombre(m.nombre());
                                    municipio.setProvincia(prov);
                                    return municipio;
                                })
                )
                .collectList()
                .flatMapMany(list ->
                        this.municipioRepository.saveAll(list)
                                .map(m -> new MunicipioOutputDTO(m.getNombre(), m.getId(), m.getProvincia().getId()))
                );
    }

    @Override
    @GetMapping
    public Flux<MunicipioOutputDTO> findAllMunicipios() {
        Specification<Municipio> spec = (root, query, criteriaBuilder) ->
                criteriaBuilder.notEqual(root.get("nombre"), "DESCONOCIDO");
        return this.municipioRepository.findAllWithoutDesconocido(spec)
                .map(m -> new MunicipioOutputDTO(m.getNombre(), m.getId(), m.getProvincia().getId()));
    }


}