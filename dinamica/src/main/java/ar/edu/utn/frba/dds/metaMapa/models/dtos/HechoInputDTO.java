package ar.edu.utn.frba.dds.metaMapa.models.dtos;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Ubicacion;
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