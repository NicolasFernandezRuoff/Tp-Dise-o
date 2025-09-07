package ar.edu.utn.frba.dds.metaMapa.controllers.impl;

import ar.edu.utn.frba.dds.metaMapa.controllers.interfaces.ICategoriaController;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.CategoriaInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.CategoriaOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.repositories.interfaces.ICategoriaRepository;
import ar.edu.utn.frba.dds.metaMapa.services.mappers.CategoriaMapper;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("api/agregacion/categorias")
public class CategoriaController implements ICategoriaController {
    private final ICategoriaRepository categoriaRepository;

    public CategoriaController(ICategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    public Mono<CategoriaOutputDTO> create(@RequestBody CategoriaInputDTO data) {
        return this.categoriaRepository.save(CategoriaMapper.toDomain(data))
                .map(CategoriaMapper::toDTO);
    }

    public Mono<Void> delete(@RequestBody Long id) {
        return this.categoriaRepository.deleteById(id);
    }

    public Mono<List<CategoriaOutputDTO>> findAll() {
        return this.categoriaRepository.findAll()
                .flatMapMany(Flux::fromIterable)
                .map(CategoriaMapper::toDTO)
                .collectList();
    }
}
