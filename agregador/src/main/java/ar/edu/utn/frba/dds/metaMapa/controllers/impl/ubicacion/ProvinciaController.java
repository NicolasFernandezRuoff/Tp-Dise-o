package ar.edu.utn.frba.dds.metaMapa.controllers.impl.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.ubicacion.IProvinciaController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion.ProvinciaOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Pais;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Provincia;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IPaisRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IProvinciaRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.adapters.ProvinciasAdapterGeoref;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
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
    public Flux<ProvinciaOutputDTO> findAllProvincias(
            @RequestParam(required = false) String pais
    ) {
        Specification<Provincia> spec = (root, query, cb) -> {
            var predicado = cb.notEqual(root.get("nombre"), "DESCONOCIDO");

            if (pais != null && !pais.isEmpty()) {
                predicado = cb.and(predicado,
                        cb.equal(root.get("pais").get("nombre"), pais)
                );
            }
            return predicado;
        };

        return this.provinciaRepository.findAll(spec)
                .map(p -> new ProvinciaOutputDTO(
                        p.getNombre(),
                        p.getId(),
                        p.getPais() != null ? p.getPais().getId() : null
                ));
    }
}
