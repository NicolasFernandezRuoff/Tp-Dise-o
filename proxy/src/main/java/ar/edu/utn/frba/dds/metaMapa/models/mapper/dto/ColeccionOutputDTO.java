package ar.edu.utn.frba.dds.metaMapa.models.mapper.dto;


import ar.edu.utn.frba.dds.metaMapa.models.consenso.AlgoritmoConsenso;
import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@ToString
@Builder
@Data
public class ColeccionOutputDTO {
    private String id;
    private String titulo;
    private String descripcion;
    private AlgoritmoConsenso algoritmoConsenso;
    private List<FuenteDTO> fuentes;
    private String criterioDePertenencia;

}