package ar.edu.utn.frba.dds.metaMapa.controllers.impl.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.ubicacion.IPaisController;
import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.ubicacion.IProvinciaController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion.ProvinciaOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Pais;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Provincia;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IPaisRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IProvinciaRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.adapters.ProvinciasAdapterGeoref;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("api/agregacion/provincias")
public class ProvinciaController implements IProvinciaController {
    private final IProvinciaRepository provinciaRepository;

    public ProvinciaController(IProvinciaRepository provinciaRepository) {
        this.provinciaRepository = provinciaRepository;
    }

    @Override
    @PreAuthorize("permitAll()")
    @GetMapping
    public Flux<ProvinciaOutputDTO> findAllProvincias() {
        return this.provinciaRepository.findAll()
                .map(p -> new ProvinciaOutputDTO(p.getId(), p.getNombre()));

    }
}
