package ar.edu.utn.frba.dds.metamapa.Models.DTOs;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class HechoOutputDTO {
    private Integer idFuente;
    private Integer idHecho;
    private String titulo;
    private String descripcion;
    private CategoriaDTO categoria;
    private UbicacionDTO ubicacion;
    private List<EtiquetaDTO> etiquetas;
    @JsonProperty("fechaAlta")
    private LocalDateTime fechaAlta;
    private String origen;
    @JsonProperty("fechaDeAcontecimiento")
    private LocalDateTime fechaDeAcontecimiento;
    @JsonProperty("updateAt")
    private LocalDateTime updateAt;
    private List<String> multimedia;
    private Integer idContribuyente;
    private Boolean eliminado;
}