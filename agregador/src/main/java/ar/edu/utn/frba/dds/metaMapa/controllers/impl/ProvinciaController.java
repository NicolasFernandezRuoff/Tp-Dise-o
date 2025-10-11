package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.IProvinciaController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion.ProvinciaOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Provincia;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.IProvinciaRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.elasticSearch.ProvinciaSearchService;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.adapters.ProvinciasAdapterGeoref;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("api/agregacion/provincias")
public class ProvinciaController implements IProvinciaController {

    private final IProvinciaRepository provinciaRepository;
    private final ProvinciasAdapterGeoref provinciasAdapterGeoref;
    private final ProvinciaSearchService provinciaSearchService;

    public ProvinciaController(IProvinciaRepository provinciaRepository,
                               ProvinciasAdapterGeoref provinciasAdapterGeoref,
                               ProvinciaSearchService provinciaSearchService) {
        this.provinciaRepository = provinciaRepository;
        this.provinciasAdapterGeoref = provinciasAdapterGeoref;
        this.provinciaSearchService = provinciaSearchService;
    }

    @Override
    @PostMapping
    public Flux<ProvinciaOutputDTO> uploadProvincias() {
        Provincia defaultProv = new Provincia();
        defaultProv.setNombre("DESCONOCIDO");

        return this.provinciasAdapterGeoref.buscarProvincias()
                .map(p -> {
                    Provincia prov = new Provincia();
                    prov.setNombre(p.nombre());
                    return prov;
                })
                .collectList()
                .flatMapMany(pp -> {
                    pp.add(0, defaultProv);

                    return this.provinciaRepository.saveAll(pp)
                            .map(p -> new ProvinciaOutputDTO(p.getId(), p.getNombre()));
                });
    }
}
