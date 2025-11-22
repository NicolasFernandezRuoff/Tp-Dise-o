package ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder

public class ColeccionInputDTO {
    private Long id;
    private List<FuenteDTO> fuentes;
    private String titulo;
}
