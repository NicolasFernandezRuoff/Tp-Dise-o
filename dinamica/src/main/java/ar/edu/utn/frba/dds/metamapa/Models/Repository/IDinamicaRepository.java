package ar.edu.utn.frba.dds.metamapa.Models.Repository;

import ar.edu.utn.frba.dds.metamapa.Models.DTOs.HechoInputDTO;
import ar.edu.utn.frba.dds.metamapa.Models.DTOs.HechoOutputDTO;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;

public interface IDinamicaRepository {

    Mono<List<HechoOutputDTO>> BuscarHechos(LocalDateTime lastUpdate);
    Mono<HechoOutputDTO> buscarPorId(Integer id);
    Mono<HechoOutputDTO> guardar(HechoOutputDTO hecho);
}
