package ar.edu.utn.frba.dds.metaMapa.dtos.hechoInputDTO;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;


@Data
@Builder
public class HechoInputDTO {
    private String titulo;
    private String descripcion;
    private CategoriaDTO categoria;
    private UbicacionDTO ubicacion;
    private Long idContribuyente;//integer

    @JsonProperty("fechaAcontecimiento")
    private String fechaAcontecimiento;
}