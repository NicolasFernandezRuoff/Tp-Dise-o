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
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("api/agregacion/localidades")
public class LocalidadController implements ILocalidadController {
    private final ILocalidadRepository localidadRepository;

    public LocalidadController(ILocalidadRepository localidadRepository) {
        this.localidadRepository = localidadRepository;
    }

    @PreAuthorize("permitAll()")
    @GetMapping
    public Flux<LocalidadOutputDTO> findAllLocalidades(
            @RequestParam(required = false) String municipio // Nombre del municipio padre
    ) {
        Specification<Localidad> spec = (root, query, cb) -> {
            // Siempre excluir DESCONOCIDO
            var predicado = cb.notEqual(root.get("nombre"), "DESCONOCIDO");

            // Si viene el parametro 'municipio', filtramos por él
            if (municipio != null && !municipio.isEmpty()) {
                // Asumiendo que Localidad tiene relación con Municipio y este tiene un campo 'nombre'
                predicado = cb.and(predicado,
                        cb.equal(root.get("municipio").get("nombre"), municipio)
                );
            }
            return predicado;
        };

        return this.localidadRepository.findAll(spec)
                .map(l -> new LocalidadOutputDTO(l.getNombre(), l.getId(), l.getMunicipio().getId()));
    }
}

