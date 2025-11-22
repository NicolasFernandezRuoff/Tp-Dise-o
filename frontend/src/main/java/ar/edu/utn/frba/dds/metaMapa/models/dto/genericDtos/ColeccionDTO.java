package ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos;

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
    private List<FuenteOutputAgregador> fuentes;
    private List<HechoInputDTO> hechosPorColeccion;
    private List<FiltrosDTO> criterioDePertenencia;
    private String imagen;
    private String categoria;
    private String ubicacionesJson; // Son todas las ubicaciones concatenadas en clave valor
    
    // Campos calculados para vistas
    private Integer cantidadHechos;
    private Integer cantidadFuentes;
    private Integer cantidadCriterios;
    private List<Long> fuentesIds;
    private String fechaCreacion;
    private String fechaModificacion;
}
