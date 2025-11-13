package ar.edu.utn.frba.dds.metaMapa.controllers.impl.ubicacion;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.ubicacion.IPaisController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.ubicacion.PaisOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Pais;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ubicacion.IPaisRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("api/agregacion/pais")
public class PaisController implements IPaisController {
    private final IPaisRepository paisRepository;
    private static final String PAIS = "Argentina";

    public PaisController(IPaisRepository paisRepository) {
        this.paisRepository = paisRepository;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Mono<PaisOutputDTO> uploadPais() {
        return this.paisRepository.save(Pais.builder()
                .nombre(PAIS)
                .build())
                .map(p -> PaisOutputDTO.builder()
                        .nombre(p.getNombre())
                        .id(p.getId())
                        .build());
    }

    @Override
    @PreAuthorize("permitAll()")
    @GetMapping
    public Mono<PaisOutputDTO> findPais(@RequestParam Long id) {
        return this.paisRepository.findById(id)
                .map(p -> PaisOutputDTO.builder()
                        .nombre(p.getNombre())
                        .id(p.getId())
                        .build());
    }
}
