package ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs;
import ar.edu.utn.frba.dds.metaMapa.models.utils.DTOs.UbicacionDTO.UbicacionDTO;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;


@Data
@Builder
@ToString
public class HechoInputDTO {
    private String titulo;
    private String descripcion;
    private CategoriaDTO categoria;
    private UbicacionDTO ubicacion;
    private Long idContribuyente;

    @JsonProperty("fechaAcontecimiento")
    private String fechaAcontecimiento;
}