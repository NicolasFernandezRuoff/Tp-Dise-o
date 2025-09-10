package ar.edu.utn.frba.dds.metaMapa.models.mapper.dto;

import ar.edu.utn.frba.dds.metaMapa.models.hechos.Categoria;
import ar.edu.utn.frba.dds.metaMapa.models.hechos.Etiqueta;
import ar.edu.utn.frba.dds.metaMapa.models.hechos.OrigenHecho;
import ar.edu.utn.frba.dds.metaMapa.models.hechos.Ubicacion;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

@Builder
@Data
@ToString
public class HechoDTO {
    @NotNull(message = "¡El título es obligatorio para la creación de un hecho!")
    private final String titulo;
    @NotNull(message = "¡La descripción es obligatoria para la creación de un hecho!")
    private String descripcion;
    @NotNull(message = "¡La categoría es obligatoria para la creación de un hecho!")
    private Categoria categoria;
    @NotNull(message = "¡La ubicación es obligatoria para la creación de un hecho!")
    private Ubicacion ubicacion;
    @NotNull(message = "¡La fecha del acontecimiento es obligatoria para la creación de un hecho!")
    private LocalDateTime fechaAcontecimiento;
    @NotNull(message = "¡La fecha de alta es obligatoria para la creación de un hecho!")
    private LocalDateTime fechaAlta;
    @NotNull(message = "¡El tipo de servicio es obligatorio para la creación de un hecho!")
    private OrigenHecho origen;
    @NotNull(message = "¡El ID es obligatorio para la creación de un hecho!")
    private Long idHecho;
    @NotNull(message = "¡El ID de la fuente es obligatorio para la creación de un hecho!")
    private Long idFuente;
    private List<Etiqueta> etiquetas;
    private boolean eliminado;
    private List<String> multimedia;
    private Long idContribuyente;
    private LocalDateTime updateAt;
}
