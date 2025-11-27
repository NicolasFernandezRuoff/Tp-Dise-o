package ar.edu.utn.frba.dds.metaMapa.controllers.impl.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.ubicacion.IMunicipioController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion.MunicipioOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Localidad;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Municipio;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Provincia;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IMunicipioRepository;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IProvinciaRepository;
import ar.edu.utn.frba.dds.metaMapa.services.impl.normalizacion.geoRef.adapters.MunicipiosAdapterGeoref;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("api/agregacion/municipios")
public class MunicipioController implements IMunicipioController {
    private final IMunicipioRepository municipioRepository;

    public MunicipioController(IMunicipioRepository municipioRepository) {
        this.municipioRepository = municipioRepository;
    }

    @PreAuthorize("permitAll()")
    @GetMapping
    public Flux<MunicipioOutputDTO> findAllMunicipios(
            @RequestParam(required = false) String provincia
    ) {
        Specification<Municipio> spec = (root, query, cb) -> {
            var predicado = cb.notEqual(root.get("nombre"), "DESCONOCIDO");

            if (provincia != null && !provincia.isEmpty()) {
                predicado = cb.and(predicado,
                        cb.equal(root.get("provincia").get("nombre"), provincia)
                );
            }
            return predicado;
        };

        return this.municipioRepository.findAll(spec)
                .map(m -> new MunicipioOutputDTO(m.getNombre(), m.getId()));
    }


}