package ar.edu.utn.frba.dds.metaMapa.models.dtos;
import ar.edu.utn.frba.dds.MetaMapa.hechos.Hecho;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class HechoOutputDTO {
    private Long id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private UbicacionDTO ubicacion;
    private List<String> etiquetas; // O usar List<IdEtiqueta> si necesitas IDs depende de agregacion
    private LocalDateTime fechaAlta;

    private String origen;

    //Esto sirve para que se recastee de una como localDateTime para respetar el tipo del JSON
    @JsonProperty("fecha_hecho")
    private LocalDateTime fechaHecho;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;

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

