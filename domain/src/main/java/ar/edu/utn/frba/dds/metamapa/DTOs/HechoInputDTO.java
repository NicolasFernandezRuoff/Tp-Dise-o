package ar.edu.utn.frba.dds.MetaMapa.DTOs;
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
    private Integer idContribuyente;
    @JsonProperty("fechaDeAcontecimiento")
    private String fechaDeAcontecimiento;
}