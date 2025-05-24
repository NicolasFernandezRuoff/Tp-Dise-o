package ar.edu.utn.frba.dds.metaMapa.models.dtos;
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
    private String categoria;
    private UbicacionDTO ubicacion;
    private List<String> etiquetas;

    @JsonProperty("fechaAlta")
    private LocalDateTime fechaAlta;

    private String origen;

    @JsonProperty("fecha_hecho")
    private LocalDateTime fechaHecho;

    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;

    private List<String> multimedia;


}

//private Hecho(Hecho.Builder builder) {
//    this.titulo = builder.titulo;
//    this.descripcion = builder.descripcion;
//    this.ubicacion = builder.ubicacion;
//    this.fechaAcontecimiento = builder.fechaAcontecimiento;
//    this.categoria = builder.categoria;
//    this.origen = builder.origen;
//    this.fechaAlta = LocalDateTime.now();
//    this.etiquetas = builder.etiquetas != null ? builder.etiquetas : new ArrayList<>();
//    this.multimedia = builder.multimedia != null ? builder.multimedia : new ArrayList<>();
//    this.contribuyente = builder.contribuyente;
//    this.eliminado = false;
//}

