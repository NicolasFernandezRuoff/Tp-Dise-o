package ar.edu.utn.frba.dds.metaMapa.controllers.impl.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.ubicacion.IPaisController;
import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.ubicacion.IProvinciaController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion.ProvinciaOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Pais;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Provincia;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IPaisRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IProvinciaRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.adapters.ProvinciasAdapterGeoref;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("api/agregacion/provincias")
public class ProvinciaController implements IProvinciaController {

    private final IProvinciaRepository provinciaRepository;
    private final ProvinciasAdapterGeoref provinciasAdapterGeoref;
    private final IPaisRepository paisRepository;

    public ProvinciaController(IProvinciaRepository provinciaRepository,
                               ProvinciasAdapterGeoref provinciasAdapterGeoref,
                               IPaisRepository paisRepository) {
        this.provinciaRepository = provinciaRepository;
        this.provinciasAdapterGeoref = provinciasAdapterGeoref;
        this.paisRepository = paisRepository;
    }

    @Override
    @PostMapping
    public Flux<ProvinciaOutputDTO> uploadProvincias() {
        return this.paisRepository.findById(1L) // traemos Argentina de la BD
                .flatMapMany(pais -> {
                    Provincia defaultProv = new Provincia();
                    defaultProv.setNombre("DESCONOCIDO");
                    defaultProv.setPais(pais);

                    return this.provinciasAdapterGeoref.buscarProvincias()
                            .map(p -> {
                                Provincia prov = new Provincia();
                                prov.setNombre(p.nombre());
                                prov.setPais(pais); // usamos la instancia ya persistida
                                return prov;
                            })
                            .collectList()
                            .flatMapMany(provincias -> {
                                provincias.add(0, defaultProv); // agregamos la default
                                return this.provinciaRepository.saveAll(provincias)
                                        .map(p -> new ProvinciaOutputDTO(p.getNombre(), p.getId(), p.getPais().getId()));
                            });
                });
    }

    @Override
    @GetMapping
    public Flux<ProvinciaOutputDTO> findAllProvincias() {
        return this.provinciaRepository.findAll()
                .map(p -> new ProvinciaOutputDTO(p.getId(), p.getNombre()));

    }
}
