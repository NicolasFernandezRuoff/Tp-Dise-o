package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.ICategoriaController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.CategoriaOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ICategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.CategoriaMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/agregacion/categorias")
public class CategoriaController implements ICategoriaController {
    private final ICategoriaRepository categoriaRepository;

    public CategoriaController(ICategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Mono<CategoriaOutputDTO> create(@RequestBody CategoriaInputDTO data) {
        return this.categoriaRepository.save(CategoriaMapper.toDomain(data))
                .map(CategoriaMapper::toDTO);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/many")
    public Flux<CategoriaOutputDTO> createAll(@RequestBody List<CategoriaInputDTO> data) {
        return this.categoriaRepository
                .saveAll(data.stream().map(CategoriaMapper::toDomain).toList())
                .map(CategoriaMapper::toDTO);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/many")
    public Mono<Void> deleteAll() {
        return this.categoriaRepository.deleteAll();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping
    public Mono<Void> delete(@RequestBody Long id) {
        return this.categoriaRepository.deleteById(id);
    }

    @PreAuthorize("permitAll()")
    @GetMapping
    public Mono<List<CategoriaOutputDTO>> findAll() {
        return this.categoriaRepository.findAll()
                .flatMapMany(Flux::fromIterable)
                .map(CategoriaMapper::toDTO)
                .collectList();
    }
}
