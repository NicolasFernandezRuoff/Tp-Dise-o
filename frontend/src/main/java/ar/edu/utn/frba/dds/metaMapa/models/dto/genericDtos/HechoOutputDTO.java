package ar.edu.utn.frba.dds.metaMapa.models.dto.genericDtos;

import ar.edu.utn.frba.dds.metaMapa.models.dto.UbicacionDTO.UbicacionDTO;
import ar.edu.utn.frba.dds.metaMapa.models.enums.OrigenHecho;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HechoOutputDTO {
    @JsonProperty("idHecho") // Mapear desde el campo "idHecho" del JSON
    private Long id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private Long idHechoExterno;
    private UbicacionDTO ubicacion;
    private String fechaAcontecimiento;
    private LocalDateTime fechaAlta;
    private Long idContribuyente;
    private List<String> multimedia;
    private boolean eliminado;
    private LocalDateTime updateAt;
    private boolean tieneSolicitudEliminacionPendiente;
    private FuenteDTO fuenteDTO;
    
    /**
     * Verifica si el hecho puede ser editado (menos de 7 días desde su creación)
     */
    public boolean puedeSerEditado() {
        if (fechaAlta == null) {
            return false;
        }
        LocalDateTime ahora = LocalDateTime.now();
        long diasDesdeCreacion = ChronoUnit.DAYS.between(fechaAlta, ahora);
        return diasDesdeCreacion < 7;
    }
    
    /**
     * Obtiene los días restantes para poder editar
     */
    public long diasRestantesParaEditar() {
        if (fechaAlta == null) {
            return 0;
        }
        LocalDateTime ahora = LocalDateTime.now();
        long diasDesdeCreacion = ChronoUnit.DAYS.between(fechaAlta, ahora);
        return Math.max(0, 7 - diasDesdeCreacion);
    }
    
    /**
     * Método helper para obtener la categoría como objeto CategoriaOutputDTO
     * para compatibilidad con vistas que esperan hecho.categoria.categoria
     */
    public CategoriaOutputDTO getCategoriaAsObject() {
        if (categoria == null) {
            return null;
        }
        CategoriaOutputDTO categoriaDTO = new CategoriaOutputDTO();
        categoriaDTO.setCategoria(categoria);
        return categoriaDTO;
    }
}

