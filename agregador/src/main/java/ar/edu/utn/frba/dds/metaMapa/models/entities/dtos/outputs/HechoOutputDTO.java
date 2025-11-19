package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos.outputs;

import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.Etiqueta;
import ar.edu.utn.frba.dds.metaMapa.models.entities.hechos.ubicacion.Ubicacion;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Builder
@Data
public class HechoOutputDTO {
    @NotNull
    @JsonProperty("idHecho")  // Serializar como "idHecho" para el frontend
    private final Long id;
    @NotNull(message = "¡El título es obligatorio para la creación de un hecho!")
    private final String titulo;
    @NotNull(message = "¡La descripción es obligatoria para la creación de un hecho!")
    private String descripcion;
    
    @JsonIgnore  // No serializar el objeto completo
    @NotNull(message = "¡La categoría es obligatoria para la creación de un hecho!")
    private CategoriaOutputDTO categoriaDTO;
    
    @NotNull(message = "¡La ubicación es obligatoria para la creación de un hecho!")
    private Ubicacion ubicacion;
    @NotNull(message = "¡La fecha del acontecimiento es obligatoria para la creación de un hecho!")
    private LocalDateTime fechaAcontecimiento;
    @NotNull(message = "¡La fecha de alta es obligatoria para la creación de un hecho!")
    private LocalDateTime fechaAlta;
    @NotNull(message = "¡La fuente del servicio externo es obligatoria para la creación de un hecho!")
    private FuenteOutputDTO fuenteDTO;
    @NotNull
    private Long idHechoExterno;

    private List<Etiqueta> etiquetas;
    private boolean eliminado;
    private List<String> multimedia;
    private Long idContribuyente;
    private LocalDateTime updateAt;

    // Serializar la categoría como String para compatibilidad con el frontend
    @JsonProperty("categoria")
    public String getCategoria() {
        return categoriaDTO != null ? categoriaDTO.getCategoria() : null;
    }
    
    // Método para mantener compatibilidad con código interno que usa el objeto
    @JsonIgnore
    public CategoriaOutputDTO getCategoriaDTO() {
        return categoriaDTO;
    }

}
