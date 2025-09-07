package ar.edu.utn.frba.dds.metaMapa.services.mappers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.FuenteInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.FuenteOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;

public class FuenteMapper {
    public static Fuente toDomain(FuenteInputDTO fuenteDTO) {
        Fuente fuente = new Fuente(fuenteDTO.getPath(), fuenteDTO.getOrigenHecho());
        fuente.setIdFuenteExterna(fuenteDTO.getIdExterno());
        return fuente;
    }

    public static FuenteOutputDTO toDTO(Fuente fuente) {
        return FuenteOutputDTO.builder()
                .id(fuente.getId())
                .idExterno(fuente.getIdFuenteExterna())
                .tipoFuente(fuente.getTipoFuente())
                .path(fuente.getUrl())
                .build();
    }
}
