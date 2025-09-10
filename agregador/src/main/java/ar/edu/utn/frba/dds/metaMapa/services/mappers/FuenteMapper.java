package ar.edu.utn.frba.dds.metaMapa.services.mappers;

import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.inputs.FuenteInputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs.FuenteOutputDTO;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.Fuente;
import ar.edu.utn.frba.dds.metaMapa.models.entities.fuentes.FuenteAdapterFactory;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.OrigenHecho;

public class FuenteMapper {
    public static Fuente toDomain(FuenteInputDTO fuenteDTO) {
        Fuente fuente = new Fuente(fuenteDTO.getPath(), fuenteDTO.getTipoFuente());
        fuente.setIdFuenteExterna(fuenteDTO.getIdExterno());
        fuente.setAdapter(FuenteAdapterFactory.createAdapter(fuente));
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
