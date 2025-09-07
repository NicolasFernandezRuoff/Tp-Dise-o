package ar.edu.utn.frba.dds.metaMapa.services.mappers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;

public class FuenteMapper {
    public static Fuente toDomain(FuenteDTO fuenteDTO) {
        Fuente fuente = new Fuente(fuenteDTO.getPath(), fuenteDTO.getTipoFuente());
        fuente.setId(fuenteDTO.getId());
        return fuente;
    }

    public static FuenteDTO toDTO(Fuente fuente) {
        return FuenteDTO.builder()
                .id(fuente.getId())
                .path(fuente.getUrl())
                .tipoFuente(fuente.getTipoFuente())
                .build();
    }
}
