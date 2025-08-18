package ar.edu.utn.frba.dds.metaMapa.services.mappers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteAdapterFactory;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteDTO;
import reactor.core.publisher.Mono;

public class FuenteMapper {
    public static Mono<Fuente> toDomain(FuenteDTO fuenteDTO) {
        Fuente fuente = new Fuente(fuenteDTO.getPath(), fuenteDTO.getTipoFuente());
        fuente.setId(fuenteDTO.getId());
        fuente.setAdapter(FuenteAdapterFactory.createAdapter(fuente));
        return Mono.just(fuente);
    }

    public static Mono<FuenteDTO> toDTO(Fuente fuente) {
        return Mono.just(FuenteDTO.builder()
                .id(fuente.getId())
                .path(fuente.getUrl())
                .tipoFuente(fuente.getTipoFuente())
                .build());
    }
}
