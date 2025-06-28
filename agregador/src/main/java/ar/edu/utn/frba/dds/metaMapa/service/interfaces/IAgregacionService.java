package ar.edu.utn.frba.dds.metaMapa.service.interfaces;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.HechoDTO;
import reactor.core.publisher.Mono;

import java.util.List;

// Agrupa el Service de todos las otras 3 Service y tiene la lógica propia del Service de su propia REST
public interface IAgregacionService {
    Mono<HechoDTO> saveHecho(HechoDTO hechoDTO);
    // Mono<Void> delete(Long idHecho);
    Mono<Void> actualizarHechosModificados();
    Mono<List<HechoDTO>> findById(Long id);
    Mono<List<HechoDTO>> findAll();
    Mono<FuenteDTO> saveFuente(FuenteDTO fuenteDTO);
}
