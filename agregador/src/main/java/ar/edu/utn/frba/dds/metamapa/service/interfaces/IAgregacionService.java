package ar.edu.utn.frba.dds.metaMapa.service.interfaces;

import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.dtos.HechoDTO;
import reactor.core.publisher.Mono;

// Agrupa el Service de todos las otras 3 Service y tiene la lógica propia del Service de su propia REST
public interface IAgregacionService {

    Mono<HechoDTO> create(HechoDTO hechoDTO);
    // Mono<Void> delete(Long idHecho);
    Mono<Void> actualizarHechosModificados();
}
