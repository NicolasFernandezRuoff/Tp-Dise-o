package ar.edu.utn.frba.dds.metaMapa.models.dto;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.UbicacionDTO;
import lombok.*;

import java.util.List;

@Builder
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ColeccionDTO {
    private Long id;
    private String titulo;
    private String descripcion;
    private String algoritmoConsenso;
    private List<FuenteDTO> fuentes;
    private List<HechoInputDTO> hechosPorColeccion;
    private String criterioDePertenencia;
    private String imagen;
    private String categoria;
    private String ubicacionesJson; // Son todas las ubicaciones concatenadas en clave valor
}
