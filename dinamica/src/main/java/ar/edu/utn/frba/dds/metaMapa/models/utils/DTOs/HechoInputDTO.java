package ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.UbicacionDTO.UbicacionDTO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;


@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class HechoInputDTO {
    private String titulo;
    private String descripcion;
    private CategoriaDTO categoria;
    private UbicacionDTO ubicacion;
    private Long idContribuyente;
    private String emailContribuyente;

    @JsonProperty("fechaAcontecimiento")
    private String fechaAcontecimiento;
}