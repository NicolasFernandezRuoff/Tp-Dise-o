package ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ColeccionAgregacion {
    private String titulo;
    private String descripcion;
    private List<FiltrosDTO> criterioDePertenencia;
    private String algoritmoConsenso;
    private List<FuenteInputAgregador> fuentes;
}