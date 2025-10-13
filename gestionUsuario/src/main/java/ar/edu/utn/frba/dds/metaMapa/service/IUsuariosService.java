
package ar.edu.utn.frba.dds.metaMapa.service;


import ar.edu.utn.frba.dds.metaMapa.models.dto.ContribuyenteDTO;
import reactor.core.publisher.Mono;

public interface IUsuariosService {
    Mono<ContribuyenteDTO> crearUsuario(ContribuyenteDTO contribuyente, Boolean administrador);
}
