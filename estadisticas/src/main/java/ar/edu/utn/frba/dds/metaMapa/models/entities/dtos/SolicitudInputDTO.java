package ar.edu.utn.frba.dds.metaMapa.models.entities.dtos;

import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.EstadoSolicitud;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Hecho;
import ar.edu.utn.frba.dds.metaMapa.models.entities.agregacion.Solicitud;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
public class SolicitudInputDTO {
    @JsonProperty("idSolicitud")
    private Long id;
    
    @JsonProperty("idHecho")
    private Long idHecho;
    
    // Estructura anidada para estadoReciente.estado
    private EstadoRecienteDTO estadoReciente;
    
    public Solicitud fromEntity() {
        // Logging para debug
        if (estadoReciente == null) {
            System.out.println("[SolicitudInputDTO] estadoReciente es null para solicitud ID=" + id);
        } else {
            System.out.println("[SolicitudInputDTO] estadoReciente no es null. Estado=" + estadoReciente.getEstado() + " para solicitud ID=" + id);
        }
        
        // Obtener el estado desde estadoReciente si existe, si no, usar null
        EstadoSolicitud estado = estadoReciente != null && estadoReciente.getEstado() != null
                ? convertirEstado(estadoReciente.getEstado())
                : null;
        
        System.out.println("[SolicitudInputDTO] Estado convertido: " + estado + " para solicitud ID=" + id);
        
        return Solicitud.builder()
                .estadoSolicitud(estado)
                .hecho(Hecho.builder()
                        .id(idHecho != null ? idHecho : id)
                        .build())
                .id(id)
                .build();
    }
    
    /**
     * Convierte el EstadoSolicitud del agregador al del módulo estadisticas
     * Mapea RECHAZADO_SPAM -> RECHAZADA_SPAM y otros estados
     */
    private EstadoSolicitud convertirEstado(String estadoStr) {
        if (estadoStr == null) {
            return null;
        }
        
        // Normalizar el string para comparar
        String estadoNormalizado = estadoStr.trim().toUpperCase();
        
        // Mapear los estados del agregador al enum de estadisticas
        switch (estadoNormalizado) {
            case "PENDIENTE":
                return EstadoSolicitud.PENDIENTE;
            case "ACEPTADO":
                return EstadoSolicitud.ACEPTADA;
            case "CANCELADO":
                return EstadoSolicitud.CANCELADA;
            case "RECHAZADO_SPAM":
                return EstadoSolicitud.RECHAZADA_SPAM;
            default:
                return null;
        }
    }
    
    // Clase interna para mapear estadoReciente
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class EstadoRecienteDTO {
        private String estado;
        
        public String getEstado() {
            return estado;
        }
        
        public void setEstado(String estado) {
            this.estado = estado;
        }
    }

}
